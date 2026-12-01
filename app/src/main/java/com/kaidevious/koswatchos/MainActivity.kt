package com.kaidevious.koswatchos

import android.os.BatteryManager
import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Card
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.ScalingLazyColumn
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.Vignette
import androidx.wear.compose.material.VignettePosition

private val KosBackground = Color(0xFF101216)
private val KosSurface = Color(0xFF20252D)
private val KosAccent = Color(0xFF8AB4F8)
private val KosText = Color(0xFFF2F4F8)
private val KosMuted = Color(0xFFADB7C5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val batteryManager = getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        val batteryLevel = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            .takeIf { it in 0..100 }?.let { "$it%" } ?: "Unavailable"

        setContent {
            MaterialTheme(
                colors = MaterialTheme.colors.copy(
                    primary = KosAccent,
                    background = KosBackground,
                    surface = KosSurface,
                    onBackground = KosText,
                    onSurface = KosText
                )
            ) {
                Scaffold(
                    timeText = { TimeText() },
                    vignette = { Vignette(vignettePosition = VignettePosition.TopAndBottom) }
                ) {
                    ScalingLazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 26.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        item {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("kOS", color = KosAccent, style = MaterialTheme.typography.title1)
                                Text("WATCHOS", color = KosMuted, style = MaterialTheme.typography.caption)
                            }
                        }
                        item {
                            StatusCard(
                                title = "Phone connection",
                                value = "Not paired",
                                detail = "Connect to kOS PhoneOS"
                            )
                        }
                        item {
                            StatusCard(
                                title = "Watch battery",
                                value = batteryLevel,
                                detail = "Device status"
                            )
                        }
                        item {
                            StatusCard(
                                title = "Sync",
                                value = "Ready to configure",
                                detail = "Local sync · Optional kOS Cloud"
                            )
                        }
                        item {
                            StatusCard(
                                title = "Quick tools",
                                value = "Coming next",
                                detail = "Media · Find phone · Offline tools"
                            )
                        }
                        item {
                            Text(
                                "kOS WatchOS 0.1.0",
                                color = KosMuted,
                                style = MaterialTheme.typography.caption,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
private fun StatusCard(title: String, value: String, detail: String) {
    Card(
        onClick = {},
        modifier = Modifier.fillMaxWidth(),
        backgroundPainter = androidx.compose.material.MaterialTheme.colors.surface.let {
            androidx.compose.foundation.background(KosSurface)
        }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(title, color = KosAccent, style = MaterialTheme.typography.caption)
            Text(value, color = KosText, style = MaterialTheme.typography.title3)
            Text(detail, color = KosMuted, style = MaterialTheme.typography.caption)
        }
    }
}
