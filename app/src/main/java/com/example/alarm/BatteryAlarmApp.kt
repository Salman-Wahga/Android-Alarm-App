package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

@Composable
fun BatteryAlarmApp(
    sharedPrefs: BatteryAlarmPreferences,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    var targetPercentage by remember { mutableIntStateOf(sharedPrefs.getTargetPercentage()) }
    var alarmType by remember { mutableIntStateOf(sharedPrefs.getAlarmType()) }
    var chargingCondition by remember { mutableIntStateOf(sharedPrefs.getChargingCondition()) }
    var isAlarmActive by remember { mutableStateOf(sharedPrefs.isAlarmActive()) }
    var isAlarmRinging by remember { mutableStateOf(sharedPrefs.isAlarmRinging()) }

    val context = LocalContext.current

    // Listen for alarm stop broadcasts
    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == "com.example.alarm.ALARM_STOPPED") {
                    isAlarmActive = false
                    isAlarmRinging = false
                }
            }
        }
        val filter = IntentFilter("com.example.alarm.ALARM_STOPPED")
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        onDispose { context.unregisterReceiver(receiver) }
    }

    // Theming colors
    val gradient = if (darkTheme)
        Brush.verticalGradient(listOf(Color(0xFF232526), Color(0xFF232526)))
    else
        Brush.verticalGradient(listOf(Color(0xFFE0EAFC), Color(0xFFCFDEF3)))
    val cardColor = if (darkTheme) Color(0xFF23272F) else Color(0xFFF8F9FB)
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val accentRed = Color(0xFFFF4D4D)
    val disabledColor = MaterialTheme.colorScheme.outlineVariant

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(gradient)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        // Theme toggle floating button
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            IconButton(
                onClick = onToggleTheme,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (darkTheme) Color(0xFF2E2E2E) else Color.White,
                        CircleShape
                    )
                    .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape)
            ) {
                Icon(
                    imageVector = if (darkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = "Toggle theme",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
        // Main Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .clip(RoundedCornerShape(28.dp)),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = "Battery Alarm",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                // Status Chip
                StatusChip(isAlarmActive, isAlarmRinging)

                Spacer(modifier = Modifier.height(12.dp))

                // Percentage
                Text(
                    text = "Set battery percentage:",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 16.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "$targetPercentage%",
                        color = primary,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = targetPercentage.toFloat(),
                    onValueChange = { targetPercentage = it.toInt() },
                    valueRange = 1f..100f,
                    steps = 98,
                    enabled = !isAlarmActive && !isAlarmRinging,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                )

                // Alarm Type
                LabeledToggleRow(
                    label = "Alarm type:",
                    options = listOf("Sound", "Vibration", "Both"),
                    selectedIndex = alarmType,
                    enabled = !isAlarmActive && !isAlarmRinging,
                    onOptionSelected = { alarmType = it }
                )

                // Charging Condition
                LabeledToggleRow(
                    label = "Trigger when:",
                    options = listOf("Any", "Charging", "Not"),
                    selectedIndex = chargingCondition,
                    enabled = !isAlarmActive && !isAlarmRinging,
                    onOptionSelected = { chargingCondition = it }
                )

                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            sharedPrefs.setAlarmSettings(targetPercentage, alarmType, chargingCondition, true)
                            sharedPrefs.setAlarmRinging(false)
                            isAlarmActive = true
                            isAlarmRinging = false
                            ContextCompat.startForegroundService(
                                context,
                                Intent(context, BatteryMonitorService::class.java)
                            )
                            Toast.makeText(context, "Alarm set for $targetPercentage% battery", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f),
                        enabled = !isAlarmActive && !isAlarmRinging,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primary,
                            contentColor = onPrimary,
                            disabledContainerColor = disabledColor,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    ) {
                        Text("Set Alarm", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            sharedPrefs.setAlarmActive(false)
                            sharedPrefs.setAlarmRinging(false)
                            isAlarmActive = false
                            isAlarmRinging = false
                            context.stopService(Intent(context, AlarmRingingService::class.java))
                            context.stopService(Intent(context, BatteryMonitorService::class.java))
                            Toast.makeText(context, "Alarm cancelled", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f),
                        enabled = isAlarmActive || isAlarmRinging,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = accentRed,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = Brush.horizontalGradient(
                                listOf(accentRed, accentRed)
                            ), width = 1.dp
                        )
                    ) {
                        Text("Cancel", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun StatusChip(isActive: Boolean, isRinging: Boolean) {
    val color = when {
        isRinging -> Color(0xFFFFA000)
        isActive -> Color(0xFF00F5A0)
        else -> Color(0xFFFF4D4D)
    }
    val text = when {
        isRinging -> "Alarm RINGING"
        isActive -> "Alarm ACTIVE"
        else -> "Alarm INACTIVE"
    }
    Surface(
        color = color.copy(alpha = 0.16f),
        shape = RoundedCornerShape(50),
        modifier = Modifier.padding(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Box(
                Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(Modifier.width(8.dp))
            Text(text, color = color, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        }
    }
}

@Composable
fun LabeledToggleRow(
    label: String,
    options: List<String>,
    selectedIndex: Int,
    enabled: Boolean,
    onOptionSelected: (Int) -> Unit
) {
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 15.sp)
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEachIndexed { index, option ->
                val selected = selectedIndex == index
                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    border = if (!selected) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = enabled,
                            onClick = { if (enabled) onOptionSelected(index) }
                        )
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = option,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}
//
//