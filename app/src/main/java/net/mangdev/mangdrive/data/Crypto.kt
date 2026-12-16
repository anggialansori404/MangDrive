package net.mangdev.mangdrive.data

import java.io.File
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Client-side file encryption (MangDrive format, not TDENC2):
 * AES-256-GCM, key from passphrase via PBKDF2-HMAC-SHA256 (120k rounds).
 * Layout: magic "MANGENC1" | salt(16) | iv(12) | ciphertext.
 * Plaintext: nameLength(2, BE) | originalName | file bytes.
 */
object Crypto {
    private const val MAGIC = "MANGENC1"
    const val EXTENSION = ".mangenc"

    private fun key(passphrase: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(passphrase.toCharArray(), salt, 120_000, 256)
        val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec).encoded
        return SecretKeySpec(bytes, "AES")
    }

    fun encrypt(source: File, passphrase: String, outDir: File): File {
        outDir.mkdirs()
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(
            Cipher.ENCRYPT_MODE, key(passphrase, salt),
            GCMParameterSpec(128, iv),
        )
        val out = File(outDir, source.name + EXTENSION)
        out.outputStream().use { output ->
            output.write(MAGIC.toByteArray())
            output.write(salt)
            output.write(iv)
            val nameBytes = source.name.toByteArray(Charsets.UTF_8)
            val header = byteArrayOf(
                (nameBytes.size shr 8).toByte(), nameBytes.size.toByte(),
            ) + nameBytes
            output.write(cipher.update(header))
            source.inputStream().use { input ->
                val buffer = ByteArray(1024 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    cipher.update(buffer, 0, read)?.let { output.write(it) }
                }
            }
            output.write(cipher.doFinal())
        }
        return out
    }

    /** Returns decrypted file (original name) or null on wrong passphrase. */
    fun decrypt(source: File, passphrase: String, outDir: File): File? {
        return runCatching {
            val bytes = source.readBytes()
            require(String(bytes.copyOfRange(0, 8)) == MAGIC)
            val salt = bytes.copyOfRange(8, 24)
            val iv = bytes.copyOfRange(24, 36)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(
                Cipher.DECRYPT_MODE, key(passphrase, salt),
                GCMParameterSpec(128, iv),
            )
            val plain = cipher.doFinal(bytes.copyOfRange(36, bytes.size))
            val nameLength = ((plain[0].toInt() and 0xFF) shl 8) or
                (plain[1].toInt() and 0xFF)
            val name = String(
                plain.copyOfRange(2, 2 + nameLength), Charsets.UTF_8,
            )
            outDir.mkdirs()
            File(outDir, name).also {
                it.writeBytes(plain.copyOfRange(2 + nameLength, plain.size))
            }
        }.getOrNull()
    }
}
