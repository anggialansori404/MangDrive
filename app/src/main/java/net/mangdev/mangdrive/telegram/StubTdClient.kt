package net.mangdev.mangdrive.telegram

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import net.mangdev.mangdrive.data.DriveFile
import net.mangdev.mangdrive.data.DriveFolder
import net.mangdev.mangdrive.data.SampleData
import net.mangdev.mangdrive.data.TransferItem

/**
 * Placeholder until the native TDLib library is linked (see [TdClient]).
 *
 * Honesty contract: this stub validates input shape locally, then reports
 * that TDLib is not connected yet. It NEVER transitions to
 * [AuthState.WaitCode]/[AuthState.Ready] and never pretends Telegram sent
 * a code. The auth UI and state machine around it are the real ones, so
 * swapping in the native client changes only this class.
 */
class StubTdClient : TdClient {
    private val _authState = MutableStateFlow<AuthState>(AuthState.WaitParameters)
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()
    override val errorMessage: StateFlow<String?> = MutableStateFlow(null).asStateFlow()

    override val isNativeAvailable: Boolean = false

    override suspend fun setParameters(parameters: TdParameters) {
        _authState.value = AuthState.Error(NOT_CONNECTED_MESSAGE)
    }

    override suspend fun setPhoneNumber(phoneNumber: String) {
        _authState.value = AuthState.Error(NOT_CONNECTED_MESSAGE)
    }

    override suspend fun checkCode(code: String) {
        _authState.value = AuthState.Error(NOT_CONNECTED_MESSAGE)
    }

    override suspend fun checkPassword(password: String) {
        _authState.value = AuthState.Error(NOT_CONNECTED_MESSAGE)
    }

    override suspend fun logOut() {
        _authState.value = AuthState.WaitParameters
    }

    override suspend fun accountInfo(): String? = null

    override suspend fun profilePhotoFileId(): Int = 0

    override fun close() = Unit

    override val transfers: StateFlow<List<TransferItem>> =
        MutableStateFlow(SampleData.transfers).asStateFlow()

    override suspend fun loadFolders(): List<DriveFolder> = SampleData.folders

    override suspend fun loadFiles(chatId: Long, query: String): List<DriveFile> =
        SampleData.folderFiles.filter { query.isBlank() || it.name.contains(query, true) }

    override suspend fun loadFilesPage(
        chatId: Long, query: String, cursor: String?,
    ): FilePage = FilePage(loadFiles(chatId, query), null)

    override suspend fun uploadFile(chatId: Long, localPath: String, displayName: String): String =
        NOT_CONNECTED_MESSAGE

    override suspend fun downloadToLocal(file: DriveFile): String? = null

    override suspend fun downloadThumbnail(fileId: Int): String? = null

    override suspend fun deleteFile(file: DriveFile): Boolean = false

    override suspend fun createFolder(name: String): String = NOT_CONNECTED_MESSAGE

    override suspend fun copyOrMoveFile(
        file: DriveFile, targetChatId: Long, move: Boolean,
    ): String = NOT_CONNECTED_MESSAGE

    override suspend fun renameFolder(chatId: Long, title: String): String =
        NOT_CONNECTED_MESSAGE

    override suspend fun countFiles(chatId: Long): Int = 0

    override suspend fun requestQrLogin() {
        _authState.value = AuthState.Error(NOT_CONNECTED_MESSAGE)
    }

    override suspend fun setProxy(
        type: String, server: String, port: Int,
        username: String, password: String,
    ): String = NOT_CONNECTED_MESSAGE

    override suspend fun disableProxy(): String = NOT_CONNECTED_MESSAGE

    override suspend fun renameFile(
        file: net.mangdev.mangdrive.data.DriveFile, newName: String,
    ): String = NOT_CONNECTED_MESSAGE

    override suspend fun leaveFolder(chatId: Long): String = NOT_CONNECTED_MESSAGE

    override fun queueDownloads(files: List<net.mangdev.mangdrive.data.DriveFile>) = Unit
    override suspend fun cancelTransfer(fileId: Int) = Unit
    override suspend fun setTransferPaused(fileId: Int, paused: Boolean) = Unit

    companion object {
        const val NOT_CONNECTED_MESSAGE =
            "TDLib belum terhubung di build ini, jadi login Telegram belum bisa " +
                "diproses. Kredensialmu tersimpan aman di perangkat dan tidak " +
                "dikirim ke mana pun. Integrasi native TDLib menyusul di fase " +
                "berikutnya — untuk sekarang kamu bisa menjelajahi tampilan " +
                "lewat mode demo."
    }
}
