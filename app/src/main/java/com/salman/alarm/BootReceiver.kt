package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                val sharedPrefs = BatteryAlarmPreferences(context)
                if (sharedPrefs.isAlarmActive()) {
                    val serviceIntent = Intent(context, BatteryMonitorService::class.java)
                    ContextCompat.startForegroundService(context, serviceIntent)
                }
            }
            Intent.ACTION_POWER_CONNECTED, Intent.ACTION_POWER_DISCONNECTED -> {
                val sharedPrefs = BatteryAlarmPreferences(context)
                if (sharedPrefs.isAlarmActive()) {
                    val serviceIntent = Intent(context, BatteryMonitorService::class.java)
                    ContextCompat.startForegroundService(context, serviceIntent)
                }
            }
        }
    }
}