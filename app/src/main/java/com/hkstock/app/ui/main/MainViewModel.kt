package com.hkstock.app.ui.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.hkstock.app.HKStockApp
import com.hkstock.app.auth.AuthManager
import com.hkstock.app.data.model.Stock
import com.hkstock.app.network.StockDataSource
import com.hkstock.app.network.dto.DataSource
import com.hkstock.app.network.dto.StockQuoteDto
import com.hkstock.app.network.dto.StockSearchDto
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as HKStockApp
    private val stockRepository = app.stockRepository
    private val cacheRepository = app.stockCacheRepository
    val authManager = AuthManager(application)

    private val _watchlist = MutableLiveData<List<Stock>>()
    val watchlist: LiveData<List<Stock>> = _watchlist

    private val _searchResults = MutableLiveData<List<StockSearchDto>>()
    val searchResults: LiveData<List<StockSearchDto>> = _searchResults

    private val _hkIndex = MutableLiveData<StockDataSource.HkIndex>()
    val hkIndex: LiveData<StockDataSource.HkIndex> = _hkIndex

    private val _top10Stocks = MutableLiveData<List<StockQuoteDto>>()
    val top10Stocks: LiveData<List<StockQuoteDto>> = _top10Stocks

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isRefreshing = MutableLiveData(false)
    val isRefreshing: LiveData<Boolean> = _isRefreshing

    private val _isLiveData = MutableLiveData(true)
    val isLiveData: LiveData<Boolean> = _isLiveData

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    // Auto-refresh job
    private var refreshJob: kotlinx.coroutines.Job? = null

    fun loadWatchlist() {
        viewModelScope.launch {
            stockRepository.getWatchlist(authManager.getCurrentUserId()).collect { stocks ->
                _watchlist.value = stocks
                refreshPrices(stocks)
            }
        }
    }

    fun loadHkIndexAndTopStocks() {
        loadHkIndex()
        loadTop10Stocks()
    }

    private fun loadHkIndex() {
        viewModelScope.launch {
            try {
                val index = StockDataSource.getHkIndex()
                _hkIndex.value = index
                _isLiveData.value = true
                // Save to cache
                cacheRepository.saveIndex(index)
            } catch (e: Exception) {
                // Try cache fallback
                val cached = cacheRepository.getIndexCache()
                if (cached != null) {
                    _hkIndex.value = StockDataSource.HkIndex(
                        name = cached.name,
                        value = cached.value,
                        change = cached.change,
                        changePercent = cached.changePercent
                    )
                    _isLiveData.value = false
                }
            }
        }
    }

    private fun loadTop10Stocks() {
        viewModelScope.launch {
            val results = mutableListOf<StockQuoteDto>()
            var liveCount = 0
            for (symbol in StockDataSource.top10Stocks) {
                try {
                    val result = StockDataSource.getQuote(symbol)
                    results.add(result.quote)
                    if (result.source == DataSource.LIVE) liveCount++
                } catch (e: Exception) {
                    // Skip failed stocks
                }
            }
            if (results.isNotEmpty()) {
                _top10Stocks.value = results
                _isLiveData.value = (liveCount == results.size)
                // Save to cache
                cacheRepository.saveStockQuotes(results)
            } else {
                // Fallback to cache
                val cached = cacheRepository.getAllStockCacheSync()
                if (cached.isNotEmpty()) {
                    _top10Stocks.value = cached.take(10).map { c ->
                        StockQuoteDto(
                            symbol = c.symbol,
                            name = c.name,
                            price = c.price,
                            change = c.change,
                            changePercent = c.changePercent,
                            open = c.open,
                            high = c.high,
                            low = c.low,
                            previousClose = c.previousClose,
                            volume = c.volume
                        )
                    }
                    _isLiveData.value = false
                }
            }
        }
    }

    private fun refreshPrices(stocks: List<Stock>) {
        viewModelScope.launch {
            for (stock in stocks) {
                try {
                    val result = StockDataSource.getQuote(stock.symbol)
                    stockRepository.updatePrice(stock.userId, stock.symbol, result.quote.price, result.quote.previousClose)
                    // Save to cache
                    cacheRepository.saveStockQuote(result.quote)
                } catch (e: Exception) {
                    // Skip failed updates
                }
            }
        }
    }

    fun searchStocks(query: String) {
        if (query.isBlank() || query.length < 2) {
            _searchResults.value = emptyList()
            return
        }
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val results = StockDataSource.searchStocks(query)
                _searchResults.value = results
            } catch (e: Exception) {
                _error.value = e.message
            }
            _isLoading.value = false
        }
    }

    fun addToWatchlist(symbol: String, name: String) {
        viewModelScope.launch {
            stockRepository.addToWatchlist(authManager.getCurrentUserId(), symbol, name)
                .onFailure { _error.value = it.message }
        }
    }

    fun removeFromWatchlist(symbol: String) {
        viewModelScope.launch {
            stockRepository.removeFromWatchlist(authManager.getCurrentUserId(), symbol)
        }
    }

    fun isInWatchlist(symbol: String): Boolean {
        return _watchlist.value?.any { it.symbol == symbol } == true
    }

    fun logout() {
        authManager.clearSession()
    }

    // ===== Auto Refresh =====

    fun startAutoRefresh() {
        stopAutoRefresh()
        refreshJob = viewModelScope.launch {
            while (true) {
                delay(60_000) // 1 minute
                _isRefreshing.value = true
                loadHkIndexAndTopStocks()
                _isRefreshing.value = false
            }
        }
    }

    fun stopAutoRefresh() {
        refreshJob?.cancel()
        refreshJob = null
    }

    override fun onCleared() {
        super.onCleared()
        stopAutoRefresh()
    }
}
