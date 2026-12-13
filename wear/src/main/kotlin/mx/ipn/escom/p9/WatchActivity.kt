package mx.ipn.escom.p9

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.InputDevice
import android.view.MotionEvent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlinx.serialization.builtins.ListSerializer
import mx.ipn.escom.p9.wear.BuildConfig
import java.util.UUID

class WatchActivity : SyncActivity() {
    override val debugBuild get() = BuildConfig.DEBUG
    private lateinit var tasks: TextView
    private lateinit var status: TextView
    private lateinit var rotary: TextView
    private lateinit var scroll: ScrollView
    private lateinit var confirm: Button
    private lateinit var campus: Button
    private var shownNotice: NoticeRequest? = null
    private var turns = 0
    private val entryList = ListSerializer(WatchEntry.serializer())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(28), dp(24), dp(28), dp(24))
        }
        scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(Color.rgb(19, 15, 22))
            addView(content)
        }
        setContentView(scroll)
        val title = label(content, "Confirmación", 22f)
        title.setTypeface(null, Typeface.BOLD)
        status = label(content, "Buscando relé…", 13f)
        tasks = label(content, "", 15f)
        confirm = button(content, "Confirmar demo") { record(null) }
        campus = button(content, "Confirmar aviso") { shownNotice?.let { record(it) } }
        rotary = label(content, "Desliza o gira la corona", 12f)
        button(content, "Configurar relé") { configureRelay { status.text = "Conectando…" } }
        render(entries(), cachedNotice(), null)
    }

    private fun label(content: LinearLayout, value: String, size: Float): TextView = TextView(this).apply {
        text = value
        textSize = size
        gravity = Gravity.CENTER
        setTextColor(Color.WHITE)
        setPadding(0, dp(4), 0, dp(4))
        content.addView(this, LinearLayout.LayoutParams(-1, -2))
    }

    private fun button(content: LinearLayout, value: String, action: () -> Unit): Button = Button(this).apply {
        text = value
        isAllCaps = false
        minHeight = dp(48)
        setOnClickListener { action() }
        content.addView(this, LinearLayout.LayoutParams(-1, -2))
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_SCROLL && event.isFromSource(InputDevice.SOURCE_ROTARY_ENCODER)) {
            val amount = event.getAxisValue(MotionEvent.AXIS_SCROLL)
            scroll.smoothScrollBy(0, (amount * dp(44)).toInt())
            turns++
            rotary.text = "Corona detectada · $turns"
            return true
        }
        return super.dispatchGenericMotionEvent(event)
    }

    private fun entries(): List<WatchEntry> = wire.decodeFromString(entryList, prefs.getString("entries", "[]")!!)
    private fun cachedNotice(): NoticeRequest? = prefs.getString("notice", null)?.let { wire.decodeFromString(it) }

    private fun writeEntries(entries: List<WatchEntry>) {
        check(prefs.edit().putString("entries", wire.encodeToString(entryList, entries)).commit())
    }

    private fun record(request: NoticeRequest?) {
        if (request == null) confirm.isEnabled = false else campus.isEnabled = false
        worker.execute {
            try {
                val current = entries()
                if (request == null || current.none { it.confirmation.requestId == request.id }) {
                    val event = Confirmation(UUID.randomUUID().toString(), System.currentTimeMillis(), request?.id)
                    writeEntries(listOf(WatchEntry(event)) + current)
                }
                val saved = entries()
                runOnUiThread {
                    confirm.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                    render(saved, cachedNotice(), "Guardado en el reloj")
                }
                sync()
            } catch (error: Exception) {
                showSyncError(error)
            }
        }
    }

    override fun sync() {
        val client = relay()
        if (client == null) {
            val local = entries()
            val notice = cachedNotice()
            runOnUiThread { render(local, notice, "Relé sin configurar") }
            return
        }
        var local = entries()
        for (entry in local.filterNot { it.sent }) {
            val event = entry.confirmation
            client.request("/v1/events/${event.id}", "PUT", wire.encodeToString(event))
            local = recordDelivery(local, event.id)
            writeEntries(local)
        }
        val serverState = wire.decodeFromString<RelayState>(client.request("/v1/state"))
        val request = serverState.request?.takeIf { it.version == 1 }
        val edit = prefs.edit()
        if (request == null) edit.remove("notice") else edit.putString("notice", wire.encodeToString(request))
        edit.commit()
        runOnUiThread { render(local, request, "Relé conectado") }
    }

    override fun showSyncError(error: Exception) {
        val local = entries()
        val notice = cachedNotice()
        val note = if (error is HttpError && error.status == 401) "Clave del relé rechazada"
            else "Sin conexión · datos locales"
        runOnUiThread { render(local, notice, note) }
    }

    private fun render(entries: List<WatchEntry>, notice: NoticeRequest?, connection: String?) {
        if (connection != null) status.text = connection
        shownNotice = notice
        val demo = entries.firstOrNull { it.confirmation.requestId == null }
        val ack = entries.firstOrNull { it.confirmation.requestId == notice?.id && notice != null }
        val pending = entries.count { !it.sent }
        tasks.text = buildString {
            append(if (demo == null) "Demo sin confirmar" else "Demo · ${date(demo.confirmation.occurredAt)}")
            if (pending > 0) append("\nPendientes: $pending")
            if (notice != null) {
                append("\n\n").append(notice.title)
                if (isOld(notice.createdAt, System.currentTimeMillis())) append("\nAviso antiguo")
                if (ack != null) append(if (ack.sent) "\nConfirmado" else "\nConfirmado · pendiente")
            }
        }
        confirm.isEnabled = true
        campus.visibility = if (notice == null) android.view.View.GONE else android.view.View.VISIBLE
        campus.isEnabled = notice != null && ack == null
    }
}
