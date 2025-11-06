# Cara Cepat Membuat Announcement/Iklan

## Step 1: Buka Firebase Console
1. Buka: https://console.firebase.google.com/
2. Pilih project: **KASIRPAKBENI**
3. Klik **Firestore Database**

## Step 2: Buat Collection "announcements"
1. Klik **Start collection** (jika baru pertama kali)
2. Nama collection: `announcements`

## Step 3: Tambah Document Baru
Klik **Add document**, lalu isi:

### Field-field yang dibutuhkan:

| Field Name | Type | Nilai Contoh | Keterangan |
|------------|------|--------------|------------|
| `title` | string | "Promo Spesial!" | Judul popup |
| `message` | string | "Diskon 20% hari ini!" | Isi pesan |
| `isActive` | boolean | `true` | true = tampilkan, false = sembunyikan |
| `showOnce` | boolean | `true` | true = tampil 1x saja, false = tampil terus |
| `createdAt` | timestamp | [pilih waktu sekarang] | Untuk sorting |

## Step 4: Save dan Test
1. Klik **Save**
2. Buka aplikasi
3. Login sebagai admin
4. Popup akan muncul otomatis! 🎉

## Cara Edit Announcement
1. Klik document di Firebase Console
2. Edit field yang ingin diubah
3. Klik **Update**

## Cara Nonaktifkan Announcement
1. Klik document
2. Ubah `isActive` jadi `false`
3. Klik **Update**

## Screenshot Contoh

```
Collection: announcements
├── Document: abc123
    ├── title: "Selamat Datang!"
    ├── message: "Terima kasih telah menggunakan aplikasi Kasir Pak Beni"
    ├── isActive: true
    ├── showOnce: true
    └── createdAt: November 6, 2025 at 10:00:00 AM UTC+7
```

---
**Selesai!** Announcement Anda akan muncul saat user masuk ke aplikasi.

