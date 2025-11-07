package com.pakbeni4.kasirtuanmuda

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pakbeni4.kasirtuanmuda.database.TransactionModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class TransactionAdapter(
    private val transactions: MutableList<TransactionModel>
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    private val dateFormat = SimpleDateFormat("dd MMM yyyy HH:mm", Locale("id", "ID"))
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    inner class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTransactionId: TextView = itemView.findViewById(R.id.tv_transaction_id)
        val tvCashierName: TextView = itemView.findViewById(R.id.tv_cashier_name)
        val tvTransactionDate: TextView = itemView.findViewById(R.id.tv_transaction_date)
        val tvTransactionTotal: TextView = itemView.findViewById(R.id.tv_transaction_total)
        val tvItemCount: TextView = itemView.findViewById(R.id.tv_item_count)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = transactions[position]

        holder.tvTransactionId.text = "ID: ${transaction.id.take(8)}"
        holder.tvCashierName.text = "Kasir: ${transaction.cashierName.ifEmpty { "Unknown" }}"
        holder.tvTransactionDate.text = dateFormat.format(Date(transaction.createdAt))

        // Format total amount as Rupiah
        val formattedAmount = "Rp ${NumberFormat.getNumberInstance(Locale("id", "ID")).format(transaction.totalAmount)}"
        holder.tvTransactionTotal.text = formattedAmount

        val itemCount = transaction.items.sumOf { it.quantity }
        holder.tvItemCount.text = "$itemCount item"
    }

    override fun getItemCount(): Int = transactions.size

    fun updateData(newTransactions: List<TransactionModel>) {
        transactions.clear()
        transactions.addAll(newTransactions)
        notifyDataSetChanged()
    }
}

