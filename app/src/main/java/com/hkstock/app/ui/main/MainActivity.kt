package com.hkstock.app.ui.main

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.hkstock.app.R
import com.hkstock.app.auth.AuthManager
import com.hkstock.app.databinding.ActivityMainBinding
import com.hkstock.app.network.dto.StockQuoteDto
import com.hkstock.app.network.dto.StockSearchDto
import com.hkstock.app.ui.login.LoginActivity
import com.hkstock.app.ui.stock.StockAdapter
import com.hkstock.app.ui.stock.StockDetailActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var stockAdapter: StockAdapter
    private lateinit var topStockAdapter: TopStockAdapter
    private lateinit var searchAdapter: SearchSuggestionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerViews()
        setupSearch()
        setupObservers()
        setupListeners()

        viewModel.loadWatchlist()
        viewModel.loadHkIndexAndTopStocks()
        viewModel.startAutoRefresh()
    }

    override fun onResume() {
        super.onResume()
        viewModel.startAutoRefresh()
    }

    override fun onPause() {
        super.onPause()
        viewModel.stopAutoRefresh()
    }

    private fun setupRecyclerViews() {
        // Watchlist adapter
        stockAdapter = StockAdapter(
            onItemClick = { stock ->
                startActivity(StockDetailActivity.newIntent(this, stock.symbol, stock.name))
            },
            onRemoveClick = { stock ->
                viewModel.removeFromWatchlist(stock.symbol)
            }
        )
        binding.rvStocks.layoutManager = LinearLayoutManager(this)
        binding.rvStocks.adapter = stockAdapter

        // Top 10 stocks adapter
        topStockAdapter = TopStockAdapter(
            onItemClick = { stock ->
                startActivity(StockDetailActivity.newIntent(this, stock.symbol, stock.name))
            },
            onAddClick = { stock ->
                if (viewModel.isInWatchlist(stock.symbol)) {
                    Toast.makeText(this, "${stock.symbol} already in watchlist", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.addToWatchlist(stock.symbol, stock.name)
                    Toast.makeText(this, "Added ${stock.symbol} ✨", Toast.LENGTH_SHORT).show()
                }
            }
        )
        binding.rvTopStocks.layoutManager = LinearLayoutManager(this)
        binding.rvTopStocks.adapter = topStockAdapter
    }

    private fun setupSearch() {
        searchAdapter = SearchSuggestionAdapter(this) { suggestion ->
            addToWatchlistFromSearch(suggestion)
        }
        binding.actvSearch.setAdapter(searchAdapter)

        // Trigger search as user types (threshold = 2 chars in XML)
        binding.actvSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString()?.trim() ?: ""
                if (query.length >= 2) {
                    viewModel.searchStocks(query)
                }
            }
        })

        // Handle dropdown item click
        binding.actvSearch.setOnItemClickListener { _, _, position, _ ->
            val suggestion = searchAdapter.getItem(position)
            addToWatchlistFromSearch(suggestion)
        }
    }

    private fun addToWatchlistFromSearch(suggestion: StockSearchDto) {
        if (viewModel.isInWatchlist(suggestion.symbol)) {
            Toast.makeText(this, "${suggestion.symbol} is already in watchlist", Toast.LENGTH_SHORT).show()
        } else {
            viewModel.addToWatchlist(suggestion.symbol, suggestion.name)
            Toast.makeText(this, "Added ${suggestion.symbol} to watchlist ✨", Toast.LENGTH_SHORT).show()
        }
        binding.actvSearch.setText("")
        binding.actvSearch.dismissDropDown()
    }

    private fun setupObservers() {
        // HK Index
        viewModel.hkIndex.observe(this) { index ->
            binding.tvIndexValue.text = String.format("%,.2f", index.value)
            val isUp = index.changePercent >= 0
            val changeText = "${if (isUp) "+" else ""}${String.format("%,.2f", index.change)} " +
                    "(${if (isUp) "+" else ""}${String.format("%.2f", index.changePercent)}%)"
            binding.tvIndexChange.text = changeText
            binding.tvIndexChange.setTextColor(
                ContextCompat.getColor(this, if (isUp) R.color.price_up else R.color.price_down)
            )
        }

        // Top 10 stocks
        viewModel.top10Stocks.observe(this) { stocks ->
            topStockAdapter.submitList(stocks)
        }

        // Watchlist
        viewModel.watchlist.observe(this) { stocks ->
            stockAdapter.submitList(stocks)
            binding.emptyState.visibility = if (stocks.isEmpty()) View.VISIBLE else View.GONE
            // Update top stock adapter with watchlist symbols
            topStockAdapter.updateWatchlist(stocks.map { it.symbol }.toSet())
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        // Refresh bar
        viewModel.isRefreshing.observe(this) { isRefreshing ->
            binding.refreshBar.visibility = if (isRefreshing) View.VISIBLE else View.GONE
        }

        // Data source indicator
        viewModel.isLiveData.observe(this) { isLive ->
            binding.tvDataSource.text = if (isLive) "● LIVE" else "● CACHE"
            binding.tvDataSource.setTextColor(
                ContextCompat.getColor(this, if (isLive) R.color.price_up else R.color.ghibli_gold)
            )
        }

        viewModel.error.observe(this) { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            }
        }

        // Observe search results
        viewModel.searchResults.observe(this) { results ->
            searchAdapter.updateResults(results)
            if (results.isNotEmpty() && binding.actvSearch.hasFocus()) {
                binding.actvSearch.showDropDown()
            }
        }

        binding.tvWelcome.text = "Welcome, ${viewModel.authManager.getCurrentUserName() ?: "Explorer"}"
    }

    private fun setupListeners() {
        // HK Index card click to refresh
        binding.indexCard.setOnClickListener {
            viewModel.loadHkIndexAndTopStocks()
            Toast.makeText(this, "Refreshing HK Index…", Toast.LENGTH_SHORT).show()
        }

        binding.btnLogout.setOnClickListener {
            viewModel.logout()
            startActivity(Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
            finish()
        }

        binding.fabAdd.setOnClickListener {
            binding.actvSearch.requestFocus()
        }
    }
}
