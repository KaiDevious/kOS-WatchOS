package com.kaidevious.koswatchos

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.Card
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.ScalingLazyColumn
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.Vignette
import androidx.wear.compose.material.VignettePosition
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
                WatchDashboard(batteryLevel = batteryLevel)
            }
        }
    }
}

@Composable
private fun WatchDashboard(batteryLevel: String) {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    var torchOn by remember { mutableStateOf(false) }
    var stepCount by remember { mutableIntStateOf(0) }
    var permissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACTIVITY_RECOGNITION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var timerSeconds by remember { mutableIntStateOf(0) }
    var timerRunning by remember { mutableStateOf(false) }
    var stopwatchSeconds by remember { mutableIntStateOf(0) }
    var stopwatchRunning by remember { mutableStateOf(false) }
    val habitPrefs = remember { context.getSharedPreferences("watch_habits", Context.MODE_PRIVATE) }
    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var waterGlasses by remember { mutableIntStateOf(if (habitPrefs.getString("water_date", null) == todayKey) habitPrefs.getInt("water_glasses", 0) else 0) }
    var stepGoal by remember { mutableIntStateOf(habitPrefs.getInt("step_goal", 8000)) }
    var breathingActive by remember { mutableStateOf(false) }
    var breathingSeconds by remember { mutableIntStateOf(60) }
    var breathingPhase by remember { mutableStateOf("Ready") }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> permissionGranted = granted }

    DisposableEffect(torchOn) {
        val window = activity.window
        val originalBrightness = window.attributes.screenBrightness
        if (torchOn) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            val params = window.attributes
            params.screenBrightness = 1f
            window.attributes = params
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            val params = window.attributes
            params.screenBrightness = originalBrightness
            window.attributes = params
        }
        onDispose {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            val params = window.attributes
            params.screenBrightness = originalBrightness
            window.attributes = params
        }
    }

    BackHandler(enabled = torchOn) { torchOn = false }

    DisposableEffect(permissionGranted, sensorManager) {
        if (!permissionGranted) {
            onDispose { }
        } else {
            val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
            if (sensor == null) {
                onDispose { }
            } else {
                val prefs = context.getSharedPreferences("watch_activity", Context.MODE_PRIVATE)
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                val listener = object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent) {
                        val totalSinceBoot = event.values.firstOrNull()?.toInt() ?: return
                        val savedDate = prefs.getString("step_date", null)
                        var baseline = prefs.getInt("step_baseline", -1)
                        if (savedDate != today || baseline < 0 || totalSinceBoot < baseline) {
                            baseline = totalSinceBoot
                            prefs.edit().putString("step_date", today)
                                .putInt("step_baseline", baseline).apply()
                        }
                        stepCount = (totalSinceBoot - baseline).coerceAtLeast(0)
                    }

                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
                }
                sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
                onDispose { sensorManager.unregisterListener(listener) }
            }
        }
    }

    LaunchedEffect(timerRunning, timerSeconds) {
        if (timerRunning && timerSeconds > 0) {
            delay(1000)
            timerSeconds -= 1
            if (timerSeconds == 0) timerRunning = false
        }
    }

    LaunchedEffect(stopwatchRunning) {
        while (stopwatchRunning) {
            delay(1000)
            stopwatchSeconds += 1
        }
    }

    LaunchedEffect(Unit) {
        if (habitPrefs.getString("water_date", null) != todayKey) {
            habitPrefs.edit().putString("water_date", todayKey).putInt("water_glasses", 0).apply()
            waterGlasses = 0
        }
    }

    LaunchedEffect(breathingActive, breathingSeconds) {
        if (breathingActive && breathingSeconds > 0) {
            breathingPhase = if ((60 - breathingSeconds) % 8 < 4) "Breathe in" else "Breathe out"
            delay(1000)
            breathingSeconds -= 1
            if (breathingSeconds == 0) {
                breathingActive = false
                breathingPhase = "Complete"
            }
        }
    }

    if (torchOn) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color.White)
                .clickable { torchOn = false },
            contentAlignment = Alignment.Center
        ) {
            Text("Tap to turn off", color = Color.Black)
        }
        return
    }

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
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text("kOS", color = KosAccent, style = MaterialTheme.typography.title1)
                    Text("WATCHOS  •  0.2.0", color = KosMuted, style = MaterialTheme.typography.caption)
                    Text("Your day at a glance", color = KosText, style = MaterialTheme.typography.body2)
                }
            }
            item { SectionLabel("DEVICE") }
            item {
                StatusCard(
                    title = "PHONE",
                    value = "Not paired",
                    detail = "Pairing will be available in a future update"
                )
            }
            item {
                StatusCard(
                    title = "WATCH BATTERY",
                    value = batteryLevel,
                    detail = "Current device charge"
                )
            }
            item { SectionLabel("ACTIVITY") }
            item {
                ProgressCard(
                    title = "STEPS TODAY",
                    value = if (permissionGranted) "%,d".format(Locale.US, stepCount) else "—",
                    detail = if (permissionGranted) "Goal: %,d steps".format(Locale.US, stepGoal) else "Enable activity access to count steps",
                    progress = if (permissionGranted) (stepCount.toFloat() / stepGoal).coerceIn(0f, 1f) else 0f
                )
                if (!permissionGranted) {
                    Button(onClick = {
                        permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                    }) {
                        Text("Enable steps")
                    }
                }
                Button(onClick = {
                    stepGoal = when (stepGoal) { 8000 -> 10000; 10000 -> 12000; else -> 8000 }
                    habitPrefs.edit().putInt("step_goal", stepGoal).apply()
                }) { Text("Goal: $stepGoal · Change") }
            }
            item { SectionLabel("DAILY TOOLS") }
            item {
                Card(onClick = {
                    waterGlasses += 1
                    habitPrefs.edit().putString("water_date", todayKey).putInt("water_glasses", waterGlasses).apply()
                }, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Hydration", color = KosAccent, style = MaterialTheme.typography.body2)
                        Text("$waterGlasses / 8 glasses", color = KosText, style = MaterialTheme.typography.title3)
                        Text("Tap to log a glass of water", color = KosMuted, style = MaterialTheme.typography.body2)
                        Button(onClick = {
                            waterGlasses = (waterGlasses - 1).coerceAtLeast(0)
                            habitPrefs.edit().putInt("water_glasses", waterGlasses).apply()
                        }) { Text("Undo") }
                    }
                }
            }
            item {
                Card(onClick = {
                    if (breathingActive) {
                        breathingActive = false
                        breathingPhase = "Paused"
                    } else {
                        if (breathingSeconds == 0) breathingSeconds = 60
                        breathingActive = true
                    }
                }, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Breathing coach", color = KosAccent, style = MaterialTheme.typography.body2)
                        Text(breathingPhase, color = KosText, style = MaterialTheme.typography.title3)
                        Text("$breathingSeconds seconds remaining · 4s in / 4s out", color = KosMuted, style = MaterialTheme.typography.body2)
                        Button(onClick = {
                            breathingActive = false
                            breathingSeconds = 60
                            breathingPhase = "Ready"
                        }) { Text("Restart") }
                    }
                }
            }
            item { SectionLabel("QUICK TOOLS") }
            item {
                FeatureCard(
                    title = "Flashlight",
                    detail = "Bright white screen · tap to exit",
                    action = "Turn on"
                ) { torchOn = true }
            }
            item {
                Card(onClick = { timerSeconds = 60; timerRunning = true }, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text("Quick timer", color = KosAccent, style = MaterialTheme.typography.body2)
                        Text(if (timerSeconds > 0) formatTime(timerSeconds) else "Choose a timer", color = KosText, style = MaterialTheme.typography.title3)
                        RowActions(
                            actions = listOf("1 min", "5 min", "10 min"),
                            onAction = { preset ->
                                timerSeconds = when (preset) { "1 min" -> 60; "5 min" -> 300; else -> 600 }
                                timerRunning = true
                            }
                        )
                        RowActions(
                            actions = listOf(if (timerRunning) "Pause" else "Resume", "Reset"),
                            onAction = { action ->
                                when (action) {
                                    "Pause" -> timerRunning = false
                                    "Resume" -> if (timerSeconds > 0) timerRunning = true
                                    "Reset" -> { timerRunning = false; timerSeconds = 0 }
                                }
                            }
                        )
                    }
                }
            }
            item {
                Card(onClick = { stopwatchRunning = !stopwatchRunning }, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text("Stopwatch", color = KosAccent, style = MaterialTheme.typography.body2)
                        Text(formatTime(stopwatchSeconds), color = KosText, style = MaterialTheme.typography.title3)
                        Text(if (stopwatchRunning) "Tap to pause" else "Tap to start", color = KosMuted, style = MaterialTheme.typography.body2)
                        Button(onClick = {
                            stopwatchRunning = false
                            stopwatchSeconds = 0
                        }) { Text("Reset") }
                    }
                }
            }
            item { SectionLabel("COMING SOON") }
            item {
                StatusCard(
                    title = "PHONE FEATURES",
                    value = "Coming next",
                    detail = "Notifications · quick replies · media · find phone"
                )
            }
            item {
                StatusCard(
                    title = "PERSONALIZATION",
                    value = "Coming next",
                    detail = "Watch faces · complications · quick tiles"
                )
            }
            item {
                Text(
                    "Made for a glance. Built for your day.",
                    color = KosMuted,
                    style = MaterialTheme.typography.caption,
                    modifier = Modifier.padding(top = 10.dp, bottom = 18.dp)
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(label: String) {
    Text(
        label,
        color = KosMuted,
        style = MaterialTheme.typography.caption,
        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, top = 8.dp, bottom = 1.dp)
    )
}

@Composable
private fun ProgressCard(title: String, value: String, detail: String, progress: Float) {
    Card(onClick = {}, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, color = KosAccent, style = MaterialTheme.typography.caption)
            Text(value, color = KosText, style = MaterialTheme.typography.title1)
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                    .background(Color(0xFF39424F))
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(progress.coerceIn(0f, 1f))
                        .background(KosAccent)
                        .padding(vertical = 3.dp)
                )
            }
            Text(detail, color = KosMuted, style = MaterialTheme.typography.caption)
        }
    }
}

@Composable
private fun RowActions(actions: List<String>, onAction: (String) -> Unit) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
    ) {
        actions.forEach { action ->
            Button(onClick = { onAction(action) }) {
                Text(action)
            }
        }
    }
}

@Composable
private fun FeatureCard(title: String, detail: String, action: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(title, color = KosAccent, style = MaterialTheme.typography.body2)
            Text(detail, color = KosMuted, style = MaterialTheme.typography.body2)
            Text(action, color = KosText, style = MaterialTheme.typography.title3)
        }
    }
}

@Composable
private fun StatusCard(title: String, value: String, detail: String) {
    Card(
        onClick = {},
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(title, color = KosAccent, style = MaterialTheme.typography.body2)
            Text(value, color = KosText, style = MaterialTheme.typography.title3)
            Text(detail, color = KosMuted, style = MaterialTheme.typography.body2)
        }
    }
}

private fun formatTime(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(Locale.US, minutes, seconds)
}
