package com.pakbeni4.kasirtuanmuda

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query // <--- IMPORT QUERY
import com.pakbeni4.kasirtuanmuda.databinding.ActivityStokBinding
import com.pakbeni4.kasirtuanmuda.utils.SharedPrefsManager

class StokActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStokBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var sharedPrefsManager: SharedPrefsManager
    private val stokList = mutableListOf<Stok>()
    private lateinit var adapter: StokAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStokBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
        sharedPrefsManager = SharedPrefsManager(this)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Stok Barang"

        setupRecyclerView()
        loadStokData()
        setupFab()
    }

    private fun loadStokData() {
        val currentUser = auth.currentUser ?: return
        val userRole = getUserRole()

        // Menampilkan Toast untuk Debugging Peran
        Toast.makeText(this, "Role Anda: $userRole", Toast.LENGTH_LONG).show()

        // Membuat query berdasarkan peran pengguna (SERVER-SIDE FILTERING)
        val query: Query = when (userRole) {
            "admin", "kasir" -> {
                firestore.collection("products")
            }
            "penitip" -> {
                firestore.collection("products").whereEqualTo("penitipId", currentUser.uid)
            }
            else -> {
                firestore.collection("products").whereEqualTo("id", "__EMPTY__")
            }
        }

        query.addSnapshotListener { snapshot, e ->
            if (e != null) {
                return@addSnapshotListener
            }

            stokList.clear()
            snapshot?.documents?.forEach { doc ->
                val stok = doc.toObject(Stok::class.java)?.copy(id = doc.id) ?: return@forEach
                stokList.add(stok)
            }
            adapter.notifyDataSetChanged()
            binding.tvEmpty.visibility = if (stokList.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun setupFab() {
        val userRole = getUserRole()
        val fab = findViewById<FloatingActionButton>(R.id.fab_add_stok)
        if (userRole == "admin" || userRole == "penitip") {
            fab.visibility = View.VISIBLE
            fab.setOnClickListener { showAddStokDialog(userRole == "admin") }
        } else {
            fab.visibility = View.GONE
        }
    }

    private fun setupRecyclerView() {
        adapter = StokAdapter(stokList) { stok ->
            val userRole = getUserRole()
            if (userRole == "admin") {
                showManagementDialog(stok)
            } else if (userRole == "penitip" && stok.penitipId == auth.currentUser?.uid) {
                showManagementDialog(stok)
            }
        }
        binding.rvStok.layoutManager = LinearLayoutManager(this)
        binding.rvStok.adapter = adapter
    }

    private fun showAddStokDialog(isAdmin: Boolean) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_stok, null)
        val etNamaProduk = dialogView.findViewById<EditText>(R.id.et_nama_produk)
        val etHarga = dialogView.findViewById<EditText>(R.id.et_harga)
        val etJumlah = dialogView.findViewById<EditText>(R.id.et_jumlah)
        val spinnerJenis = dialogView.findViewById<Spinner>(R.id.spinner_jenis)
        val etPenitipId = dialogView.findViewById<EditText>(R.id.et_penitip_id)

        if (isAdmin) {
            val jenisOptions = arrayOf("PRIBADI", "TITIPAN")
            spinnerJenis.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, jenisOptions)
            spinnerJenis.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    etPenitipId.visibility = if (position == 1) View.VISIBLE else View.GONE
                }
                override fun onNothingSelected(parent: AdapterView<*>?) {}
            }
        } else { // Jika Penitip
            spinnerJenis.visibility = View.GONE
            etPenitipId.visibility = View.GONE
        }

        AlertDialog.Builder(this)
            .setTitle("Tambah Stok Baru")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val jenis = if (isAdmin) spinnerJenis.selectedItem.toString() else "TITIPAN"
                val penitipId = if (isAdmin) {
                    if (spinnerJenis.selectedItemPosition == 1) etPenitipId.text.toString().trim() else ""
                } else {
                    auth.currentUser?.uid ?: ""
                }

                val newStok = Stok(
                    id = firestore.collection("products").document().id,
                    namaProduk = etNamaProduk.text.toString().trim(),
                    harga = etHarga.text.toString().toDoubleOrNull() ?: 0.0,
                    jumlah = etJumlah.text.toString().toIntOrNull() ?: 0,
                    jenis = jenis,
                    penitipId = penitipId
                )
                saveNewStokToFirestore(newStok)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun saveNewStokToFirestore(stok: Stok) {
        if (stok.namaProduk.isEmpty() || stok.harga <= 0 || stok.jumlah < 0) {
            Toast.makeText(this, "Input tidak valid", Toast.LENGTH_SHORT).show()
            return
        }
        if (stok.jenis == "TITIPAN" && stok.penitipId.isEmpty()) {
            Toast.makeText(this, "ID Penitip tidak boleh kosong untuk barang titipan", Toast.LENGTH_SHORT).show()
            return
        }

        firestore.collection("products").document(stok.id)
            .set(stok)
            .addOnSuccessListener {
                Toast.makeText(this, "Stok baru berhasil ditambahkan", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show() }
    }

    private fun showManagementDialog(stok: Stok) {
        val options = arrayOf("Edit", "Hapus")
        AlertDialog.Builder(this)
            .setTitle("Kelola: ${stok.namaProduk}")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showEditDialog(stok)
                    1 -> showDeleteConfirmation(stok)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showEditDialog(stok: Stok) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_stok, null)
        val etNamaProduk = dialogView.findViewById<EditText>(R.id.etNamaProduk)
        val etJumlahStok = dialogView.findViewById<EditText>(R.id.etJumlahStok)

        etNamaProduk.setText(stok.namaProduk)
        etJumlahStok.setText(stok.jumlah.toString())

        AlertDialog.Builder(this)
            .setTitle("Edit Stok")
            .setView(dialogView)
            .setPositiveButton("Simpan") { _, _ ->
                val newName = etNamaProduk.text.toString().trim()
                val newStock = etJumlahStok.text.toString().toIntOrNull()
                if (newName.isNotEmpty() && newStock != null) {
                    updateStokInFirestore(stok.id, newName, newStock)
                } else {
                    Toast.makeText(this, "Input tidak valid", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun updateStokInFirestore(id: String, newName: String, newStock: Int) {
        firestore.collection("products").document(id)
            .update(mapOf("namaProduk" to newName, "jumlah" to newStock))
            .addOnSuccessListener { Toast.makeText(this, "Stok berhasil diupdate", Toast.LENGTH_SHORT).show() }
            .addOnFailureListener { e -> Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show() }
    }

    private fun showDeleteConfirmation(stok: Stok) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Produk")
            .setMessage("Anda yakin ingin menghapus ${stok.namaProduk}?")
            .setPositiveButton("Hapus") { _, _ -> deleteStokFromFirestore(stok.id) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteStokFromFirestore(id: String) {
        firestore.collection("products").document(id)
            .delete()
            .addOnSuccessListener { Toast.makeText(this, "Produk berhasil dihapus", Toast.LENGTH_SHORT).show() }
            .addOnFailureListener { e -> Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show() }
    }

    private fun getUserRole(): String {
        // ✅ BACA DATA TERENKRIPSI DENGAN DEKRIPSI OTOMATIS
        return sharedPrefsManager.getStringEncrypted(SharedPrefsManager.KEY_USER_ROLE, "penitip")
    }
}
