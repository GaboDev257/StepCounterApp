package com.example.stepcounter.ui.screens

import android.graphics.Color
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.utils.ColorTemplate
import com.example.stepcounter.data.database.StepDatabase
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun StepHistoryScreen(context: android.content.Context) {
    val db = StepDatabase.getDatabase(context)
    val scope = rememberCoroutineScope()
    var entries by remember { mutableStateOf<List<BarEntry>>(emptyList()) }
    var labels by remember { mutableStateOf<List<String>>(emptyList()) }

    // Cargar datos desde la base de datos
    LaunchedEffect(Unit) {
        scope.launch {
            val steps = db.stepDao().getAllSteps().takeLast(7)
            val dateFormatter = DateTimeFormatter.ofPattern("dd/MM")

            entries = steps.mapIndexed { index, step ->
                BarEntry(index.toFloat(), step.steps.toFloat())
            }

            labels = steps.map {
                LocalDate.parse(it.date, DateTimeFormatter.ISO_DATE).format(dateFormatter)
            }
        }
    }

    // Diseño visual
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Historial de Pasos (7 días)",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (entries.isEmpty()) {
            Text("Aún no hay datos suficientes 📉")
        } else {
            AndroidView(
                factory = { context ->
                    BarChart(context).apply {
                        description.isEnabled = false
                        xAxis.apply {
                            position = XAxis.XAxisPosition.BOTTOM
                            granularity = 1f
                            setDrawGridLines(false)
                        }
                        axisLeft.setDrawGridLines(false)
                        axisRight.isEnabled = false
                        legend.isEnabled = false
                    }
                },
                update = { chart ->
                    val dataSet = BarDataSet(entries, "Pasos").apply {
                        colors = ColorTemplate.MATERIAL_COLORS.toList()
                        valueTextColor = Color.BLACK
                        valueTextSize = 12f
                    }

                    chart.data = BarData(dataSet)
                    chart.xAxis.valueFormatter =
                        com.github.mikephil.charting.formatter.IndexAxisValueFormatter(labels)
                    chart.invalidate()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            )
        }
    }
}
