package com.pakbeni4.kasirtuanmuda

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.pakbeni4.kasirtuanmuda.databinding.ActivityLoginBinding
import com.pakbeni4.kasirtuanmuda.utils.SharedPrefsManager

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var sharedPrefsManager: SharedPrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()
        sharedPrefsManager = SharedPrefsManager(this)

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
                    user?.let { checkUserRole(it.uid, email) } // Langsung cek role jika user ada
                } else {
                    Toast.makeText(this, "Login gagal: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun checkUserRole(uid: String, email: String) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val role = document.getString("role") ?: ""

                    // ✅ SIMPAN DATA USER DENGAN ENKRIPSI
                    sharedPrefsManager.saveStringEncrypted(SharedPrefsManager.KEY_USER_ROLE, role)
                    sharedPrefsManager.saveStringEncrypted(SharedPrefsManager.KEY_USER_EMAIL, email)
                    sharedPrefsManager.saveStringEncrypted(SharedPrefsManager.KEY_USER_UID, uid)
                    sharedPrefsManager.saveBoolean(SharedPrefsManager.KEY_IS_LOGGED_IN, true)

                    // Arahkan ke activity yang sesuai
                    when (role) {
                        "admin" -> startActivity(Intent(this, AdminActivity::class.java))
                        "kasir" -> startActivity(Intent(this, KasirActivity::class.java))
                        "penitip" -> startActivity(Intent(this, StokActivity::class.java)) // Penitip langsung ke StokActivity
                        else -> Toast.makeText(this, "Role tidak dikenali: $role", Toast.LENGTH_SHORT).show()
                    }
                    finish() // Tutup LoginActivity setelah berhasil
                } else {
                    Toast.makeText(this, "Data user tidak ditemukan di Firestore", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Gagal mengambil data role: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}