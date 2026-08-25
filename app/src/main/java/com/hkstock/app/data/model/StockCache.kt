package com.hkstock.app.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Cache table for stock quotes - enables offline viewing
 */
@Entity(
    tableName = "stock_cache",
    indices = [Index(value = ["symbol"], unique = true)]
)
data class StockCache(
    @PrimaryKey
    val symbol: String,
    val name: String = "",
    val price: Double = 0.0,
    val change: Double = 0.0,
    val changePercent: Double = 0.0,
    val open: Double = 0.0,
    val high: Double = 0.0,
    val low: Double = 0.0,
    val previousClose: Double = 0.0,
    val volume: Long = 0,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Cache table for HK Index - enables offline viewing
 */
@Entity(
    tableName = "index_cache",
    indices = [Index(value = ["name"], unique = true)]
)
data class IndexCache(
    @PrimaryKey
    val name: String,
    val value: Double = 0.0,
    val change: Double = 0.0,
    val changePercent: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis()
)
