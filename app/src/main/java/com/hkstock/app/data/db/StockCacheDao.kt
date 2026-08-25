package com.hkstock.app.data.db

import androidx.room.*
import com.hkstock.app.data.model.IndexCache
import com.hkstock.app.data.model.StockCache
import kotlinx.coroutines.flow.Flow

@Dao
interface StockCacheDao {
    // Stock cache operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveStockCache(cache: StockCache)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveStockCaches(caches: List<StockCache>)

    @Query("SELECT * FROM stock_cache WHERE symbol = :symbol LIMIT 1")
    suspend fun getStockCache(symbol: String): StockCache?

    @Query("SELECT * FROM stock_cache ORDER BY timestamp DESC")
    fun getAllStockCache(): Flow<List<StockCache>>

    @Query("SELECT * FROM stock_cache ORDER BY timestamp DESC")
    suspend fun getAllStockCacheSync(): List<StockCache>

    @Query("DELETE FROM stock_cache WHERE symbol = :symbol")
    suspend fun deleteStockCache(symbol: String)

    @Query("DELETE FROM stock_cache WHERE timestamp < :before")
    suspend fun deleteOldCache(before: Long)

    // Index cache operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveIndexCache(cache: IndexCache)

    @Query("SELECT * FROM index_cache WHERE name = :name LIMIT 1")
    suspend fun getIndexCache(name: String): IndexCache?

    @Query("DELETE FROM index_cache WHERE timestamp < :before")
    suspend fun deleteOldIndexCache(before: Long)
}
