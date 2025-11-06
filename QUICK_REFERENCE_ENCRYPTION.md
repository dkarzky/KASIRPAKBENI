# 🔐 Quick Reference - Enkripsi & Dekripsi

## 📌 Ringkasan Singkat

Sistem enkripsi telah ditambahkan ke project Anda menggunakan **Android Keystore** dengan algoritma **AES-GCM**.

## 🎯 Apa yang Sudah Diimplementasikan?

### ✅ File yang Ditambahkan/Diupdate:

1. **CryptoManager.kt** - Core encryption engine
2. **SharedPrefsManager.kt** - Enkripsi SharedPreferences (UPDATED)
3. **SecureDataHelper.kt** - Helper untuk enkripsi data kompleks
4. **LoginActivity.kt** - Simpan role/email/uid terenkripsi (UPDATED)
5. **AdminActivity.kt** - Clear encrypted data saat logout (UPDATED)

### 📍 Lokasi Penerapan di Project:

```
LoginActivity.kt → Simpan user role, email, UID (terenkripsi)
AdminActivity.kt → Clear encrypted data saat logout
```

## 🚀 Cara Cepat Menggunakan

### 1️⃣ Simpan Data Terenkripsi (SharedPreferences)

```kotlin
val sharedPrefsManager = SharedPrefsManager(this)

// Simpan dengan enkripsi
sharedPrefsManager.saveStringEncrypted("user_phone", "08123456789")
sharedPrefsManager.saveStringEncrypted("user_email", "user@example.com")

// Baca dengan dekripsi otomatis
val phone = sharedPrefsManager.getStringEncrypted("user_phone")
val email = sharedPrefsManager.getStringEncrypted("user_email")
```

### 2️⃣ Enkripsi Data Transaksi (Firebase)

```kotlin
val secureDataHelper = SecureDataHelper.getInstance()

// Sebelum simpan ke Firebase
val transactionData = mapOf(
    "totalAmount" to "250000",
    "paymentMethod" to "cash"
)
val encryptedData = secureDataHelper.encryptTransactionData(transactionData)
firestore.collection("transactions").add(encryptedData)

// Saat load dari Firebase
val decryptedData = secureDataHelper.decryptTransactionData(firestoreData)
```

### 3️⃣ Enkripsi Email/Phone Individual

```kotlin
val secureDataHelper = SecureDataHelper.getInstance()

// Enkripsi
val encryptedEmail = secureDataHelper.encryptEmail("user@example.com")
val encryptedPhone = secureDataHelper.encryptPhoneNumber("08123456789")

// Dekripsi
val email = secureDataHelper.decryptEmail(encryptedEmail)
val phone = secureDataHelper.decryptPhoneNumber(encryptedPhone)
```

### 4️⃣ Clear Data Saat Logout

```kotlin
val sharedPrefsManager = SharedPrefsManager(this)

private fun performLogout() {
    sharedPrefsManager.clearAll() // ✅ Clear all encrypted data
    FirebaseAuth.getInstance().signOut()
    // Redirect to login...
}
```

## 📋 Kapan Menggunakan Enkripsi?

### ✅ **HARUS Dienkripsi:**
- Password (gunakan hash)
- Email pengguna
- Nomor telepon
- User role & permissions
- Data transaksi (amount, payment method)
- Alamat
- Token & session data

### ⚠️ **Opsional:**
- Nama produk (jika sensitif)
- Catatan transaksi
- Log aktivitas

### ❌ **Tidak Perlu:**
- Timestamp
- ID/Reference (sudah random)
- Data publik (kategori, dll)
- Data statistik agregat

## 🔧 Dimana Menambahkan Enkripsi?

### Scenario 1: Activity Baru yang Simpan User Data

```kotlin
class YourNewActivity : AppCompatActivity() {
    private lateinit var sharedPrefsManager: SharedPrefsManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedPrefsManager = SharedPrefsManager(this)
        
        // Simpan data terenkripsi
        sharedPrefsManager.saveStringEncrypted("key", "value")
    }
}
```

### Scenario 2: Activity yang Simpan ke Firebase

```kotlin
class TransactionActivity : AppCompatActivity() {
    private val secureDataHelper = SecureDataHelper.getInstance()
    
    private fun saveTransaction() {
        val data = mapOf("amount" to "100000")
        val encrypted = secureDataHelper.encryptTransactionData(data)
        firestore.collection("transactions").add(encrypted)
    }
}
```

### Scenario 3: Update Activity Existing dengan Logout

```kotlin
class KasirActivity : AppCompatActivity() {
    private lateinit var sharedPrefsManager: SharedPrefsManager
    
    private fun logout() {
        sharedPrefsManager.clearAll() // ✅ Tambahkan ini
        FirebaseAuth.getInstance().signOut()
    }
}
```

## 🎓 Best Practices

1. **Selalu enkripsi data sensitif** sebelum simpan
2. **Dekripsi hanya saat akan ditampilkan** ke user
3. **Clear semua encrypted data** saat logout
4. **Handle error** dengan try-catch saat dekripsi
5. **Dokumentasikan** field mana yang dienkripsi

## 📚 File Referensi Lengkap

- `ENCRYPTION_GUIDE.md` - Dokumentasi lengkap
- `examples/EncryptionExampleActivity.kt` - Contoh implementasi

## ⚡ Troubleshooting Cepat

**Q: Error "Decryption failed"?**
**A:** Data mungkin corrupt. Gunakan try-catch:
```kotlin
val data = try {
    cryptoManager.decrypt(encrypted)
} catch (e: Exception) {
    "" // fallback
}
```

**Q: Data hilang setelah reinstall app?**
**A:** Normal. Android Keystore key hilang saat uninstall.

**Q: Bagaimana test enkripsi bekerja?**
**A:** Jalankan app, simpan data, lihat di Device File Explorer → SharedPreferences. Data akan terlihat terenkripsi.

## 🎯 Next Steps

1. ✅ Enkripsi sudah aktif di Login & SharedPreferences
2. 🔄 Tambahkan ke Activity lain yang handle data sensitif
3. 🧪 Test enkripsi dengan menyimpan dan load data
4. 📝 Dokumentasikan field yang dienkripsi di team

---

**Catatan:** Semua file utility sudah siap pakai. Tinggal import dan gunakan di activity yang membutuhkan!

