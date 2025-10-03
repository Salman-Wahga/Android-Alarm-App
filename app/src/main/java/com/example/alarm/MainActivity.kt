package com.example.alarm

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.core.content.ContextCompat
import com.example.alarm.ui.theme.AlarmTheme

class MainActivity : ComponentActivity() {

    private lateinit var sharedPrefs: BatteryAlarmPreferences
    private lateinit var themePrefs: ThemePreferences

    // ✅ Permission launcher for notifications (Android 13+)
    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                // User denied the notification permission
                // You can show a dialog or toast explaining that alarms may not show notifications
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sharedPrefs = BatteryAlarmPreferences(this)
        themePrefs = ThemePreferences(this)
        val initialDarkTheme = themePrefs.isDarkTheme()

        // ✅ Ask for notification permission if Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            var darkTheme by remember { mutableStateOf(initialDarkTheme) }

            AlarmTheme(darkTheme = darkTheme) {
                BatteryAlarmApp(
                    sharedPrefs = sharedPrefs,
                    darkTheme = darkTheme,
                    onToggleTheme = {
                        darkTheme = !darkTheme
                        themePrefs.setDarkTheme(darkTheme)
                    }
                )
            }
        }

        // Start service if alarm is active
        if (sharedPrefs.isAlarmActive()) {
            startBatteryMonitorService()
        }
    }

    private fun startBatteryMonitorService() {
        val serviceIntent = android.content.Intent(this, BatteryMonitorService::class.java)
        androidx.core.content.ContextCompat.startForegroundService(this, serviceIntent)
    }
}
//
//
//