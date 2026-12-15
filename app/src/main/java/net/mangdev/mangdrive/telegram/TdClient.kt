package net.mangdev.mangdrive.telegram

import kotlinx.coroutines.flow.StateFlow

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

    fun close()
}
