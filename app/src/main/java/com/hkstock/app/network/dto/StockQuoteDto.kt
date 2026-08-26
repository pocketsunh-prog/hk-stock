package com.hkstock.app.network.dto

import com.google.gson.annotations.SerializedName

data class StockQuoteDto(
    @SerializedName("symbol") val symbol: String,
    @SerializedName("name") val name: String = "",
    @SerializedName("price") val price: Double = 0.0,
    @SerializedName("change") val change: Double = 0.0,
    @SerializedName("changePercent") val changePercent: Double = 0.0,
    @SerializedName("open") val open: Double = 0.0,
    @SerializedName("high") val high: Double = 0.0,
    @SerializedName("low") val low: Double = 0.0,
    @SerializedName("previousClose") val previousClose: Double = 0.0,
    @SerializedName("volume") val volume: Long = 0,
    @SerializedName("timestamp") val timestamp: Long = System.currentTimeMillis()
)

data class StockSearchDto(
    @SerializedName("symbol") val symbol: String,
    @SerializedName("name") val name: String,
    @SerializedName("exchange") val exchange: String = "",
    @SerializedName("type") val type: String = ""
)

data class StockHistoryDto(
    @SerializedName("symbol") val symbol: String,
    @SerializedName("prices") val prices: List<PricePointDto> = emptyList()
)

data class PricePointDto(
    @SerializedName("timestamp") val timestamp: Long,
    @SerializedName("open") val open: Double = 0.0,
    @SerializedName("high") val high: Double = 0.0,
    @SerializedName("low") val low: Double = 0.0,
    @SerializedName("close") val close: Double = 0.0,
    @SerializedName("volume") val volume: Long = 0
)

// Data source enum
enum class DataSource { LIVE, CACHE, SIMULATED }

// Wrapper that includes data source info
data class StockQuoteResult(
    val quote: StockQuoteDto,
    val source: DataSource
)
