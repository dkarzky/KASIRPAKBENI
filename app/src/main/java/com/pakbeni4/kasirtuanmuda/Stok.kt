package com.pakbeni4.kasirtuanmuda

import com.google.firebase.firestore.PropertyName

data class Stok(
    // Properti 'id' tidak perlugfhgfhgf anotasi karena kita mengisinya secara manual dari doc.id
    val id: String = "",

    @get:PropertyName("namaProduk") @set:PropertyName("namaProduk")
    var namaProduk: String = "",

    @get:PropertyName("jumlah") @set:PropertyName("jumlah")
    var jumlah: Int = 0,

    @get:PropertyName("harga") @set:PropertyName("harga")
    var harga: Double = 0.0,

    @get:PropertyName("minimalStok") @set:PropertyName("minimalStok")
    var minimalStok: Int = 5,

    @get:PropertyName("jenis") @set:PropertyName("jenis")
    var jenis: String = "",

    @get:PropertyName("penitipId") @set:PropertyName("penitipId")
    var penitipId: String = ""
)
