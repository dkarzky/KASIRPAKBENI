package com.pakbeni4.kasirtuanmuda

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.pakbeni4.kasirtuanmuda.databinding.ActivityKelolaUserBinding
import android.view.View

class KelolaUserActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKelolaUserBinding
    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var userAdapter: UserAdapter
    private val userList = mutableListOf<User>()

    private val roles = arrayOf("kasir", "penitip")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKelolaUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        setupRecyclerView()
        readUsers()

        binding.fabAddUser.setOnClickListener {
            showAddUserDialog()
        }
    }

    private fun setupRecyclerView() {
        userAdapter = UserAdapter(userList, { user ->
            showEditUserDialog(user)
        }, { user ->
            deleteUser(user)
        })
        binding.recyclerViewUsers.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewUsers.adapter = userAdapter
    }

    // CREATE (Tambah Pengguna)
    private fun showAddUserDialog() {
        val builder = AlertDialog.Builder(this)
        val view = layoutInflater.inflate(R.layout.dialog_add_edit_user, null)
        builder.setView(view)

        val tvDialogTitle = view.findViewById<TextView>(R.id.tvDialogTitle)
        val etEmail = view.findViewById<EditText>(R.id.etEmail)
        val etPassword = view.findViewById<EditText>(R.id.etPassword)
        val passwordInputLayout = view.findViewById<TextInputLayout>(R.id.passwordInputLayout)
        val autoCompleteRole = view.findViewById<AutoCompleteTextView>(R.id.autoCompleteRole)

        tvDialogTitle.text = "Tambah Pengguna Baru"
        passwordInputLayout.visibility = View.VISIBLE

        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, roles)
        autoCompleteRole.setAdapter(adapter)

        builder.setPositiveButton("Tambah") { _, _ ->
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val role = autoCompleteRole.text.toString().trim()

            if (email.isNotEmpty() && password.isNotEmpty() && role.isNotEmpty()) {
                createUser(email, password, role)
            } else {
                Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Batal") { dialog, _ ->
            dialog.cancel()
        }
        builder.show()
    }

    private fun createUser(email: String, password: String, role: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    user?.let {
                        val userData = hashMapOf(
                            "email" to email,
                            "role" to role
                        )
                        firestore.collection("users")
                            .document(it.uid)
                            .set(userData)
                            .addOnSuccessListener {
                                Toast.makeText(this, "Pengguna berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(this, "Gagal menambah pengguna ke Firestore: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                    }
                } else {
                    Toast.makeText(this, "Gagal membuat pengguna: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    // READ (Baca Semua Pengguna)
    private fun readUsers() {
        firestore.collection("users")
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Toast.makeText(this, "Gagal membaca pengguna: ${e.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    val users = snapshots.documents.map { document ->
                        User(
                            uid = document.id,
                            email = document.getString("email") ?: "",
                            role = document.getString("role") ?: ""
                        )
                    }
                    userAdapter.updateUsers(users)
                }
            }
    }

    // UPDATE (Edit Pengguna)
    private fun showEditUserDialog(user: User) {
        val builder = AlertDialog.Builder(this)
        val view = layoutInflater.inflate(R.layout.dialog_add_edit_user, null)
        builder.setView(view)

        val tvDialogTitle = view.findViewById<TextView>(R.id.tvDialogTitle)
        val etEmail = view.findViewById<EditText>(R.id.etEmail)
        val passwordInputLayout = view.findViewById<TextInputLayout>(R.id.passwordInputLayout)
        val autoCompleteRole = view.findViewById<AutoCompleteTextView>(R.id.autoCompleteRole)

        tvDialogTitle.text = "Edit Pengguna"
        etEmail.setText(user.email)
        etEmail.isEnabled = false // Email tidak bisa diubah
        passwordInputLayout.visibility = View.GONE // Password tidak ditampilkan

        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, roles)
        autoCompleteRole.setAdapter(adapter)
        autoCompleteRole.setText(user.role, false)

        builder.setPositiveButton("Simpan") { _, _ ->
            val newRole = autoCompleteRole.text.toString().trim()
            if (newRole.isNotEmpty()) {
                updateUser(user.uid, newRole)
            } else {
                Toast.makeText(this, "Role tidak boleh kosong", Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton("Batal") { dialog, _ ->
            dialog.cancel()
        }
        builder.show()
    }

    // Logika ini hanya bisa memperbarui role
    private fun updateUser(uid: String, newRole: String) {
        firestore.collection("users").document(uid)
            .update("role", newRole)
            .addOnSuccessListener {
                Toast.makeText(this, "Role pengguna berhasil diperbarui!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Gagal memperbarui role: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // DELETE (Hapus Pengguna)
    private fun deleteUser(user: User) {
        firestore.collection("users").document(user.uid)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Pengguna berhasil dihapus!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Gagal menghapus pengguna: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
