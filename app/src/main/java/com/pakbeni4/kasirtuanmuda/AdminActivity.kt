package com.pakbeni4.kasirtuanmuda

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import com.google.firebase.auth.FirebaseAuth
import com.pakbeni4.kasirtuanmuda.databinding.ActivityAdminBinding
import com.pakbeni4.kasirtuanmuda.databinding.NavHeaderBinding

class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // Setup Toolbar dan Sidebar
        setSupportActionBar(binding.toolbar)
        val toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        // Perbarui teks di header sidebar
        updateNavHeader()

        // Listener untuk item-item di sidebar
        binding.navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_dashboard -> {
                    supportActionBar?.title = "Dashboard Utama"
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }
                R.id.nav_kelola_user -> {
                    startActivity(Intent(this, KelolaUserActivity::class.java))
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                    true
                }
                R.id.nav_laporan_transaksi -> {
                    supportActionBar?.title = "Laporan Transaksi"
                    Toast.makeText(this, "Laporan Transaksi dipilih", Toast.LENGTH_SHORT).show()
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                    // TODO: Pindah ke Activity Laporan Transaksi
                    true
                }
                R.id.nav_logout -> {
                    auth.signOut()
                    Toast.makeText(this, "Berhasil logout", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    // Fungsi untuk memperbarui teks di header sidebar
    private fun updateNavHeader() {
        val headerView = binding.navView.getHeaderView(0)
        val tvWelcomeText: TextView = headerView.findViewById(R.id.tvWelcomeText)
        val user = auth.currentUser

        if (user != null) {
            val welcomeMessage = "Selamat Datang, Admin" // Anda bisa ambil nama dari Firestore jika ada
            tvWelcomeText.text = welcomeMessage
        }
    }

    // Logika untuk menutup sidebar saat tombol back ditekan
    override fun onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            super.onBackPressed()
        }
    }
}