package com.example.hastakalashop.ui.components

import android.graphics.Color
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.hastakalashop.data.BestSeller
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.utils.ColorTemplate

@Composable
fun PieChartComponent(bestSellers: List<BestSeller>) {
    AndroidView(
        modifier = Modifier
            .fillMaxSize()
            .height(300.dp),
        factory = { context ->
            PieChart(context).apply {
                description.isEnabled = false
                isDrawHoleEnabled = true
                setHoleColor(Color.WHITE)
                setEntryLabelColor(Color.BLACK)
                setEntryLabelTextSize(12f)
                legend.isEnabled = true
            }
        },
        update = { pieChart ->
            val entries = bestSellers.map { 
                PieEntry(it.count.toFloat(), "${it.productName} (${it.color})") 
            }
            val dataSet = PieDataSet(entries, "Best Selling Designs").apply {
                colors = ColorTemplate.MATERIAL_COLORS.toList()
                valueTextColor = Color.BLACK
                valueTextSize = 14f
            }
            pieChart.data = PieData(dataSet)
            pieChart.invalidate()
        }
    )
}
