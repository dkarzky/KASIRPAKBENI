package com.pakbeni4.kasirtuanmuda.utils

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.Window
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.google.firebase.firestore.FirebaseFirestore
import com.pakbeni4.kasirtuanmuda.R

/**
 * Helper class untuk menampilkan popup announcement dari Firebase Firestore
 */
class AnnouncementManager(private val context: Context) {

    private val firestore = FirebaseFirestore.getInstance()
    private val sharedPrefs = context.getSharedPreferences("announcement_prefs", Context.MODE_PRIVATE)

    /**
     * Mengecek dan menampilkan announcement jika ada
     */
    fun checkAndShowAnnouncement() {
        firestore.collection("announcements")
            .whereEqualTo("isActive", true)
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(1)
            .get()
            .addOnSuccessListener { documents ->
                if (!documents.isEmpty) {
                    val announcement = documents.documents[0]
                    val announcementId = announcement.id
                    val title = announcement.getString("title") ?: "Pengumuman"
                    val message = announcement.getString("message") ?: ""
                    val showOnce = announcement.getBoolean("showOnce") ?: false

                    // Cek apakah announcement ini sudah pernah ditampilkan
                    if (showOnce && hasShownAnnouncement(announcementId)) {
                        return@addOnSuccessListener
                    }

                    // Tampilkan dialog
                    if (message.isNotEmpty()) {
                        showAnnouncementDialog(title, message, announcementId, showOnce)
                    }
                }
            }
            .addOnFailureListener { exception ->
                // Silently fail - tidak perlu menampilkan error ke user
                exception.printStackTrace()
            }
    }

    /**
     * Menampilkan dialog announcement
     */
    private fun showAnnouncementDialog(title: String, message: String, announcementId: String, showOnce: Boolean) {
        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val view = LayoutInflater.from(context).inflate(R.layout.dialog_announcement, null)
        dialog.setContentView(view)

        // Set title dan message
        val tvTitle = view.findViewById<TextView>(R.id.tvAnnouncementTitle)
        val tvMessage = view.findViewById<TextView>(R.id.tvAnnouncementMessage)
        val btnClose = view.findViewById<Button>(R.id.btnCloseAnnouncement)

        tvTitle.text = title
        tvMessage.text = message

        btnClose.setOnClickListener {
            if (showOnce) {
                markAnnouncementAsShown(announcementId)
            }
            dialog.dismiss()
        }

        dialog.setOnDismissListener {
            if (showOnce) {
                markAnnouncementAsShown(announcementId)
            }
        }

        dialog.show()
    }

    /**
     * Cek apakah announcement sudah pernah ditampilkan
     */
    private fun hasShownAnnouncement(announcementId: String): Boolean {
        return sharedPrefs.getBoolean("shown_$announcementId", false)
    }

    /**
     * Tandai announcement sebagai sudah ditampilkan
     */
    private fun markAnnouncementAsShown(announcementId: String) {
        sharedPrefs.edit().putBoolean("shown_$announcementId", true).apply()
    }

    /**
     * Reset semua announcement yang sudah ditampilkan (untuk testing)
     */
    fun resetShownAnnouncements() {
        sharedPrefs.edit().clear().apply()
    }
}

