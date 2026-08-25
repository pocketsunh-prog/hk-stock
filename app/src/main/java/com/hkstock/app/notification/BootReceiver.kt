package com.hkstock.app.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.hkstock.app.auth.AuthManager

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val authManager = AuthManager(context)
            if (authManager.isLoggedIn()) {
                val serviceIntent = Intent(context, PriceAlertService::class.java).apply {
                    putExtra("userId", authManager.getCurrentUserId())
                }
                context.startForegroundService(serviceIntent)
            }
        }
    }
}
