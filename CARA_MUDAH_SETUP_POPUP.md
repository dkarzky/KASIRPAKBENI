# 🚀 Cara Mudah Setup Popup Announcement

## ⚠️ BINGUNG CARI MENU IN-APP MESSAGING?

**BACA INI DULU:** `PANDUAN_VISUAL_FIAM.md`

Panduan lengkap dengan visual cara menemukan menu Firebase In-App Messaging di Firebase Console.

**Ringkasan Cepat:**
```
Firebase Console → Menu Kiri "Engage" → "Messaging" → Tab "In-App Messaging"
```

---

## 📱 LANGKAH CEPAT (5 MENIT!)

### ✅ Step 1: Sync & Build
1. Buka Android Studio
2. Klik **File** → **Sync Project with Gradle Files**
3. Tunggu sampai selesai (lihat progress bar di bawah)
4. Klik **Run** (ikon ▶️ hijau) atau tekan **Shift+F10**

### ✅ Step 2: Dapatkan Installation ID
1. Setelah aplikasi running, buka **Logcat** di Android Studio (Alt+6)
2. Di kolom filter, ketik: `FIAM_DEBUG`
3. Cari log yang seperti ini:
   ```
   D/FIAM_DEBUG: Firebase Installation ID: cXYz123ABC456def789GHI...
   ```
4. **COPY Installation ID** tersebut (blok text lalu Ctrl+C)

### ✅ Step 3: Buka Firebase Console
1. Buka browser, ke: https://console.firebase.google.com/
2. Login dengan akun Google Anda
3. Pilih project: **KASIRPAKBENI**

### ✅ Step 4: Buat Popup Campaign

**🔍 BINGUNG CARI MENU?** Lihat detail lengkap di `PANDUAN_VISUAL_FIAM.md`

1. Di menu kiri, cari section **"Engage"**
2. Klik **"Messaging"** (ikon amplop ☁️)
3. Klik tab **"In-App Messaging"** (tab kedua)
4. Klik tombol **"New campaign"** (warna biru)
5. Pilih **"In-App Messaging"**

### ✅ Step 5: Atur Tampilan Popup

**A. Style (Tampilan)**
- **Message style**: Pilih **Modal** (popup di tengah layar)
- **Title**: Ketik judul, contoh: `"Promo Hari Ini!"`
- **Body**: Ketik pesan, contoh: `"Diskon 20% untuk semua produk!"`
- **Image**: (Opsional) Upload gambar jika punya
- **Primary button text**: Ketik: `"OK"`
- **Primary button action**: Pilih **Dismiss message**
- Klik **Next**

**B. Target (Siapa yang lihat)**
- **Select your app**: Pilih aplikasi Android Anda
- **Target**: Pilih **All users**
- Klik **Next**

**C. Scheduling (Kapan muncul)**
- **Start date**: Pilih **Now** (atau pilih tanggal)
- **End date**: Pilih tanggal akhir atau **No end date**
- **Events**: Pilih **On app launch** ✅ (ini penting!)
- **Limit**: Pilih **Once per user** (popup hanya muncul sekali per user)
- Klik **Next**

**D. Conversion Events (Optional)**
- Skip saja, klik **Next**

**E. Additional Options**
- **Name**: Ketik nama campaign, contoh: `"Promo Nov 2025"`
- Klik **Review**

### ✅ Step 6: Test Popup Anda

**PENTING! Jangan langsung Publish, test dulu!**

1. Di halaman Review, jangan klik **Publish** dulu
2. Klik **Test on Device** di pojok kanan atas
3. Paste **Installation ID** yang Anda copy tadi
4. Klik **Test**
5. **Tutup aplikasi** di device/emulator (force close)
6. **Buka aplikasi lagi**
7. **TADA!** Popup akan muncul! 🎉

### ✅ Step 7: Publish ke Semua User

Jika test berhasil:
1. Kembali ke halaman campaign
2. Klik **Publish** untuk mengaktifkan ke semua user
3. Selesai! Popup akan muncul otomatis untuk semua user yang buka aplikasi

---

## 🎨 Contoh Popup yang Bisa Dibuat

### 1. Promo Diskon
```
Title: 🎉 Promo Spesial!
Body: Dapatkan diskon 20% untuk pembelian di atas Rp 100.000. 
      Promo berlaku sampai akhir bulan!
Button: Tutup
```

### 2. Pengumuman Penting
```
Title: ⚠️ Pemeliharaan Sistem
Body: Sistem akan maintenance tanggal 15 Nov pukul 02.00-04.00 WIB. 
      Mohon maaf atas ketidaknyamanannya.
Button: OK
```

### 3. Info Fitur Baru
```
Title: ✨ Fitur Baru!
Body: Sekarang Anda bisa cetak struk langsung dari aplikasi. 
      Coba fitur baru ini sekarang!
Button: OK, Mengerti
```

---

## ❓ Troubleshooting

### Popup tidak muncul?
- ✅ Pastikan internet aktif
- ✅ Force close aplikasi, lalu buka lagi
- ✅ Tunggu 5-10 detik setelah buka aplikasi
- ✅ Cek campaign status: harus **Published** atau di **Test Mode**
- ✅ Gunakan **Test on Device** dengan Installation ID

### Campaign sudah Published tapi tidak muncul?
- ✅ Cek trigger: harus **On app launch**
- ✅ Cek target: harus **All users**
- ✅ Cek tanggal: campaign harus dalam periode aktif
- ✅ Coba gunakan Test Mode dulu

### Popup muncul terus-terusan?
- ✅ Ubah **Limit** menjadi **Once per user**
- ✅ Atau ubah jadi **Unlimited** jika memang mau muncul terus

---

## 📝 Tips Penting

1. **Test dulu sebelum Publish** - Gunakan Test on Device
2. **Pesan singkat dan jelas** - Maksimal 2-3 kalimat
3. **Gunakan emoji** - Agar lebih menarik (tapi jangan berlebihan)
4. **Set tanggal berakhir** - Untuk promo temporary
5. **Once per user** - Agar user tidak terganggu
6. **Gunakan gambar** - Jika punya promo visual (ukuran: 1200x628 px)

---

## 🎯 Kapan Menggunakan Popup?

✅ **GUNAKAN untuk:**
- Promo/diskon penting
- Pengumuman maintenance
- Info fitur baru
- Peringatan penting

❌ **JANGAN gunakan untuk:**
- Pesan sehari-hari
- Info yang tidak penting
- Terlalu banyak campaign sekaligus (max 1-2 aktif)

---

**Selamat! Anda sudah bisa membuat popup announcement! 🎉**

Jika ada masalah, cek **PANDUAN_ANNOUNCEMENT.md** untuk detail lengkap.

