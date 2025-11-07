package com.pakbeni4.kasirtuanmuda

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.installations.FirebaseInstallations
import com.google.firebase.inappmessaging.FirebaseInAppMessaging
import com.pakbeni4.kasirtuanmuda.databinding.ActivityAdminBinding
import com.pakbeni4.kasirtuanmuda.utils.SharedPrefsManager
import com.pakbeni4.kasirtuanmuda.utils.AnnouncementManager

class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var sharedPrefsManager: SharedPrefsManager
    private lateinit var announcementManager: AnnouncementManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        sharedPrefsManager = SharedPrefsManager(this)
        announcementManager = AnnouncementManager(this)

        // ✅ Aktifkan Firebase In-App Messaging
        FirebaseInAppMessaging.getInstance().isAutomaticDataCollectionEnabled = true

        // ✅ Log Installation ID untuk testing di Firebase Console
        FirebaseInstallations.getInstance().id.addOnSuccessListener { installationId ->
            Log.d("FIAM_DEBUG", "Firebase Installation ID: $installationId")
            Log.d("FIAM_DEBUG", "Gunakan ID ini untuk Test on Device di Firebase Console")
        }

        setupToolbar()
        setupNavigationDrawer()
        setupBottomNavigation()
        updateNavHeader()
        setupClickListeners()

        // Tampilkan announcement setelah UI siap (Firestore based - fallback)
        binding.root.post {
            announcementManager.checkAndShowAnnouncement()
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Dashboard Admin"
    }

    private fun setupNavigationDrawer() {
        val toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        binding.navView.setNavigationItemSelectedListener { menuItem ->
            handleNavigationItemSelected(menuItem)
        }
    }

    private fun handleNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_dashboard -> binding.drawerLayout.closeDrawer(GravityCompat.START)
            R.id.nav_kelola_user -> startActivity(Intent(this, KelolaUserActivity::class.java))
            R.id.nav_stok -> startActivity(Intent(this, StokActivity::class.java))
            R.id.nav_laporan_transaksi -> startActivity(Intent(this, TransactionActivity::class.java))
            R.id.nav_logout -> showLogoutDialog()
        }
        binding.drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> Toast.makeText(this, "Dashboard", Toast.LENGTH_SHORT).show()
                R.id.nav_users -> startActivity(Intent(this, KelolaUserActivity::class.java))
                R.id.nav_products -> startActivity(Intent(this, StokActivity::class.java))
                R.id.nav_reports -> startActivity(Intent(this, TransactionActivity::class.java))
            }
            true
        }
    }

    private fun setupClickListeners() {
        binding.btnManageUsers.setOnClickListener {
            startActivity(Intent(this, KelolaUserActivity::class.java))
        }
        binding.btnViewStock.setOnClickListener {
            startActivity(Intent(this, StokActivity::class.java))
        }
        binding.btnTransactionReports.setOnClickListener {
            startActivity(Intent(this, TransactionActivity::class.java))
        }

        // Tombol Test & Migration (untuk debugging)
        findViewById<View>(R.id.btn_product_test)?.setOnClickListener {
            startActivity(Intent(this, ProductTestActivity::class.java))
        }
    }

    private fun updateNavHeader() {
        val headerView = binding.navView.getHeaderView(0)
        val tvWelcomeText: TextView = headerView.findViewById(R.id.tvWelcomeText)
        val user = auth.currentUser
        if (user != null) {
            tvWelcomeText.text = "Selamat Datang, Admin"
        }
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Logout")
            .setMessage("Apakah Anda yakin ingin keluar?")
            .setPositiveButton("Ya") { _, _ -> performLogout() }
            .setNegativeButton("Tidak", null)
            .show()
    }


    private fun performLogout() {
        // ✅ CLEAR encrypted data dari SharedPreferences
        sharedPrefsManager.clearAll()

        // ✅ Logout dari Firebase
        auth.signOut()

        Toast.makeText(this, "Berhasil logout", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.options_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_settings -> {
                Toast.makeText(this, "Pengaturan", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.menu_help -> {
                Toast.makeText(this, "Bantuan", Toast.LENGTH_SHORT).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}
