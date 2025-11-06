const functions = require("firebase-functions");
const admin = require("firebase-admin");

admin.initializeApp();

// 🔐 Fungsi callable: Update user oleh admin (tetap dipertahankan)
exports.updateUserFromAdmin = functions.https.onCall(async (data, context) => {
  // Verifikasi bahwa pengguna adalah admin
  if (!context.auth || !context.auth.token.admin) {
    throw new functions.https.HttpsError(
      "permission-denied",
      "Fungsi ini hanya dapat dipanggil oleh admin."
    );
  }

  const { uid, email, password, role } = data;

  if (!uid || !email || !role) {
    throw new functions.https.HttpsError(
      "invalid-argument",
      "Data pengguna tidak lengkap."
    );
  }

  const authUpdates = { email };
  if (password && password.length > 0) {
    if (password.length < 6) {
      throw new functions.https.HttpsError(
        "invalid-argument",
        "Kata sandi minimal 6 karakter."
      );
    }
    authUpdates.password = password;
  }

  try {
    await admin.auth().updateUser(uid, authUpdates);
    await admin.firestore().collection("users").doc(uid).update({ email, role });
    return { success: true, message: "Pengguna berhasil diperbarui." };
  } catch (error) {
    console.error("Error updating user:", error);
    throw new functions.https.HttpsError(
      "internal",
      `Gagal memperbarui pengguna: ${error.message}`
    );
  }
});

// 🔔 ✅ FUNGSI BARU: Notifikasi otomatis saat stok menipis
exports.checkStockLow = functions.firestore
  .document('stok/{stokId}')
  .onUpdate(async (change, context) => {
    const before = change.before.data();
    const after = change.after.data();

    // Gunakan minimalStok dari dokumen, atau default ke 5
    const threshold = after.minimalStok ?? 5;

    // Cek apakah stok baru saja turun di bawah batas
    if (after.jumlah < threshold && before.jumlah >= threshold) {
      let tokens = [];

      if (after.jenis === 'warung') {
        // Kirim ke semua admin & kasir
        const usersSnapshot = await admin.firestore()
          .collection('users')
          .where('role', 'in', ['admin', 'kasir'])
          .get();

        usersSnapshot.forEach(doc => {
          const token = doc.data().fcmToken;
          if (token) tokens.push(token);
        });
      } else if (after.jenis === 'penitip' && after.penitipId) {
        // Kirim hanya ke penitip pemilik
        const penitipDoc = await admin.firestore()
          .collection('users')
          .doc(after.penitipId)
          .get();

        const token = penitipDoc.data()?.fcmToken;
        if (token) tokens.push(token);
      }

      // Kirim notifikasi jika ada token
      if (tokens.length > 0) {
        const message = {
          notification: {
            title: "⚠️ Stok Menipis!",
            body: `Stok ${after.nama} tinggal ${after.jumlah}. Segera restock!`
          },
          data: {
            screen: "stok",
            stokId: context.params.stokId
          }
        };

        try {
          const response = await admin.messaging().sendMulticast({
            tokens,
            ...message
          });
          console.log(`✅ Notifikasi terkirim ke ${response.successCount} perangkat.`);
        } catch (error) {
          console.error("❌ Gagal mengirim notifikasi:", error);
        }
      }
    }
  });