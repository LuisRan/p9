package mx.ipn.escom.p9

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ProtocolTest {
    @Test fun duplicateKeepsOriginalAndUnsupportedVersionIsIgnored() {
        val first = Confirmation("first", 1)
        val latest = Confirmation("latest", 2)
        val invalid = Confirmation("invalid", 300, version = 3)
        assertEquals(listOf(latest, first),
            mergeConfirmations(listOf(first), listOf(invalid, latest, first.copy(occurredAt = 600))))
    }

    @Test fun oldBoundaryAndDeliveryStatus() {
        val confirmation = Confirmation("action", 100)
        assertFalse(isOld(100, 86_400_099))
        assertTrue(isOld(100, 86_400_100))
        assertEquals(listOf(WatchEntry(confirmation, sent = true)),
            recordDelivery(listOf(WatchEntry(confirmation)), "action"))
        assertEquals(confirmation, wire.decodeFromString<Confirmation>(wire.encodeToString(confirmation)))
    }
}
