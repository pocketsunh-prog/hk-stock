package com.hkstock.app.network

import com.hkstock.app.network.dto.DataSource
import com.hkstock.app.network.dto.PricePointDto
import com.hkstock.app.network.dto.StockHistoryDto
import com.hkstock.app.network.dto.StockQuoteDto
import com.hkstock.app.network.dto.StockQuoteResult
import com.hkstock.app.network.dto.StockSearchDto
import kotlinx.coroutines.delay
import kotlin.random.Random

object StockDataSource {

    // Popular HK stocks with base prices (fallback)
    private val hkStockDatabase = mapOf(
        "0700.HK" to StockInfo("0700.HK", "Tencent Holdings Ltd", 370.0),
        "0941.HK" to StockInfo("0941.HK", "China Mobile Ltd", 65.0),
        "0005.HK" to StockInfo("0005.HK", "HSBC Holdings plc", 62.0),
        "1299.HK" to StockInfo("1299.HK", "AIA Group Ltd", 72.0),
        "0388.HK" to StockInfo("0388.HK", "HKEX Ltd", 320.0),
        "9988.HK" to StockInfo("9988.HK", "Alibaba Group", 85.0),
        "3690.HK" to StockInfo("3690.HK", "Meituan", 125.0),
        "9618.HK" to StockInfo("9618.HK", "JD.com Inc", 115.0),
        "1810.HK" to StockInfo("1810.HK", "Xiaomi Corp", 16.0),
        "9888.HK" to StockInfo("9888.HK", "Baidu Inc", 110.0),
        "0011.HK" to StockInfo("0011.HK", "Hang Seng Bank", 95.0),
        "0012.HK" to StockInfo("0012.HK", "Henderson Land", 25.0),
        "0001.HK" to StockInfo("0001.HK", "CK Hutchison", 48.0),
        "0019.HK" to StockInfo("0019.HK", "Swire Pacific", 68.0),
        "0101.HK" to StockInfo("0101.HK", "Hang Lung Properties", 12.0),
        "1113.HK" to StockInfo("1113.HK", "CK Asset Holdings", 38.0),
        "2318.HK" to StockInfo("2318.HK", "Ping An Insurance", 48.0),
        "2382.HK" to StockInfo("2382.HK", "Sunny Optical", 55.0),
        "0823.HK" to StockInfo("0823.HK", "Link REIT", 38.0),
        "0016.HK" to StockInfo("0016.HK", "Sun Hung Kai Properties", 90.0),
        "0017.HK" to StockInfo("0017.HK", "New World Development", 16.0),
        "0027.HK" to StockInfo("0027.HK", "Galaxy Entertainment", 48.0),
        "0066.HK" to StockInfo("0066.HK", "MTR Corporation", 35.0),
        "0175.HK" to StockInfo("0175.HK", "Geely Auto", 10.0),
        "0267.HK" to StockInfo("0267.HK", "CITIC Ltd", 8.0),
        "0288.HK" to StockInfo("0288.HK", "WH Group", 5.5),
        "0688.HK" to StockInfo("0688.HK", "China Overseas Land", 16.0),
        "0857.HK" to StockInfo("0857.HK", "PetroChina", 6.0),
        "0883.HK" to StockInfo("0883.HK", "CNOOC Ltd", 14.0),
        "0939.HK" to StockInfo("0939.HK", "CCB Corporation", 5.5),
        "1044.HK" to StockInfo("1044.HK", "Hengan Intl", 28.0),
        "1088.HK" to StockInfo("1088.HK", "China Shenhua", 28.0),
        "1093.HK" to StockInfo("1093.HK", "CSPC Pharma", 6.5),
        "1109.HK" to StockInfo("1109.HK", "China Resources Land", 28.0),
        "1177.HK" to StockInfo("1177.HK", "Sino Biopharm", 3.5),
        "1211.HK" to StockInfo("1211.HK", "BYD Company", 250.0),
        "1398.HK" to StockInfo("1398.HK", "ICBC", 4.5),
        "1928.HK" to StockInfo("1928.HK", "Sands China", 22.0),
        "2020.HK" to StockInfo("2020.HK", "Anta Sports", 85.0),
        "2313.HK" to StockInfo("2313.HK", "Shenzhou Intl", 85.0),
        "2319.HK" to StockInfo("2319.HK", "Mengniu Dairy", 22.0),
        "2331.HK" to StockInfo("2331.HK", "Li Ning", 22.0),
        "2359.HK" to StockInfo("2359.HK", "Wuxi Biologics", 22.0),
        "2388.HK" to StockInfo("2388.HK", "BOC Hong Kong", 24.0),
        "2628.HK" to StockInfo("2628.HK", "China Life", 12.0),
        "2688.HK" to StockInfo("2688.HK", "ENN Energy", 65.0),
        "2899.HK" to StockInfo("2899.HK", "Zijin Mining", 12.0),
        "3988.HK" to StockInfo("3988.HK", "Bank of China", 3.0),
        "6098.HK" to StockInfo("6098.HK", "CG Property Services", 4.5),
        "6618.HK" to StockInfo("6618.HK", "JD Health", 42.0),
        "6690.HK" to StockInfo("6690.HK", "Haier Smart Home", 26.0),
        "6862.HK" to StockInfo("6862.HK", "Haidilao", 18.0),
        "9633.HK" to StockInfo("9633.HK", "Nonferrous Mining", 6.5),
        "9868.HK" to StockInfo("9868.HK", "XPeng Inc", 42.0),
        "9961.HK" to StockInfo("9961.HK", "Trip.com Group", 350.0),
        "9999.HK" to StockInfo("9999.HK", "NetEase Inc", 160.0)
    )

    private data class StockInfo(val symbol: String, val name: String, val basePrice: Double)

    // HK Index data
    data class HkIndex(
        val name: String,
        val value: Double,
        val change: Double,
        val changePercent: Double
    )

    // Top 10 HK stocks by market cap
    val top10Stocks = listOf(
        "0700.HK",  // Tencent
        "9988.HK",  // Alibaba
        "0005.HK",  // HSBC
        "1299.HK",  // AIA
        "0388.HK",  // HKEX
        "3690.HK",  // Meituan
        "0941.HK",  // China Mobile
        "1211.HK",  // BYD
        "2318.HK",  // Ping An
        "0011.HK"   // Hang Seng Bank
    )

    // Cache for simulated prices to maintain consistency
    private val priceCache = mutableMapOf<String, Double>()

    // ===== REAL-TIME API =====

    /**
     * Get real-time quote from Yahoo Finance API
     * Priority: 1) Live API  2) Cache  3) Simulation (last resort)
     * Returns StockQuoteResult with data source info
     */
    suspend fun getQuote(symbol: String): StockQuoteResult {
        // 1. Try live API
        try {
            val response = RetrofitClient.stockApiService.getChart(symbol, "1d", "5m")
            val result = response.chart?.result?.firstOrNull()
            val meta = result?.meta
            if (meta != null && meta.regularMarketPrice != null) {
                val price = meta.regularMarketPrice
                val prevClose = meta.previousClose ?: meta.chartPreviousClose ?: price
                val change = price - prevClose
                val changePercent = if (prevClose > 0) (change / prevClose) * 100 else 0.0

                // Get latest OHLC from indicators
                val quotes = result.indicators?.quote?.firstOrNull()
                val closes = quotes?.close?.filterNotNull()
                val opens = quotes?.open?.filterNotNull()
                val highs = quotes?.high?.filterNotNull()
                val lows = quotes?.low?.filterNotNull()
                val volumes = quotes?.volume?.filterNotNull()

                val quote = StockQuoteDto(
                    symbol = symbol,
                    name = hkStockDatabase[symbol]?.name ?: meta.symbol ?: symbol,
                    price = price,
                    change = Math.round(change * 100.0) / 100.0,
                    changePercent = Math.round(changePercent * 100.0) / 100.0,
                    open = opens?.lastOrNull() ?: 0.0,
                    high = highs?.maxOrNull() ?: price,
                    low = lows?.minOrNull() ?: price,
                    previousClose = prevClose,
                    volume = volumes?.lastOrNull() ?: 0,
                    timestamp = meta.regularMarketTime?.times(1000) ?: System.currentTimeMillis()
                )
                return StockQuoteResult(quote, DataSource.LIVE)
            }
        } catch (e: Exception) {
            // API failed - will try cache next
            android.util.Log.e("StockDataSource", "API failed for $symbol: ${e.message}")
        }

        // 2. Try cache
        try {
            val app = com.hkstock.app.HKStockApp.instance
            val cached = app.stockCacheRepository.getStockCache(symbol)
            if (cached != null && cached.price > 0) {
                val quote = StockQuoteDto(
                    symbol = cached.symbol,
                    name = cached.name,
                    price = cached.price,
                    change = cached.change,
                    changePercent = cached.changePercent,
                    open = cached.open,
                    high = cached.high,
                    low = cached.low,
                    previousClose = cached.previousClose,
                    volume = cached.volume,
                    timestamp = cached.timestamp
                )
                return StockQuoteResult(quote, DataSource.CACHE)
            }
        } catch (e: Exception) {
            // Cache read failed
        }

        // 3. Last resort: simulated data
        return StockQuoteResult(getSimulatedQuote(symbol), DataSource.SIMULATED)
    }

    /**
     * Get real-time history from Yahoo Finance API, fallback to simulation
     */
    suspend fun getHistory(symbol: String, range: String, interval: String): StockHistoryDto {
        try {
            val yahooRange = mapRangeToYahoo(range)
            val yahooInterval = mapIntervalToYahoo(range)
            val response = RetrofitClient.stockApiService.getChart(symbol, yahooRange, yahooInterval)
            val result = response.chart?.result?.firstOrNull()
            val timestamps = result?.timestamp
            val quotes = result?.indicators?.quote?.firstOrNull()

            if (timestamps != null && quotes != null) {
                val prices = mutableListOf<PricePointDto>()
                for (i in timestamps.indices) {
                    val close = quotes.close?.getOrNull(i) ?: continue
                    prices.add(
                        PricePointDto(
                            timestamp = timestamps[i] * 1000,
                            open = quotes.open?.getOrNull(i) ?: close,
                            high = quotes.high?.getOrNull(i) ?: close,
                            low = quotes.low?.getOrNull(i) ?: close,
                            close = close,
                            volume = quotes.volume?.getOrNull(i) ?: 0
                        )
                    )
                }
                if (prices.isNotEmpty()) {
                    return StockHistoryDto(symbol, prices)
                }
            }
        } catch (e: Exception) {
            // API failed, fallback to simulation
        }
        // Fallback to simulated data
        return getSimulatedHistory(symbol, range)
    }

    /**
     * Search stocks using Yahoo Finance search API
     */
    suspend fun searchStocks(query: String): List<StockSearchDto> {
        try {
            val response = RetrofitClient.stockApiService.searchStocks(query, 10, 0)
            val results = response.quotes
                ?.filter { it.symbol?.contains(".HK") == true || it.exchange?.contains("Hong Kong") == true || it.exchange?.contains("HKG") == true }
                ?.map { quote ->
                    StockSearchDto(
                        symbol = quote.symbol ?: "",
                        name = quote.longname ?: quote.shortname ?: quote.symbol ?: "",
                        exchange = quote.exchange ?: "",
                        type = quote.quoteType ?: ""
                    )
                }
            if (!results.isNullOrEmpty()) {
                return results
            }
        } catch (e: Exception) {
            // API failed, fallback to local search
        }
        // Fallback to local database search
        return hkStockDatabase.values
            .filter { it.symbol.contains(query, true) || it.name.contains(query, true) }
            .map { StockSearchDto(it.symbol, it.name, "HKSE", "Equity") }
    }

    /**
     * Get Hang Seng Index real-time data
     */
    suspend fun getHkIndex(): HkIndex {
        try {
            val response = RetrofitClient.stockApiService.getChart("^HSI", "1d", "5m")
            val result = response.chart?.result?.firstOrNull()
            val meta = result?.meta
            if (meta != null && meta.regularMarketPrice != null) {
                val value = meta.regularMarketPrice
                val prevClose = meta.previousClose ?: meta.chartPreviousClose ?: value
                val change = value - prevClose
                val changePercent = if (prevClose > 0) (change / prevClose) * 100 else 0.0
                return HkIndex(
                    name = "Hang Seng Index",
                    value = Math.round(value * 100.0) / 100.0,
                    change = Math.round(change * 100.0) / 100.0,
                    changePercent = Math.round(changePercent * 100.0) / 100.0
                )
            }
        } catch (e: Exception) {
            // API failed, fallback to simulation
        }
        // Fallback
        val baseValue = 17800.0
        val variation = (Random.nextDouble() - 0.48) * 0.025
        val value = baseValue * (1 + variation)
        val previousClose = baseValue * (1 + (Random.nextDouble() - 0.5) * 0.015)
        val change = value - previousClose
        val changePercent = (change / previousClose) * 100
        return HkIndex(
            name = "Hang Seng Index",
            value = Math.round(value * 100.0) / 100.0,
            change = Math.round(change * 100.0) / 100.0,
            changePercent = Math.round(changePercent * 100.0) / 100.0
        )
    }

    /**
     * Get top 10 stocks with real-time quotes
     */
    suspend fun getTop10Stocks(): List<StockQuoteDto> {
        return top10Stocks.map { symbol ->
            try {
                getQuote(symbol).quote
            } catch (e: Exception) {
                StockQuoteDto(symbol = symbol, name = hkStockDatabase[symbol]?.name ?: symbol)
            }
        }
    }

    fun getKnownStocks(): List<StockSearchDto> {
        return hkStockDatabase.values.map { StockSearchDto(it.symbol, it.name, "HKSE", "Equity") }
    }

    /**
     * Test if Yahoo Finance API is accessible
     */
    suspend fun testApiConnection(): Boolean {
        return try {
            val response = RetrofitClient.stockApiService.getChart("0700.HK", "1d", "5m")
            val result = response.chart?.result?.firstOrNull()
            result?.meta?.regularMarketPrice != null
        } catch (e: Exception) {
            false
        }
    }

    // ===== SIMULATION FALLBACK =====

    private fun getSimulatedQuote(symbol: String): StockQuoteDto {
        val info = hkStockDatabase[symbol] ?: throw IllegalArgumentException("Stock not found: $symbol")
        // Use more realistic variation - not always starting from exact base price
        val price = simulatePrice(symbol, info.basePrice)
        // Generate a realistic previous close that's different from current price
        val variation = (Random.nextDouble() - 0.5) * 0.04 // ±2%
        val previousClose = price * (1 + variation)
        val change = price - previousClose
        val changePercent = if (previousClose > 0) (change / previousClose) * 100 else 0.0

        return StockQuoteDto(
            symbol = symbol,
            name = info.name,
            price = price,
            change = Math.round(change * 100.0) / 100.0,
            changePercent = Math.round(changePercent * 100.0) / 100.0,
            open = previousClose * (1 + (Random.nextDouble() - 0.5) * 0.01),
            high = price * (1 + Random.nextDouble() * 0.015),
            low = price * (1 - Random.nextDouble() * 0.015),
            previousClose = Math.round(previousClose * 100.0) / 100.0,
            volume = (Random.nextDouble() * 50_000_000 + 5_000_000).toLong()
        )
    }

    private fun getSimulatedHistory(symbol: String, range: String): StockHistoryDto {
        val info = hkStockDatabase[symbol] ?: throw IllegalArgumentException("Stock not found: $symbol")
        val points = generatePriceHistory(info.basePrice, range)
        return StockHistoryDto(symbol, points)
    }

    private fun simulatePrice(symbol: String, basePrice: Double): Double {
        val cached = priceCache[symbol]
        if (cached != null) {
            val variation = (Random.nextDouble() - 0.5) * 0.004
            val newPrice = cached * (1 + variation)
            priceCache[symbol] = newPrice
            return Math.round(newPrice * 100.0) / 100.0
        }
        val initialVariation = (Random.nextDouble() - 0.5) * 0.04
        val price = basePrice * (1 + initialVariation)
        priceCache[symbol] = price
        return Math.round(price * 100.0) / 100.0
    }

    private fun generatePriceHistory(basePrice: Double, range: String): List<PricePointDto> {
        val points = mutableListOf<PricePointDto>()
        val dataPoints = when (range) {
            "1m" -> 22
            "3m" -> 66
            "6m" -> 130
            "1y" -> 252
            "5y" -> 1260
            else -> 30
        }

        var currentPrice = basePrice * (1 + (Random.nextDouble() - 0.5) * 0.05)
        val now = System.currentTimeMillis()
        val intervalMs = when (range) {
            "1m" -> 24 * 60 * 60 * 1000L
            "3m" -> 24 * 60 * 60 * 1000L
            "6m" -> 24 * 60 * 60 * 1000L
            "1y" -> 24 * 60 * 60 * 1000L
            "5y" -> 7 * 24 * 60 * 60 * 1000L
            else -> 24 * 60 * 60 * 1000L
        }

        for (i in dataPoints downTo 0) {
            val timestamp = now - (i * intervalMs)
            val variation = (Random.nextDouble() - 0.48) * 0.02
            currentPrice *= (1 + variation)
            val dayHigh = currentPrice * (1 + Random.nextDouble() * 0.015)
            val dayLow = currentPrice * (1 - Random.nextDouble() * 0.015)
            val open = currentPrice * (1 + (Random.nextDouble() - 0.5) * 0.008)

            points.add(
                PricePointDto(
                    timestamp = timestamp,
                    open = Math.round(open * 100.0) / 100.0,
                    high = Math.round(dayHigh * 100.0) / 100.0,
                    low = Math.round(dayLow * 100.0) / 100.0,
                    close = Math.round(currentPrice * 100.0) / 100.0,
                    volume = (Random.nextDouble() * 30_000_000 + 2_000_000).toLong()
                )
            )
        }
        return points
    }

    // ===== HELPERS =====

    private fun mapRangeToYahoo(range: String): String {
        return when (range) {
            "1m" -> "1mo"
            "3m" -> "3mo"
            "6m" -> "6mo"
            "1y" -> "1y"
            "5y" -> "5y"
            else -> "1mo"
        }
    }

    private fun mapIntervalToYahoo(range: String): String {
        return when (range) {
            "1m" -> "1d"
            "3m" -> "1d"
            "6m" -> "1d"
            "1y" -> "1wk"
            "5y" -> "1mo"
            else -> "1d"
        }
    }
}
