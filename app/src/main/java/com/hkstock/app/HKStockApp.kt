package com.hkstock.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.hkstock.app.data.db.AppDatabase
import com.hkstock.app.data.repository.StockCacheRepository
import com.hkstock.app.data.repository.StockRepository
import com.hkstock.app.data.repository.UserRepository

class HKStockApp : Application() {

    val database by lazy { AppDatabase.getInstance(this) }
    val userRepository by lazy { UserRepository(database.userDao()) }
    val stockRepository by lazy { StockRepository(database.stockDao()) }
    val stockCacheRepository by lazy { StockCacheRepository(database.stockCacheDao()) }

    override fun onCreate() {
        super.onCreate()
        instance = this
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val alertChannel = NotificationChannel(
                CHANNEL_ID_ALERTS,
                "Stock Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Price movement alerts for your watchlist"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 300, 200, 300)
            }

            val serviceChannel = NotificationChannel(
                CHANNEL_ID_SERVICE,
                "Background Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Background price monitoring"
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(alertChannel)
            notificationManager.createNotificationChannel(serviceChannel)
        }
    }

    companion object {
        lateinit var instance: HKStockApp
            private set

        const val CHANNEL_ID_ALERTS = "stock_alerts"
        const val CHANNEL_ID_SERVICE = "price_service"
    }
}
