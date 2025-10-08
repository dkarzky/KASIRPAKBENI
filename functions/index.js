const functions = require("firebase-functions");
const admin = require("firebase-admin");

admin.initializeApp();

exports.updateUserFromAdmin = functions.https.onCall(async (data, context) => {
  // Verifikasi bahwa pengguna adalah admin
  if (!context.auth || !context.auth.token.admin) {
    throw new functions.https.HttpsError(
        "permission-denied",
        "Fungsi ini hanya dapat dipanggil oleh admin.",
    );
  }

  // Ambil data dari aplikasi
  const uid = data.uid;
  const email = data.email;
  const password = data.password;
  const role = data.role;

  if (!uid || !email || !role) {
    throw new functions.https.HttpsError(
        "invalid-argument",
        "Data pengguna tidak lengkap.",
    );
  }

  const authUpdates = {};
  authUpdates.email = email;
  if (password && password.length > 0) {
    if (password.length < 6) {
      throw new functions.https.HttpsError(
          "invalid-argument",
          "Kata sandi minimal 6 karakter.",
      );
    }
    authUpdates.password = password;
  }

  try {
    // Perbarui data di Firebase Authentication
    await admin.auth().updateUser(uid, authUpdates);

    // Perbarui data di Firestore
    const userRef = admin.firestore().collection("users").doc(uid);
    await userRef.update({email, role});

    return {success: true, message: "Pengguna berhasil diperbarui."};
  } catch (error) {
    console.error("Error updating user:", error);
    throw new functions.https.HttpsError(
        "internal",
        `Gagal memperbarui pengguna: ${error.message}`,
    );
  }
});