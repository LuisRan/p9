import { strict as assert } from 'node:assert';
import { randomUUID } from 'node:crypto';
import { mkdtemp, rm } from 'node:fs/promises';
import { once } from 'node:events';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { test } from 'node:test';
import { createRelay } from './server.mjs';

test('relay protects state, deduplicates and restores the exchange after restart', async () => {
  const dir = await mkdtemp(join(tmpdir(), 'p9-relay-'));
  const key = 'cd'.repeat(24);
  const config = { database: join(dir, 'test.sqlite'), key };
  let server;
  async function start() {
    server = createRelay(config).listen(0, '127.0.0.1');
    await once(server, 'listening');
  }
  async function request(path, body, token = key) {
    const response = await fetch(`http://127.0.0.1:${server.address().port}/v1/${path}`, {
      method: body ? 'PUT' : 'GET', body: body && JSON.stringify(body),
      headers: { Authorization: `Bearer ${token}` },
    });
    return [response.status, await response.json()];
  }
  try {
    await start();
    assert.equal((await request('state', null, 'incorrect'))[0], 401);
    const notice = { id: randomUUID(), version: 1, createdAt: Date.now(), title: 'Horario de evaluación' };
    assert.deepEqual(await request(`requests/${notice.id}`, notice), [200, notice]);
    const event = { id: randomUUID(), version: 1, source: 'wear-os', occurredAt: Date.now(), requestId: notice.id };
    const path = `events/${event.id}`;
    assert.equal((await request(path, { ...event, version: 2 }))[0], 400);
    assert.equal((await request(path, { ...event, requestId: randomUUID() }))[0], 404);
    assert.deepEqual(await request(path, event), [200, event]);
    assert.deepEqual(await request(path, event), [200, event]);
    assert.equal((await request(path, { ...event, occurredAt: event.occurredAt - 1 }))[0], 409);
    const duplicate = { ...event, id: randomUUID() };
    assert.deepEqual(await request(`events/${duplicate.id}`, duplicate), [200, event]);
    await new Promise(resolve => server.close(resolve));
    await start();
    assert.deepEqual(await request('state'), [200, { request: notice, confirmations: [event] }]);
  } finally {
    if (server?.listening) await new Promise(resolve => server.close(resolve));
    await rm(dir, { recursive: true, force: true });
  }
});
