# 🎯 Quick Reference - Announcement System

## 📌 Firebase Setup (Copy-Paste Ready)

### Collection Name:
```
announcements
```

### Document Fields:
```
Field: title       | Type: string    | Example: "Promo Hari Ini!"
Field: message     | Type: string    | Example: "Diskon 20%..."
Field: isActive    | Type: boolean   | Example: true
Field: showOnce    | Type: boolean   | Example: true
Field: createdAt   | Type: timestamp | Example: [now]
```

---

## 🔥 Firebase Console URL
```
https://console.firebase.google.com/
```

---

## 💻 Code Reference

### Menampilkan Announcement di Activity Lain:

```kotlin
class YourActivity : AppCompatActivity() {
    private lateinit var announcementManager: AnnouncementManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // ... setup binding ...
        
        announcementManager = AnnouncementManager(this)
        
        // Tampilkan announcement
        binding.root.post {
            announcementManager.checkAndShowAnnouncement()
        }
    }
}
```

---

## 📝 Contoh Data Firebase

### Promo:
```json
{
  "title": "Flash Sale!",
  "message": "Diskon 50% untuk semua produk kategori Minuman!",
  "isActive": true,
  "showOnce": false,
  "createdAt": "2025-11-06T10:00:00Z"
}
```

### Pengumuman:
```json
{
  "title": "Fitur Baru!",
  "message": "Sekarang sudah ada fitur laporan transaksi. Coba sekarang!",
  "isActive": true,
  "showOnce": true,
  "createdAt": "2025-11-06T10:00:00Z"
}
```

### Maintenance:
```json
{
  "title": "Pemeliharaan Sistem",
  "message": "Server maintenance pada 15 Nov 2025 jam 02.00-04.00 WIB",
  "isActive": false,
  "showOnce": true,
  "createdAt": "2025-11-06T10:00:00Z"
}
```

---

## ⚡ Commands

### Sync Gradle:
```bash
.\gradlew build --refresh-dependencies
```

### Clean Build:
```bash
.\gradlew clean
.\gradlew build
```

---

## 🎨 Customization Files

### Layout Dialog:
```
app/src/main/res/layout/dialog_announcement.xml
```

### Manager Class:
```
app/src/main/java/com/pakbeni4/kasirtuanmuda/utils/AnnouncementManager.kt
```

---

## 🔍 Troubleshooting Commands

### Check Logcat:
```bash
adb logcat | grep "Announcement"
```

### Clear App Data:
```bash
adb shell pm clear com.pakbeni4.kasirtuanmuda
```

---

## 📊 Field Explanations

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| `title` | string | ✅ Yes | Judul popup (max 50 char) |
| `message` | string | ✅ Yes | Isi pesan (max 200 char) |
| `isActive` | boolean | ✅ Yes | true = aktif, false = nonaktif |
| `showOnce` | boolean | ✅ Yes | true = 1x tampil, false = selalu |
| `createdAt` | timestamp | ✅ Yes | Untuk sorting (terbaru muncul) |

---

## ✅ Testing Checklist

- [ ] Firestore collection "announcements" sudah dibuat
- [ ] Document dengan isActive=true sudah ada
- [ ] Gradle sync berhasil
- [ ] Build berhasil tanpa error
- [ ] Aplikasi bisa login
- [ ] Popup muncul saat masuk AdminActivity
- [ ] Tombol "Tutup" berfungsi
- [ ] showOnce=true tidak muncul lagi setelah ditutup

---

## 🎁 Bonus Tips

### Reset Announcement History (untuk testing):
```kotlin
announcementManager.resetShownAnnouncements()
```

### Nonaktifkan Semua Announcement:
- Set semua `isActive` jadi `false` di Firebase

### Tampilkan di Semua Activity:
- Copy-paste code snippet di setiap Activity yang diinginkan

---

## 📞 Files Created

1. ✅ `AnnouncementManager.kt` - Logic handler
2. ✅ `dialog_announcement.xml` - UI layout
3. ✅ `AdminActivity.kt` - Updated dengan announcement
4. ✅ `PANDUAN_ANNOUNCEMENT.md` - Full guide
5. ✅ `CARA_CEPAT_ANNOUNCEMENT.md` - Quick guide
6. ✅ `PANDUAN_VISUAL_FIREBASE.md` - Visual guide
7. ✅ `RINGKASAN_ANNOUNCEMENT.md` - Summary
8. ✅ `firebase_announcement_template.json` - Templates

---

**Last Updated**: 6 November 2025  
**Version**: 1.0  
**Status**: ✅ READY TO USE

