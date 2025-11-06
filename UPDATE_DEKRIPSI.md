# 🔓 UPDATE: DEKRIPSI DATA - Penjelasan & Implementasi

## 📢 PENTING: Anda HARUS Menambahkan Dekripsi!

### ❓ Kenapa Perlu Dekripsi?

Bayangkan seperti ini:
1. **Saat Login** → Data di-**ENKRIPSI** (dikunci) lalu disimpan
2. **Saat Membaca** → Data harus di-**DEKRIPSI** (dibuka kuncinya) dulu

**Analogi Sederhana:**
```
📦 Login: Data "admin" → Enkripsi → "x8j2k4m9..." (tersimpan)
🔓 Baca: "x8j2k4m9..." → Dekripsi → "admin" (digunakan)
```

**Jika TIDAK pakai dekripsi:**
```
❌ Baca: "x8j2k4m9..." → Langsung pakai → ERROR! (bukan "admin")
```

---

## ✅ APA YANG SUDAH DIPERBAIKI

### 1. **StokActivity** - SUDAH DITAMBAHKAN DEKRIPSI ✅

#### Sebelum (SALAH ❌):
```kotlin
private fun getUserRole(): String {
    val prefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
    return prefs.getString("role", "penitip") ?: "penitip"
    // ❌ Membaca data LAMA yang sudah tidak ada
    // ❌ Data sekarang sudah TERENKRIPSI di SharedPrefsManager
}
```

#### Sesudah (BENAR ✅):
```kotlin
// Import yang ditambahkan
import com.pakbeni4.kasirtuanmuda.utils.SharedPrefsManager

class StokActivity : AppCompatActivity() {
    private lateinit var sharedPrefsManager: SharedPrefsManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // ...
        sharedPrefsManager = SharedPrefsManager(this) // ✅ Inisialisasi
    }
    
    private fun getUserRole(): String {
        // ✅ DEKRIPSI OTOMATIS saat membaca data
        return sharedPrefsManager.getStringEncrypted(SharedPrefsManager.KEY_USER_ROLE, "penitip")
    }
}
```

**Perubahan:**
1. ✅ Import `SharedPrefsManager`
2. ✅ Deklarasi variable `sharedPrefsManager`
3. ✅ Inisialisasi di `onCreate()`
4. ✅ Ganti `getSharedPreferences()` dengan `getStringEncrypted()`

---

### 2. **AdminActivity** - BUG FIX LOGOUT ✅

#### Sebelum (BUG 🐛):
```kotlin
private fun showLogoutDialog() {
    AlertDialog.Builder(this)
        .setTitle("Konfirmasi Logout")
        .setMessage("Apakah Anda yakin ingin keluar?")
        .setPositiveButton("Ya") { _, _ -> performLogout() }
        .setNegativeButton("Tidak", null)
        .show()
    
    // ❌ BUG: clearAll() dipanggil SETIAP kali dialog muncul
    // ❌ Bahkan kalau user klik "Tidak", data sudah terhapus!
    sharedPrefsManager.clearAll()
}

private fun performLogout() {
    auth.signOut()
    // ... redirect
}
```

#### Sesudah (FIXED ✅):
```kotlin
private fun showLogoutDialog() {
    AlertDialog.Builder(this)
        .setTitle("Konfirmasi Logout")
        .setMessage("Apakah Anda yakin ingin keluar?")
        .setPositiveButton("Ya") { _, _ -> performLogout() }
        .setNegativeButton("Tidak", null)
        .show()
    // ✅ Tidak ada clearAll() di sini
}

private fun performLogout() {
    // ✅ clearAll() hanya dipanggil saat user BENAR-BENAR logout
    sharedPrefsManager.clearAll()
    auth.signOut()
    // ... redirect
}
```

**Perbaikan:**
- ✅ `clearAll()` dipindahkan ke dalam `performLogout()`
- ✅ Data hanya dihapus saat user klik "Ya"
- ✅ Data TIDAK dihapus saat user klik "Tidak"

---

## 📋 ACTIVITY YANG BUTUH DEKRIPSI

### ✅ Sudah Selesai:
1. ✅ **LoginActivity** - Enkripsi saat login
2. ✅ **AdminActivity** - Clear data saat logout (FIXED)
3. ✅ **StokActivity** - Dekripsi untuk baca role

### 🔄 Belum Selesai (PERLU DITAMBAHKAN):

#### **KasirActivity** - Priority TINGGI ⚠️
**Apa yang perlu ditambahkan:**
1. Import `SharedPrefsManager`
2. Inisialisasi di `onCreate()`
3. Tambahkan **logout menu/button**
4. Implementasi `performLogout()` dengan `clearAll()`

**Code yang perlu ditambahkan:**
```kotlin
import com.pakbeni4.kasirtuanmuda.utils.SharedPrefsManager

class KasirActivity : AppCompatActivity() {
    private lateinit var sharedPrefsManager: SharedPrefsManager
    private lateinit var auth: FirebaseAuth
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // ...
        auth = FirebaseAuth.getInstance()
        sharedPrefsManager = SharedPrefsManager(this)
    }
    
    // Tambahkan di menu options
    private fun performLogout() {
        sharedPrefsManager.clearAll() // ✅ Hapus data terenkripsi
        auth.signOut()
        
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
```

#### **KelolaUserActivity** - Priority SEDANG
**Catatan:** Activity ini untuk mengelola user, biasanya tidak perlu baca data terenkripsi dari SharedPrefs kecuali butuh info current user.

**Jika butuh tahu siapa yang sedang login:**
```kotlin
private fun getCurrentUserEmail(): String {
    return sharedPrefsManager.getStringEncrypted(SharedPrefsManager.KEY_USER_EMAIL, "")
}

private fun getCurrentUserRole(): String {
    return sharedPrefsManager.getStringEncrypted(SharedPrefsManager.KEY_USER_ROLE, "")
}
```

---

## 🔍 CARA MENGECEK APAKAH DEKRIPSI SUDAH BEKERJA

### Test 1: Debug di StokActivity

1. Jalankan aplikasi
2. Login sebagai **admin** atau **penitip**
3. Buka **StokActivity**
4. Perhatikan Toast: "Role Anda: ..."
5. **Hasil yang benar:**
   - ✅ "Role Anda: admin" (atau penitip/kasir)
   - ❌ "Role Anda: " (kosong) = DEKRIPSI GAGAL!
   - ❌ "Role Anda: x8j2k4..." (kode aneh) = TIDAK ADA DEKRIPSI!

### Test 2: Cek di Logcat (Android Studio)

Tambahkan log untuk debugging:
```kotlin
private fun getUserRole(): String {
    val role = sharedPrefsManager.getStringEncrypted(SharedPrefsManager.KEY_USER_ROLE, "penitip")
    Log.d("StokActivity", "Role yang didapat: $role") // ✅ Debug
    return role
}
```

**Hasil di Logcat:**
```
✅ BENAR: Role yang didapat: admin
❌ SALAH: Role yang didapat: (kosong)
❌ SALAH: Role yang didapat: Xy9mK2pL8n3d...
```

### Test 3: Test Full Flow

1. **Login** → Data terenkripsi tersimpan
2. **Buka StokActivity** → Data terdekripsi & role muncul dengan benar
3. **Logout** → Data terhapus
4. **Cek SharedPreferences** → Kosong

---

## 💡 CARA KERJA ENKRIPSI & DEKRIPSI

### Alur Lengkap:

```
┌─────────────────┐
│   USER LOGIN    │
│  (email, role)  │
└────────┬────────┘
         │
         ▼
  ┌──────────────┐
  │   ENKRIPSI   │ ← CryptoManager.encrypt()
  └──────┬───────┘
         │
         ▼
┌──────────────────────┐
│ SIMPAN ke SharedPrefs│
│  "x8j2k4m9..."       │ ← Data terenkripsi
└──────────────────────┘
         │
         │ [User pakai aplikasi]
         │
         ▼
  ┌──────────────┐
  │  BACA DATA   │
  └──────┬───────┘
         │
         ▼
  ┌──────────────┐
  │   DEKRIPSI   │ ← CryptoManager.decrypt()
  └──────┬───────┘
         │
         ▼
  ┌──────────────┐
  │  "admin"     │ ← Data asli
  └──────────────┘
         │
         ▼
  ┌──────────────┐
  │ GUNAKAN DATA │
  │ (Show UI, etc)│
  └──────────────┘
```

### Kode di Balik Layar:

#### SharedPrefsManager.kt:
```kotlin
// ENKRIPSI (saat simpan)
fun saveStringEncrypted(key: String, value: String) {
    val encryptedValue = cryptoManager.encryptForPrefs(value) // ✅ Enkripsi
    editor.putString(key, encryptedValue) // Simpan yang terenkripsi
    editor.apply()
}

// DEKRIPSI (saat baca)
fun getStringEncrypted(key: String, defaultValue: String = ""): String {
    val encryptedValue = sharedPreferences.getString(key, null)
    return if (!encryptedValue.isNullOrEmpty()) {
        cryptoManager.decryptFromPrefs(encryptedValue) // ✅ Dekripsi otomatis
    } else {
        defaultValue
    }
}
```

**Magic-nya:**
- ✅ Anda TIDAK perlu panggil `cryptoManager.decrypt()` manual
- ✅ `getStringEncrypted()` sudah otomatis dekripsi
- ✅ Anda langsung dapat data yang sudah didekripsi

---

## ⚠️ KESALAHAN UMUM

### ❌ Kesalahan 1: Masih Pakai `getSharedPreferences()`
```kotlin
// ❌ SALAH - Data tidak akan ketemu
val prefs = getSharedPreferences("user_prefs", MODE_PRIVATE)
val role = prefs.getString("role", "")
// Hasil: KOSONG (karena data tersimpan di "kasir_tuan_muda_prefs" dengan enkripsi)
```

### ❌ Kesalahan 2: Lupa Inisialisasi SharedPrefsManager
```kotlin
// ❌ SALAH - NullPointerException
class MyActivity : AppCompatActivity() {
    private lateinit var sharedPrefsManager: SharedPrefsManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // LUPA inisialisasi!
        
        val role = sharedPrefsManager.getStringEncrypted(...) // ❌ CRASH!
    }
}
```

```kotlin
// ✅ BENAR
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    sharedPrefsManager = SharedPrefsManager(this) // ✅ Inisialisasi dulu
}
```

### ❌ Kesalahan 3: Pakai Key yang Salah
```kotlin
// ❌ SALAH - Key tidak sesuai
sharedPrefsManager.getStringEncrypted("role") // Key salah!

// ✅ BENAR - Pakai constant yang sudah didefinisikan
sharedPrefsManager.getStringEncrypted(SharedPrefsManager.KEY_USER_ROLE)
```

---

## 📝 CHECKLIST IMPLEMENTASI

Untuk setiap Activity yang perlu baca data terenkripsi:

```
☑ Import SharedPrefsManager
☑ Deklarasi variable sharedPrefsManager
☑ Inisialisasi di onCreate()
☑ Ganti getSharedPreferences() dengan getStringEncrypted()
☑ Pakai KEY_* constants dari SharedPrefsManager
☑ Test: Data terbaca dengan benar
☑ (Opsional) Tambahkan logout dengan clearAll()
```

---

## 🎯 RINGKASAN

### Yang Sudah Dikerjakan:
1. ✅ **LoginActivity** - Enkripsi data saat login
2. ✅ **AdminActivity** - Clear data + logout (FIXED)
3. ✅ **StokActivity** - Dekripsi untuk baca role

### Yang Perlu Anda Lakukan:
1. 🔄 **KasirActivity** - Tambahkan logout flow
2. 🔄 **Activity lain** - Tambahkan jika butuh baca data user

### Kenapa Perlu Dekripsi:
- ✅ Data sudah TERENKRIPSI saat disimpan
- ✅ Harus DIDEKRIPSI saat dibaca
- ✅ `getStringEncrypted()` otomatis dekripsi
- ✅ Tidak perlu decrypt manual

---

## 🚀 LANGKAH SELANJUTNYA

1. **Build & Test** aplikasi
2. **Coba login** sebagai admin/kasir/penitip
3. **Buka StokActivity** → Cek apakah role muncul dengan benar
4. **Coba logout** → Cek apakah data terhapus
5. **Tambahkan logout** ke KasirActivity

---

**Status:** ✅ **DEKRIPSI SUDAH DITAMBAHKAN KE STOKACTIVITY**

Jika ada pertanyaan atau butuh bantuan implementasi di activity lain, silakan tanya! 🙂

