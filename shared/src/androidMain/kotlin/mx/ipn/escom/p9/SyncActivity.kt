package mx.ipn.escom.p9

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import java.text.DateFormat
import java.util.Date
import java.util.concurrent.Executors

abstract class SyncActivity : Activity() {
    protected lateinit var prefs: SharedPreferences
    protected val worker = Executors.newSingleThreadExecutor()
    private val handler = Handler(Looper.getMainLooper())
    private var active = false
    private var running = false
    private val poll = object : Runnable {
        override fun run() {
            if (!active || running) return
            running = true
            worker.execute {
                try {
                    sync()
                } catch (error: Exception) {
                    showSyncError(error)
                } finally {
                    handler.post {
                        running = false
                        if (active) handler.postDelayed(this, 4_000)
                    }
                }
            }
        }
    }

    protected abstract val debugBuild: Boolean
    protected abstract fun sync()
    protected abstract fun showSyncError(error: Exception)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("campus", Context.MODE_PRIVATE)
        if (debugBuild) {
            val endpoint = intent.getStringExtra("relay_url")
            val key = intent.getStringExtra("relay_key")
            if (endpoint != null && key != null) {
                prefs.edit().putString("relayUrl", endpoint).putString("relayKey", key).commit()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        active = true
        handler.removeCallbacks(poll)
        handler.post(poll)
    }

    override fun onStop() {
        active = false
        handler.removeCallbacks(poll)
        super.onStop()
    }

    override fun onDestroy() {
        worker.shutdown()
        super.onDestroy()
    }

    protected fun relay(): Http? {
        val key = prefs.getString("relayKey", "").orEmpty()
        if (key.isBlank()) return null
        return Http(prefs.getString("relayUrl", "http://10.0.2.2:8790").orEmpty(), key, debugBuild)
    }

    protected fun configureRelay(onSaved: () -> Unit) {
        val fields = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), 0, dp(18), 0)
        }
        val endpoint = field(fields, "Dirección del relé", prefs.getString("relayUrl", "http://10.0.2.2:8790").orEmpty())
        val key = field(fields, "Clave del relé", prefs.getString("relayKey", "").orEmpty(), secret = true)
        AlertDialog.Builder(this).setTitle("Conexión al relé").setView(fields)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Guardar") { _, _ ->
                prefs.edit().putString("relayUrl", endpoint.text.toString().trim())
                    .putString("relayKey", key.text.toString().trim()).apply()
                onSaved()
            }.show()
    }

    protected fun field(parent: ViewGroup, label: String, initial: String = "", secret: Boolean = false): EditText =
        EditText(this).apply {
            hint = label
            contentDescription = label
            isSingleLine = true
            if (secret) inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setText(initial)
            setSelectAllOnFocus(true)
            parent.addView(this, ViewGroup.LayoutParams(-1, -2))
        }

    protected fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    protected fun date(value: Long): String = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
        .format(Date(value))

    protected fun readableError(error: Exception): String = when ((error as? HttpError)?.status) {
        400 -> "Revisa los datos enviados (400)."
        401 -> "Acceso rechazado (401). Revisa la clave o inicia sesión de nuevo."
        404 -> "Aviso no disponible para esta cuenta (404)."
        409 -> "El servidor conservó la confirmación anterior (409)."
        else -> if (error is IllegalArgumentException) error.message ?: "Revisa la configuración."
            else "Sin conexión. Vuelve a intentarlo cuando el servidor esté disponible."
    }
}
