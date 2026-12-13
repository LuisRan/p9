package mx.ipn.escom.p9

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI

class HttpError(val status: Int) : IOException("HTTP ${status}")

class Http(private val endpoint: String, private val token: String?, private val dev: Boolean) {
    fun request(path: String, method: String = "GET", body: String? = null): String {
        val base = URI(endpoint.trim().trimEnd('/'))
        require(base.host != null && base.userInfo == null && base.query == null && base.fragment == null) {
            "Revisa la dirección del servidor."
        }
        require(base.scheme == "https" ||
            (dev && base.scheme == "http" && base.host in setOf("10.0.2.2", "127.0.0.1", "localhost"))) {
            "Usa HTTPS o la dirección local de depuración."
        }
        val connection = URI(base.toString() + path).toURL().openConnection() as HttpURLConnection
        try {
            connection.instanceFollowRedirects = false
            connection.requestMethod = method
            connection.connectTimeout = 2500
            connection.readTimeout = 2500
            token?.let { connection.setRequestProperty("Authorization", "Bearer $it") }
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json")
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val status = connection.responseCode
            if (status !in 200..299) throw HttpError(status)
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}
