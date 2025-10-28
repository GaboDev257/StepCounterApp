package com.example.stepcounter

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.stepcounter.data.database.StepDatabase
import com.example.stepcounter.data.entity.StepEntry
import com.example.stepcounter.ui.theme.StepCounterAppTheme
import com.example.stepcounter.ui.screens.StepHistoryScreen
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.sqrt

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    private var previousMagnitude = 0.0
    private var stepCount = 0
    private var currentDate: String = getTodayDate()

    private val stepCountState = mutableStateOf(0)
    private lateinit var db: StepDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = StepDatabase.getDatabase(this)

        // Inicializa sensor
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        // Cargar pasos del día actual desde la base de datos
        lifecycleScope.launch {
            val todaySteps = db.stepDao().getStepsForDate(currentDate)
            stepCount = todaySteps?.steps ?: 0
            stepCountState.value = stepCount
        }

        setContent {
            StepCounterAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    StepCounterScreen(stepCountState.value)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        val magnitude = sqrt((x * x + y * y + z * z).toDouble())
        val delta = magnitude - previousMagnitude
        previousMagnitude = magnitude

        // 🔹 Detectar si cambió el día
        val today = getTodayDate()
        if (today != currentDate) {
            // Guarda los pasos del día anterior antes de reiniciar
            saveStepsForDate(currentDate, stepCount)
            currentDate = today
            stepCount = 0
            stepCountState.value = 0
        }

        // 🔹 Detección básica de pasos
        if (delta > 6) {
            stepCount++
            stepCountState.value = stepCount
            saveStepsForDate(currentDate, stepCount)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    // 🔹 Guarda o actualiza los pasos del día
    private fun saveStepsForDate(date: String, steps: Int) {
        lifecycleScope.launch {
            val existingEntry = db.stepDao().getStepsForDate(date)
            if (existingEntry != null) {
                db.stepDao().insertStep(existingEntry.copy(steps = steps))
            } else {
                db.stepDao().insertStep(StepEntry(date = date, steps = steps))
            }
        }
    }

    private fun getTodayDate(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(Date())
    }
}

@Composable
fun StepCounterScreen(steps: Int) {
    var showHistory by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current

    if (showHistory) {
        StepHistoryScreen(context = context)
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Contador de Pasos",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "$steps",
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "¡Sigue caminando!")

            Spacer(modifier = Modifier.height(32.dp))

            Button(onClick = { showHistory = true }) {
                Text("Ver historial")
            }
        }
    }
}
