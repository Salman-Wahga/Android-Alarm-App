package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmStopReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        context.stopService(Intent(context, AlarmRingingService::class.java))

        // Save dismissed state
        val prefs = context.getSharedPreferences("alarm_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("alarm_dismissed", true).apply()

        val sharedPrefs = BatteryAlarmPreferences(context)
        sharedPrefs.setAlarmActive(false)
        sharedPrefs.setAlarmRinging(false)

        val updateIntent = Intent("com.example.alarm.ALARM_STOPPED")
        context.sendBroadcast(updateIntent)
    }
}

