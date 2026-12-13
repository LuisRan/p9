package mx.ipn.escom.p9

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

val wire = Json { ignoreUnknownKeys = true; encodeDefaults = true }

@Serializable
data class NoticeRequest(val id: String, val title: String, val createdAt: Long, val version: Int = 1)

@Serializable
data class Confirmation(
    val id: String,
    val occurredAt: Long,
    val requestId: String? = null,
    val version: Int = 1,
    val source: String = "wear-os",
)

@Serializable
data class RelayState(
    val request: NoticeRequest? = null,
    val confirmations: List<Confirmation> = emptyList(),
)

@Serializable
data class WatchEntry(val confirmation: Confirmation, val sent: Boolean = false)

fun isOld(timestamp: Long, now: Long): Boolean = now - timestamp >= 24 * 60 * 60 * 1000

fun recordDelivery(entries: List<WatchEntry>, id: String): List<WatchEntry> =
    entries.map { if (it.confirmation.id == id) it.copy(sent = true) else it }

fun mergeConfirmations(previous: List<Confirmation>, incoming: List<Confirmation>): List<Confirmation> =
    (previous + incoming.filter { it.version == 1 && it.source == "wear-os" })
        .distinctBy { it.id }
        .sortedByDescending { it.occurredAt }
