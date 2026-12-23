package com.example.data.security

import android.util.Base64
import org.json.JSONObject
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Password-protected AES-GCM (256-bit) backup envelope using PBKDF2WithHmacSHA256 (120,000 rounds),
 * random 16-byte salt, and random 12-byte nonce per export. Passwords are never persisted or logged.
 */
object EncryptedBackupHelper {

    private const val FORMAT_MARKER = "SuryaPanchangEncrypted"
    private const val FORMAT_VERSION = 1
    private const val PBKDF2_ALGO = "PBKDF2WithHmacSHA256"
    private const val PBKDF2_ITERATIONS = 120_000
    private const val KEY_BITS = 256
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val GCM_TAG_BITS = 128

    fun isEncryptedEnvelope(raw: String): Boolean = runCatching {
        JSONObject(raw).optString("format") == FORMAT_MARKER
    }.getOrDefault(false)

    fun encrypt(plainJson: String, password: String): Result<String> = runCatching {
        require(password.length >= 6) { "Password must be at least 6 characters." }
        val rng = SecureRandom()
        val salt = ByteArray(SALT_BYTES).also(rng::nextBytes)
        val iv = ByteArray(IV_BYTES).also(rng::nextBytes)
        val key = deriveKey(password, salt)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        val ciphertext = cipher.doFinal(plainJson.toByteArray(Charsets.UTF_8))

        JSONObject().apply {
            put("format", FORMAT_MARKER)
            put("version", FORMAT_VERSION)
            put("kdf", PBKDF2_ALGO)
            put("iterations", PBKDF2_ITERATIONS)
            put("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            put("iv", Base64.encodeToString(iv, Base64.NO_WRAP))
            put("data", Base64.encodeToString(ciphertext, Base64.NO_WRAP))
        }.toString(2)
    }

    fun decrypt(envelopeJson: String, password: String): Result<String> = runCatching {
        require(envelopeJson.length <= 1_500_000) { "Backup file exceeds safe size limit." }
        require(password.isNotEmpty()) { "Enter your backup password." }
        val root = JSONObject(envelopeJson)
        require(root.optString("format") == FORMAT_MARKER) { "Not an encrypted Surya Panchang backup." }
        val iterations = root.optInt("iterations", PBKDF2_ITERATIONS).coerceIn(50_000, 300_000)
        val salt = Base64.decode(root.getString("salt"), Base64.NO_WRAP)
        val iv = Base64.decode(root.getString("iv"), Base64.NO_WRAP)
        val ciphertext = Base64.decode(root.getString("data"), Base64.NO_WRAP)
        require(salt.size >= 12 && iv.size == IV_BYTES && ciphertext.size > 16) { "Corrupted encrypted backup header." }

        val key = deriveKey(password, salt, iterations)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        val plainBytes = cipher.doFinal(ciphertext)
        String(plainBytes, Charsets.UTF_8)
    }

    private fun deriveKey(
        password: String,
        salt: ByteArray,
        iterations: Int = PBKDF2_ITERATIONS
    ): SecretKeySpec {
        val chars = password.toCharArray()
        return try {
            val spec = PBEKeySpec(chars, salt, iterations, KEY_BITS)
            val factory = SecretKeyFactory.getInstance(PBKDF2_ALGO)
            SecretKeySpec(factory.generateSecret(spec).encoded, "AES")
        } finally {
            chars.fill('\u0000')
        }
    }
}
