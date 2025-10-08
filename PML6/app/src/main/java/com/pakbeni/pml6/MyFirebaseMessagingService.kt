package com.pakbeni.pml6

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.pakbeni.pml6.MainActivity // Import MainActivity dari package yang sama

class MyFirebaseMessagingService: FirebaseMessagingService() {
    val TAG = "FCMService"
    val TOPIC = "PML_FCM"
    val RC_INTENT = 100
    var promoId = ""
    var promo = ""
    var promoUntil = ""
    var msgTitle = ""
    var msgBody = ""

    /**
     * Dipanggil ketika token device baru di-generate.
     * Token ini harus dikirim ke server aplikasi Anda (jika ada) untuk penargetan pesan spesifik.
     */
    override fun onNewToken(token: String) {
        Log.d(TAG, "token baru = $token")
        // Di sini Anda biasanya mengirim token ke server backend Anda
    }

    /**
     * Dipanggil ketika pesan FCM diterima saat aplikasi berada di latar depan (foreground)
     * atau ketika pesan data murni diterima di latar belakang (background).
     */
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Log.d("msg","Data Message = ${message.data}")

        // Siapkan Intent untuk membuka MainActivity ketika notifikasi diklik
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)

        // Ambil isi notifikasi (title dan body)
        msgTitle = message.notification?.title ?: "Notifikasi Baru"
        msgBody = message.notification?.body ?: "Anda memiliki pesan baru."

        // Jika pesan memiliki Custom Data Payload
        if (message.data.isNotEmpty()) {
            Log.d("msg","Notification & Data = $message")

            // Ambil data kustom
            promoId = message.data["promoId"] ?: ""
            promo = message.data["promo"] ?: ""
            promoUntil = message.data["promoUntil"] ?: ""

            // Masukkan semua data (custom dan notifikasi) ke Intent
            intent.putExtra("promoId", promoId)
            intent.putExtra("promo", promo)
            intent.putExtra("promoUntil", promoUntil)
            intent.putExtra("title", msgTitle)
            intent.putExtra("body", msgBody)
        }

        // Tampilkan notifikasi
        sendNotification (msgTitle, msgBody, intent)
    }

    /**
     * Fungsi untuk membuat dan menampilkan notifikasi ke HP pengguna.
     */
    private fun sendNotification (title: String, messageBody: String, intent: Intent) {
        // Buat PendingIntent untuk menangani klik notifikasi
        val pendingIntent = PendingIntent.getActivity(this, RC_INTENT, intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE)

        // Siapkan suara notifikasi default
        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        val audioAttributes = AudioAttributes.Builder().setUsage(
            AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as
                NotificationManager

        // Buat Notification Channel untuk Android Oreo (API 26) ke atas
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                TOPIC, TOPIC, NotificationManager.IMPORTANCE_HIGH)
            channel.description = TOPIC
            channel.setSound(defaultSoundUri, audioAttributes)
            notificationManager.createNotificationChannel(channel)
        }

        // Bangun notifikasi
        val notificationBuilder = NotificationCompat.Builder(this, TOPIC)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setLargeIcon(BitmapFactory.decodeResource(
                resources, android.R.drawable.ic_dialog_info))
            .setContentTitle(title)
            .setContentText(messageBody)
            .setSound(defaultSoundUri)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true) // Notifikasi hilang setelah diklik

        // Tampilkan notifikasi
        notificationManager.notify(RC_INTENT, notificationBuilder.build())
    }
}