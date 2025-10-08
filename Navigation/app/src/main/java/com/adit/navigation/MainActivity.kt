package com.adit.navigation

import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentTransaction
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity(), BottomNavigationView.OnNavigationItemSelectedListener {



    lateinit var fragProdi: FragmentProdi
    lateinit var fragMahasiswa: FragmentMahasiswa
    lateinit var ft: FragmentTransaction

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val bottomNav = findViewById<BottomNavigationView>(R.id.bnv1)
        bottomNav.setOnNavigationItemSelectedListener(this)

        // Inisialisasi fragment
        fragProdi = FragmentProdi()
        fragMahasiswa = FragmentMahasiswa()
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.itemProdi -> {
                ft = supportFragmentManager.beginTransaction()
                ft.replace(R.id.fragmentLayout, fragProdi).commit()
                findViewById<View>(R.id.fragmentLayout).apply {
                    setBackgroundColor(Color.argb(245, 255, 255, 225))
                    visibility = View.VISIBLE
                }
                return true
            }
            R.id.itemMhs -> {
                ft = supportFragmentManager.beginTransaction()
                ft.replace(R.id.fragmentLayout, fragMahasiswa).commit()
                findViewById<View>(R.id.fragmentLayout).apply {
                    setBackgroundColor(Color.argb(245, 255, 255, 225))
                    visibility = View.VISIBLE
                }
                return true
            }
            R.id.itemAbout -> {
                findViewById<View>(R.id.fragmentLayout).visibility = View.GONE
                return true
            }
        }
        return false
    }
}
