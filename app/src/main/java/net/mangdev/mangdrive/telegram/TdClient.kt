package net.mangdev.mangdrive.telegram

import kotlinx.coroutines.flow.StateFlow
import net.mangdev.mangdrive.data.DriveFile
import net.mangdev.mangdrive.data.DriveFolder
import net.mangdev.mangdrive.data.TransferItem

/**
 * Telegram auth state machine, mirroring TDLib's AuthorizationState flow:
 * WaitTdlibParameters → WaitPhoneNumber → WaitCode → WaitPassword → Ready.
 *
 * Phase 1 status: no usable TDLib Android artifact exists on Maven Central
 * (checked 2026-12-15: org.drinkless has zero artifacts; the only "tdlib"
 * artifact, ca.denisab85:tdlib v1.8.8-20221107, is a desktop jar with no
 * Android AAR/native libraries). The real implementation will either build
 * TDLib from source in CI or vendor the official AAR; until then
 * [StubTdClient] reports the missing native layer honestly and never
 * fakes a successful login.
 */
sealed interface AuthState {
    /** Waiting for api_id/api_hash + setTdlibParameters. */
    data object WaitParameters : AuthState

    /** Parameters accepted; waiting for phone number. */
    data object WaitPhoneNumber : AuthState

    /** Login code sent by Telegram; waiting for the code. */
    data object WaitCode : AuthState

    /** Cloud password (2FA) required. [hint] is TDLib's password hint. */
    data class WaitPassword(val hint: String = "") : AuthState

    /** QR login: scan [link] from another Telegram device. */
    data class WaitQr(val link: String) : AuthState

    /** Authorized; session persisted in the app files directory. */
    data object Ready : AuthState

    /** Terminal-for-now error with a user-facing Indonesian message. */
    data class Error(val message: String) : AuthState
}

data class TdParameters(
    val apiId: Int,
    val apiHash: String,
    /** TDLib database directory (app files dir). */
    val databaseDirectory: String,
    val deviceModel: String,
    val systemVersion: String,
    val appVersion: String,
    val languageCode: String = "id",
)

interface TdClient {
    val authState: StateFlow<AuthState>

    /** Last request error, shown without leaving the current step. */
    val errorMessage: StateFlow<String?>

    /** True only when the native TDLib library is actually linked. */
    val isNativeAvailable: Boolean

    /** TDLib: setTdlibParameters. */
    suspend fun setParameters(parameters: TdParameters)

    /** TDLib: setAuthenticationPhoneNumber. */
    suspend fun setPhoneNumber(phoneNumber: String)

    /** TDLib: checkAuthenticationCode. */
    suspend fun checkCode(code: String)

    /** TDLib: checkAuthenticationPassword. */
    suspend fun checkPassword(password: String)

    /** TDLib: logOut. */
    suspend fun logOut()

    /** "Nama (@username) · +62…" or null when not logged in. */
    suspend fun accountInfo(): String?

    /** Telegram profile photo file id; 0 when none. */
    suspend fun profilePhotoFileId(): Int

    fun close()

    // ---- Phase 2: drive operations ----

    /** Live upload/download queue. */
    val transfers: StateFlow<List<TransferItem>>

    /** Saved Messages first, then channel folders. Empty on failure. */
    suspend fun loadFolders(): List<DriveFolder>

    /** Media files in a chat folder, newest first. [query] searches. */
    suspend fun loadFiles(chatId: Long, query: String = ""): List<DriveFile>

    /** One page of files; pass [cursor] from the previous page to continue. */
    suspend fun loadFilesPage(
        chatId: Long, query: String = "", cursor: String? = null,
    ): FilePage

    /** Upload a local file as a document message. Returns error or null. */
    suspend fun uploadFile(chatId: Long, localPath: String, displayName: String): String?

    /** Download synchronously; returns local path or null. */
    suspend fun downloadToLocal(file: DriveFile): String?

    /** Download a thumbnail file; returns local path or null. */
    suspend fun downloadThumbnail(fileId: Int): String?

    suspend fun deleteFile(file: DriveFile): Boolean

    /** Create a private channel folder. Returns error or null. */
    suspend fun createFolder(name: String): String?

    /** Forward-copy a file to another folder; delete original if move. */
    suspend fun copyOrMoveFile(file: DriveFile, targetChatId: Long, move: Boolean): String?

    suspend fun renameFolder(chatId: Long, title: String): String?

    /** Media count for one folder, loaded lazily per visible row. */
    suspend fun countFiles(chatId: Long): Int

    suspend fun requestQrLogin()

    /** Add + enable a SOCKS5/HTTP proxy. Returns error or null. */
    suspend fun setProxy(
        type: String, server: String, port: Int,
        username: String, password: String,
    ): String?

    suspend fun disableProxy(): String?

    /** Rename via caption marker; MangDrive shows it as the file name. */
    suspend fun renameFile(file: net.mangdev.mangdrive.data.DriveFile, newName: String): String?

    /** Leave/delete a folder chat. Returns error or null. */
    suspend fun leaveFolder(chatId: Long): String?

    /** Show queued entries for a bulk download before they start. */
    fun queueDownloads(files: List<net.mangdev.mangdrive.data.DriveFile>)

    suspend fun cancelTransfer(fileId: Int)
    suspend fun setTransferPaused(fileId: Int, paused: Boolean)
}


data class FilePage(
    val files: List<net.mangdev.mangdrive.data.DriveFile>,
    val nextCursor: String?,
)
