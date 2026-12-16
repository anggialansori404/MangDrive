package net.mangdev.mangdrive.telegram

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * api_id/api_hash storage: AES-256-GCM with a key that never leaves the
 * Android Keystore. Ciphertext lives in private SharedPreferences.
 * Credentials never leave the device (no relay, per PLAN.md).
 */
class CredentialStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun save(apiId: Int, apiHash: String) {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val encrypted = cipher.doFinal(apiHash.toByteArray(Charsets.UTF_8))
        prefs.edit()
            .putInt(KEY_API_ID, apiId)
            .putString(KEY_API_HASH, Base64.encodeToString(encrypted, Base64.NO_WRAP))
            .putString(KEY_IV, Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .apply()
    }

    fun load(): Pair<Int, String>? {
        val apiId = prefs.getInt(KEY_API_ID, 0)
        val hashB64 = prefs.getString(KEY_API_HASH, null) ?: return null
        val ivB64 = prefs.getString(KEY_IV, null) ?: return null
        if (apiId == 0) return null
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE, secretKey(),
                GCMParameterSpec(128, Base64.decode(ivB64, Base64.NO_WRAP)),
            )
            val plain = cipher.doFinal(Base64.decode(hashB64, Base64.NO_WRAP))
            apiId to String(plain, Charsets.UTF_8)
        } catch (e: Exception) {
            null
        }
    }

    fun savePassphrase(passphrase: String) {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val encrypted = cipher.doFinal(passphrase.toByteArray(Charsets.UTF_8))
        prefs.edit()
            .putString(KEY_PASS, Base64.encodeToString(encrypted, Base64.NO_WRAP))
            .putString(KEY_PASS_IV, Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .apply()
    }

    fun loadPassphrase(): String? {
        val passB64 = prefs.getString(KEY_PASS, null) ?: return null
        val ivB64 = prefs.getString(KEY_PASS_IV, null) ?: return null
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE, secretKey(),
                GCMParameterSpec(128, Base64.decode(ivB64, Base64.NO_WRAP)),
            )
            String(
                cipher.doFinal(Base64.decode(passB64, Base64.NO_WRAP)),
                Charsets.UTF_8,
            )
        } catch (e: Exception) {
            null
        }
    }

    fun clear() = prefs.edit().clear().apply()

    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getEntry(ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return generator.generateKey()
    }

    private companion object {
        const val PREFS = "mangdrive_credentials"
        const val KEY_API_ID = "api_id"
        const val KEY_API_HASH = "api_hash_enc"
        const val KEY_IV = "api_hash_iv"
        const val KEY_PASS = "enc_pass"
        const val KEY_PASS_IV = "enc_pass_iv"
        const val KEYSTORE = "AndroidKeyStore"
        const val ALIAS = "mangdrive_api_hash"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}
