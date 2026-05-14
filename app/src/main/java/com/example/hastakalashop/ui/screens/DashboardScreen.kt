package com.example.hastakalashop.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.hastakalashop.ui.ShopViewModel
import com.example.hastakalashop.ui.components.BarChartComponent
import com.example.hastakalashop.ui.components.PieChartComponent

@Composable
fun DashboardScreen(viewModel: ShopViewModel) {
    val bestSellers by viewModel.bestSellers.collectAsState()
    val lowStockProducts by viewModel.lowStockProducts.collectAsState()
    val allSales by viewModel.getSalesForRange(7).collectAsState(initial = emptyList())

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Dashboard", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }

        // 1. Pie Chart - Best Sellers
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Most Popular Designs", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (bestSellers.isEmpty()) {
                        Box(modifier = Modifier.height(150.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("No popularity data")
                        }
                    } else {
                        PieChartComponent(bestSellers)
                    }
                }
            }
        }

        // 2. Bar Chart - Sales Analytics
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Income Analytics (Last 7 Days)", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (allSales.isEmpty()) {
                        Box(modifier = Modifier.height(150.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("No sales income recorded")
                        }
                    } else {
                        BarChartComponent(allSales)
                    }
                }
            }
        }

        // 3. Stock Alerts
        item {
            Text("Stock Alerts", style = MaterialTheme.typography.titleLarge)
        }

        if (lowStockProducts.isEmpty()) {
            item {
                Text("All stock levels are healthy.", color = Color.Gray)
            }
        } else {
            items(lowStockProducts) { product ->
                StockAlertItem(product)
            }
        }
    }
}

@Composable
fun StockAlertItem(product: com.example.hastakalashop.data.Product) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Red)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("${product.name} (${product.color})", fontWeight = FontWeight.Bold)
                Text("Only ${product.stock} left — Time to make more.", color = Color.Red)
            }
        }
    }
}
