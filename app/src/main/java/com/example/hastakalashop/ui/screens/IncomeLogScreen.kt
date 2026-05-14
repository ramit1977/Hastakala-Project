package com.example.hastakalashop.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.hastakalashop.data.Sale
import com.example.hastakalashop.ui.ShopViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncomeLogScreen(viewModel: ShopViewModel) {
    var selectedFilter by remember { mutableStateOf("This Week") }
    val days = if (selectedFilter == "This Week") 7 else 30
    val sales by viewModel.getSalesForRange(days).collectAsState(initial = emptyList())
    
    val totalIncome = sales.sumOf { it.price }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Income Log", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedFilter == "This Week",
                onClick = { selectedFilter = "This Week" },
                label = { Text("This Week") }
            )
            FilterChip(
                selected = selectedFilter == "This Month",
                onClick = { selectedFilter = "This Month" },
                label = { Text("This Month") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Total Income", style = MaterialTheme.typography.titleMedium)
                Text("₹${String.format("%.2f", totalIncome)}", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Recent Sales", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(sales) { sale ->
                SaleItem(sale)
            }
        }
    }
}

@Composable
fun SaleItem(sale: Sale) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    val dateString = dateFormat.format(Date(sale.timestamp))

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(sale.productName, fontWeight = FontWeight.Bold)
                Text(sale.color, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Text(dateString, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Text("₹${sale.price}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}
