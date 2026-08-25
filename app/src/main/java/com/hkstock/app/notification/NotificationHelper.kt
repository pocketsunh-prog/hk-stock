package com.hkstock.app.notification

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.hkstock.app.R
import com.hkstock.app.ui.main.MainActivity

object NotificationHelper {

    fun showPriceAlert(
        context: Context,
        symbol: String,
        stockName: String,
        changePercent: Double,
        currentPrice: Double,
        notificationId: Int
    ) {
        val isUp = changePercent > 0
        val title = if (isUp) "📈 $symbol Surged!" else "📉 $symbol Dropped!"
        val content = if (isUp) {
            "$stockName up ${"%.2f".format(kotlin.math.abs(changePercent))}% to $${"%.2f".format(currentPrice)}"
        } else {
            "$stockName down ${"%.2f".format(kotlin.math.abs(changePercent))}% to $${"%.2f".format(currentPrice)}"
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("navigate_to_stock", symbol)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, com.hkstock.app.HKStockApp.CHANNEL_ID_ALERTS)
            .setSmallIcon(if (isUp) R.drawable.ic_trending_up else R.drawable.ic_trending_down)
            .setContentTitle(title)
            .setContentText(content)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory("finance")
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setColor(context.getColor(if (isUp) R.color.price_up else R.color.price_down))
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notification)
    }
}
