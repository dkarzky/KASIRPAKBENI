package com.pakbeni.pml6

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.Firebase
import com.google.firebase.messaging.messaging
import com.pakbeni.pml6.databinding.ActivityMainBinding

class MainActivity: AppCompatActivity() {

    // Inisialisasi View Binding
    lateinit var b: ActivityMainBinding

    val TOPIC = "PML_FCM"
    val TAG = "MainActivity"
    var bundle: Bundle? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Inisialisasi View Binding
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        // PERBAIKAN: Mengganti findViewById(b.main.id) dengan b.root
        ViewCompat.setOnApplyWindowInsetsListener(b.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    override fun onResume() {
        super.onResume()

        // 1. Buat Notification Channel (untuk Android O ke atas)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(
                NotificationChannel (TOPIC, TOPIC,
                    NotificationManager.IMPORTANCE_HIGH)
            )
        }

        // 2. Minta Izin Notifikasi (untuk Android Tiramisu/API 33 ke atas)
        askNotificationPermission()

        // 3. Berlangganan ke Topik FCM
        Firebase.messaging.subscribeToTopic (TOPIC)
            .addOnCompleteListener { task ->
                var msg = "Berhasil subscribe ke topik: $TOPIC"
                if (!task.isSuccessful) msg = "Tidak berhasil subscribe"
                Log.d(TAG, msg)
                Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
            }

        // 4. Ambil Token Device
        Firebase.messaging.token.addOnCompleteListener{
            if (!it.isSuccessful) return@addOnCompleteListener
            val token = it.result
            Log.d(TOPIC, "Token = $token")

            // Tampilkan token di EditText
            b.edToken.setText(token)

            // FITUR BARU: Tambahkan listener untuk menyalin token saat diklik
            b.edToken.setOnClickListener {
                if (b.edToken.text.isNotEmpty()) {
                    copyToClipboard(b.edToken.text.toString(), "FCM_Token")
                }
            }
        }

        // 5. Cek dan Tampilkan Data dari Pesan FCM
        try {
            // Ambil data dari Intent (jika dibuka dari notifikasi)
            bundle = intent.extras!!
        }catch (e: Exception) {
            Log.e(TAG,"${e.message}")
        }

        if(bundle!=null) {
            val keys = bundle!!.keySet()
            for(key in keys)
                Log.d(TAG, "$key: ${bundle!!.getString(key)}")

            // Tampilkan data Custom Payload (promoId, promo, promoUntil)
            b.edPromoId.setText(bundle!!.getString("promoId"))
            b.edPromo.setText(bundle!!.getString("promo"))
            b.edPromoUntil.setText(bundle!!.getString("promoUntil"))

            // Tampilkan data Notification (title, body)
            try {
                b.edTitle.setText(bundle!!.getString("title"))
                b.edBody.setText(bundle!!.getString("body"))
            }catch (e: Exception) {
                Log.e(TAG,"${e.message}")
            }
        }
    }

    // Fungsi tambahan untuk Copy to Clipboard
    private fun copyToClipboard(text: String, label: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, "Token FCM berhasil disalin!", Toast.LENGTH_SHORT).show()
    }


    // Fungsi untuk meminta Izin Notifikasi
    private fun askNotificationPermission() {
        // Hanya diperlukan untuk API Level > 33 (TIRAMISU)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED)
            { requestPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS) }
        }
    }

    // Launcher untuk hasil permintaan Izin
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(this, "Izin notifikasi diberikan",
                Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "FCM tidak dapat berjalan tanpa izin notifikasi",
                Toast.LENGTH_LONG).show() }
    }
}