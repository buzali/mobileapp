package coredevices.ring.agent

import com.eygraber.uri.Uri
import coredevices.ring.data.RetryTarget

/** Deep links handled by [ShortcutActionHandler]. */
object RingDeepLinks {
    private const val SCHEME = "pebblecore"
    private const val HOST = "index-link"

    const val PATH_RETRY_RECORDING = "retry-recording"

    private const val PARAM_RECORDING_ID = "recordingId"
    private const val PARAM_ENTRY_ID = "entryId"

    fun isRingLink(uri: Uri) = uri.scheme == SCHEME && uri.host == HOST

    fun retryRecording(target: RetryTarget) =
        "$SCHEME://$HOST/$PATH_RETRY_RECORDING" +
            "?$PARAM_RECORDING_ID=${target.recordingId}" +
            "&$PARAM_ENTRY_ID=${target.recordingEntryId}"

    fun parseRetryRecording(uri: Uri): RetryTarget? {
        if (!isRingLink(uri) || uri.pathSegments.firstOrNull() != PATH_RETRY_RECORDING) return null
        val recordingId = uri.getQueryParameter(PARAM_RECORDING_ID)?.toLongOrNull() ?: return null
        val entryId = uri.getQueryParameter(PARAM_ENTRY_ID)?.toLongOrNull() ?: return null
        return RetryTarget(recordingId, entryId)
    }
}
