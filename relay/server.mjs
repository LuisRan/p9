import { createHash, timingSafeEqual } from 'node:crypto';
import { createServer } from 'node:http';
import { DatabaseSync } from 'node:sqlite';
import { pathToFileURL } from 'node:url';

const uuid = /^[a-f0-9]{8}-[a-f0-9]{4}-4[a-f0-9]{3}-[89ab][a-f0-9]{3}-[a-f0-9]{12}$/;
const digest = (value) => createHash('sha256').update(value).digest();
const validDate = (value) => Number.isSafeInteger(value) && value > 0 && value <= Date.now() + 300_000;
const issue = (status, message) => Object.assign(new Error(message), { status });

async function readBody(request) {
  const chunks = [];
  let size = 0;
  for await (const chunk of request) {
    size += chunk.length;
    if (size > 4096) throw issue(413, 'Payload too large');
    chunks.push(chunk);
  }
  try {
    return JSON.parse(Buffer.concat(chunks).toString('utf8'));
  } catch {
    throw issue(400, 'Invalid JSON');
  }
}

export function createRelay({ database, key }) {
  if (!/^[a-f0-9]{32,}$/.test(key ?? '')) throw new Error('Set P9_RELAY_KEY using openssl rand -hex 24');
  const db = new DatabaseSync(database);
  db.exec(`
    PRAGMA journal_mode = WAL;
    PRAGMA foreign_keys = ON;
    PRAGMA busy_timeout = 5000;
    CREATE TABLE IF NOT EXISTS requests (id TEXT PRIMARY KEY, payload TEXT NOT NULL);
    CREATE TABLE IF NOT EXISTS confirmations (
      id TEXT PRIMARY KEY, request_id TEXT REFERENCES requests(id), payload TEXT NOT NULL
    );
    CREATE UNIQUE INDEX IF NOT EXISTS confirmations_request ON confirmations(request_id);
  `);

  const server = createServer(async (request, response) => {
    const send = (status, data) => {
      response.writeHead(status, { 'Content-Type': 'application/json', 'Cache-Control': 'no-store' });
      response.end(JSON.stringify(data));
    };
    try {
      if (!timingSafeEqual(digest(request.headers.authorization ?? ''), digest(`Bearer ${key}`))) {
        throw issue(401, 'Invalid relay key');
      }
      if (request.method === 'GET' && request.url === '/v1/state') {
        const latest = db.prepare('SELECT payload FROM requests ORDER BY rowid DESC LIMIT 1').get();
        const confirmations = db.prepare('SELECT payload FROM confirmations ORDER BY rowid DESC LIMIT 200').all();
        return send(200, {
          request: latest ? JSON.parse(latest.payload) : null,
          confirmations: confirmations.map(({ payload }) => JSON.parse(payload)),
        });
      }

      const route = /^\/v1\/(requests|events)\/([^/]+)$/.exec(request.url);
      if (request.method !== 'PUT' || !route) throw issue(404, 'Unknown route');
      const [, collection, id] = route;
      const body = await readBody(request);
      if (!uuid.test(id) || body?.version !== 1 || body?.id !== id) throw issue(400, 'Invalid ID or version');

      if (collection === 'requests') {
        const { title, createdAt } = body;
        if (typeof title !== 'string' || !title.trim() || title.length > 80 || !validDate(createdAt)) {
          throw issue(400, 'Invalid notice');
        }
        const payload = JSON.stringify({ id, title, createdAt, version: 1 });
        const existing = db.prepare('SELECT payload FROM requests WHERE id = ?').get(id);
        if (existing && existing.payload !== payload) throw issue(409, 'ID already in use');
        db.prepare('INSERT OR IGNORE INTO requests VALUES (?, ?)').run(id, payload);
        return send(200, JSON.parse(payload));
      }

      const { occurredAt, requestId, source } = body;
      if (!validDate(occurredAt) || source !== 'wear-os' || (requestId !== null && !uuid.test(requestId))) {
        throw issue(400, 'Invalid confirmation');
      }
      if (requestId && !db.prepare('SELECT 1 FROM requests WHERE id = ?').get(requestId)) {
        throw issue(404, 'Notice unavailable');
      }
      const payload = JSON.stringify({ id, occurredAt, requestId, version: 1, source });
      const existing = db.prepare('SELECT payload FROM confirmations WHERE id = ?').get(id);
      if (existing && existing.payload !== payload) throw issue(409, 'ID already in use');
      db.prepare('INSERT OR IGNORE INTO confirmations VALUES (?, ?, ?)').run(id, requestId, payload);
      const saved = existing ?? (requestId
        ? db.prepare('SELECT payload FROM confirmations WHERE request_id = ?').get(requestId)
        : { payload });
      return send(200, JSON.parse(saved.payload));
    } catch (error) {
      if (!error.status) console.error(error);
      return send(error.status ?? 500, { error: error.status ? error.message : 'Service unavailable' });
    }
  });
  server.on('close', () => db.close());
  return server;
}

if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) {
  const relay = createRelay({ database: process.env.P9_RELAY_DB ?? 'relay.sqlite', key: process.env.P9_RELAY_KEY });
  relay.listen(Number(process.env.P9_RELAY_PORT ?? 8790), '127.0.0.1', () => {
    console.log('Wear relay listening on', relay.address());
  });
}
