// StokAdapter.kt
package com.pakbeni4.kasirtuanmuda

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class StokAdapter(
    private val stokList: List<Stok>,
    private val onItemClick: (Stok) -> Unit // <--- CALLBACK DITAMBAHKAN
) : RecyclerView.Adapter<StokAdapter.StokViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StokViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_stok, parent, false)
        return StokViewHolder(view)
    }

    override fun onBindViewHolder(holder: StokViewHolder, position: Int) {
        holder.bind(stokList[position])
    }

    override fun getItemCount() = stokList.size

    inner class StokViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvNamaBarang = itemView.findViewById<TextView>(R.id.tvNamaBarang)
        private val tvJumlah = itemView.findViewById<TextView>(R.id.tvJumlah)
        private val tvJenis = itemView.findViewById<TextView>(R.id.tvJenis)
        private val tvMinimal = itemView.findViewById<TextView>(R.id.tvMinimal)
        private val tvWarning = itemView.findViewById<TextView>(R.id.tvWarning)

        fun bind(stok: Stok) {
            tvNamaBarang.text = stok.namaProduk
            tvJumlah.text = stok.jumlah.toString()
            tvJenis.text = stok.jenis.replaceFirstChar { it.uppercase() }
            tvMinimal.text = "Min: ${stok.minimalStok}"

            if (stok.jumlah < stok.minimalStok) {
                tvWarning.visibility = View.VISIBLE
            } else {
                tvWarning.visibility = View.GONE
            }

            // Menambahkan OnClickListener untuk memanggil callback
            itemView.setOnClickListener {
                onItemClick(stok)
            }
        }
    }
}
