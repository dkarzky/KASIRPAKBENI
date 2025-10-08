package com.pakbeni4.kasirtuanmuda

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.pakbeni4.kasirtuanmuda.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        binding.loginBtn.setOnClickListener {
            val email = binding.emailInput.text.toString().trim()
            val password = binding.passwordInput.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email dan Password tidak boleh kosong", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            loginUser(email, password)
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun loginUser(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null) {
                        // MEMERIKSA APAKAH EMAIL SUDAH DIVERIFIKASI
                        if (user.isEmailVerified) {
                            val uid = user.uid
                            checkUserRole(uid)
                        } else {
                            Toast.makeText(this, "Login gagal: Email Anda belum diverifikasi.", Toast.LENGTH_LONG).show()
                            auth.signOut() // Logout pengguna agar tidak bisa masuk
                        }
                    } else {
                        Toast.makeText(this, "Login berhasil, tetapi user tidak ditemukan", Toast.LENGTH_LONG).show()
                    }
                } else {
                    Toast.makeText(this, "Login gagal: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun checkUserRole(uid: String) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val role = document.getString("role")
                    when (role) {
                        "admin" -> startActivity(Intent(this, AdminActivity::class.java))
                        "kasir" -> startActivity(Intent(this, KasirActivity::class.java))
                        "penitip" -> startActivity(Intent(this, PenitipActivity::class.java))
                        else -> Toast.makeText(this, "Role tidak dikenali: $role", Toast.LENGTH_SHORT).show()
                    }
                    finish()
                } else {
                    Toast.makeText(this, "Data user tidak ditemukan di Firestore", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Gagal mengambil data role: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}