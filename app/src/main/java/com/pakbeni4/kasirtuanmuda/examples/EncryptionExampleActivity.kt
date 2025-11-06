package com.pakbeni4.kasirtuanmuda.examples

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.pakbeni4.kasirtuanmuda.utils.SecureDataHelper
import com.pakbeni4.kasirtuanmuda.utils.SharedPrefsManager

/**
 * CONTOH IMPLEMENTASI ENKRIPSI
 *
 * File ini adalah contoh bagaimana menggunakan enkripsi di activity Anda.
 * TIDAK PERLU dijalankan - hanya untuk referensi.
 */
class EncryptionExampleActivity : AppCompatActivity() {

    private lateinit var sharedPrefsManager: SharedPrefsManager
    private lateinit var secureDataHelper: SecureDataHelper
    private lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize
        sharedPrefsManager = SharedPrefsManager(this)
        secureDataHelper = SecureDataHelper.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // Contoh penggunaan
        example1_SaveEncryptedPreferences()
        example2_LoadEncryptedPreferences()
        example3_EncryptTransactionData()
        example4_DecryptTransactionData()
        example5_EncryptUserData()
    }

    /**
     * CONTOH 1: Simpan data terenkripsi ke SharedPreferences
     */
    private fun example1_SaveEncryptedPreferences() {
        // Simpan data sensitif dengan enkripsi
        sharedPrefsManager.saveStringEncrypted("user_phone", "08123456789")
        sharedPrefsManager.saveStringEncrypted("user_address", "Jl. Contoh No. 123")
        sharedPrefsManager.saveStringEncrypted("user_role", "kasir")

        // Simpan data non-sensitif tanpa enkripsi
        sharedPrefsManager.saveBoolean("show_tutorial", false)
        sharedPrefsManager.saveString("app_theme", "dark")

        Toast.makeText(this, "Data berhasil disimpan (terenkripsi)", Toast.LENGTH_SHORT).show()
    }

    /**
     * CONTOH 2: Load data terenkripsi dari SharedPreferences
     */
    private fun example2_LoadEncryptedPreferences() {
        // Load dan dekripsi otomatis
        val phone = sharedPrefsManager.getStringEncrypted("user_phone")
        val address = sharedPrefsManager.getStringEncrypted("user_address")
        val role = sharedPrefsManager.getStringEncrypted("user_role")

        // Load data non-sensitif
        val showTutorial = sharedPrefsManager.getBoolean("show_tutorial", true)
        val theme = sharedPrefsManager.getString("app_theme", "light")

        // Gunakan data
        println("Phone: $phone")
        println("Address: $address")
        println("Role: $role")
        println("Show Tutorial: $showTutorial")
        println("Theme: $theme")
    }

    /**
     * CONTOH 3: Enkripsi data transaksi sebelum simpan ke Firebase
     */
    private fun example3_EncryptTransactionData() {
        // Data transaksi original
        val transactionData = hashMapOf(
            "transactionId" to "TRX001",
            "totalAmount" to "250000",
            "paymentMethod" to "cash",
            "customerName" to "John Doe",
            "customerPhone" to "08123456789",
            "timestamp" to System.currentTimeMillis()
        )

        // Enkripsi data sensitif
        val encryptedData = secureDataHelper.encryptTransactionData(transactionData)

        // Simpan ke Firestore
        firestore.collection("transactions")
            .add(encryptedData)
            .addOnSuccessListener {
                Toast.makeText(this, "Transaksi berhasil disimpan (terenkripsi)", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    /**
     * CONTOH 4: Dekripsi data transaksi saat load dari Firebase
     */
    private fun example4_DecryptTransactionData() {
        firestore.collection("transactions")
            .limit(10)
            .get()
            .addOnSuccessListener { documents ->
                for (document in documents) {
                    // Data terenkripsi dari Firestore
                    val encryptedData = document.data

                    // Dekripsi data
                    val decryptedData = secureDataHelper.decryptTransactionData(encryptedData)

                    // Gunakan data yang sudah didekripsi
                    val transactionId = decryptedData["transactionId"]
                    val amount = decryptedData["totalAmount"]
                    val method = decryptedData["paymentMethod"]
                    val customerName = decryptedData["customerName"]

                    println("Transaction: $transactionId, Amount: $amount, Method: $method, Customer: $customerName")
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error loading: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    /**
     * CONTOH 5: Enkripsi data user individual (email, phone)
     */
    private fun example5_EncryptUserData() {
        val email = "user@example.com"
        val phone = "08123456789"

        // Enkripsi individual fields
        val encryptedEmail = secureDataHelper.encryptEmail(email)
        val encryptedPhone = secureDataHelper.encryptPhoneNumber(phone)

        // Simpan ke Firebase
        val userData = hashMapOf(
            "email" to encryptedEmail,
            "phone" to encryptedPhone,
            "createdAt" to System.currentTimeMillis()
        )

        firestore.collection("users").document("userId123")
            .set(userData)
            .addOnSuccessListener {
                Toast.makeText(this, "User data saved (encrypted)", Toast.LENGTH_SHORT).show()

                // Load dan dekripsi
                loadAndDecryptUserData("userId123")
            }
    }

    /**
     * Helper: Load dan dekripsi user data
     */
    private fun loadAndDecryptUserData(userId: String) {
        firestore.collection("users").document(userId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val encryptedEmail = document.getString("email") ?: ""
                    val encryptedPhone = document.getString("phone") ?: ""

                    // Dekripsi
                    val email = secureDataHelper.decryptEmail(encryptedEmail)
                    val phone = secureDataHelper.decryptPhoneNumber(encryptedPhone)

                    println("Decrypted - Email: $email, Phone: $phone")
                }
            }
    }

    /**
     * CONTOH 6: Clear semua data saat logout
     */
    private fun performLogout() {
        // Clear semua data terenkripsi
        sharedPrefsManager.clearAll()

        Toast.makeText(this, "Logged out - all data cleared", Toast.LENGTH_SHORT).show()

        // Redirect ke login
        // startActivity(Intent(this, LoginActivity::class.java))
        // finish()
    }

    /**
     * CONTOH 7: Enkripsi catatan/notes sensitif
     */
    private fun saveSecureNote() {
        val sensitiveNote = "Informasi rahasia tentang transaksi"

        // Enkripsi note
        val encryptedNote = secureDataHelper.encryptJsonData(sensitiveNote)

        // Simpan
        sharedPrefsManager.saveStringEncrypted("secure_note", encryptedNote)

        // Load dan dekripsi
        val loadedNote = sharedPrefsManager.getStringEncrypted("secure_note")
        val decryptedNote = secureDataHelper.decryptJsonData(loadedNote)

        println("Original: $sensitiveNote")
        println("Decrypted: $decryptedNote")
    }
}

