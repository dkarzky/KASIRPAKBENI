package com.pakbeni4.kasirtuanmuda

import android.os.Bundle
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
                    return@addSnapshotListener
                }
                allProducts.clear()
                snapshots?.forEach { doc ->
                    allProducts.add(doc.toObject(ProductModel::class.java))
                }
                stokKasirAdapter.notifyDataSetChanged()
            }
    }

    private fun addProductToOrder(product: ProductModel) {
        val existingItem = currentOrder.find { it.productId == product.id }

        if (existingItem != null) {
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
}
