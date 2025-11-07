package com.pakbeni4.kasirtuanmuda.database

import com.google.firebase.firestore.PropertyName

// Collection: users
data class UserModel(
    @get:PropertyName("uid") @set:PropertyName("uid") var uid: String = "",
    @get:PropertyName("email") @set:PropertyName("email") var email: String = "",
    @get:PropertyName("name") @set:PropertyName("name") var name: String = "",
    @get:PropertyName("role") @set:PropertyName("role") var role: String = ""
)

// Collection: products
data class ProductModel(
    val id: String = "", // Diisi manual dari doc.id, tidak perlu anotasi

    @get:PropertyName("namaProduk") @set:PropertyName("namaProduk")
    var namaProduk: String = "", // NAMA DISAMAKAN

    @get:PropertyName("price") @set:PropertyName("price")
    var price: Double = 0.0,

    @get:PropertyName("stock") @set:PropertyName("stock")
    var stock: Int = 0,

    @get:PropertyName("supplierId") @set:PropertyName("supplierId")
    var supplierId: String = ""
)

// Collection: transactions
data class TransactionModel(
    val id: String = "",
    @get:PropertyName("cashierId") @set:PropertyName("cashierId") var cashierId: String = "",
    @get:PropertyName("cashierName") @set:PropertyName("cashierName") var cashierName: String = "",
    @get:PropertyName("items") @set:PropertyName("items") var items: List<TransactionItem> = emptyList(),
    @get:PropertyName("totalAmount") @set:PropertyName("totalAmount") var totalAmount: Double = 0.0,
    @get:PropertyName("createdAt") @set:PropertyName("createdAt") var createdAt: Long = 0L
)

// Sub-collection item dalam transaksi
data class TransactionItem(
    @get:PropertyName("productId") @set:PropertyName("productId") var productId: String = "",
    @get:PropertyName("productName") @set:PropertyName("productName") var productName: String = "",
    @get:PropertyName("quantity") @set:PropertyName("quantity") var quantity: Int = 0,
    @get:PropertyName("price") @set:PropertyName("price") var price: Double = 0.0
)

// Firestore Collections Constants
object FirestoreCollections {
    const val USERS = "users"
    const val PRODUCTS = "products"
    const val TRANSACTIONS = "transactions"
}
