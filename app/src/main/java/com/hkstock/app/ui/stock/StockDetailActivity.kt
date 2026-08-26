package com.hkstock.app.ui.stock

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.hkstock.app.R
import com.hkstock.app.databinding.ActivityStockDetailBinding
import com.hkstock.app.network.StockDataSource
import com.hkstock.app.network.dto.StockQuoteDto
import com.hkstock.app.ui.stock.viewmodel.StockDetailViewModel
import java.text.SimpleDateFormat
import java.util.*

class StockDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStockDetailBinding
    private val viewModel: StockDetailViewModel by viewModels()
    private var currentRange = "1d"
    private var isWatchlisted = false

    companion object {
        private const val EXTRA_SYMBOL = "extra_symbol"
        private const val EXTRA_NAME = "extra_name"

        fun newIntent(context: Context, symbol: String, name: String): Intent {
            return Intent(context, StockDetailActivity::class.java).apply {
                putExtra(EXTRA_SYMBOL, symbol)
                putExtra(EXTRA_NAME, name)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStockDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val symbol = intent.getStringExtra(EXTRA_SYMBOL) ?: ""
        val name = intent.getStringExtra(EXTRA_NAME) ?: ""

        binding.tvSymbol.text = symbol
        binding.tvName.text = name

        setupChart()
        setupListeners()
        setupObservers()

        viewModel.loadStockDetail(symbol, name)
    }

    override fun onResume() {
        super.onResume()
        viewModel.startAutoRefresh()
    }

    override fun onPause() {
        super.onPause()
        viewModel.stopAutoRefresh()
    }

    private fun setupChart() {
        binding.lineChart.apply {
            description.isEnabled = false
            setTouchEnabled(true)
            isDragEnabled = true
            setScaleEnabled(true)
            setPinchZoom(true)
            setDrawGridBackground(false)
            legend.isEnabled = false

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                setDrawGridLines(false)
                textColor = ContextCompat.getColor(this@StockDetailActivity, R.color.ghibli_soft_gray)
                textSize = 10f
            }

            axisLeft.apply {
                setDrawGridLines(true)
                gridColor = ContextCompat.getColor(this@StockDetailActivity, R.color.ghibli_cloud_white)
                textColor = ContextCompat.getColor(this@StockDetailActivity, R.color.ghibli_soft_gray)
                textSize = 10f
            }

            axisRight.isEnabled = false
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnWatchlist.setOnClickListener {
            if (isWatchlisted) {
                viewModel.removeFromWatchlist()
                isWatchlisted = false
                binding.btnWatchlist.setImageResource(R.drawable.ic_star_empty)
                Toast.makeText(this, "Removed from watchlist", Toast.LENGTH_SHORT).show()
            } else {
                viewModel.addToWatchlist()
                isWatchlisted = true
                binding.btnWatchlist.setImageResource(R.drawable.ic_star_filled)
                Toast.makeText(this, "Added to watchlist", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btn1M.setOnClickListener { changeRange("1m") }
        binding.btn3M.setOnClickListener { changeRange("3m") }
        binding.btn6M.setOnClickListener { changeRange("6m") }
        binding.btn1Y.setOnClickListener { changeRange("1y") }
        binding.btn5Y.setOnClickListener { changeRange("5y") }
    }

    private fun setupObservers() {
        viewModel.quote.observe(this) { quote ->
            updatePriceUI(quote)
            // Hide refresh indicator when data arrives
            binding.refreshIndicator.visibility = View.GONE
        }

        viewModel.chartData.observe(this) { entries ->
            updateChart(entries)
        }

        viewModel.isWatchlisted.observe(this) { watchlisted ->
            isWatchlisted = watchlisted
            binding.btnWatchlist.setImageResource(
                if (watchlisted) R.drawable.ic_star_filled else R.drawable.ic_star_empty
            )
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.loadingOverlay.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        // Show refresh indicator during auto-refresh
        viewModel.isRefreshing.observe(this) { isRefreshing ->
            binding.refreshIndicator.visibility = if (isRefreshing) View.VISIBLE else View.GONE
        }
    }

    private fun updatePriceUI(quote: StockQuoteDto) {
        binding.tvCurrentPrice.text = "$${String.format("%.2f", quote.price)}"

        val isUp = quote.changePercent >= 0
        val changeText = "${if (isUp) "+" else ""}${String.format("%.2f", quote.change)} " +
                "(${if (isUp) "+" else ""}${String.format("%.2f", quote.changePercent)}%)"
        binding.tvPriceChange.text = changeText
        binding.tvPriceChange.setTextColor(
            ContextCompat.getColor(this, if (isUp) R.color.price_up else R.color.price_down)
        )

        binding.tvOpen.text = "$${String.format("%.2f", quote.open)}"
        binding.tvHigh.text = "$${String.format("%.2f", quote.high)}"
        binding.tvLow.text = "$${String.format("%.2f", quote.low)}"
        binding.tvVolume.text = formatVolume(quote.volume)

        // Update last updated timestamp
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        binding.tvLastUpdated.text = "Updated: ${sdf.format(Date())}"
        // Show data source (LIVE for API, CACHE for offline, SIMULATED for fallback)
        val source = viewModel.dataSource.value ?: com.hkstock.app.network.dto.DataSource.LIVE
        val sourceText = when (source) {
            com.hkstock.app.network.dto.DataSource.LIVE -> "● LIVE"
            com.hkstock.app.network.dto.DataSource.CACHE -> "● CACHE"
            com.hkstock.app.network.dto.DataSource.SIMULATED -> "● SIMULATED"
        }
        binding.tvDataSource.text = sourceText
        val colorRes = when (source) {
            com.hkstock.app.network.dto.DataSource.LIVE -> com.hkstock.app.R.color.price_up
            com.hkstock.app.network.dto.DataSource.CACHE -> com.hkstock.app.R.color.ghibli_gold
            com.hkstock.app.network.dto.DataSource.SIMULATED -> com.hkstock.app.R.color.price_down
        }
        binding.tvDataSource.setTextColor(ContextCompat.getColor(this, colorRes))
    }

    private fun updateChart(entries: List<Entry>) {
        if (entries.isEmpty()) return

        val dataSet = LineDataSet(entries, "Price").apply {
            color = ContextCompat.getColor(this@StockDetailActivity, R.color.ghibli_forest_green)
            setCircleColor(ContextCompat.getColor(this@StockDetailActivity, R.color.ghibli_sky_blue))
            lineWidth = 2.5f
            circleRadius = 3f
            setDrawCircleHole(false)
            valueTextSize = 0f
            setDrawFilled(true)
            fillColor = ContextCompat.getColor(this@StockDetailActivity, R.color.ghibli_soft_blue)
            fillAlpha = 80
            mode = LineDataSet.Mode.CUBIC_BEZIER
        }

        binding.lineChart.data = LineData(dataSet)
        binding.lineChart.invalidate()
    }

    private fun changeRange(range: String) {
        currentRange = range
        // Map range strings to button IDs
        val rangeToButton = mapOf(
            "1m" to binding.btn1M,
            "3m" to binding.btn3M,
            "6m" to binding.btn6M,
            "1y" to binding.btn1Y,
            "5y" to binding.btn5Y
        )
        val buttons = listOf(binding.btn1M, binding.btn3M, binding.btn6M, binding.btn1Y, binding.btn5Y)
        buttons.forEach { btn ->
            val isSelected = rangeToButton[range] == btn
            btn.backgroundTintList = ContextCompat.getColorStateList(
                this, if (isSelected) R.color.ghibli_forest_green else R.color.ghibli_soft_gray
            )
        }
        viewModel.loadChartData(range)
    }

    private fun formatVolume(volume: Long): String {
        return when {
            volume >= 1_000_000_000 -> "${String.format("%.1f", volume / 1_000_000_000.0)}B"
            volume >= 1_000_000 -> "${String.format("%.1f", volume / 1_000_000.0)}M"
            volume >= 1_000 -> "${String.format("%.1f", volume / 1_000.0)}K"
            else -> volume.toString()
        }
    }
}