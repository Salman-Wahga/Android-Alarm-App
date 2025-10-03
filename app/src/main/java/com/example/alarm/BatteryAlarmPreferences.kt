package com.example.alarm

import android.content.Context
import android.content.SharedPreferences

class BatteryAlarmPreferences(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("battery_alarm_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TARGET_PERCENTAGE = "target_percentage"
        private const val KEY_ALARM_TYPE = "alarm_type"
        private const val KEY_CHARGING_CONDITION = "charging_condition"
        private const val KEY_ALARM_ACTIVE = "alarm_active"
        private const val KEY_ALARM_RINGING = "alarm_ringing"   // 👈 NEW
        private const val DEFAULT_PERCENTAGE = 80
    }

    fun setAlarmSettings(percentage: Int, alarmType: Int, chargingCondition: Int, isActive: Boolean) {
        prefs.edit().apply {
            putInt(KEY_TARGET_PERCENTAGE, percentage)
            putInt(KEY_ALARM_TYPE, alarmType)
            putInt(KEY_CHARGING_CONDITION, chargingCondition)
            putBoolean(KEY_ALARM_ACTIVE, isActive)
            apply()
        }
    }

    fun getTargetPercentage(): Int {
        return prefs.getInt(KEY_TARGET_PERCENTAGE, DEFAULT_PERCENTAGE)
    }

    fun getAlarmType(): Int {
        return prefs.getInt(KEY_ALARM_TYPE, 0)
    }

    fun getChargingCondition(): Int {
        return prefs.getInt(KEY_CHARGING_CONDITION, 0)
    }

    fun isAlarmActive(): Boolean {
        return prefs.getBoolean(KEY_ALARM_ACTIVE, false)
    }

    fun setAlarmActive(isActive: Boolean) {
        prefs.edit().putBoolean(KEY_ALARM_ACTIVE, isActive).apply()
    }

    // ✅ New ringing state methods
    fun isAlarmRinging(): Boolean {
        return prefs.getBoolean(KEY_ALARM_RINGING, false)
    }

    fun setAlarmRinging(isRinging: Boolean) {
        prefs.edit().putBoolean(KEY_ALARM_RINGING, isRinging).apply()
    }
}
