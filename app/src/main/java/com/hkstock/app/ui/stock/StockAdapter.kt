package com.hkstock.app.ui.stock

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.hkstock.app.R
import com.hkstock.app.data.model.Stock
import com.hkstock.app.databinding.ItemStockBinding

class StockAdapter(
    private val onItemClick: (Stock) -> Unit,
    private val onRemoveClick: (Stock) -> Unit
) : ListAdapter<Stock, StockAdapter.StockViewHolder>(StockDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StockViewHolder {
        val binding = ItemStockBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return StockViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StockViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class StockViewHolder(
        private val binding: ItemStockBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(stock: Stock) {
            binding.tvSymbol.text = stock.symbol
            binding.tvName.text = stock.name

            val price = if (stock.lastPrice > 0) stock.lastPrice else 0.0
            binding.tvPrice.text = "$${String.format("%.2f", price)}"

            val changePercent = if (stock.previousClose > 0 && stock.lastPrice > 0) {
                ((stock.lastPrice - stock.previousClose) / stock.previousClose) * 100
            } else 0.0

            val isUp = changePercent >= 0
            val changeText = "${if (isUp) "+" else ""}${String.format("%.2f", changePercent)}%"
            binding.tvChange.text = changeText
            binding.tvChange.setTextColor(
                ContextCompat.getColor(
                    binding.root.context,
                    if (isUp) R.color.price_up else R.color.price_down
                )
            )

            binding.root.setOnClickListener { onItemClick(stock) }
            binding.root.setOnLongClickListener {
                onRemoveClick(stock)
                true
            }
        }
    }

    class StockDiffCallback : DiffUtil.ItemCallback<Stock>() {
        override fun areItemsTheSame(oldItem: Stock, newItem: Stock) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Stock, newItem: Stock) = oldItem == newItem
    }
}
