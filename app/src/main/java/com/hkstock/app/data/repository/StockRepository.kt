package com.hkstock.app.data.repository

import com.hkstock.app.data.db.StockDao
import com.hkstock.app.data.model.Stock
import com.hkstock.app.data.model.StockPrice
import kotlinx.coroutines.flow.Flow

class StockRepository(private val stockDao: StockDao) {

    fun getWatchlist(userId: Long): Flow<List<Stock>> = stockDao.getWatchlist(userId)

    suspend fun getWatchlistSync(userId: Long): List<Stock> = stockDao.getWatchlistSync(userId)

    suspend fun addToWatchlist(userId: Long, symbol: String, name: String): Result<Stock> {
        return try {
            val existing = stockDao.getStock(userId, symbol)
            if (existing != null) {
                return Result.failure(IllegalArgumentException("Stock already in watchlist"))
            }
            val stock = Stock(userId = userId, symbol = symbol, name = name)
            val id = stockDao.insertStock(stock)
            Result.success(stock.copy(id = id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeFromWatchlist(userId: Long, symbol: String) {
        stockDao.removeFromWatchlist(userId, symbol)
    }

    suspend fun updatePrice(userId: Long, symbol: String, price: Double, previousClose: Double) {
        stockDao.updatePrice(userId, symbol, price, previousClose)
    }

    suspend fun getStock(userId: Long, symbol: String): Stock? = stockDao.getStock(userId, symbol)

    suspend fun savePrice(price: StockPrice): Long = stockDao.insertPrice(price)

    suspend fun savePrices(prices: List<StockPrice>) = stockDao.insertPrices(prices)

    suspend fun getPriceHistory(symbol: String, limit: Int = 100): List<StockPrice> =
        stockDao.getPriceHistory(symbol, limit)

    fun getPriceHistoryFlow(symbol: String): Flow<List<StockPrice>> =
        stockDao.getPriceHistoryFlow(symbol)
}
