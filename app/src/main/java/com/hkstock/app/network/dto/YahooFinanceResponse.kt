package com.hkstock.app.network.dto

import com.google.gson.annotations.SerializedName

// Yahoo Finance Chart API response
data class YahooChartResponse(
    @SerializedName("chart") val chart: YahooChart?
)

data class YahooChart(
    @SerializedName("result") val result: List<YahooChartResult>?,
    @SerializedName("error") val error: YahooChartError?
)

data class YahooChartError(
    @SerializedName("code") val code: String?,
    @SerializedName("description") val description: String?
)

data class YahooChartResult(
    @SerializedName("meta") val meta: YahooChartMeta?,
    @SerializedName("timestamp") val timestamp: List<Long>?,
    @SerializedName("indicators") val indicators: YahooIndicators?
)

data class YahooChartMeta(
    @SerializedName("currency") val currency: String?,
    @SerializedName("symbol") val symbol: String?,
    @SerializedName("exchangeName") val exchangeName: String?,
    @SerializedName("instrumentType") val instrumentType: String?,
    @SerializedName("regularMarketPrice") val regularMarketPrice: Double?,
    @SerializedName("previousClose") val previousClose: Double?,
    @SerializedName("chartPreviousClose") val chartPreviousClose: Double?,
    @SerializedName("regularMarketTime") val regularMarketTime: Long?,
    @SerializedName("gmtoffset") val gmtoffset: Int?,
    @SerializedName("timezone") val timezone: String?
)

data class YahooIndicators(
    @SerializedName("quote") val quote: List<YahooQuote>?,
    @SerializedName("adjclose") val adjclose: List<YahooAdjClose>?
)

data class YahooQuote(
    @SerializedName("open") val open: List<Double?>?,
    @SerializedName("high") val high: List<Double?>?,
    @SerializedName("low") val low: List<Double?>?,
    @SerializedName("close") val close: List<Double?>?,
    @SerializedName("volume") val volume: List<Long?>?
)

data class YahooAdjClose(
    @SerializedName("adjclose") val adjclose: List<Double?>?
)

// Yahoo Finance Search API response
data class YahooSearchResponse(
    @SerializedName("quotes") val quotes: List<YahooSearchQuote>?
)

data class YahooSearchQuote(
    @SerializedName("symbol") val symbol: String?,
    @SerializedName("shortname") val shortname: String?,
    @SerializedName("longname") val longname: String?,
    @SerializedName("exchange") val exchange: String?,
    @SerializedName("quoteType") val quoteType: String?
)
