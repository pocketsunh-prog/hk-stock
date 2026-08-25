package com.hkstock.app.ui.main

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Filter
import android.widget.Filterable
import com.hkstock.app.databinding.ItemSearchSuggestionBinding
import com.hkstock.app.network.dto.StockSearchDto

class SearchSuggestionAdapter(
    private val context: Context,
    private val onItemClick: (StockSearchDto) -> Unit
) : BaseAdapter(), Filterable {

    private var results = listOf<StockSearchDto>()
    private var filteredResults = listOf<StockSearchDto>()

    fun updateResults(newResults: List<StockSearchDto>) {
        results = newResults
        filteredResults = newResults
        notifyDataSetChanged()
    }

    override fun getCount(): Int = filteredResults.size

    override fun getItem(position: Int): StockSearchDto = filteredResults[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val binding = if (convertView == null) {
            ItemSearchSuggestionBinding.inflate(
                LayoutInflater.from(context), parent, false
            ).also { it.root.tag = it }
        } else {
            convertView.tag as ItemSearchSuggestionBinding
        }

        val item = filteredResults[position]
        binding.tvSuggestionSymbol.text = item.symbol
        binding.tvSuggestionName.text = item.name
        binding.root.setOnClickListener { onItemClick(item) }

        return binding.root
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val query = constraint?.toString()?.trim() ?: ""
                val filtered = if (query.length < 2) {
                    emptyList()
                } else {
                    results.filter {
                        it.symbol.contains(query, ignoreCase = true) ||
                                it.name.contains(query, ignoreCase = true)
                    }
                }
                return FilterResults().apply { values = filtered }
            }

            @Suppress("UNCHECKED_CAST")
            override fun publishResults(constraint: CharSequence?, filterResults: FilterResults?) {
                filteredResults = (filterResults?.values as? List<StockSearchDto>) ?: emptyList()
                notifyDataSetChanged()
            }
        }
    }
}
