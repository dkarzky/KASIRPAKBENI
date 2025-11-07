package com.pakbeni4.kasirtuanmuda

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.pakbeni4.kasirtuanmuda.database.FirestoreCollections
import com.pakbeni4.kasirtuanmuda.database.ProductModel
import com.pakbeni4.kasirtuanmuda.database.TransactionItem
import com.pakbeni4.kasirtuanmuda.database.TransactionModel
import com.pakbeni4.kasirtuanmuda.utils.AnnouncementManager

class KasirActivity : AppCompatActivity() {

    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var announcementManager: AnnouncementManager

    private var currentUserName: String = ""

    private lateinit var rvProdukKasir: RecyclerView
    private lateinit var listOrderItems: ListView
    private lateinit var tvTotalHarga: TextView
    private lateinit var btnCompleteOrder: Button

    private var allProducts = mutableListOf<ProductModel>()
    private lateinit var stokKasirAdapter: StokKasirAdapter

    private var currentOrder = mutableListOf<TransactionItem>()
    private lateinit var orderAdapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kasir)

        firestore = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()
        announcementManager = AnnouncementManager(this)

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        initViews()
        loadCurrentUserName()
        setupRecyclerView()
        loadProducts()

        btnCompleteOrder.setOnClickListener {
            completeOrder()
        }

        // Tampilkan announcement setelah UI siap
        findViewById<View>(android.R.id.content).post {
            announcementManager.checkAndShowAnnouncement()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.kasir_options_menu, menu)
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
        popup.menuInflater.inflate(R.menu.kasir_popup_menu, popup.menu)

        popup.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.popup_view_transactions -> {
                    startActivity(Intent(this, TransactionActivity::class.java))
                    true
                }
                R.id.popup_clear_order -> {
                    clearOrder()
                    Toast.makeText(this, "Pesanan dibersihkan", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    // ... (Sisa kode lainnya tetap sama)

    private fun initViews() {
        rvProdukKasir = findViewById(R.id.rv_produk_kasir)
        listOrderItems = findViewById(R.id.list_order_items)
        tvTotalHarga = findViewById(R.id.tv_total_harga)
        btnCompleteOrder = findViewById(R.id.btn_complete_order)

        orderAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf<String>())
        listOrderItems.adapter = orderAdapter
    }

    private fun setupRecyclerView() {
        stokKasirAdapter = StokKasirAdapter(allProducts) { product ->
            addProductToOrder(product)
        }
        rvProdukKasir.layoutManager = LinearLayoutManager(this)
        rvProdukKasir.adapter = stokKasirAdapter
    }

    private fun loadProducts() {
        firestore.collection(FirestoreCollections.PRODUCTS)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.e("KasirActivity", "Error loading products", e)
                    Toast.makeText(this, "Error loading products: ${e.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                allProducts.clear()
                var loadedCount = 0
                var stockCount = 0

                snapshots?.forEach { doc ->
                    val product = doc.toObject(ProductModel::class.java).copy(id = doc.id)
                    allProducts.add(product)
                    loadedCount++
                    if (product.stock > 0) stockCount++
                    Log.d("KasirActivity", "Product: ${product.namaProduk}, Stock: ${product.stock}, Price: ${product.price}, ID: ${product.id}")
                }

                stokKasirAdapter.notifyDataSetChanged()
                Log.d("KasirActivity", "Loaded $loadedCount products, $stockCount with stock > 0")

                if (allProducts.isEmpty()) {
                    Toast.makeText(this, "Tidak ada produk tersedia", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun addProductToOrder(product: ProductModel) {
        // Validasi stok
        if (product.stock <= 0) {
            Toast.makeText(this, "Stok ${product.namaProduk} habis!", Toast.LENGTH_SHORT).show()
            return
        }

        val existingItem = currentOrder.find { it.productId == product.id }

        if (existingItem != null) {
            // Cek apakah quantity tidak melebihi stok
            if (existingItem.quantity >= product.stock) {
                Toast.makeText(this, "Stok ${product.namaProduk} tidak cukup! (Tersedia: ${product.stock})", Toast.LENGTH_SHORT).show()
                return
            }
            existingItem.quantity++
        } else {
            val newItem = TransactionItem(
                productId = product.id,
                productName = product.namaProduk,
                price = product.price,
                quantity = 1
            )
            currentOrder.add(newItem)
        }

        Toast.makeText(this, "${product.namaProduk} ditambahkan", Toast.LENGTH_SHORT).show()
        updateOrderUI()
    }

    private fun updateOrderUI() {
        val orderStrings = currentOrder.map { "${it.productName} x${it.quantity}" }
        orderAdapter.clear()
        orderAdapter.addAll(orderStrings)
        orderAdapter.notifyDataSetChanged()

        val total = currentOrder.sumOf { it.price * it.quantity }
        tvTotalHarga.text = "Total: Rp $total"
    }

    private fun completeOrder() {
        if (currentOrder.isEmpty()) {
            Toast.makeText(this, "Keranjang masih kosong", Toast.LENGTH_SHORT).show()
            return
        }

        val transaction = TransactionModel(
            id = firestore.collection(FirestoreCollections.TRANSACTIONS).document().id,
            cashierId = auth.currentUser?.uid ?: "",
            cashierName = currentUserName,
            items = currentOrder,
            totalAmount = currentOrder.sumOf { it.price * it.quantity },
            createdAt = System.currentTimeMillis()
        )

        firestore.collection(FirestoreCollections.TRANSACTIONS).document(transaction.id)
            .set(transaction)
            .addOnSuccessListener {
                Toast.makeText(this, "Transaksi berhasil disimpan", Toast.LENGTH_SHORT).show()
                currentOrder.forEach { item ->
                    val productRef = firestore.collection(FirestoreCollections.PRODUCTS).document(item.productId)
                    firestore.runTransaction { transaction ->
                        val snapshot = transaction.get(productRef)
                        val newStock = snapshot.getLong("stock")!! - item.quantity
                        transaction.update(productRef, "stock", newStock)
                    }
                }
                clearOrder()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun clearOrder() {
        currentOrder.clear()
        updateOrderUI()
    }

    private fun loadCurrentUserName() {
        val userId = auth.currentUser?.uid ?: return
        firestore.collection(FirestoreCollections.USERS)
            .document(userId)
            .get()
            .addOnSuccessListener { document ->
                currentUserName = document.getString("name") ?: auth.currentUser?.email ?: "Unknown"
            }
            .addOnFailureListener { e ->
                currentUserName = auth.currentUser?.email ?: "Unknown"
                Log.e("KasirActivity", "Error loading user name: ${e.message}")
            }
    }
}
