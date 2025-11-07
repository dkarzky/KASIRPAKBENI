package com.pakbeni4.kasirtuanmuda

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.pakbeni4.kasirtuanmuda.utils.ProductDataMigrationHelper

/**
 * Activity untuk test enkripsi/dekripsi dan migrasi data produk
 * Digunakan untuk debugging masalah stock produk
 */
class ProductTestActivity : AppCompatActivity() {

    private lateinit var migrationHelper: ProductDataMigrationHelper
    private lateinit var firestore: FirebaseFirestore

    private lateinit var tvLog: TextView
    private lateinit var scrollView: ScrollView
    private lateinit var progressBar: ProgressBar

    private lateinit var etProductName: EditText
    private lateinit var etStock: EditText
    private lateinit var etPrice: EditText
    private lateinit var etEncryptedData: EditText

    private lateinit var btnTestEncrypt: Button
    private lateinit var btnTestDecrypt: Button
    private lateinit var btnMigrateAll: Button
    private lateinit var btnVerifyData: Button
    private lateinit var btnClearLog: Button
    private lateinit var btnListProducts: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_test)

        migrationHelper = ProductDataMigrationHelper(this)
        firestore = FirebaseFirestore.getInstance()

        initViews()
        setupClickListeners()

        appendLog("=== Product Test & Migration Tool ===")
        appendLog("Gunakan tool ini untuk:")
        appendLog("1. Test enkripsi/dekripsi data produk")
        appendLog("2. Migrasi produk lama ke format baru")
        appendLog("3. Verifikasi data produk")
        appendLog("=====================================\n")
    }

    private fun initViews() {
        tvLog = findViewById(R.id.tv_log)
        scrollView = findViewById(R.id.scroll_view)
        progressBar = findViewById(R.id.progress_bar)

        etProductName = findViewById(R.id.et_product_name)
        etStock = findViewById(R.id.et_stock)
        etPrice = findViewById(R.id.et_price)
        etEncryptedData = findViewById(R.id.et_encrypted_data)

        btnTestEncrypt = findViewById(R.id.btn_test_encrypt)
        btnTestDecrypt = findViewById(R.id.btn_test_decrypt)
        btnMigrateAll = findViewById(R.id.btn_migrate_all)
        btnVerifyData = findViewById(R.id.btn_verify_data)
        btnClearLog = findViewById(R.id.btn_clear_log)
        btnListProducts = findViewById(R.id.btn_list_products)

        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.title = "Product Test & Migration"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    private fun setupClickListeners() {
        btnTestEncrypt.setOnClickListener {
            testEncryption()
        }

        btnTestDecrypt.setOnClickListener {
            testDecryption()
        }

        btnMigrateAll.setOnClickListener {
            migrateAllProducts()
        }

        btnVerifyData.setOnClickListener {
            verifyProductData()
        }

        btnClearLog.setOnClickListener {
            tvLog.text = ""
            appendLog("Log cleared.\n")
        }

        btnListProducts.setOnClickListener {
            listAllProducts()
        }
    }

    private fun testEncryption() {
        val name = etProductName.text.toString()
        val stock = etStock.text.toString().toIntOrNull() ?: 0
        val price = etPrice.text.toString().toDoubleOrNull() ?: 0.0

        if (name.isEmpty()) {
            appendLog("❌ Error: Nama produk tidak boleh kosong\n")
            return
        }

        appendLog("🔐 Testing Enkripsi...")
        appendLog("Input:")
        appendLog("  Nama: $name")
        appendLog("  Stock: $stock")
        appendLog("  Price: Rp ${"%,.0f".format(price)}")

        val encrypted = migrationHelper.testEncryptProductData(name, stock, price)

        etEncryptedData.setText(encrypted)
        appendLog("✅ Enkripsi berhasil!")
        appendLog("Data terenkripsi: $encrypted\n")

        scrollToBottom()
    }

    private fun testDecryption() {
        val encrypted = etEncryptedData.text.toString()

        if (encrypted.isEmpty()) {
            appendLog("❌ Error: Data terenkripsi tidak boleh kosong\n")
            return
        }

        appendLog("🔓 Testing Dekripsi...")
        appendLog("Data terenkripsi: $encrypted")

        val decrypted = migrationHelper.testDecryptProductData(encrypted)

        appendLog("✅ Dekripsi berhasil!")
        appendLog("Data terdekripsi: $decrypted\n")

        scrollToBottom()
    }

    private fun migrateAllProducts() {
        appendLog("🔄 Memulai migrasi semua produk...")
        appendLog("Menambahkan field 'stock' & 'price' ke semua produk...")
        showProgress(true)

        migrationHelper.migrateAllProductsToNewFormat { success, failed ->
            showProgress(false)

            appendLog("✅ Migrasi selesai!")
            appendLog("  Sukses: $success produk")
            appendLog("  Gagal: $failed produk")

            if (success > 0) {
                appendLog("\n💡 Silakan test di halaman Kasir!")
                appendLog("   Produk seharusnya muncul dengan benar.\n")
            }

            scrollToBottom()
        }
    }

    private fun verifyProductData() {
        appendLog("🔍 Memverifikasi data produk...")
        showProgress(true)

        migrationHelper.verifyProductData { total, withStock, withPrice ->
            showProgress(false)

            appendLog("📊 Hasil Verifikasi:")
            appendLog("  Total produk: $total")
            appendLog("  Dengan stock > 0: $withStock")
            appendLog("  Dengan price > 0: $withPrice")

            if (withStock == total && withPrice == total) {
                appendLog("✅ Semua produk sudah benar!")
            } else {
                appendLog("⚠️ Ada ${total - withStock} produk tanpa stock")
                appendLog("⚠️ Ada ${total - withPrice} produk tanpa price")
                appendLog("💡 Jalankan 'Migrate All Products' untuk fix\n")
            }

            scrollToBottom()
        }
    }

    private fun listAllProducts() {
        appendLog("📋 Mengambil daftar produk dari Firestore...")
        showProgress(true)

        firestore.collection("products").get()
            .addOnSuccessListener { snapshot ->
                showProgress(false)

                appendLog("📦 Total produk: ${snapshot.documents.size}\n")

                snapshot.documents.forEachIndexed { index, doc ->
                    val namaProduk = doc.getString("namaProduk") ?: "Unknown"
                    val jumlah = doc.getLong("jumlah")
                    val stock = doc.getLong("stock")
                    val harga = doc.getDouble("harga")
                    val price = doc.getDouble("price")
                    val id = doc.id

                    appendLog("${index + 1}. $namaProduk (ID: ${id.take(8)})")
                    appendLog("   jumlah: $jumlah → stock: $stock")
                    appendLog("   harga: $harga → price: $price")

                    // Status check
                    val hasStock = stock != null && stock > 0
                    val hasPrice = price != null && price > 0.0

                    if (hasStock && hasPrice) {
                        appendLog("   ✅ OK untuk Kasir")
                    } else {
                        appendLog("   ❌ PERLU MIGRASI")
                    }
                    appendLog("")
                }

                scrollToBottom()
            }
            .addOnFailureListener { e ->
                showProgress(false)
                appendLog("❌ Error: ${e.message}\n")
                scrollToBottom()
            }
    }

    private fun appendLog(message: String) {
        tvLog.append("$message\n")
    }

    private fun scrollToBottom() {
        scrollView.post {
            scrollView.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun showProgress(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}

