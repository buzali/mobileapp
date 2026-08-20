package coredevices.ring.agent

import com.eygraber.uri.Uri
import coredevices.ring.data.RetryTarget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class RingDeepLinksTest {

    private fun parse(uri: String) = RingDeepLinks.parseRetryRecording(Uri.parse(uri))

    @Test
    fun retryLinkRoundTrips() {
        val target = RetryTarget(recordingId = 12, recordingEntryId = 34)
        assertEquals(target, parse(RingDeepLinks.retryRecording(target)))
    }

    @Test
    fun rejectsAnotherHostsRetryPath() {
        assertNull(parse("pebblecore://deep-link/retry-recording?recordingId=1&entryId=2"))
    }

    @Test
    fun rejectsAnotherScheme() {
        assertNull(parse("pebble://index-link/retry-recording?recordingId=1&entryId=2"))
    }

    @Test
    fun rejectsAnotherPath() {
        assertNull(parse("pebblecore://index-link/send-to-me?recordingId=1&entryId=2"))
    }

    @Test
    fun rejectsMissingEntryId() {
        assertNull(parse("pebblecore://index-link/retry-recording?recordingId=1"))
    }

    @Test
    fun rejectsMissingRecordingId() {
        assertNull(parse("pebblecore://index-link/retry-recording?entryId=2"))
    }

    @Test
    fun rejectsNonNumericIds() {
        assertNull(parse("pebblecore://index-link/retry-recording?recordingId=abc&entryId=2"))
        assertNull(parse("pebblecore://index-link/retry-recording?recordingId=1&entryId=abc"))
    }
}
