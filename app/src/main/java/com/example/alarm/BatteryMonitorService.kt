package com.example.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.IBinder
import androidx.core.app.NotificationCompat

class BatteryMonitorService : Service() {

    private lateinit var batteryReceiver: BroadcastReceiver
    private lateinit var sharedPrefs: BatteryAlarmPreferences
    private var lastBatteryLevel: Int = -1

    override fun onCreate() {
        super.onCreate()
        sharedPrefs = BatteryAlarmPreferences(this)
        createNotificationChannel()
        setupBatteryReceiver()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(1, createNotification())
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "battery_monitor_channel",
                "Battery Monitor",
                NotificationManager.IMPORTANCE_LOW
            )
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, "battery_monitor_channel")
            .setContentTitle("Battery Alarm Monitor")
            .setContentText("Monitoring battery level...")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun setupBatteryReceiver() {
        batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == Intent.ACTION_BATTERY_CHANGED) {
                    checkBatteryLevel(intent)
                }
            }
        }

        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        registerReceiver(batteryReceiver, filter)
    }

    private fun checkBatteryLevel(batteryIntent: Intent) {
        if (!sharedPrefs.isAlarmActive()) return

        val level = batteryIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = batteryIntent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val batteryPct = (level * 100 / scale.toFloat()).toInt()

        val status = batteryIntent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL

        val targetPercentage = sharedPrefs.getTargetPercentage()
        val chargingCondition = sharedPrefs.getChargingCondition()

        val meetsChargingCondition = when (chargingCondition) {
            0 -> true
            1 -> isCharging
            2 -> !isCharging
            else -> true
        }

        // Trigger immediately if equal to target
        if (batteryPct == targetPercentage && meetsChargingCondition) {
            triggerAlarm(batteryPct, isCharging)
            lastBatteryLevel = batteryPct
            return
        }

        if (lastBatteryLevel != -1) {
            var shouldTrigger = false

            when (chargingCondition) {
                0 -> { // Any
                    if (lastBatteryLevel < targetPercentage && batteryPct >= targetPercentage) {
                        shouldTrigger = true
                    }
                    if (lastBatteryLevel > targetPercentage && batteryPct <= targetPercentage) {
                        shouldTrigger = true
                    }
                }
                1 -> { // Charging only
                    if (isCharging &&
                        lastBatteryLevel < targetPercentage && batteryPct >= targetPercentage
                    ) {
                        shouldTrigger = true
                    }
                }
                2 -> { // Not charging only
                    if (!isCharging &&
                        lastBatteryLevel > targetPercentage && batteryPct <= targetPercentage
                    ) {
                        shouldTrigger = true
                    }
                }
            }

            if (shouldTrigger && meetsChargingCondition) {
                triggerAlarm(batteryPct, isCharging)
            }
        }

        lastBatteryLevel = batteryPct
    }

    private fun triggerAlarm(currentPercentage: Int, isCharging: Boolean) {
        val chargingStatus = if (isCharging) "while charging" else "while not charging"
        val message = "Battery reached $currentPercentage% $chargingStatus"

        val ringIntent = Intent(this, AlarmRingingService::class.java).apply {
            putExtra("title", "Battery Alarm Triggered!")
            putExtra("message", message)
            putExtra("type", sharedPrefs.getAlarmType())
        }
        startForegroundService(ringIntent)

        sharedPrefs.setAlarmActive(false)
        sharedPrefs.setAlarmRinging(true)
        stopSelf()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(batteryReceiver)
        } catch (e: Exception) {
            // Ignore if already unregistered
        }
    }
}
