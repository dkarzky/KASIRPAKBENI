package com.pakbeni4.kasirtuanmuda

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pakbeni4.kasirtuanmuda.database.ProductModel

class StokKasirAdapter(
    private val productList: List<ProductModel>,
    private val onAddClick: (ProductModel) -> Unit
) : RecyclerView.Adapter<StokKasirAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_kasir_product, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val product = productList[position]
        holder.bind(product)
    }

    override fun getItemCount() = productList.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvNama: TextView = itemView.findViewById(R.id.tv_nama_produk)
        private val tvHarga: TextView = itemView.findViewById(R.id.tv_harga_produk)
        private val tvStok: TextView = itemView.findViewById(R.id.tv_stok_produk)
        private val btnAdd: Button = itemView.findViewById(R.id.btn_add_to_cart)

        fun bind(product: ProductModel) {
            tvNama.text = product.namaProduk // <-- PERBAIKAN DI SINI
            tvHarga.text = "Rp ${product.price}"

            if (product.stock > 0) {
                tvStok.text = "Stok: ${product.stock}"
                tvStok.setTextColor(Color.DKGRAY)
                btnAdd.isEnabled = true
                btnAdd.setOnClickListener {
                    onAddClick(product)
                }
            } else {
                tvStok.text = "Stok: HABIS"
                tvStok.setTextColor(Color.RED)
                btnAdd.isEnabled = false
            }
        }
    }
}
