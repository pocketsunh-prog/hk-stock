package com.hkstock.app.ui.stock.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.github.mikephil.charting.data.Entry
import com.hkstock.app.HKStockApp
import com.hkstock.app.auth.AuthManager
import com.hkstock.app.data.model.StockCache
import com.hkstock.app.network.StockDataSource
import com.hkstock.app.network.dto.StockQuoteDto
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class StockDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as HKStockApp
    private val stockRepository = app.stockRepository
    private val cacheRepository = app.stockCacheRepository
    private val authManager = AuthManager(application)

    private val _quote = MutableLiveData<StockQuoteDto>()
    val quote: LiveData<StockQuoteDto> = _quote

    private val _chartData = MutableLiveData<List<Entry>>()
    val chartData: LiveData<List<Entry>> = _chartData

    private val _isWatchlisted = MutableLiveData(false)
    val isWatchlisted: LiveData<Boolean> = _isWatchlisted

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isRefreshing = MutableLiveData(false)
    val isRefreshing: LiveData<Boolean> = _isRefreshing

    private val _isLiveData = MutableLiveData(true)
    val isLiveData: LiveData<Boolean> = _isLiveData

    private var symbol: String = ""
    private var name: String = ""

    // Auto-refresh job
    private var refreshJob: kotlinx.coroutines.Job? = null

    fun loadStockDetail(symbol: String, name: String) {
        this.symbol = symbol
        this.name = name
        _isLoading.value = true

        viewModelScope.launch {
            try {
                // Try API first
                val quote = StockDataSource.getQuote(symbol)
                _quote.value = quote
                _isLiveData.value = true
                // Save to cache
                cacheRepository.saveStockQuote(quote)
            } catch (e: Exception) {
                // Fallback to cache
                val cached = cacheRepository.getStockCache(symbol)
                if (cached != null) {
                    _quote.value = StockQuoteDto(
                        symbol = cached.symbol,
                        name = cached.name,
                        price = cached.price,
                        change = cached.change,
                        changePercent = cached.changePercent,
                        open = cached.open,
                        high = cached.high,
                        low = cached.low,
                        previousClose = cached.previousClose,
                        volume = cached.volume
                    )
                    _isLiveData.value = false
                }
            }

            // Check if in watchlist
            val userId = authManager.getCurrentUserId()
            val stock = stockRepository.getStock(userId, symbol)
            _isWatchlisted.value = stock != null

            // Load chart data
            loadChartData("1m")

            // Save price to history
            try {
                _quote.value?.let { q ->
                    stockRepository.savePrice(
                        com.hkstock.app.data.model.StockPrice(
                            stockId = stock?.id ?: 0,
                            symbol = symbol,
                            price = q.price,
                            open = q.open,
                            high = q.high,
                            low = q.low,
                            volume = q.volume
                        )
                    )
                }
            } catch (e: Exception) {
                // Ignore history save errors
            }

            _isLoading.value = false
        }
    }

    fun loadChartData(range: String) {
        viewModelScope.launch {
            try {
                val history = StockDataSource.getHistory(symbol, range, mapRangeToInterval(range))
                val entries = history.prices.mapIndexed { index, point ->
                    Entry(index.toFloat(), point.close.toFloat())
                }
                _chartData.value = entries
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun addToWatchlist() {
        viewModelScope.launch {
            stockRepository.addToWatchlist(authManager.getCurrentUserId(), symbol, name)
            _isWatchlisted.value = true
        }
    }

    fun removeFromWatchlist() {
        viewModelScope.launch {
            stockRepository.removeFromWatchlist(authManager.getCurrentUserId(), symbol)
            _isWatchlisted.value = false
        }
    }

    private fun mapRangeToInterval(range: String): String {
        return when (range) {
            "1m" -> "1d"
            "3m" -> "1d"
            "6m" -> "1d"
            "1y" -> "1wk"
            "5y" -> "1mo"
            else -> "1d"
        }
    }

    // ===== Auto Refresh =====

    fun startAutoRefresh() {
        stopAutoRefresh()
        refreshJob = viewModelScope.launch {
            while (true) {
                delay(60_000) // 1 minute
                refreshQuote()
            }
        }
    }

    fun stopAutoRefresh() {
        refreshJob?.cancel()
        refreshJob = null
    }

    private suspend fun refreshQuote() {
        _isRefreshing.value = true
        try {
            val quote = StockDataSource.getQuote(symbol)
            _quote.value = quote
            _isLiveData.value = true
            cacheRepository.saveStockQuote(quote)
        } catch (e: Exception) {
            // Ignore refresh errors - keep showing last data
        } finally {
            _isRefreshing.value = false
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopAutoRefresh()
    }
}
