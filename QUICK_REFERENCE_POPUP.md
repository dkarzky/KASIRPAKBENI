# ⚡ Quick Reference - Firebase In-App Messaging

## 🎯 3 Langkah Setup Cepat

### 1️⃣ Sync & Build
```bash
File → Sync Project with Gradle Files
Klik ▶️ Run
```

### 2️⃣ Dapatkan Installation ID
```bash
Logcat → Filter: FIAM_DEBUG
Copy Installation ID yang muncul
```

### 3️⃣ Buat Campaign di Firebase
```bash
Firebase Console → Messaging → In-App Messaging → New campaign
Trigger: On app launch
Frequency: Once per user
Test → Publish
```

---

## 📋 Cheat Sheet Firebase Console

### A. Style (Tampilan)
| Field | Value | Keterangan |
|-------|-------|------------|
| Message style | **Modal** | Popup di tengah layar |
| Title | `"Promo Hari Ini!"` | Judul popup |
| Body | `"Diskon 20%..."` | Isi pesan (max 2-3 kalimat) |
| Button | `"OK"` atau `"Tutup"` | Text tombol |
| Action | **Dismiss message** | Tutup popup saat klik |

### B. Target (Siapa)
| Field | Value |
|-------|-------|
| App | Android app Anda |
| Users | **All users** |

### C. Scheduling (Kapan)
| Field | Value | Keterangan |
|-------|-------|------------|
| Start | **Now** | Atau pilih tanggal |
| End | Pilih tanggal | Atau "No end date" |
| Trigger | **On app launch** ⭐ | **PENTING!** |
| Frequency | **Once per user** | Popup hanya muncul 1x |

---

## 🔍 Logcat Filters

```bash
# Installation ID untuk testing
FIAM_DEBUG

# Debug Firebase In-App Messaging
FIAM

# Debug semua Firebase
FirebaseApp

# Error In-App Messaging
InAppMessaging
```

---

## 🎨 Template Popup

### Promo
```
Title: 🎉 Promo Spesial!
Body: Diskon 20% untuk pembelian di atas Rp 100.000
Button: Tutup
```

### Maintenance
```
Title: ⚠️ Pemeliharaan Sistem
Body: Maintenance 15 Nov pukul 02.00-04.00 WIB
Button: OK
```

### Fitur Baru
```
Title: ✨ Fitur Baru!
Body: Coba fitur cetak struk sekarang
Button: OK, Mengerti
```

---

## 🐛 Quick Fix

| Masalah | Solusi |
|---------|--------|
| Popup tidak muncul | Force close app → Buka lagi |
| Campaign Published tapi tidak muncul | Gunakan Test Mode dulu |
| Popup muncul terus | Ubah Frequency → Once per user |
| Tidak ada Installation ID | Cek Logcat filter: FIAM_DEBUG |
| Error saat build | Sync Gradle → Clean Project |

---

## ✅ Checklist Sebelum Publish

- [ ] Test dengan Test on Device menggunakan Installation ID
- [ ] Popup muncul dengan benar di test device
- [ ] Pesan singkat dan jelas (max 2-3 kalimat)
- [ ] Trigger = "On app launch"
- [ ] Frequency sesuai kebutuhan (Once/Unlimited)
- [ ] Tanggal mulai dan berakhir sudah benar
- [ ] Target audience sudah benar

---

## 📱 Testing Flow

```
1. Build & Run aplikasi
   ↓
2. Copy Installation ID dari Logcat
   ↓
3. Buat campaign di Firebase Console
   ↓
4. Klik "Test on Device"
   ↓
5. Paste Installation ID
   ↓
6. Force close aplikasi
   ↓
7. Buka aplikasi lagi
   ↓
8. ✅ Popup muncul!
   ↓
9. Jika OK → Publish
```

---

## 🎯 Best Practices

| Do ✅ | Don't ❌ |
|-------|----------|
| Test sebelum publish | Publish tanpa test |
| Pesan singkat (2-3 kalimat) | Pesan panjang/bertele-tele |
| Once per user untuk announcement | Unlimited untuk semua campaign |
| Set end date untuk promo | Campaign tanpa end date |
| Gunakan emoji secukupnya | Terlalu banyak emoji 🎉🎊✨🌟⭐💫 |
| Max 1-2 campaign aktif | Banyak campaign aktif bersamaan |

---

## 🔗 Quick Links

- Firebase Console: https://console.firebase.google.com/
- Dokumentasi Lengkap: `PANDUAN_ANNOUNCEMENT.md`
- Panduan Setup: `CARA_MUDAH_SETUP_POPUP.md`
- Template Campaign: `firebase_in_app_messaging_template.json`

---

## 💡 Pro Tips

1. 🧪 **Always test first** dengan Test on Device
2. 📊 **Monitor analytics** di Firebase Console
3. 🎨 **Use images** untuk promo (ukuran: 1200x628 px)
4. ⏰ **Schedule wisely** - jangan spam user
5. 🎯 **Target specific** user jika perlu
6. 📝 **Keep it short** - user suka pesan singkat
7. 🔄 **Update regularly** - stop campaign lama, buat yang baru

---

**Last Updated**: November 6, 2025

