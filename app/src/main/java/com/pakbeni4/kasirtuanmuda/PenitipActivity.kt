package com.pakbeni4.kasirtuanmuda

import android.os.Bundle
import android.view.ContextMenu
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.pakbeni4.kasirtuanmuda.database.FirestoreCollections
import com.pakbeni4.kasirtuanmuda.database.ProductModel
import com.pakbeni4.kasirtuanmuda.utils.AnnouncementManager

class PenitipActivity : AppCompatActivity() {

    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var announcementManager: AnnouncementManager

    private lateinit var etProductName: EditText
    private lateinit var etProductPrice: EditText
    private lateinit var etProductStock: EditText
    private lateinit var btnSaveProduct: Button
    private lateinit var listMyProducts: ListView

    private var myProducts = mutableListOf<ProductModel>()
    private lateinit var productAdapter: ArrayAdapter<String>
    private var selectedProduct: ProductModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_penitip)

        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()
        announcementManager = AnnouncementManager(this)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Kelola Produk Saya"

        initViews()
        setupListeners()
        loadMyProducts()

        // Tampilkan announcement setelah UI siap
        findViewById<View>(android.R.id.content).post {
            announcementManager.checkAndShowAnnouncement()
        }
    }

    // ... (Fungsi lainnya tetap sama)

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.penitip_options_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_more -> {
                showPopupMenu(findViewById(R.id.menu_more))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showPopupMenu(anchor: View) {
        val popup = PopupMenu(this, anchor)
        popup.menuInflater.inflate(R.menu.penitip_popup_menu, popup.menu)

        popup.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.popup_refresh -> {
                    loadMyProducts()
                    Toast.makeText(this, "Daftar diperbarui", Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.popup_clear_form -> {
                    clearForm()
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun initViews() {
        etProductName = findViewById(R.id.et_product_name)
        etProductPrice = findViewById(R.id.et_product_price)
        etProductStock = findViewById(R.id.et_product_stock)
        btnSaveProduct = findViewById(R.id.btn_save_product)
        listMyProducts = findViewById(R.id.list_my_products)

        productAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf<String>())
        listMyProducts.adapter = productAdapter
        registerForContextMenu(listMyProducts)
    }

    private fun setupListeners() {
        btnSaveProduct.setOnClickListener {
            saveOrUpdateProduct()
        }

        listMyProducts.setOnItemClickListener { _, _, position, _ ->
            selectedProduct = myProducts[position]
            populateFormForEdit()
        }
    }

    private fun loadMyProducts() {
        val userId = auth.currentUser?.uid ?: return

        firestore.collection(FirestoreCollections.PRODUCTS)
            .whereEqualTo("supplierId", userId)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Toast.makeText(this, "Error loading products: ${e.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                myProducts.clear()
                snapshots?.forEach { doc ->
                    val product = doc.toObject(ProductModel::class.java).copy(id = doc.id)
                    myProducts.add(product)
                }
                updateProductListView()
            }
    }

    private fun updateProductListView() {
        val productNames = myProducts.map { "${it.namaProduk} (Stok: ${it.stock}) - Rp ${it.price}" } // PERBAIKAN
        productAdapter.clear()
        productAdapter.addAll(productNames)
        productAdapter.notifyDataSetChanged()
    }

    private fun saveOrUpdateProduct() {
        val name = etProductName.text.toString().trim()
        val price = etProductPrice.text.toString().trim().toDoubleOrNull()
        val stock = etProductStock.text.toString().trim().toIntOrNull()
        val userId = auth.currentUser?.uid

        if (name.isEmpty() || price == null || stock == null || userId == null) {
            Toast.makeText(this, "Harap isi semua kolom dengan benar", Toast.LENGTH_SHORT).show()
            return
        }

        val product = ProductModel(
            id = selectedProduct?.id ?: firestore.collection(FirestoreCollections.PRODUCTS).document().id,
            namaProduk = name, // PERBAIKAN
            price = price,
            stock = stock,
            supplierId = userId
        )

        firestore.collection(FirestoreCollections.PRODUCTS).document(product.id)
            .set(product)
            .addOnSuccessListener {
                Toast.makeText(this, "Produk berhasil disimpan", Toast.LENGTH_SHORT).show()
                clearForm()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun populateFormForEdit() {
        selectedProduct?.let {
            etProductName.setText(it.namaProduk) // PERBAIKAN
            etProductPrice.setText(it.price.toString())
            etProductStock.setText(it.stock.toString())
            btnSaveProduct.text = "Update Produk"
        }
    }

    private fun clearForm() {
        etProductName.text.clear()
        etProductPrice.text.clear()
        etProductStock.text.clear()
        selectedProduct = null
        btnSaveProduct.text = "Simpan Produk"
    }

    override fun onCreateContextMenu(menu: ContextMenu, v: View, menuInfo: ContextMenu.ContextMenuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo)
        menuInflater.inflate(R.menu.product_context_menu, menu)
        menu.setHeaderTitle("Pilih Aksi")
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        val info = item.menuInfo as AdapterView.AdapterContextMenuInfo
        val productToDelete = myProducts[info.position]

        return when (item.itemId) {
            R.id.context_delete -> {
                deleteProduct(productToDelete)
                true
            }
            else -> super.onContextItemSelected(item)
        }
    }

    private fun deleteProduct(product: ProductModel) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Produk")
            .setMessage("Apakah Anda yakin ingin menghapus '${product.namaProduk}'?") // PERBAIKAN
            .setPositiveButton("Hapus") { _, _ ->
                firestore.collection(FirestoreCollections.PRODUCTS).document(product.id)
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(this, "Produk berhasil dihapus", Toast.LENGTH_SHORT).show()
                        clearForm() // Clear form in case it was populated
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
