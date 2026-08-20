package coredevices.ring.service.recordings

import coredevices.indexai.data.entity.RecordingEntryEntity
import coredevices.libindex.database.dao.RingTransferDao
import coredevices.ring.database.room.repository.RecordingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * Re-enqueues a recording whose processing failed. A ring transfer is retried from the audio
 * still held on the device; anything else is retried from the locally stored file.
 */
class RecordingRetrier(
    private val recordingQueue: RecordingProcessingQueue,
    private val ringTransferDao: RingTransferDao,
    private val recordingRepository: RecordingRepository,
) {
    suspend fun retry(entry: RecordingEntryEntity): Boolean {
        val transfer = withContext(Dispatchers.IO) {
            ringTransferDao.getByRecordingId(entry.recordingId).firstOrNull()
        }
        if (transfer != null) {
            recordingQueue.retryRecording(
                transferId = transfer.id,
                buttonSequence = null,
                recordingId = entry.recordingId,
                recordingEntryId = entry.id,
            )
            return true
        }
        val fileId = entry.fileName ?: return false
        recordingQueue.retryLocalRecording(
            fileId = fileId,
            buttonSequence = null,
            recordingId = entry.recordingId,
            recordingEntryId = entry.id,
        )
        return true
    }

    /**
     * Retry by id, re-reading the entry first. Notification actions outlive the state they were
     * posted for, so a stale tap must not re-run a recording that has since succeeded.
     */
    suspend fun retry(recordingId: Long, recordingEntryId: Long): Boolean {
        val entry = recordingRepository.getRecordingEntriesFlow(recordingId).first()
            .firstOrNull { it.id == recordingEntryId }
            ?: return false
        if (!entry.status.isError()) return false
        return retry(entry)
    }
}
