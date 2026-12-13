package mx.ipn.escom.p9

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import mx.ipn.escom.p9.mobile.BuildConfig
import java.util.UUID

@Serializable
private data class CampusUser(val uid: String)

@Serializable
private data class CampusLogin(val user: CampusUser, val token: String)

@Serializable
private data class CampusNotice(val id: String, val title: String, val wearAcknowledgedAt: String? = null)

@Serializable
private data class CampusInbox(val notices: List<CampusNotice>)

@Serializable
private data class CampusAck(val wearAcknowledgedAt: String)

@Serializable
private data class NoticeLink(
    val owner: String,
    val server: String,
    val campusId: String,
    val request: NoticeRequest,
    val published: Boolean = false,
    val acknowledgedAt: String? = null,
)

private data class CampusSession(val server: String, val owner: String, val client: Http)

class PhoneActivity : SyncActivity() {
    override val debugBuild get() = BuildConfig.DEBUG
    private lateinit var root: LinearLayout
    private lateinit var wearable: TextView
    private lateinit var linkStatus: TextView
    private lateinit var campus: TextView
    private lateinit var login: Button
    private lateinit var inbox: Button
    private lateinit var logout: Button
    private lateinit var activity: TextView
    private var session: CampusSession? = null
    private var connectionInfo = "Esperando al relé"
    private var campusInfo = "Inicia sesión de Aviso Campus."
    private var night = false
    private var blue = false
    private val linksCodec = ListSerializer(NoticeLink.serializer())
    private val resultsCodec = ListSerializer(Confirmation.serializer())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        night = prefs.getBoolean("night", false)
        blue = prefs.getBoolean("blue", false)
        build()
    }

    private val accent: Int get() = Color.parseColor(
        if (night) if (blue) "#A9CBFF" else "#FFC1D4" else if (blue) "#15509B" else "#781B43"
    )
    private val ink: Int get() = Color.parseColor(if (night) "#F5EEF3" else "#291D29")
    private val surface: Int get() = Color.parseColor(if (night) "#1C1821" else "#FFF9FC")
    private val panel: Int get() = Color.parseColor(if (night) "#2D2632" else "#F4E9F0")

    private fun build() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(14), dp(24), dp(28))
            setBackgroundColor(surface)
            setOnApplyWindowInsetsListener { view, insets ->
                @Suppress("DEPRECATION")
                val top = insets.systemWindowInsetTop
                @Suppress("DEPRECATION")
                val bottom = insets.systemWindowInsetBottom
                view.setPadding(dp(24), top + dp(14), dp(24), bottom + dp(28))
                insets
            }
        }
        setContentView(ScrollView(this).apply { addView(root) })
        text("Campus", 14f, accent)
        text("Confirmación desde el reloj", 32f, ink, bold = true)
        linkStatus = text("", 14f, accent)
        wearable = card()
        button("Configurar relé") { configureRelay { linkStatus.text = "Nueva configuración guardada" } }
        text("Avisos de Práctica 7", 23f, ink, bold = true)
        campus = card()
        login = button("Iniciar sesión en P7") { loginDialog() }
        inbox = button("Elegir aviso para el reloj") { loadInbox() }
        logout = button("Cerrar sesión") { signOut() }
        activity = text("", 14f, accent)
        text("Apariencia", 18f, ink, bold = true)
        val themes = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        root.addView(themes)
        button(if (blue) "Tema guinda" else "Tema azul", themes) {
            blue = !blue
            prefs.edit().putBoolean("blue", blue).apply()
            build()
        }
        button(if (night) "Modo claro" else "Modo oscuro", themes) {
            night = !night
            prefs.edit().putBoolean("night", night).apply()
            build()
        }
        render(prefs.getString("demo", null)?.let { wire.decodeFromString<Confirmation>(it) })
        renderCampus()
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(null, Typeface.BOLD)
        setPadding(0, dp(5), 0, dp(5))
        root.addView(this)
    }

    private fun card(): TextView = text("", 17f, ink).apply {
        background = GradientDrawable().apply { setColor(panel); cornerRadius = dp(16).toFloat() }
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }

    private fun button(value: String, parent: LinearLayout = root, action: () -> Unit): Button = Button(this).apply {
        text = value
        isAllCaps = false
        minHeight = dp(48)
        setTextColor(accent)
        setOnClickListener { action() }
        parent.addView(this)
    }

    private fun render(last: Confirmation?) {
        val synced = prefs.getLong("relaySynced", 0)
        linkStatus.text = connectionInfo
        wearable.text = if (last == null) "Actividad de demostración\nAún no hay confirmaciones del reloj."
            else buildString {
                append("Actividad de demostración\nOrigen: Wear OS")
                append("\nFecha: ").append(date(last.occurredAt))
                append("\nEstado: ").append(if (isOld(last.occurredAt, System.currentTimeMillis())) "Antiguo" else "Confirmado")
                append("\nÚltima sincronización: ").append(date(synced))
                if (connectionInfo.startsWith("Sin conexión")) append("\nMostrando copia local")
            }
    }

    private fun links() = wire.decodeFromString(linksCodec, prefs.getString("links", "[]")!!)
    private fun save(links: List<NoticeLink>) {
        check(prefs.edit().putString("links", wire.encodeToString(linksCodec, links)).commit())
    }

    @Synchronized private fun currentSession() = session
    @Synchronized private fun setSession(value: CampusSession?) { session = value }

    private fun renderCampus() {
        val signedIn = currentSession() != null
        login.visibility = if (signedIn) View.GONE else View.VISIBLE
        inbox.visibility = if (signedIn) View.VISIBLE else View.GONE
        logout.visibility = if (signedIn) View.VISIBLE else View.GONE
        campus.text = campusInfo
    }

    private fun loginDialog() {
        val fields = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), 0, dp(20), 0) }
        val url = field(fields, "Servidor P7", prefs.getString("campusServer", "http://10.0.2.2:8787").orEmpty())
        val email = field(fields, "Correo")
        val password = field(fields, "Contraseña", secret = true)
        AlertDialog.Builder(this).setTitle("Cuenta de Aviso Campus").setView(fields)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Entrar") { _, _ ->
                val address = url.text.toString().trim().trimEnd('/')
                val credentials = buildJsonObject {
                    put("email", email.text.toString().trim())
                    put("password", password.text.toString())
                }.toString()
                doCampus {
                    val http = Http(address, null, debugBuild)
                    val result = wire.decodeFromString<CampusLogin>(http.request("/v1/auth/login", "POST", credentials))
                    setSession(CampusSession(address, result.user.uid, Http(address, result.token, debugBuild)))
                    prefs.edit().putString("campusServer", address).apply()
                    runOnUiThread {
                        campusInfo = "Sesión activa. Elige un aviso para enviarlo."
                        activity.text = ""
                        renderCampus()
                    }
                }
            }.show()
    }

    private fun loadInbox() {
        val account = currentSession() ?: return
        doCampus {
            val data = wire.decodeFromString<CampusInbox>(account.client.request("/v1/inbox"))
            val pending = data.notices.filter { it.wearAcknowledgedAt == null }
            runOnUiThread {
                if (pending.isEmpty()) {
                    activity.text = "No hay avisos sin confirmar."
                } else {
                    activity.text = ""
                    AlertDialog.Builder(this).setTitle("Enviar al reloj")
                        .setItems(pending.map { it.title }.toTypedArray()) { _, index -> sendNotice(account, pending[index]) }
                        .setNegativeButton("Cancelar", null).show()
                }
            }
        }
    }

    private fun sendNotice(account: CampusSession, item: CampusNotice) = doCampus {
        val existing = links()
        val pending = existing.firstOrNull { it.owner == account.owner && it.server == account.server && it.acknowledgedAt == null }
        if (pending != null) {
            runOnUiThread { activity.text = "Confirma primero el aviso pendiente: ${pending.request.title}" }
        } else {
            val request = NoticeRequest(UUID.randomUUID().toString(), item.title, System.currentTimeMillis())
            save(listOf(NoticeLink(account.owner, account.server, item.id, request)) + existing)
            runOnUiThread { activity.text = "Aviso en cola para el reloj." }
        }
    }

    private fun signOut() {
        val account = currentSession() ?: return
        setSession(null)
        campusInfo = "Sesión cerrada. Inicia sesión para sincronizar con P7."
        activity.text = ""
        renderCampus()
        worker.execute { runCatching { account.client.request("/v1/auth/logout", "POST") } }
    }

    private fun doCampus(work: () -> Unit) {
        activity.text = "Consultando Aviso Campus…"
        worker.execute {
            try { work() } catch (error: Exception) {
                runOnUiThread { activity.text = readableError(error) }
            }
        }
    }

    override fun sync() {
        val client = relay()
        if (client == null) {
            runOnUiThread { linkStatus.text = "Configura el relé para recibir confirmaciones." }
            return
        }
        val account = currentSession()
        var records = links()
        val waiting = if (account == null) emptyList() else records.filter {
            it.owner == account.owner && it.server == account.server && it.acknowledgedAt == null
        }
        for (link in waiting.filterNot { it.published }) {
            client.request("/v1/requests/${link.request.id}", "PUT", wire.encodeToString(link.request))
            records = records.map { if (it.request.id == link.request.id) it.copy(published = true) else it }
            save(records)
        }
        val state = wire.decodeFromString<RelayState>(client.request("/v1/state"))
        val previous = wire.decodeFromString(resultsCodec, prefs.getString("confirmations", "[]")!!)
        val events = mergeConfirmations(previous, state.confirmations)
        val demo = events.firstOrNull { it.requestId == null }
        prefs.edit().putString("demo", demo?.let { wire.encodeToString(it) })
            .putString("confirmations", wire.encodeToString(resultsCodec, events.take(200)))
            .putLong("relaySynced", System.currentTimeMillis()).apply()
        runOnUiThread {
            connectionInfo = "Relé conectado"
            render(demo)
        }
        if (account != null) {
            try {
                for (link in waiting) {
                    val confirmation = events.firstOrNull { it.requestId == link.request.id } ?: continue
                    val payload = buildJsonObject { put("eventId", confirmation.id); put("version", confirmation.version) }
                    val result = account.client.request("/v1/inbox/${link.campusId}/wear-ack", "PUT", payload.toString())
                    val ack = wire.decodeFromString<CampusAck>(result)
                    records = records.map {
                        if (it.request.id == link.request.id) it.copy(acknowledgedAt = ack.wearAcknowledgedAt) else it
                    }
                    save(records)
                }
                val latest = records.firstOrNull { it.owner == account.owner && it.server == account.server }
                runOnUiThread {
                    if (currentSession() != account) return@runOnUiThread
                    campusInfo = when {
                        latest == null -> "Sesión activa. Elige un aviso para enviarlo."
                        latest.acknowledgedAt != null -> "${latest.request.title}\nConfirmado en P7 · ${date(java.time.Instant.parse(latest.acknowledgedAt).toEpochMilli())}"
                        else -> "${latest.request.title}\nEnviado al reloj · esperando confirmación"
                    }
                    if (latest?.acknowledgedAt != null) activity.text = ""
                    renderCampus()
                }
            } catch (error: Exception) {
                runOnUiThread {
                    if (currentSession() != account) return@runOnUiThread
                    campusInfo = "Confirmación pendiente en Aviso Campus. ${readableError(error)}"
                    renderCampus()
                }
            }
        }
    }

    override fun showSyncError(error: Exception) {
        val cached = prefs.getString("demo", null)?.let { wire.decodeFromString<Confirmation>(it) }
        runOnUiThread {
            connectionInfo = "Sin conexión al relé. ${readableError(error)}"
            render(cached)
        }
    }
}
