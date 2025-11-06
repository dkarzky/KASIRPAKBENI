package com.pakbeni4.kasirtuanmuda.utils

import android.content.Context
import android.content.SharedPreferences

class SharedPrefsManager(context: Context) {

    private val PREFS_NAME = "kasir_tuan_muda_prefs"
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val editor: SharedPreferences.Editor = sharedPreferences.edit()
    private val cryptoManager: CryptoManager = CryptoManager()

    // ===== ENCRYPTED STRING OPERATIONS =====

    /**
     * Simpan string dengan enkripsi
     * Digunakan untuk data sensitif seperti role, user info, dll
     */
    fun saveStringEncrypted(key: String, value: String) {
        val encryptedValue = cryptoManager.encryptForPrefs(value)
        editor.putString(key, encryptedValue)
        editor.apply()
    }

    /**
     * Ambil string yang terenkripsi dan dekripsi
     */
    fun getStringEncrypted(key: String, defaultValue: String = ""): String {
        val encryptedValue = sharedPreferences.getString(key, null)
        return if (!encryptedValue.isNullOrEmpty()) {
            cryptoManager.decryptFromPrefs(encryptedValue)
        } else {
            defaultValue
        }
    }

    // ===== STANDARD STRING OPERATIONS (Non-encrypted) =====

    /**
     * Simpan string tanpa enkripsi
     * Untuk data yang tidak sensitif
     */
    fun saveString(key: String, value: String) {
        editor.putString(key, value)
        editor.apply()
    }

    /**
     * Ambil string tanpa dekripsi
     */
    fun getString(key: String, defaultValue: String): String {
        return sharedPreferences.getString(key, defaultValue) ?: defaultValue
    }

    // ===== BOOLEAN OPERATIONS =====

    fun saveBoolean(key: String, value: Boolean) {
        editor.putBoolean(key, value)
        editor.apply()
    }

    fun getBoolean(key: String, defaultValue: Boolean): Boolean {
        return sharedPreferences.getBoolean(key, defaultValue)
    }

    // ===== UTILITY =====

    fun clearAll() {
        editor.clear()
        editor.apply()
    }

    companion object {
        // Keys untuk data yang disimpan
        const val KEY_USER_ROLE = "user_role"
        const val KEY_USER_EMAIL = "user_email"
        const val KEY_USER_UID = "user_uid"
        const val KEY_IS_LOGGED_IN = "is_logged_in"
    }
}
