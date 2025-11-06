package com.pakbeni4.kasirtuanmuda.utils

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * CryptoManager - Utility class untuk enkripsi dan dekripsi data
 * Menggunakan Android Keystore System untuk keamanan maksimal
 */
class CryptoManager {

    companion object {
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "KasirTuanMudaKey"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_LENGTH = 128
        private const val IV_SEPARATOR = "]"
    }

    private val keyStore: KeyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply {
        load(null)
    }

    init {
        // Generate key jika belum ada
        if (!keyStore.containsAlias(KEY_ALIAS)) {
            generateKey()
        }
    }

    /**
     * Generate secret key menggunakan Android Keystore
     */
    private fun generateKey() {
        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            KEYSTORE_PROVIDER
        )

        val keyGenParameterSpec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setUserAuthenticationRequired(false)
            .setRandomizedEncryptionRequired(true)
            .build()

        keyGenerator.init(keyGenParameterSpec)
        keyGenerator.generateKey()
    }

    /**
     * Mendapatkan secret key dari Keystore
     */
    private fun getSecretKey(): SecretKey {
        return keyStore.getKey(KEY_ALIAS, null) as SecretKey
    }

    /**
     * Enkripsi data string
     * @param plainText Text yang akan dienkripsi
     * @return Encrypted text dalam format Base64 dengan IV
     */
    fun encrypt(plainText: String): String {
        try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())

            val iv = cipher.iv
            val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))

            // Gabungkan IV dan encrypted data, lalu encode ke Base64
            val ivString = Base64.encodeToString(iv, Base64.DEFAULT)
            val encryptedString = Base64.encodeToString(encryptedBytes, Base64.DEFAULT)

            return "$ivString$IV_SEPARATOR$encryptedString"
        } catch (e: Exception) {
            throw EncryptionException("Encryption failed: ${e.message}", e)
        }
    }

    /**
     * Dekripsi data string
     * @param encryptedText Text yang sudah dienkripsi (format Base64)
     * @return Decrypted text asli
     */
    fun decrypt(encryptedText: String): String {
        try {
            // Pisahkan IV dan encrypted data
            val parts = encryptedText.split(IV_SEPARATOR)
            if (parts.size != 2) {
                throw IllegalArgumentException("Invalid encrypted text format")
            }

            val iv = Base64.decode(parts[0], Base64.DEFAULT)
            val encryptedBytes = Base64.decode(parts[1], Base64.DEFAULT)

            val cipher = Cipher.getInstance(TRANSFORMATION)
            val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
            cipher.init(Cipher.DECRYPT_MODE, getSecretKey(), spec)

            val decryptedBytes = cipher.doFinal(encryptedBytes)
            return String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            throw DecryptionException("Decryption failed: ${e.message}", e)
        }
    }

    /**
     * Enkripsi data sensitif untuk SharedPreferences
     * Menangani null/empty values dengan aman
     */
    fun encryptForPrefs(value: String?): String {
        if (value.isNullOrEmpty()) return ""
        return encrypt(value)
    }

    /**
     * Dekripsi data dari SharedPreferences
     * Menangani null/empty values dengan aman
     */
    fun decryptFromPrefs(encryptedValue: String?): String {
        if (encryptedValue.isNullOrEmpty()) return ""
        return try {
            decrypt(encryptedValue)
        } catch (e: Exception) {
            "" // Return empty jika dekripsi gagal
        }
    }

    /**
     * Hash password menggunakan SHA-256
     * Untuk validasi password (one-way encryption)
     */
    fun hashPassword(password: String): String {
        val bytes = password.toByteArray()
        val md = java.security.MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }

    class EncryptionException(message: String, cause: Throwable) : Exception(message, cause)
    class DecryptionException(message: String, cause: Throwable) : Exception(message, cause)
}

