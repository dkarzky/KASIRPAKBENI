# 📸 Panduan Visual - Setup Announcement di Firebase

## Langkah 1: Buka Firebase Console

```
🌐 Buka browser dan kunjungi:
https://console.firebase.google.com/
```

**Tampilan yang akan Anda lihat:**
```
┌─────────────────────────────────────────────────┐
│  Firebase Console                               │
│  ┌───────────────────────────────────────────┐  │
│  │  Your Projects                            │  │
│  │                                           │  │
│  │  📱 KASIRPAKBENI                         │  │
│  │     Android App                           │  │
│  │     [SELECT]                              │  │
│  └───────────────────────────────────────────┘  │
└─────────────────────────────────────────────────┘
```

---

## Langkah 2: Pilih Firestore Database

```
Sidebar kiri:
┌──────────────────────┐
│ 🏠 Project Overview  │
│ 👥 Authentication    │
│ 🗄️  Firestore Database│ ← KLIK INI
│ 💾 Storage           │
│ 📱 Cloud Messaging   │
└──────────────────────┘
```

---

## Langkah 3: Create Collection

**Jika baru pertama kali:**
```
┌─────────────────────────────────────────┐
│  Cloud Firestore                        │
│                                         │
│  [+ Start collection]  ← KLIK INI       │
│                                         │
└─────────────────────────────────────────┘
```

**Input Collection ID:**
```
┌─────────────────────────────────────────┐
│  Start a collection                     │
│                                         │
│  Collection ID:                         │
│  ┌───────────────────────────────────┐  │
│  │ announcements                     │  │ ← KETIK INI
│  └───────────────────────────────────┘  │
│                                         │
│  [Cancel]              [Next]           │
└─────────────────────────────────────────┘
```

---

## Langkah 4: Add First Document

**Klik "Add Document" atau "Next", lalu isi field:**

```
┌─────────────────────────────────────────────────────┐
│  Add a document                                     │
│                                                     │
│  Document ID: [Auto-ID] ✓                          │
│                                                     │
│  Field           Type       Value                   │
│  ────────────────────────────────────────────────  │
│  title           string     Selamat Datang!        │
│  message         string     Terima kasih telah...  │
│  isActive        boolean    ✓ true                 │
│  showOnce        boolean    ✓ true                 │
│  createdAt       timestamp  Nov 6, 2025 10:00 AM   │
│                                                     │
│  [+ Add field]                                      │
│                                                     │
│  [Cancel]                              [Save]       │
└─────────────────────────────────────────────────────┘
```

### Cara Mengisi Field:

#### 1️⃣ Field: **title**
```
┌────────────────────────────────┐
│ Field name: title              │
│ Type: [string ▼]               │
│ Value: Selamat Datang!         │
└────────────────────────────────┘
```

#### 2️⃣ Field: **message**
```
┌────────────────────────────────────────────────┐
│ Field name: message                            │
│ Type: [string ▼]                               │
│ Value: Terima kasih telah menggunakan         │
│        Aplikasi Kasir Pak Beni                 │
└────────────────────────────────────────────────┘
```

#### 3️⃣ Field: **isActive**
```
┌────────────────────────────────┐
│ Field name: isActive           │
│ Type: [boolean ▼]              │
│ Value: ☑ true                  │
└────────────────────────────────┘
```

#### 4️⃣ Field: **showOnce**
```
┌────────────────────────────────┐
│ Field name: showOnce           │
│ Type: [boolean ▼]              │
│ Value: ☑ true                  │
└────────────────────────────────┘
```

#### 5️⃣ Field: **createdAt**
```
┌────────────────────────────────┐
│ Field name: createdAt          │
│ Type: [timestamp ▼]            │
│ Value: Nov 6, 2025 10:00:00 AM │
│        (klik untuk pilih waktu) │
└────────────────────────────────┘
```

---

## Langkah 5: Hasil Akhir

**Tampilan di Firestore Database:**
```
📁 announcements
  └── 📄 abc123xyz (Document ID)
      ├── title: "Selamat Datang!"
      ├── message: "Terima kasih telah menggunakan..."
      ├── isActive: true
      ├── showOnce: true
      └── createdAt: November 6, 2025 at 10:00:00 AM UTC+7
```

---

## Langkah 6: Test di Aplikasi

1. **Build aplikasi:**
   ```
   Build > Clean Project
   Build > Rebuild Project
   ```

2. **Run aplikasi:**
   ```
   Run > Run 'app'
   ```

3. **Login sebagai Admin**

4. **Popup akan muncul:**
   ```
   ┌────────────────────────────────────┐
   │                                    │
   │          [🔔 ICON]                │
   │                                    │
   │      Selamat Datang!              │
   │                                    │
   │  Terima kasih telah menggunakan   │
   │  Aplikasi Kasir Pak Beni          │
   │                                    │
   │      ┌──────────────┐             │
   │      │    Tutup     │             │
   │      └──────────────┘             │
   │                                    │
   └────────────────────────────────────┘
   ```

---

## 🎯 Tips Menggunakan Firebase Console

### Menambah Announcement Baru:
```
announcements (collection)
└── [+ Add document] ← KLIK INI
```

### Edit Announcement:
```
announcements (collection)
└── 📄 abc123xyz ← KLIK document ini
    ├── title: "..." ← EDIT di sini
    └── [Update] ← Klik setelah edit
```

### Nonaktifkan Announcement:
```
announcements (collection)
└── 📄 abc123xyz ← KLIK document
    └── isActive: true ← Ubah jadi false
        [Update]
```

### Hapus Announcement:
```
announcements (collection)
└── 📄 abc123xyz ← KLIK document
    └── [⋮] Menu > Delete ← KLIK
```

---

## 📊 Contoh Data Multiple Announcements

**Firestore Structure:**
```
📁 announcements
  ├── 📄 doc001
  │   ├── title: "Flash Sale!"
  │   ├── message: "Diskon 50% hari ini!"
  │   ├── isActive: true
  │   ├── showOnce: false
  │   └── createdAt: Nov 6, 2025 11:00 AM
  │
  ├── 📄 doc002
  │   ├── title: "Fitur Baru"
  │   ├── message: "Coba fitur laporan baru!"
  │   ├── isActive: true
  │   ├── showOnce: true
  │   └── createdAt: Nov 5, 2025 10:00 AM
  │
  └── 📄 doc003
      ├── title: "Maintenance"
      ├── message: "Server maintenance besok"
      ├── isActive: false  ← TIDAK AKTIF
      ├── showOnce: true
      └── createdAt: Nov 4, 2025 09:00 AM
```

**Yang akan ditampilkan:**
- ✅ doc001 (terbaru, isActive = true)

---

## 🔧 Troubleshooting Visual

### ❌ Popup tidak muncul?

**Checklist:**
```
☐ Cek koneksi internet
☐ Cek isActive = true di Firebase
☐ Cek ada data di collection "announcements"
☐ Cek spelling collection name (harus "announcements")
☐ Restart aplikasi
```

**Firebase Console Check:**
```
announcements
└── ❌ EMPTY atau
└── ✅ Ada document dengan isActive: true
```

### ❌ Error di Logcat?

**Periksa:**
1. Firebase Firestore sudah enable
2. Internet connected
3. Google services sudah sync

---

## 📱 Preview Layout

**Dialog Announcement:**
```
        ┌──────────────────────────────┐
        │                              │
        │       ┌────────┐             │
        │       │  Icon  │             │
        │       └────────┘             │
        │                              │
        │    Selamat Datang!          │
        │    ─────────────────         │
        │                              │
        │  Terima kasih telah          │
        │  menggunakan Aplikasi        │
        │  Kasir Pak Beni              │
        │                              │
        │  ┌────────────────────────┐  │
        │  │       Tutup            │  │
        │  └────────────────────────┘  │
        │                              │
        └──────────────────────────────┘
```

---

**Selesai! Announcement Anda sudah siap digunakan! 🎉**

