package com.hkstock.app.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "watchlist_stocks",
    indices = [Index(value = ["userId", "symbol"], unique = true)]
)
data class Stock(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: Long,
    val symbol: String,       // e.g. "0700.HK"
    val name: String,         // e.g. "Tencent Holdings"
    val addedAt: Long = System.currentTimeMillis(),
    val lastPrice: Double = 0.0,
    val previousClose: Double = 0.0,
    val alertThreshold: Double = 10.0  // percentage threshold for alerts
)
