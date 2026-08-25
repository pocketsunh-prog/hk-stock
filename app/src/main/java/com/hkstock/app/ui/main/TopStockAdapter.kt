package com.hkstock.app.ui.main

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.hkstock.app.R
import com.hkstock.app.databinding.ItemTopStockBinding
import com.hkstock.app.network.dto.StockQuoteDto

class TopStockAdapter(
    private val onItemClick: (StockQuoteDto) -> Unit,
    private val onAddClick: (StockQuoteDto) -> Unit
) : ListAdapter<StockQuoteDto, TopStockAdapter.TopStockViewHolder>(TopStockDiffCallback()) {

    private var watchlistSymbols = setOf<String>()

    fun updateWatchlist(symbols: Set<String>) {
        watchlistSymbols = symbols
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TopStockViewHolder {
        val binding = ItemTopStockBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return TopStockViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TopStockViewHolder, position: Int) {
        holder.bind(getItem(position), position + 1)
    }

    inner class TopStockViewHolder(
        private val binding: ItemTopStockBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun bind(stock: StockQuoteDto, rank: Int) {
            binding.tvRank.text = rank.toString()
            binding.tvSymbol.text = stock.symbol
            binding.tvName.text = stock.name
            binding.tvPrice.text = "$${String.format("%.2f", stock.price)}"

            val isUp = stock.changePercent >= 0
            val changeText = "${if (isUp) "+" else ""}${String.format("%.2f", stock.changePercent)}%"
            binding.tvChange.text = changeText
            binding.tvChange.setTextColor(
                ContextCompat.getColor(
                    binding.root.context,
                    if (isUp) R.color.price_up else R.color.price_down
                )
            )

            // Show add button only if not in watchlist
            val inWatchlist = watchlistSymbols.contains(stock.symbol)
            binding.btnAddStock.visibility = if (inWatchlist) ViewGroup.GONE else ViewGroup.VISIBLE

            binding.root.setOnClickListener { onItemClick(stock) }
            binding.btnAddStock.setOnClickListener { onAddClick(stock) }
        }
    }

    class TopStockDiffCallback : DiffUtil.ItemCallback<StockQuoteDto>() {
        override fun areItemsTheSame(oldItem: StockQuoteDto, newItem: StockQuoteDto) =
            oldItem.symbol == newItem.symbol
        override fun areContentsTheSame(oldItem: StockQuoteDto, newItem: StockQuoteDto) =
            oldItem == newItem
    }
}
