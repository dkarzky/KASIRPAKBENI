package com.pakbeni4.kasirtuanmuda.utils

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.google.firebase.firestore.FirebaseFirestore
import com.pakbeni4.kasirtuanmuda.database.ProductModel

/**
 * Helper untuk migrasi dan test enkripsi/dekripsi data produk
 * Digunakan untuk memperbaiki field name mismatch antara Admin dan Kasir
 */
class ProductDataMigrationHelper(private val context: Context) {

    private val firestore = FirebaseFirestore.getInstance()
    private val cryptoManager = CryptoManager()
    private val TAG = "ProductMigration"

    /**
     * Test enkripsi data produk
     */
    fun testEncryptProductData(productName: String, stock: Int, price: Double): String {
        val originalData = "Product: $productName, Stock: $stock, Price: $price"

        Log.d(TAG, "========== TEST ENKRIPSI PRODUK ==========")
        Log.d(TAG, "Data Original: $originalData")

        // Enkripsi data
        val encryptedData = cryptoManager.encrypt(originalData)
        Log.d(TAG, "Data Terenkripsi: $encryptedData")

        // Dekripsi kembali
        val decryptedData = cryptoManager.decrypt(encryptedData)
        Log.d(TAG, "Data Terdekripsi: $decryptedData")

        // Verifikasi
        val isMatch = originalData == decryptedData
        Log.d(TAG, "Verifikasi Match: $isMatch")
        Log.d(TAG, "==========================================")

        Toast.makeText(
            context,
            "Enkripsi ${if (isMatch) "BERHASIL" else "GAGAL"}",
            Toast.LENGTH_LONG
        ).show()

        return encryptedData
    }

    /**
     * Test dekripsi data produk terenkripsi
     */
    fun testDecryptProductData(encryptedData: String): String {
        Log.d(TAG, "========== TEST DEKRIPSI PRODUK ==========")
        Log.d(TAG, "Data Terenkripsi: $encryptedData")

        val decryptedData = cryptoManager.decrypt(encryptedData)
        Log.d(TAG, "Data Terdekripsi: $decryptedData")
        Log.d(TAG, "==========================================")

        Toast.makeText(
            context,
            "Dekripsi berhasil: $decryptedData",
            Toast.LENGTH_LONG
        ).show()

        return decryptedData
    }

    /**
     * Migrasi data produk lama ke format baru (dual fields)
     * Menambahkan field 'stock' & 'price' dari 'jumlah' & 'harga'
     */
    fun migrateAllProductsToNewFormat(onComplete: (success: Int, failed: Int) -> Unit) {
        Log.d(TAG, "========== MULAI MIGRASI PRODUK ==========")

        firestore.collection("products").get()
            .addOnSuccessListener { snapshot ->
                var successCount = 0
                var failedCount = 0
                val totalDocs = snapshot.documents.size

                Log.d(TAG, "Total produk yang akan di-migrate: $totalDocs")

                if (totalDocs == 0) {
                    Log.d(TAG, "Tidak ada produk untuk di-migrate")
                    Toast.makeText(context, "Tidak ada produk untuk di-migrate", Toast.LENGTH_SHORT).show()
                    onComplete(0, 0)
                    return@addOnSuccessListener
                }

                snapshot.documents.forEachIndexed { index, doc ->
                    val docId = doc.id
                    val jumlah = doc.getLong("jumlah")?.toInt()
                    val harga = doc.getDouble("harga")
                    val namaProduk = doc.getString("namaProduk") ?: "Unknown"

                    Log.d(TAG, "[$index/$totalDocs] Migrating: $namaProduk")
                    Log.d(TAG, "  - jumlah: $jumlah -> stock: $jumlah")
                    Log.d(TAG, "  - harga: $harga -> price: $harga")

                    // Buat update map dengan dual fields
                    val updates = hashMapOf<String, Any>()

                    // Copy jumlah ke stock
                    if (jumlah != null) {
                        updates["stock"] = jumlah
                        Log.d(TAG, "  ✅ Added stock field: $jumlah")
                    } else {
                        // Jika tidak ada jumlah, set default 0
                        updates["stock"] = 0
                        Log.d(TAG, "  ⚠️ No jumlah field, setting stock: 0")
                    }

                    // Copy harga ke price
                    if (harga != null) {
                        updates["price"] = harga
                        Log.d(TAG, "  ✅ Added price field: $harga")
                    } else {
                        // Jika tidak ada harga, set default 0.0
                        updates["price"] = 0.0
                        Log.d(TAG, "  ⚠️ No harga field, setting price: 0.0")
                    }

                    // Tambahkan supplierId jika belum ada
                    if (!doc.contains("supplierId")) {
                        val penitipId = doc.getString("penitipId") ?: ""
                        updates["supplierId"] = penitipId
                        Log.d(TAG, "  ✅ Added supplierId: $penitipId")
                    }

                    // Update dokumen
                    doc.reference.update(updates)
                        .addOnSuccessListener {
                            successCount++
                            Log.d(TAG, "  ✅ Success migrating: $namaProduk ($successCount/$totalDocs)")

                            // Jika sudah semua
                            if (successCount + failedCount == totalDocs) {
                                Log.d(TAG, "========== MIGRASI SELESAI ==========")
                                Log.d(TAG, "Sukses: $successCount, Gagal: $failedCount")
                                onComplete(successCount, failedCount)

                                Toast.makeText(
                                    context,
                                    "Migrasi selesai!\nSukses: $successCount\nGagal: $failedCount",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                        .addOnFailureListener { e ->
                            failedCount++
                            Log.e(TAG, "  ❌ Failed migrating: $namaProduk - ${e.message}")

                            // Jika sudah semua
                            if (successCount + failedCount == totalDocs) {
                                Log.d(TAG, "========== MIGRASI SELESAI ==========")
                                Log.d(TAG, "Sukses: $successCount, Gagal: $failedCount")
                                onComplete(successCount, failedCount)

                                Toast.makeText(
                                    context,
                                    "Migrasi selesai!\nSukses: $successCount\nGagal: $failedCount",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error getting products: ${e.message}")
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                onComplete(0, 0)
            }
    }

    /**
     * Verifikasi data produk setelah migrasi
     */
    fun verifyProductData(onComplete: (total: Int, withStock: Int, withPrice: Int) -> Unit) {
        Log.d(TAG, "========== VERIFIKASI DATA PRODUK ==========")

        firestore.collection("products").get()
            .addOnSuccessListener { snapshot ->
                var totalProducts = 0
                var productsWithStock = 0
                var productsWithPrice = 0

                snapshot.documents.forEach { doc ->
                    totalProducts++
                    val namaProduk = doc.getString("namaProduk") ?: "Unknown"
                    val stock = doc.getLong("stock")
                    val price = doc.getDouble("price")
                    val jumlah = doc.getLong("jumlah")
                    val harga = doc.getDouble("harga")

                    Log.d(TAG, "Produk: $namaProduk")
                    Log.d(TAG, "  - jumlah: $jumlah, stock: $stock")
                    Log.d(TAG, "  - harga: $harga, price: $price")

                    if (stock != null && stock > 0) {
                        productsWithStock++
                        Log.d(TAG, "  ✅ Has stock field")
                    } else {
                        Log.d(TAG, "  ❌ Missing or zero stock field")
                    }

                    if (price != null && price > 0.0) {
                        productsWithPrice++
                        Log.d(TAG, "  ✅ Has price field")
                    } else {
                        Log.d(TAG, "  ❌ Missing or zero price field")
                    }
                }

                Log.d(TAG, "==========================================")
                Log.d(TAG, "Total produk: $totalProducts")
                Log.d(TAG, "Dengan stock > 0: $productsWithStock")
                Log.d(TAG, "Dengan price > 0: $productsWithPrice")

                onComplete(totalProducts, productsWithStock, productsWithPrice)

                Toast.makeText(
                    context,
                    "Total: $totalProducts\nDengan stock: $productsWithStock\nDengan price: $productsWithPrice",
                    Toast.LENGTH_LONG
                ).show()
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error verifying: ${e.message}")
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                onComplete(0, 0, 0)
            }
    }

    /**
     * Fix single product - untuk test manual
     */
    fun fixSingleProduct(productId: String, stock: Int, price: Double, onComplete: (success: Boolean) -> Unit) {
        Log.d(TAG, "========== FIX SINGLE PRODUCT ==========")
        Log.d(TAG, "Product ID: $productId")
        Log.d(TAG, "Setting stock: $stock, price: $price")

        val updates = hashMapOf<String, Any>(
            "stock" to stock,
            "price" to price,
            "jumlah" to stock,
            "harga" to price
        )

        firestore.collection("products").document(productId)
            .update(updates)
            .addOnSuccessListener {
                Log.d(TAG, "✅ Successfully fixed product: $productId")
                Toast.makeText(context, "Produk berhasil diperbaiki!", Toast.LENGTH_SHORT).show()
                onComplete(true)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "❌ Failed to fix product: ${e.message}")
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                onComplete(false)
            }
    }

    /**
     * Test load product sebagai ProductModel (seperti yang dibaca Kasir)
     */
    fun testLoadProductAsKasir(productId: String, onComplete: (product: ProductModel?) -> Unit) {
        Log.d(TAG, "========== TEST LOAD AS KASIR ==========")
        Log.d(TAG, "Product ID: $productId")

        firestore.collection("products").document(productId).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val product = doc.toObject(ProductModel::class.java)?.copy(id = doc.id)

                    Log.d(TAG, "Product loaded:")
                    Log.d(TAG, "  - ID: ${product?.id}")
                    Log.d(TAG, "  - Name: ${product?.namaProduk}")
                    Log.d(TAG, "  - Stock: ${product?.stock}")
                    Log.d(TAG, "  - Price: ${product?.price}")

                    if (product?.stock ?: 0 > 0 && product?.price ?: 0.0 > 0.0) {
                        Log.d(TAG, "✅ Product data VALID untuk Kasir")
                        Toast.makeText(
                            context,
                            "✅ ${product?.namaProduk}\nStock: ${product?.stock}\nPrice: ${product?.price}",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        Log.d(TAG, "❌ Product data INVALID untuk Kasir")
                        Toast.makeText(
                            context,
                            "❌ Data tidak valid!\nStock: ${product?.stock}\nPrice: ${product?.price}",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                    onComplete(product)
                } else {
                    Log.d(TAG, "❌ Product not found")
                    Toast.makeText(context, "Produk tidak ditemukan!", Toast.LENGTH_SHORT).show()
                    onComplete(null)
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "❌ Error loading: ${e.message}")
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                onComplete(null)
            }
    }
}

