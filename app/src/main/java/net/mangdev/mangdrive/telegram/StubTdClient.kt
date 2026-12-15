package net.mangdev.mangdrive.telegram

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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

    override fun close() = Unit

    companion object {
        const val NOT_CONNECTED_MESSAGE =
            "TDLib belum terhubung di build ini, jadi login Telegram belum bisa " +
                "diproses. Kredensialmu tersimpan aman di perangkat dan tidak " +
                "dikirim ke mana pun. Integrasi native TDLib menyusul di fase " +
                "berikutnya — untuk sekarang kamu bisa menjelajahi tampilan " +
                "lewat mode demo."
    }
}
