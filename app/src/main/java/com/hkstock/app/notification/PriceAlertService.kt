package com.hkstock.app.notification

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.hkstock.app.HKStockApp
import com.hkstock.app.data.model.Stock
import com.hkstock.app.network.StockDataSource
import kotlinx.coroutines.*

class PriceAlertService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val checkedStocks = mutableMapOf<String, Double>() // symbol -> last notified price

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val userId = intent?.getLongExtra("userId", -1) ?: -1
        if (userId == -1L) {
            stopSelf()
            return START_NOT_STICKY
        }

        startPriceMonitoring(userId)
        return START_STICKY
    }

    private fun startPriceMonitoring(userId: Long) {
        serviceScope.launch {
            val repository = (application as HKStockApp).stockRepository
            while (isActive) {
                try {
                    val stocks = repository.getWatchlistSync(userId)
                    checkPriceAlerts(stocks)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                delay(60_000) // Check every 60 seconds
            }
        }
    }

    private suspend fun checkPriceAlerts(stocks: List<Stock>) {
        for (stock in stocks) {
            try {
                val result = StockDataSource.getQuote(stock.symbol)
                val quote = result.quote
                val changePercent = stock.previousClose.let { prev ->
                    if (prev > 0) ((quote.price - prev) / prev) * 100 else 0.0
                }

                // Check if change exceeds threshold (default 10%)
                if (kotlin.math.abs(changePercent) >= stock.alertThreshold) {
                    val lastNotifiedPrice = checkedStocks[stock.symbol]
                    // Only notify if price has changed significantly since last notification
                    if (lastNotifiedPrice == null ||
                        kotlin.math.abs(quote.price - lastNotifiedPrice) / lastNotifiedPrice > 0.02) {

                        NotificationHelper.showPriceAlert(
                            context = this@PriceAlertService,
                            symbol = stock.symbol,
                            stockName = stock.name,
                            changePercent = changePercent,
                            currentPrice = quote.price,
                            notificationId = stock.symbol.hashCode()
                        )
                        checkedStocks[stock.symbol] = quote.price
                    }
                }

                // Update stored price
                (application as HKStockApp).stockRepository.updatePrice(
                    userId = stock.userId,
                    symbol = stock.symbol,
                    price = quote.price,
                    previousClose = quote.previousClose
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
