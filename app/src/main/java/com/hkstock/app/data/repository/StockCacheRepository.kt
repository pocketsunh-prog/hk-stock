package com.hkstock.app.data.repository

import com.hkstock.app.data.db.StockCacheDao
import com.hkstock.app.data.model.IndexCache
import com.hkstock.app.data.model.StockCache
import com.hkstock.app.network.dto.StockQuoteDto
import com.hkstock.app.network.StockDataSource
import kotlinx.coroutines.flow.Flow

class StockCacheRepository(private val cacheDao: StockCacheDao) {

    // ===== Stock Cache =====

    suspend fun saveStockQuote(quote: StockQuoteDto) {
        val cache = StockCache(
            symbol = quote.symbol,
            name = quote.name,
            price = quote.price,
            change = quote.change,
            changePercent = quote.changePercent,
            open = quote.open,
            high = quote.high,
            low = quote.low,
            previousClose = quote.previousClose,
            volume = quote.volume,
            timestamp = System.currentTimeMillis()
        )
        cacheDao.saveStockCache(cache)
    }

    suspend fun saveStockQuotes(quotes: List<StockQuoteDto>) {
        val caches = quotes.map { quote ->
            StockCache(
                symbol = quote.symbol,
                name = quote.name,
                price = quote.price,
                change = quote.change,
                changePercent = quote.changePercent,
                open = quote.open,
                high = quote.high,
                low = quote.low,
                previousClose = quote.previousClose,
                volume = quote.volume,
                timestamp = System.currentTimeMillis()
            )
        }
        cacheDao.saveStockCaches(caches)
    }

    suspend fun getStockCache(symbol: String): StockCache? {
        return cacheDao.getStockCache(symbol)
    }

    fun getAllStockCache(): Flow<List<StockCache>> {
        return cacheDao.getAllStockCache()
    }

    suspend fun getAllStockCacheSync(): List<StockCache> {
        return cacheDao.getAllStockCacheSync()
    }

    suspend fun deleteOldCache(maxAgeMs: Long = 24 * 60 * 60 * 1000) {
        val cutoff = System.currentTimeMillis() - maxAgeMs
        cacheDao.deleteOldCache(cutoff)
    }

    // ===== Index Cache =====

    suspend fun saveIndex(index: StockDataSource.HkIndex) {
        val cache = IndexCache(
            name = index.name,
            value = index.value,
            change = index.change,
            changePercent = index.changePercent,
            timestamp = System.currentTimeMillis()
        )
        cacheDao.saveIndexCache(cache)
    }

    suspend fun getIndexCache(name: String = "Hang Seng Index"): IndexCache? {
        return cacheDao.getIndexCache(name)
    }

    suspend fun deleteOldIndexCache(maxAgeMs: Long = 24 * 60 * 60 * 1000) {
        val cutoff = System.currentTimeMillis() - maxAgeMs
        cacheDao.deleteOldIndexCache(cutoff)
    }
}
