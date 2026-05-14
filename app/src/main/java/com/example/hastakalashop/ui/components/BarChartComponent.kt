package com.example.hastakalashop.ui.components

import android.graphics.Color
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.hastakalashop.data.Sale
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.ValueFormatter
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun BarChartComponent(sales: List<Sale>) {
    // Group sales by day
    val sdf = SimpleDateFormat("dd/MM", Locale.getDefault())
    val salesByDay = sales.groupBy { sdf.format(Date(it.timestamp)) }
        .mapValues { entry -> entry.value.sumOf { it.price } }
        .toSortedMap()

    val labels = salesByDay.keys.toList()

    AndroidView(
        modifier = Modifier
            .fillMaxSize()
            .height(250.dp),
        factory = { context ->
            BarChart(context).apply {
                description.isEnabled = false
                setDrawGridBackground(false)
                setDrawBarShadow(false)
                isHighlightFullBarEnabled = false
                
                xAxis.apply {
                    position = XAxis.XAxisPosition.BOTTOM
                    setDrawGridLines(false)
                    granularity = 1f
                    valueFormatter = object : ValueFormatter() {
                        override fun getFormattedValue(value: Float): String {
                            return labels.getOrNull(value.toInt()) ?: ""
                        }
                    }
                }
                
                axisLeft.apply {
                    setDrawGridLines(true)
                    axisMinimum = 0f
                }
                axisRight.isEnabled = false
            }
        },
        update = { barChart ->
            val entries = salesByDay.values.mapIndexed { index, total ->
                BarEntry(index.toFloat(), total.toFloat())
            }
            
            val dataSet = BarDataSet(entries, "Daily Income (₹)").apply {
                color = Color.parseColor("#4CAF50")
                valueTextSize = 10f
            }
            
            barChart.data = BarData(dataSet)
            barChart.invalidate()
        }
    )
}
