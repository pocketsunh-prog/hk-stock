package com.hkstock.app.network

import com.hkstock.app.network.dto.YahooChartResponse
import com.hkstock.app.network.dto.YahooSearchResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface StockApiService {
    // Yahoo Finance Chart API - real-time quote + history
    @GET("v8/finance/chart/{symbol}")
    suspend fun getChart(
        @Path("symbol") symbol: String,
        @Query("range") range: String = "1d",
        @Query("interval") interval: String = "5m"
    ): YahooChartResponse

    // Yahoo Finance Search API
    @GET("v1/finance/search")
    suspend fun searchStocks(
        @Query("q") query: String,
        @Query("quotesCount") quotesCount: Int = 10,
        @Query("newsCount") newsCount: Int = 0
    ): YahooSearchResponse
}
