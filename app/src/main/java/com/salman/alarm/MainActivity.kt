package com.example.alarm

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.compose.ui.viewinterop.AndroidView
import com.example.alarm.ui.theme.AlarmTheme
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds

class MainActivity : ComponentActivity() {

    private lateinit var sharedPrefs: BatteryAlarmPreferences
    private lateinit var themePrefs: ThemePreferences

    // ✅ Permission launcher for notifications (Android 13+)
    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                // Optional: notify user that alarms may not show notifications
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Initialize AdMob SDK
        MobileAds.initialize(this) {}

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
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 🔹 Your main app UI
                    BatteryAlarmApp(
                        sharedPrefs = sharedPrefs,
                        darkTheme = darkTheme,
                        onToggleTheme = {
                            darkTheme = !darkTheme
                            themePrefs.setDarkTheme(darkTheme)
                        }
                    )

                    // 🔹 Banner ad shown at bottom
                    BannerAdView()
                }
            }
        }

        // ✅ Start service if alarm is active
        if (sharedPrefs.isAlarmActive()) {
            startBatteryMonitorService()
        }
    }

    private fun startBatteryMonitorService() {
        val serviceIntent = android.content.Intent(this, BatteryMonitorService::class.java)
        ContextCompat.startForegroundService(this, serviceIntent)
    }
}

@Composable
fun BannerAdView() {
    AndroidView(
        factory = { context ->
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = "ca-app-pub-3940256099942544/6300978111" // ✅ Google test ad unit ID
                loadAd(AdRequest.Builder().build())
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
    )
}
