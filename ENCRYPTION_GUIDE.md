# Dokumentasi Enkripsi & Dekripsi - Aplikasi Kasir Pak Beni

## Gambaran Umum

Sistem enkripsi telah ditambahkan ke aplikasi untuk melindungi data sensitif pengguna dan transaksi. Implementasi menggunakan **Android Keystore System** dengan algoritma **AES-GCM** untuk keamanan maksimal.

## Struktur File yang Ditambahkan

### 1. **CryptoManager.kt** 
   - **Lokasi**: `app/src/main/java/com/pakbeni4/kasirtuanmuda/utils/CryptoManager.kt`
   - **Fungsi**: Class utama untuk enkripsi dan dekripsi data
   - **Fitur**:
     - Enkripsi/dekripsi string menggunakan AES-GCM
     - Hash password menggunakan SHA-256
     - Integrasi dengan Android Keystore System
     - Automatic key generation

### 2. **SharedPrefsManager.kt** (Updated)
   - **Lokasi**: `app/src/main/java/com/pakbeni4/kasirtuanmuda/utils/SharedPrefsManager.kt`
   - **Fungsi**: Menyimpan dan membaca data terenkripsi dari SharedPreferences
   - **Metode Baru**:
     - `saveStringEncrypted()` - Simpan data terenkripsi
     - `getStringEncrypted()` - Baca data terenkripsi

### 3. **SecureDataHelper.kt**
   - **Lokasi**: `app/src/main/java/com/pakbeni4/kasirtuanmuda/utils/SecureDataHelper.kt`
   - **Fungsi**: Helper untuk enkripsi data transaksi dan data sensitif lainnya
   - **Fitur**:
     - Enkripsi data transaksi (amount, payment method)
     - Enkripsi email dan nomor telepon
     - Enkripsi data JSON kompleks

## Penerapan di Project

### 1. **Login & Authentication (LoginActivity.kt)**

Data yang dienkripsi saat login:
- ✅ User Role (admin/kasir/penitip)
- ✅ User Email
- ✅ User UID
- ✅ Login Status

```kotlin
// Contoh di LoginActivity.kt
sharedPrefsManager.saveStringEncrypted(SharedPrefsManager.KEY_USER_ROLE, role)
sharedPrefsManager.saveStringEncrypted(SharedPrefsManager.KEY_USER_EMAIL, email)
sharedPrefsManager.saveStringEncrypted(SharedPrefsManager.KEY_USER_UID, uid)
```

### 2. **Logout (AdminActivity.kt & Others)**

Saat logout, semua data terenkripsi dihapus:

```kotlin
// Contoh di AdminActivity.kt
private fun performLogout() {
    sharedPrefsManager.clearAll() // ✅ Clear all encrypted data
    auth.signOut()
    // ... redirect to login
}
```

### 3. **Data Transaksi (Opsional)**

Untuk enkripsi data transaksi:

```kotlin
// Contoh penggunaan SecureDataHelper
val secureDataHelper = SecureDataHelper.getInstance()

// Enkripsi data sebelum disimpan ke Firestore
val transactionData = mapOf(
    "totalAmount" to "150000",
    "paymentMethod" to "cash",
    "customerName" to "John Doe"
)

val encryptedData = secureDataHelper.encryptTransactionData(transactionData)
// Simpan encryptedData ke Firestore

// Dekripsi saat membaca dari Firestore
val decryptedData = secureDataHelper.decryptTransactionData(firestoreData)
```

## Cara Menggunakan Enkripsi di Activity Lain

### Contoh 1: Menyimpan Data User di SharedPreferences

```kotlin
class YourActivity : AppCompatActivity() {
    private lateinit var sharedPrefsManager: SharedPrefsManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize
        sharedPrefsManager = SharedPrefsManager(this)
        
        // Simpan data terenkripsi
        sharedPrefsManager.saveStringEncrypted("user_phone", "08123456789")
        sharedPrefsManager.saveStringEncrypted("user_address", "Jl. Example No. 123")
        
        // Baca data terenkripsi
        val phone = sharedPrefsManager.getStringEncrypted("user_phone")
        val address = sharedPrefsManager.getStringEncrypted("user_address")
    }
}
```

### Contoh 2: Enkripsi Data Sebelum Kirim ke Firebase

```kotlin
class TransactionActivity : AppCompatActivity() {
    private val secureDataHelper = SecureDataHelper.getInstance()
    
    private fun saveTransaction() {
        val transactionData = hashMapOf(
            "totalAmount" to totalAmount.toString(),
            "paymentMethod" to paymentMethod,
            "customerPhone" to customerPhone,
            "timestamp" to System.currentTimeMillis()
        )
        
        // Enkripsi data sensitif
        val encryptedData = secureDataHelper.encryptTransactionData(transactionData)
        
        // Simpan ke Firestore
        firestore.collection("transactions")
            .add(encryptedData)
            .addOnSuccessListener {
                Toast.makeText(this, "Transaksi berhasil disimpan", Toast.LENGTH_SHORT).show()
            }
    }
    
    private fun loadTransactions() {
        firestore.collection("transactions")
            .get()
            .addOnSuccessListener { documents ->
                for (document in documents) {
                    val encryptedData = document.data
                    // Dekripsi data
                    val decryptedData = secureDataHelper.decryptTransactionData(encryptedData)
                    
                    val amount = decryptedData["totalAmount"]
                    val method = decryptedData["paymentMethod"]
                    // ... gunakan data
                }
            }
    }
}
```

### Contoh 3: Enkripsi Email dan Nomor Telepon

```kotlin
class UserProfileActivity : AppCompatActivity() {
    private val secureDataHelper = SecureDataHelper.getInstance()
    
    private fun saveUserProfile() {
        val email = "user@example.com"
        val phone = "08123456789"
        
        // Enkripsi
        val encryptedEmail = secureDataHelper.encryptEmail(email)
        val encryptedPhone = secureDataHelper.encryptPhoneNumber(phone)
        
        // Simpan ke database
        val userData = hashMapOf(
            "email" to encryptedEmail,
            "phone" to encryptedPhone
        )
        
        firestore.collection("users").document(userId)
            .set(userData)
    }
    
    private fun loadUserProfile() {
        firestore.collection("users").document(userId)
            .get()
            .addOnSuccessListener { document ->
                val encryptedEmail = document.getString("email") ?: ""
                val encryptedPhone = document.getString("phone") ?: ""
                
                // Dekripsi
                val email = secureDataHelper.decryptEmail(encryptedEmail)
                val phone = secureDataHelper.decryptPhoneNumber(encryptedPhone)
                
                // Tampilkan ke UI
                emailTextView.text = email
                phoneTextView.text = phone
            }
    }
}
```

## Keuntungan Implementasi Ini

### 1. **Keamanan Tinggi**
   - Menggunakan Android Keystore System
   - Key tidak pernah keluar dari hardware security module
   - AES-GCM memberikan confidentiality dan authenticity

### 2. **Mudah Digunakan**
   - API sederhana dan intuitif
   - Error handling otomatis
   - Tidak perlu manage key secara manual

### 3. **Fleksibel**
   - Bisa digunakan untuk berbagai tipe data
   - Mendukung enkripsi SharedPreferences
   - Mendukung enkripsi data Firebase/Firestore
   - Mendukung hashing untuk password

### 4. **Compliance**
   - Memenuhi standar keamanan data
   - Cocok untuk GDPR dan regulasi privasi lainnya
   - Melindungi PII (Personally Identifiable Information)

## Data yang Sebaiknya Dienkripsi

### ✅ **Sangat Direkomendasikan**
1. Password (gunakan hash, bukan enkripsi)
2. Email pengguna
3. Nomor telepon
4. Data transaksi (jumlah, metode pembayaran)
5. User role dan permissions
6. Token dan session data
7. Alamat lengkap
8. Informasi pembayaran

### ⚠️ **Opsional**
1. Nama produk (jika sensitif)
2. Catatan transaksi
3. Preference pengguna
4. Log aktivitas sensitif

### ❌ **Tidak Perlu Dienkripsi**
1. Data publik (kategori produk, dll)
2. Timestamp
3. ID/Reference number (sudah random)
4. Data statistik agregat

## Best Practices

### 1. **Selalu Enkripsi di Layer Application**
   - Enkripsi sebelum simpan ke SharedPreferences
   - Enkripsi sebelum kirim ke Firebase
   - Dekripsi hanya saat akan ditampilkan

### 2. **Handle Error dengan Baik**
   - Gunakan try-catch saat dekripsi
   - Berikan fallback value jika dekripsi gagal
   - Log error untuk debugging (jangan log data sensitif)

### 3. **Konsisten**
   - Jika data dienkripsi saat simpan, harus didekripsi saat load
   - Dokumentasikan field mana yang terenkripsi
   - Gunakan naming convention (e.g., `encrypted_email`)

### 4. **Testing**
   - Test enkripsi/dekripsi dengan berbagai input
   - Test backward compatibility
   - Test jika key hilang/corrupt

## Troubleshooting

### Problem: "Decryption failed"
**Solusi**: Data mungkin corrupt atau tidak terenkripsi dengan benar. Implement fallback:
```kotlin
val data = try {
    cryptoManager.decrypt(encryptedData)
} catch (e: Exception) {
    "" // atau value default
}
```

### Problem: "Key not found in keystore"
**Solusi**: Key akan di-generate otomatis saat pertama kali. Jika masih error, hapus dan install ulang aplikasi untuk development.

### Problem: Data tidak bisa dibaca setelah reinstall
**Solusi**: Android Keystore key akan hilang saat uninstall. Untuk production, pertimbangkan backup mechanism atau gunakan server-side encryption.

## Contoh Implementasi Lengkap di Activity

```kotlin
package com.pakbeni4.kasirtuanmuda

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.pakbeni4.kasirtuanmuda.utils.SharedPrefsManager
import com.pakbeni4.kasirtuanmuda.utils.SecureDataHelper

class SecureExampleActivity : AppCompatActivity() {

    private lateinit var sharedPrefsManager: SharedPrefsManager
    private lateinit var secureDataHelper: SecureDataHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize
        sharedPrefsManager = SharedPrefsManager(this)
        secureDataHelper = SecureDataHelper.getInstance()
        
        // Contoh 1: Simpan data user terenkripsi
        saveUserData()
        
        // Contoh 2: Load data user terenkripsi
        loadUserData()
        
        // Contoh 3: Enkripsi data transaksi
        saveSecureTransaction()
    }
    
    private fun saveUserData() {
        // Simpan dengan enkripsi
        sharedPrefsManager.saveStringEncrypted("user_email", "admin@kasir.com")
        sharedPrefsManager.saveStringEncrypted("user_role", "admin")
        sharedPrefsManager.saveBoolean("is_logged_in", true)
    }
    
    private fun loadUserData() {
        // Load dengan dekripsi otomatis
        val email = sharedPrefsManager.getStringEncrypted("user_email")
        val role = sharedPrefsManager.getStringEncrypted("user_role")
        val isLoggedIn = sharedPrefsManager.getBoolean("is_logged_in", false)
        
        // Gunakan data
        println("Email: $email, Role: $role, Logged in: $isLoggedIn")
    }
    
    private fun saveSecureTransaction() {
        val transactionData = mapOf(
            "totalAmount" to "250000",
            "paymentMethod" to "credit_card",
            "customerPhone" to "08123456789"
        )
        
        // Enkripsi sebelum simpan
        val encryptedData = secureDataHelper.encryptTransactionData(transactionData)
        
        // Simpan ke Firestore (example)
        // firestore.collection("transactions").add(encryptedData)
    }
}
```

## Kesimpulan

Implementasi enkripsi telah ditambahkan ke project Anda dengan fokus pada:

1. ✅ **SharedPreferences** - Data user role, email, UID terenkripsi
2. ✅ **Login/Logout** - Secure storage dan clear pada logout
3. ✅ **Helper Classes** - Siap digunakan untuk enkripsi data lainnya

Anda sekarang bisa menggunakan enkripsi di seluruh aplikasi untuk melindungi data sensitif pengguna dan transaksi.

