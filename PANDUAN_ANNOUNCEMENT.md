# Panduan Penggunaan Popup Announcement / Iklan

## Fitur yang Dibuat
Sistem popup announcement/iklan yang muncul **OTOMATIS** saat membuka aplikasi (AdminActivity). Pesan dikelola melalui **Firebase In-App Messaging** dan akan muncul langsung tanpa perlu klik apapun.

## ✅ IMPLEMENTASI SUDAH SELESAI!

Aplikasi Anda sudah diupdate dengan:
1. ✅ Firebase In-App Messaging Display SDK
2. ✅ Firebase Analytics (diperlukan untuk In-App Messaging)
3. ✅ Auto-enable In-App Messaging di AdminActivity
4. ✅ Logging Installation ID untuk testing

**Yang perlu Anda lakukan sekarang:**
1. Sync Gradle Project di Android Studio
2. Build & Run aplikasi
3. Cek Logcat untuk mendapatkan Installation ID
4. Setup campaign di Firebase Console
5. Test popup akan muncul otomatis saat buka aplikasi!

## Cara Setup di Firebase Console

### LANGKAH 1: Build & Run Aplikasi untuk Mendapatkan Installation ID

1. **Sync Gradle Project** di Android Studio (File → Sync Project with Gradle Files)
2. **Build & Run** aplikasi ke device/emulator
3. **Buka Logcat** di Android Studio
4. **Filter dengan "FIAM_DEBUG"** untuk melihat Installation ID
5. **Copy Installation ID** yang muncul - akan digunakan untuk testing

Contoh log yang akan muncul:
```
D/FIAM_DEBUG: Firebase Installation ID: cXYz123ABC456def789...
D/FIAM_DEBUG: Gunakan ID ini untuk Test on Device di Firebase Console
```

### LANGKAH 2: Buka Firebase Console
- Buka https://console.firebase.google.com/
- Pilih project Anda: **KASIRPAKBENI**

### LANGKAH 3: Aktifkan Firebase In-App Messaging
1. Klik **Messaging** di menu kiri (ikon amplop)
2. Pilih tab **In-App Messaging**
3. Klik **New campaign** atau **Create your first campaign**

### LANGKAH 4: Buat Campaign In-App Message

#### A. Style (Tampilan)
1. Pilih **Message style**: **Modal** (popup di tengah layar)
2. Isi **Message title**: "Promo Spesial!"
3. Isi **Message body**: "Dapatkan diskon 20% untuk pembelian di atas Rp 100.000!"
4. Pilih **Image** (opsional): Upload gambar promo jika ada
5. **Button text**: "Tutup" atau "OK"
6. **Button action**: Dismiss message
7. Klik **Next**

#### B. Target (Siapa yang melihat)
1. **App**: Pilih aplikasi Android Anda (KASIRPAKBENI)
2. **Target users**: 
   - Pilih **All users** untuk semua user
   - Atau pilih **User audiences** untuk target spesifik
3. Klik **Next**

#### C. Scheduling (Kapan ditampilkan)
1. **Start**: Pilih tanggal/waktu mulai (atau "Now")
2. **End**: Pilih tanggal/waktu berakhir (atau "No end date")
3. **Trigger**: Pilih kapan message muncul:
   - **On app launch** = saat buka aplikasi (PILIH INI)
   - **On app foreground** = saat aplikasi aktif
   - **Custom event** = event tertentu
4. **Frequency**: 
   - **Once per user** = hanya sekali per user ✅ (untuk announcement penting)
   - **Unlimited** = setiap kali trigger terpenuhi
5. Klik **Next**

#### D. Review & Publish
1. Review semua pengaturan
2. Klik **Publish** untuk mengaktifkan campaign

### 4. Contoh Campaign Setup

```
Campaign Name: Promo Diskon 20%
------------------------
Style:
  - Type: Modal
  - Title: "Promo Spesial Hari Ini!"
  - Body: "Dapatkan diskon 20% untuk pembelian di atas Rp 100.000!"
  - Button: "Tutup"
  
Target:
  - App: KASIRPAKBENI (Android)
  - Users: All users
  
Scheduling:
  - Start: Now (atau pilih tanggal)
  - End: 31 Dec 2025
  - Trigger: On app launch
  - Frequency: Once per user
```

**Penjelasan:**
- Firebase In-App Messaging akan otomatis handle tracking per user
- Tidak perlu koding tambahan untuk tracking "sudah ditampilkan"
- Message muncul otomatis saat user membuka aplikasi
- Data disimpan di Firebase Cloud, bisa diupdate real-time tanpa update aplikasi

### 5. Membuat Campaign Baru
1. Di halaman **In-App Messaging**, klik **New campaign**
2. Ikuti langkah A-D seperti di atas
3. Klik **Publish** untuk mengaktifkan

### 6. Mengedit/Menonaktifkan Campaign
1. Di halaman **In-App Messaging**, pilih campaign yang ingin diedit
2. Klik tombol **⋮** (tiga titik) di sebelah kanan
3. Pilih:
   - **Edit** untuk mengubah pesan/pengaturan
   - **Stop** untuk menonaktifkan campaign
   - **Duplicate** untuk membuat salinan
   - **Delete** untuk menghapus campaign

### 7. Menambahkan Dependency (Jika Belum Ada)
Pastikan file `app/build.gradle.kts` sudah memiliki dependency berikut:

```kotlin
dependencies {
    // Firebase In-App Messaging
    implementation("com.google.firebase:firebase-inappmessaging-display:20.4.0")
    
    // ...dependencies lain
}
```

**Catatan**: Firebase In-App Messaging sudah otomatis terintegrasi dengan Firebase SDK, tidak perlu setup tambahan di kode.

## Cara Kerja Sistem

### Firebase In-App Messaging:
1. Saat user membuka aplikasi (**on app launch**), Firebase SDK otomatis mengecek campaign aktif
2. Jika ada campaign yang sesuai dengan trigger dan target, popup akan muncul otomatis
3. Firebase SDK mengelola tracking "once per user" secara otomatis
4. Tidak perlu kode tambahan untuk menampilkan atau tracking popup
5. Semua diatur dari Firebase Console secara real-time

## Kustomisasi

### Mengubah Tampilan Popup
Tampilan popup dikustomisasi langsung di **Firebase Console** saat membuat campaign:
- **Modal**: Popup di tengah layar (paling umum)
- **Banner**: Strip di atas/bawah layar
- **Image Only**: Hanya gambar full screen
- **Card**: Kartu kecil di bagian bawah

### Menambahkan Gambar/Icon
1. Di Firebase Console, saat membuat campaign
2. Pilih **Image** dan upload gambar promo
3. Ukuran rekomendasi: 1200x628 px
4. Format: JPG atau PNG

### Custom Action Button
Di Firebase Console, Anda bisa set action button:
- **Dismiss message**: Tutup popup
- **Navigate to URL**: Buka website/link
- **Custom analytics event**: Trigger event tertentu

## Testing

### 1. Test Campaign di Firebase Console
1. Buat campaign baru dengan **Trigger: On app launch**
2. Set **Frequency: Unlimited** (untuk testing)
3. Set **Start: Now** dan **End: No end date**
4. Klik **Publish**

### 2. Test di Device/Emulator
1. **Tutup aplikasi sepenuhnya** (force close)
2. **Buka aplikasi lagi** dari launcher
3. Popup seharusnya muncul otomatis
4. **Catatan**: Popup mungkin perlu beberapa detik untuk muncul pertama kali

### 3. Test Mode untuk Development
Untuk testing real-time tanpa menunggu:
1. Di Firebase Console, pilih campaign
2. Klik **⋮** → **Test on device**
3. Masukkan **Installation ID** dari device Anda
4. Popup akan langsung muncul di device testing

**Cara mendapat Installation ID:**
Tambahkan kode ini di `onCreate()` activity:
```kotlin
FirebaseInstallations.getInstance().id.addOnSuccessListener { id ->
    Log.d("FIAM", "Installation ID: $id")
}
```

### 4. Test Frequency Settings
- **Once per user**: Popup hanya muncul sekali, tidak akan muncul lagi
- **Unlimited**: Popup muncul setiap kali trigger (on app launch)
- Untuk reset testing, hapus data aplikasi atau gunakan device berbeda

## Troubleshooting

### Popup tidak muncul?
1. **Cek koneksi internet** - FIAM butuh internet untuk sync
2. **Force close aplikasi** dan buka lagi (bukan hanya minimize)
3. **Tunggu 5-10 detik** setelah buka aplikasi
4. **Cek campaign status** di Firebase Console (harus "Published")
5. **Cek trigger settings**: Pastikan trigger adalah "On app launch"
6. **Cek target**: Pastikan device masuk dalam target audience
7. **Cek tanggal**: Pastikan campaign masih dalam periode aktif

### Campaign sudah Published tapi tidak muncul?
1. **Gunakan Test Mode**: 
   - Di Firebase Console, klik campaign → Test on device
   - Masukkan Installation ID dari Logcat
2. **Cek Logcat** untuk error FIAM:
   ```
   Filter: "FIAM" atau "InAppMessaging"
   ```
3. **Reinstall aplikasi** jika perlu
4. **Cek dependency**: Pastikan `firebase-inappmessaging-display` sudah ada

### Campaign muncul terus padahal sudah set "Once per user"?
- Kemungkinan Firebase belum sync tracking
- Tunggu beberapa menit dan coba lagi
- Atau ubah campaign dan publish ulang

## Contoh Use Case

### 1. Promo/Diskon
```
Campaign: Promo Diskon 25%
Style: Modal
Title: "Promo Spesial Hari Ini!"
Message: "Dapatkan diskon 25% untuk semua produk kategori Makanan. Promo berlaku sampai 31 Desember 2025!"
Trigger: On app launch
Frequency: Once per user
```

### 2. Pengumuman Pemeliharaan
```
Campaign: Maintenance Notice
Style: Modal
Title: "Pemeliharaan Sistem"
Message: "Sistem akan mengalami pemeliharaan pada tanggal 15 November 2025 pukul 02.00 - 04.00 WIB. Mohon maaf atas ketidaknyamanannya."
Trigger: On app launch
Frequency: Once per user
Start: 14 Nov 2025, 18:00
End: 15 Nov 2025, 05:00
```

### 3. Fitur Baru
```
Campaign: New Feature Launch
Style: Modal with Image
Title: "Fitur Baru Tersedia!"
Message: "Sekarang Anda bisa mencetak struk transaksi langsung dari aplikasi. Coba fitur baru ini sekarang!"
Image: [upload gambar fitur]
Button: "Coba Sekarang" (action: dismiss)
Trigger: On app launch
Frequency: Unlimited (untuk seminggu pertama)
```

## FAQ (Frequently Asked Questions)

### Q: Apakah perlu koding tambahan untuk menampilkan popup?
**A:** Tidak. Firebase In-App Messaging bekerja otomatis. Cukup tambahkan dependency dan buat campaign di Firebase Console.

### Q: Bagaimana cara melihat apakah campaign sudah aktif?
**A:** Di Firebase Console → Messaging → In-App Messaging, status campaign akan terlihat:
- **Published** = Aktif
- **Draft** = Belum aktif
- **Stopped** = Dinonaktifkan

### Q: Mengapa popup tidak muncul di emulator?
**A:** Pastikan:
1. Emulator terkoneksi internet
2. Firebase sudah tersinkronisasi (tunggu 5-10 detik setelah launch)
3. Campaign sudah Published dan dalam periode aktif
4. Gunakan Test Mode untuk testing cepat

### Q: Bagaimana cara menampilkan lagi popup yang sudah pernah muncul?
**A:** Ada 3 cara:
1. **Buat campaign baru** (cara terbaik)
2. **Ubah Frequency** menjadi "Unlimited"
3. **Hapus data aplikasi** di Settings Android
4. **Gunakan device/emulator berbeda**

### Q: Apakah tracking berlaku per user atau per device?
**A:** Per Installation ID (per install aplikasi di device). Jika user uninstall dan install lagi, popup akan muncul lagi.

### Q: Bisakah menampilkan popup hanya untuk user tertentu?
**A:** Bisa! Saat setup Target, gunakan:
- **User properties**: Buat custom user properties di Firebase Analytics
- **User audiences**: Target berdasarkan perilaku user
- **Conditional properties**: Berdasarkan versi app, bahasa, dll

### Q: Bagaimana cara debug jika popup tidak muncul?
**A:** Langkah-langkah debugging:
1. Cek Logcat dengan filter "FIAM" atau "InAppMessaging"
2. Gunakan **Test Mode** di Firebase Console
3. Pastikan dependency `firebase-inappmessaging-display` sudah ada
4. Force close dan buka aplikasi lagi
5. Cek internet connection dan Firebase sync

## Tips Penggunaan

1. **Gunakan "Once per user" untuk announcement penting** - Agar tidak mengganggu user
2. **Pesan singkat dan jelas** - Maksimal 2-3 kalimat agar mudah dibaca
3. **Set tanggal berakhir** - Untuk promo atau pengumuman temporary
4. **Gunakan gambar menarik** - Untuk campaign promo/iklan (ukuran 1200x628 px)
5. **Test di device real** - Sebelum publish, gunakan Test Mode untuk memastikan tampilan OK
6. **Monitor analytics** - Cek di Firebase Console untuk melihat berapa banyak user yang melihat/klik
7. **Jangan terlalu banyak campaign aktif** - Maksimal 1-2 campaign aktif sekaligus
8. **Update berkala** - Stop campaign lama dan buat yang baru untuk konten fresh

---

**Dibuat untuk**: Aplikasi Kasir Pak Beni  
**Menggunakan**: Firebase In-App Messaging  
**Tanggal**: 6 November 2025

