package net.mangdev.mangdrive.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class SyncProgress(
    val mappingId: String,
    val folderName: String,
    val currentFile: String,
    val done: Int,
    val total: Int,
    val automatic: Boolean,
)

/** Live Folder Sync progress + cooperative cancellation. */
object SyncState {
    private val _progress = MutableStateFlow<SyncProgress?>(null)
    val progress: StateFlow<SyncProgress?> = _progress

    @Volatile
    var cancelRequested: Boolean = false
        private set

    fun start(progress: SyncProgress) {
        cancelRequested = false
        _progress.value = progress
    }

    fun update(currentFile: String, done: Int, total: Int) {
        _progress.value = _progress.value?.copy(
            currentFile = currentFile, done = done, total = total,
        )
    }

    fun requestCancel() {
        cancelRequested = true
    }

    fun finish() {
        _progress.value = null
        cancelRequested = false
    }
}
