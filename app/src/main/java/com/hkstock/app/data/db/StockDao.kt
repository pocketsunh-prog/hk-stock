package com.hkstock.app.data.db

import androidx.room.*
import com.hkstock.app.data.model.Stock
import com.hkstock.app.data.model.StockPrice
import kotlinx.coroutines.flow.Flow

@Dao
interface StockDao {
    // Watchlist operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStock(stock: Stock): Long

    @Query("SELECT * FROM watchlist_stocks WHERE userId = :userId ORDER BY addedAt DESC")
    fun getWatchlist(userId: Long): Flow<List<Stock>>

    @Query("SELECT * FROM watchlist_stocks WHERE userId = :userId AND symbol = :symbol LIMIT 1")
    suspend fun getStock(userId: Long, symbol: String): Stock?

    @Query("SELECT * FROM watchlist_stocks WHERE userId = :userId")
    suspend fun getWatchlistSync(userId: Long): List<Stock>

    @Update
    suspend fun updateStock(stock: Stock)

    @Query("UPDATE watchlist_stocks SET lastPrice = :price, previousClose = :previousClose WHERE userId = :userId AND symbol = :symbol")
    suspend fun updatePrice(userId: Long, symbol: String, price: Double, previousClose: Double)

    @Delete
    suspend fun deleteStock(stock: Stock)

    @Query("DELETE FROM watchlist_stocks WHERE userId = :userId AND symbol = :symbol")
    suspend fun removeFromWatchlist(userId: Long, symbol: String)

    // Price history operations
    @Insert
    suspend fun insertPrice(price: StockPrice): Long

    @Insert
    suspend fun insertPrices(prices: List<StockPrice>)

    @Query("SELECT * FROM stock_prices WHERE symbol = :symbol ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getPriceHistory(symbol: String, limit: Int = 100): List<StockPrice>

    @Query("SELECT * FROM stock_prices WHERE symbol = :symbol ORDER BY timestamp ASC")
    fun getPriceHistoryFlow(symbol: String): Flow<List<StockPrice>>

    @Query("DELETE FROM stock_prices WHERE symbol = :symbol AND timestamp < :before")
    suspend fun deleteOldPrices(symbol: String, before: Long)
}
