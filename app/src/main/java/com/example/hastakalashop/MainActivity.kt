package com.example.hastakalashop

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.hastakalashop.ui.ShopViewModel
import com.example.hastakalashop.ui.ShopViewModelFactory
import com.example.hastakalashop.ui.screens.AddProductScreen
import com.example.hastakalashop.ui.screens.DashboardScreen
import com.example.hastakalashop.ui.screens.IncomeLogScreen
import com.example.hastakalashop.ui.screens.QuickBillScreen
import com.example.hastakalashop.ui.theme.HastaKalaShopTheme
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // --- Firebase Connection Test ---
        val db = FirebaseFirestore.getInstance()
        val testData = hashMapOf(
            "status" to "connected",
            "device_time" to System.currentTimeMillis()
        )
        db.collection("connection_test")
            .add(testData)
            .addOnSuccessListener { 
                Log.d("FirebaseTest", "Successfully connected to Firebase Firestore!") 
            }
            .addOnFailureListener { e -> 
                Log.e("FirebaseTest", "Firebase connection failed: ${e.message}") 
            }
        // --------------------------------

        enableEdgeToEdge()
        setContent {
            val app = application as ShopApplication
            val viewModel: ShopViewModel = viewModel(
                factory = ShopViewModelFactory(app.repository)
            )
            HastaKalaShopTheme {
                MainScreen(viewModel)
            }
        }
    }
}

sealed class Screen(val route: String, val label: String, val icon: @Composable () -> Unit) {
    object QuickBill : Screen("quick_bill", "Quick Bill", { Icon(Icons.Default.ShoppingCart, contentDescription = null) })
    object Dashboard : Screen("dashboard", "Dashboard", { Icon(Icons.Default.Home, contentDescription = null) })
    object IncomeLog : Screen("income_log", "Income Log", { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) })
    object AddProduct : Screen("add_product", "Settings", { Icon(Icons.Default.Add, contentDescription = null) })
}

@Composable
fun MainScreen(viewModel: ShopViewModel) {
    val navController = rememberNavController()
    val items = listOf(
        Screen.QuickBill,
        Screen.Dashboard,
        Screen.IncomeLog,
        Screen.AddProduct
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = screen.icon,
                        label = { Text(screen.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController,
            startDestination = Screen.QuickBill.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.QuickBill.route) { QuickBillScreen(viewModel) }
            composable(Screen.Dashboard.route) { DashboardScreen(viewModel) }
            composable(Screen.IncomeLog.route) { IncomeLogScreen(viewModel) }
            composable(Screen.AddProduct.route) { 
                AddProductScreen(viewModel) {
                    navController.navigate(Screen.QuickBill.route)
                }
            }
        }
    }
}
