package net.mangdev.mangdrive.telegram

import dev.g000sha256.tdl.TdlClient
import dev.g000sha256.tdl.TdlResult
import dev.g000sha256.tdl.dto.AuthorizationState
import dev.g000sha256.tdl.dto.AuthorizationStateClosed
import dev.g000sha256.tdl.dto.AuthorizationStateClosing
import dev.g000sha256.tdl.dto.AuthorizationStateLoggingOut
import dev.g000sha256.tdl.dto.AuthorizationStateReady
import dev.g000sha256.tdl.dto.AuthorizationStateWaitCode
import dev.g000sha256.tdl.dto.AuthorizationStateWaitPassword
import dev.g000sha256.tdl.dto.AuthorizationStateWaitOtherDeviceConfirmation
import dev.g000sha256.tdl.dto.AuthorizationStateWaitPhoneNumber
import dev.g000sha256.tdl.dto.Proxy
import dev.g000sha256.tdl.dto.ProxyTypeHttp
import dev.g000sha256.tdl.dto.ProxyTypeSocks5
import dev.g000sha256.tdl.dto.AuthorizationStateWaitTdlibParameters
import dev.g000sha256.tdl.dto.ChatListMain
import dev.g000sha256.tdl.dto.ChatListArchive
import dev.g000sha256.tdl.dto.ChatTypeBasicGroup
import dev.g000sha256.tdl.dto.ChatTypeSupergroup
import dev.g000sha256.tdl.dto.InputDocument
import dev.g000sha256.tdl.dto.InputFileLocal
import dev.g000sha256.tdl.dto.InputMessageDocument
import dev.g000sha256.tdl.dto.Message
import dev.g000sha256.tdl.dto.MessageAudio
import dev.g000sha256.tdl.dto.MessageDocument
import dev.g000sha256.tdl.dto.MessagePhoto
import dev.g000sha256.tdl.dto.MessageVideo
import dev.g000sha256.tdl.dto.SearchMessagesFilter
import dev.g000sha256.tdl.dto.SearchMessagesFilterAudio
import dev.g000sha256.tdl.dto.SearchMessagesFilterDocument
import dev.g000sha256.tdl.dto.SearchMessagesFilterPhoto
import dev.g000sha256.tdl.dto.SearchMessagesFilterVideo
import net.mangdev.mangdrive.data.DriveFile
import net.mangdev.mangdrive.data.DriveFolder
import net.mangdev.mangdrive.data.FileKind
import net.mangdev.mangdrive.data.TransferItem
import net.mangdev.mangdrive.data.TransferState
import net.mangdev.mangdrive.data.formatBytes
import net.mangdev.mangdrive.data.formatDate
import net.mangdev.mangdrive.data.formatDuration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Real TDLib client via dev.g000sha256:tdl-coroutines (TDLib v1.8.71).
 * Implements the same [TdClient] seam the Phase 1 stub used, so the UI
 * did not change. Session persists in the app files directory; api_hash
 * stays Keystore-encrypted via CredentialStore and is only handed to
 * TDLib in setTdlibParameters.
 */
class RealTdClient : TdClient {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val client: TdlClient = TdlClient.create()

    private val _authState = MutableStateFlow<AuthState>(AuthState.WaitParameters)
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    override val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    override val isNativeAvailable: Boolean = true

    private var updatesJob: Job? = null

    init {
        // Update flows have no replay: subscribe before the first request.
        updatesJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            client.authorizationStateUpdates.collect { update ->
                _authState.value = mapState(update.authorizationState)
            }
        }
        watchFileUpdates()
    }

    private fun mapState(state: AuthorizationState): AuthState = when (state) {
        is AuthorizationStateWaitTdlibParameters -> AuthState.WaitParameters
        is AuthorizationStateWaitPhoneNumber -> AuthState.WaitPhoneNumber
        is AuthorizationStateWaitCode -> AuthState.WaitCode
        is AuthorizationStateWaitPassword -> AuthState.WaitPassword(hint = state.passwordHint)
        is AuthorizationStateWaitOtherDeviceConfirmation -> AuthState.WaitQr(state.link)
        is AuthorizationStateReady -> AuthState.Ready
        is AuthorizationStateLoggingOut,
        is AuthorizationStateClosing,
        is AuthorizationStateClosed -> AuthState.WaitParameters
        else -> AuthState.Error(
            "TDLib meminta langkah yang belum didukung MangDrive " +
                "(${state.javaClass.simpleName}). Coba masuk lewat nomor telepon."
        )
    }

    private fun reportFailure(result: TdlResult<*>) {
        // Keep the current step (e.g. WaitCode) so a wrong code can be
        // retried in place; the error is surfaced separately.
        _errorMessage.value = if (result is TdlResult.Failure) {
            "Telegram menolak permintaan (${result.code}): ${result.message}"
        } else {
            null
        }
    }

    @Volatile
    private var parametersSet = false

    override suspend fun setParameters(parameters: TdParameters) {
        // TDLib accepts setTdlibParameters exactly once per client.
        // A second call (auto-restore + manual submit, activity
        // recreate) fails with "Can't lock file td.binlog".
        if (parametersSet) return
        parametersSet = true
        // Wait until TDLib actually asks for parameters.
        withTimeoutOrNull(10_000) {
            _authState.first { it == AuthState.WaitParameters }
        }
        val result = client.setTdlibParameters(
            useTestDc = false,
            databaseDirectory = parameters.databaseDirectory,
            filesDirectory = parameters.databaseDirectory,
            databaseEncryptionKey = ByteArray(0),
            useFileDatabase = true,
            useChatInfoDatabase = true,
            useMessageDatabase = true,
            useSecretChats = false,
            apiId = parameters.apiId,
            apiHash = parameters.apiHash,
            systemLanguageCode = parameters.languageCode,
            deviceModel = parameters.deviceModel,
            systemVersion = parameters.systemVersion,
            applicationVersion = parameters.appVersion,
        )
        if (result is TdlResult.Failure) parametersSet = false
        reportFailure(result)
        if (result is TdlResult.Success) {
            // Wait until TDLib tells us the next step (or an existing
            // session goes straight to Ready) so the UI can chain the
            // phone-number submit deterministically.
            withTimeoutOrNull(15_000) {
                _authState.first {
                    it == AuthState.WaitPhoneNumber ||
                        it == AuthState.Ready ||
                        it is AuthState.Error
                }
            }
        }
    }

    override suspend fun setPhoneNumber(phoneNumber: String) {
        reportFailure(client.setAuthenticationPhoneNumber(phoneNumber = phoneNumber))
    }

    override suspend fun checkCode(code: String) {
        reportFailure(client.checkAuthenticationCode(code = code))
    }

    override suspend fun checkPassword(password: String) {
        reportFailure(client.checkAuthenticationPassword(password = password))
    }

    override suspend fun accountInfo(): String? {
        val me = (client.getMe() as? TdlResult.Success)?.result ?: return null
        val name = listOf(me.firstName, me.lastName)
            .filter { it.isNotBlank() }.joinToString(" ")
        val username = me.usernames?.activeUsernames?.firstOrNull()
        return buildString {
            append(name.ifBlank { "Akun Telegram" })
            if (!username.isNullOrBlank()) append(" (@$username)")
            if (me.phoneNumber.isNotBlank()) append(" · +${me.phoneNumber}")
        }
    }

    override suspend fun profilePhotoFileId(): Int {
        val me = (client.getMe() as? TdlResult.Success)?.result ?: return 0
        return me.profilePhoto?.small?.id ?: 0
    }

    override suspend fun logOut() {
        reportFailure(client.logOut())
    }


    // ---- Phase 2: drive operations ----

    private val _transfers = MutableStateFlow<List<TransferItem>>(emptyList())
    override val transfers: StateFlow<List<TransferItem>> = _transfers.asStateFlow()

    /** fileId -> transfer id, for progress updates. */
    private val chatTitles = mutableMapOf<Long, String>()
    private val transferByFileId = mutableMapOf<Int, String>()

    private fun upsertTransfer(item: TransferItem) {
        _transfers.value = listOf(item) + _transfers.value.filter { it.id != item.id }
    }

    private fun watchFileUpdates() {
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            client.fileUpdates.collect { update ->
                val file = update.file
                val transferId = transferByFileId[file.id] ?: return@collect
                val current = _transfers.value.firstOrNull { it.id == transferId }
                    ?: return@collect
                val total = if (file.size > 0) file.size else file.expectedSize
                val doneBytes = maxOf(file.local.downloadedSize, file.local.downloadedPrefixSize)
                val progress = if (total > 0) (doneBytes.toFloat() / total).coerceIn(0f, 1f) else 0f
                val finished = file.local.isDownloadingCompleted ||
                    (current.upload && total > 0 && file.remote.isUploadingCompleted)
                upsertTransfer(
                    current.copy(
                        progress = if (finished) 1f else progress,
                        state = if (finished) TransferState.DONE else TransferState.ACTIVE,
                        detail = current.detail.substringBefore(" · ") +
                            " · " + formatBytes(doneBytes) + " / " + formatBytes(total),
                    )
                )
            }
        }
    }

    override suspend fun countFiles(chatId: Long): Int = mediaCount(chatId)

    private suspend fun mediaCount(chatId: Long): Int {
        var total = 0
        for (filter in listOf<SearchMessagesFilter>(
            SearchMessagesFilterDocument(), SearchMessagesFilterPhoto(),
            SearchMessagesFilterVideo(), SearchMessagesFilterAudio(),
        )) {
            val result = client.searchChatMessages(
                chatId = chatId, query = "", fromMessageId = 0,
                offset = 0, limit = 1, filter = filter,
            )
            if (result is TdlResult.Success) total += result.result.totalCount
        }
        return total
    }

    override suspend fun loadFolders(): List<DriveFolder> {
        val me = (client.getMe() as? TdlResult.Success)?.result ?: return emptyList()
        val saved = (client.createPrivateChat(userId = me.id, force = false)
            as? TdlResult.Success)?.result
        withTimeoutOrNull(20_000) {
            client.loadChats(chatList = ChatListMain(), limit = 200)
        }
        withTimeoutOrNull(20_000) {
            client.loadChats(chatList = ChatListArchive(), limit = 200)
        }
        val mainIds = (client.getChats(chatList = ChatListMain(), limit = 200)
            as? TdlResult.Success)?.result?.chatIds ?: LongArray(0)
        val archiveIds = (client.getChats(chatList = ChatListArchive(), limit = 200)
            as? TdlResult.Success)?.result?.chatIds ?: LongArray(0)
        val chatIds = (mainIds.asList() + archiveIds.asList()).distinct()
        val folders = mutableListOf<DriveFolder>()
        if (saved != null) {
            folders += DriveFolder(
                id = "chat-${saved.id}", name = "Saved Messages",
                subtitle = "Pesan tersimpan · folder utama",
                fileCount = -1, sizeLabel = "tanpa batas",
                pinned = true, chatId = saved.id,
                photoFileId = saved.photo?.small?.id ?: 0,
            )
        }
        val semaphore = kotlinx.coroutines.sync.Semaphore(16)
        val fetched = kotlinx.coroutines.coroutineScope {
            chatIds.filter { it != saved?.id }.map { chatId ->
                async {
                    semaphore.acquire()
                    try {
                        (client.getChat(chatId) as? TdlResult.Success)?.result
                    } finally {
                        semaphore.release()
                    }
                }
            }.map { it.await() }
        }
        for (chat in fetched) {
            if (chat == null) continue
            val subtitle = when (val type = chat.type) {
                is ChatTypeSupergroup -> if (type.isChannel) "Channel" else "Grup"
                is ChatTypeBasicGroup -> "Grup"
                else -> continue
            }
            folders += DriveFolder(
                id = "chat-${chat.id}", name = chat.title,
                subtitle = subtitle,
                fileCount = -1, sizeLabel = "tanpa batas",
                chatId = chat.id,
                photoFileId = chat.photo?.small?.id ?: 0,
            )
        }
        folders.forEach { chatTitles[it.chatId] = it.name }
        return folders
    }

    private fun captionName(message: Message): String? {
        val caption = when (val c = message.content) {
            is MessageDocument -> c.caption.text
            is MessagePhoto -> c.caption.text
            is MessageVideo -> c.caption.text
            is MessageAudio -> c.caption.text
            else -> ""
        }
        return caption.removePrefix("MangDrive:").takeIf {
            caption.startsWith("MangDrive:") && it.isNotBlank()
        }
    }

    private fun mapMessage(message: Message): DriveFile? {
        val date = message.date.toLong()
        fun base(
            name: String, kind: FileKind, size: Long, mime: String,
            fileId: Int, localPath: String, thumbId: Int, duration: String?,
        ) = DriveFile(
            id = "${message.chatId}:${message.id}",
            name = captionName(message) ?: name, kind = kind,
            sizeLabel = formatBytes(size), dateLabel = formatDate(date),
            durationLabel = duration, chatId = message.chatId,
            messageId = message.id, fileId = fileId, sizeBytes = size,
            mimeType = mime, localPath = localPath, thumbnailFileId = thumbId,
            dateEpoch = date,
            folderName = chatTitles[message.chatId] ?: "",
        )
        return when (val content = message.content) {
            is MessageDocument -> {
                val doc = content.document
                val kind = when {
                    doc.mimeType.startsWith("image/") -> FileKind.IMAGE
                    doc.mimeType.startsWith("video/") -> FileKind.VIDEO
                    doc.mimeType.startsWith("audio/") -> FileKind.AUDIO
                    doc.mimeType.contains("zip") || doc.mimeType.contains("compressed") ||
                        doc.fileName.endsWith(".apk", true) -> FileKind.ARCHIVE
                    else -> FileKind.DOCUMENT
                }
                base(doc.fileName.ifBlank { "dokumen" }, kind, doc.document.size,
                    doc.mimeType, doc.document.id, doc.document.local.path,
                    doc.thumbnail?.file?.id ?: 0, null)
            }
            is MessagePhoto -> {
                val sizes = content.photo.sizes
                val largest = sizes.maxByOrNull { it.width * it.height } ?: return null
                val thumb = sizes.minByOrNull { it.width * it.height }
                base("foto-${message.id}.jpg", FileKind.IMAGE, largest.photo.size,
                    "image/jpeg", largest.photo.id, largest.photo.local.path,
                    thumb?.photo?.id ?: 0, null)
            }
            is MessageVideo -> {
                val video = content.video
                base(video.fileName.ifBlank { "video-${message.id}.mp4" }, FileKind.VIDEO,
                    video.video.size, video.mimeType, video.video.id,
                    video.video.local.path, video.thumbnail?.file?.id ?: 0,
                    formatDuration(video.duration))
            }
            is MessageAudio -> {
                val audio = content.audio
                val name = audio.fileName.ifBlank {
                    listOf(audio.performer, audio.title).filter { it.isNotBlank() }
                        .joinToString(" - ").ifBlank { "audio-${message.id}.mp3" }
                }
                base(name, FileKind.AUDIO, audio.audio.size, audio.mimeType,
                    audio.audio.id, audio.audio.local.path,
                    audio.albumCoverThumbnail?.file?.id ?: 0,
                    formatDuration(audio.duration))
            }
            else -> null
        }
    }

    override suspend fun loadFiles(chatId: Long, query: String): List<DriveFile> =
        loadFilesPage(chatId, query, null).files

    override suspend fun loadFilesPage(
        chatId: Long, query: String, cursor: String?,
    ): FilePage {
        val filters = listOf<SearchMessagesFilter>(
            SearchMessagesFilterDocument(), SearchMessagesFilterPhoto(),
            SearchMessagesFilterVideo(), SearchMessagesFilterAudio(),
        )
        val fromIds = cursor?.split(",")?.map { it.toLongOrNull() ?: -1L }
            ?: List(filters.size) { 0L }
        val files = mutableListOf<DriveFile>()
        val nextFrom = MutableList(filters.size) { -1L }
        filters.forEachIndexed { index, filter ->
            val fromId = fromIds.getOrElse(index) { -1L }
            if (fromId < 0) return@forEachIndexed
            val result = client.searchChatMessages(
                chatId = chatId, query = query, fromMessageId = fromId,
                offset = 0, limit = 100, filter = filter,
            )
            if (result is TdlResult.Success) {
                files += result.result.messages.mapNotNull { mapMessage(it) }
                val next = result.result.nextFromMessageId
                // TDLib may return fewer than limit while more pages exist;
                // only nextFromMessageId == 0 (or an empty page) ends paging.
                nextFrom[index] =
                    if (next == 0L || result.result.messages.isEmpty()) -1L else next
            }
        }
        val nextCursor = if (nextFrom.all { it < 0 }) null
        else nextFrom.joinToString(",")
        return FilePage(
            files.distinctBy { it.id }.sortedByDescending { it.dateEpoch },
            nextCursor,
        )
    }

    override suspend fun uploadFile(
        chatId: Long, localPath: String, displayName: String,
    ): String? {
        val transferId = "up-${System.currentTimeMillis()}"
        upsertTransfer(TransferItem(
            id = transferId, name = displayName,
            detail = "Mengunggah · " + formatBytes(java.io.File(localPath).length()),
            progress = 0f, state = TransferState.ACTIVE, upload = true,
        ))
        val result = client.sendMessage(
            chatId = chatId,
            inputMessageContent = InputMessageDocument(
                document = InputDocument(
                    document = InputFileLocal(localPath),
                    thumbnail = null, disableContentTypeDetection = false,
                ),
                caption = null,
            ),
        )
        return when (result) {
            is TdlResult.Success -> {
                val sent = mapMessage(result.result)
                if (sent != null) transferByFileId[sent.fileId] = transferId
                null
            }
            is TdlResult.Failure -> {
                _transfers.value = _transfers.value.map {
                    if (it.id == transferId) it.copy(
                        state = TransferState.DONE,
                        detail = "Gagal: ${result.message}",
                    ) else it
                }
                "Telegram menolak unggahan (${result.code}): ${result.message}"
            }
        }
    }

    override suspend fun downloadToLocal(file: DriveFile): String? {
        if (file.localPath.isNotBlank() && java.io.File(file.localPath).exists()) {
            return file.localPath
        }
        _transfers.value = _transfers.value.filterNot { it.id == "queue-${file.fileId}" }
        val transferId = "down-${file.fileId}-${System.currentTimeMillis()}"
        transferByFileId[file.fileId] = transferId
        upsertTransfer(TransferItem(
            id = transferId, name = file.name,
            detail = "Mengunduh · " + formatBytes(file.sizeBytes),
            progress = 0f, state = TransferState.ACTIVE, upload = false, fileId = file.fileId,
        ))
        val result = client.downloadFile(
            fileId = file.fileId, priority = 32, offset = 0, limit = 0,
            synchronous = true,
        )
        val path = (result as? TdlResult.Success)?.result?.local?.path
        _transfers.value = _transfers.value.map {
            if (it.id == transferId) it.copy(
                progress = if (path != null) 1f else it.progress,
                state = TransferState.DONE,
                detail = if (path != null) "Selesai · " + formatBytes(file.sizeBytes)
                else "Gagal mengunduh",
            ) else it
        }
        return path?.takeIf { it.isNotBlank() }
    }

    override suspend fun downloadThumbnail(fileId: Int): String? {
        if (fileId == 0) return null
        val result = client.downloadFile(
            fileId = fileId, priority = 16, offset = 0, limit = 0,
            synchronous = true,
        )
        return (result as? TdlResult.Success)?.result?.local?.path
            ?.takeIf { it.isNotBlank() }
    }

    override suspend fun deleteFile(file: DriveFile): Boolean {
        val result = client.deleteMessages(
            chatId = file.chatId,
            messageIds = longArrayOf(file.messageId), revoke = true,
        )
        return result is TdlResult.Success
    }

    override suspend fun createFolder(name: String): String? {
        val result = client.createNewSupergroupChat(
            title = name, isForum = false, isChannel = true,
            description = "Folder MangDrive", messageAutoDeleteTime = 0,
            forImport = false,
        )
        return if (result is TdlResult.Failure) {
            "Gagal membuat folder (${result.code}): ${result.message}"
        } else null
    }

    override suspend fun copyOrMoveFile(
        file: DriveFile, targetChatId: Long, move: Boolean,
    ): String? {
        val result = client.forwardMessages(
            chatId = targetChatId,
            fromChatId = file.chatId,
            messageIds = longArrayOf(file.messageId),
            sendCopy = true,
            removeCaption = false,
        )
        if (result is TdlResult.Failure) {
            return "Gagal ${if (move) "memindahkan" else "menyalin"} " +
                "(${result.code}): ${result.message}"
        }
        if (move) deleteFile(file)
        return null
    }

    override suspend fun renameFolder(chatId: Long, title: String): String? {
        val result = client.setChatTitle(chatId = chatId, title = title)
        return if (result is TdlResult.Failure) {
            "Gagal mengganti nama (${result.code}): ${result.message}"
        } else null
    }

    override suspend fun requestQrLogin() {
        reportFailure(client.requestQrCodeAuthentication(otherUserIds = LongArray(0)))
    }

    override suspend fun setProxy(
        type: String, server: String, port: Int,
        username: String, password: String,
    ): String? {
        val proxyType = if (type == "HTTP") {
            ProxyTypeHttp(username = username, password = password, httpOnly = false)
        } else {
            ProxyTypeSocks5(username = username, password = password)
        }
        val result = client.addProxy(
            proxy = Proxy(server = server, port = port, type = proxyType),
            enable = true, comment = "MangDrive",
        )
        return if (result is TdlResult.Failure) {
            "Gagal memasang proxy (${result.code}): ${result.message}"
        } else null
    }

    override suspend fun disableProxy(): String? {
        val result = client.disableProxy()
        return if (result is TdlResult.Failure) {
            "Gagal menonaktifkan proxy (${result.code}): ${result.message}"
        } else null
    }

    override suspend fun renameFile(file: DriveFile, newName: String): String? {
        val result = client.editMessageCaption(
            chatId = file.chatId, messageId = file.messageId,
            replyMarkup = null,
            caption = dev.g000sha256.tdl.dto.FormattedText(
                text = "MangDrive:$newName", entities = emptyArray(),
            ),
            showCaptionAboveMedia = false,
        )
        return if (result is TdlResult.Failure) {
            "Gagal mengganti nama (${result.code}): ${result.message}"
        } else null
    }

    override suspend fun leaveFolder(chatId: Long): String? {
        val result = client.leaveChat(chatId = chatId)
        return if (result is TdlResult.Failure) {
            "Gagal menghapus folder (${result.code}): ${result.message}"
        } else null
    }

    override fun queueDownloads(files: List<DriveFile>) {
        val queued = files.map { file ->
            TransferItem(
                id = "queue-${file.fileId}", name = file.name,
                detail = "Mengantre · " + formatBytes(file.sizeBytes),
                progress = 0f, state = TransferState.QUEUED, upload = false,
                fileId = file.fileId,
            )
        }
        val ids = queued.map { it.id }.toSet()
        _transfers.value = queued + _transfers.value.filter { it.id !in ids }
    }

    override suspend fun cancelTransfer(fileId: Int) {
        client.cancelDownloadFile(fileId = fileId, onlyIfPending = false)
        _transfers.value = _transfers.value.filterNot { it.fileId == fileId }
    }

    override suspend fun setTransferPaused(fileId: Int, paused: Boolean) {
        client.toggleDownloadIsPaused(fileId = fileId, isPaused = paused)
    }

    override fun close() {
        scope.launch { client.close() }
        updatesJob?.cancel()
        scope.cancel()
    }
}
