package com.example.hastakalashop.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.hastakalashop.data.BestSeller
import com.example.hastakalashop.data.Product
import com.example.hastakalashop.data.Sale
import com.example.hastakalashop.data.ShopRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class ShopViewModel(private val repository: ShopRepository) : ViewModel() {

    val allProducts: StateFlow<List<Product>> = repository.allProducts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val lowStockProducts: StateFlow<List<Product>> = repository.lowStockProducts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val bestSellers: StateFlow<List<BestSeller>> = repository.bestSellers.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun sellProduct(product: Product) {
        viewModelScope.launch {
            if (product.stock > 0) {
                repository.updateProduct(product.copy(stock = product.stock - 1))
                repository.insertSale(
                    Sale(
                        productId = product.id,
                        productName = product.name,
                        color = product.color,
                        price = product.price
                    )
                )
            }
        }
    }

    fun addProduct(product: Product) {
        viewModelScope.launch {
            repository.insertProduct(product)
        }
    }

    fun seedSampleData() {
        viewModelScope.launch {
            val samples = listOf(
                Product(name = "Banana Fiber Bag", category = "Bag", color = "Natural", price = 450.0, stock = 12),
                Product(name = "Keychain", category = "Craft", color = "Red", price = 50.0, stock = 3),
                Product(name = "Keychain", category = "Craft", color = "Blue", price = 50.0, stock = 20),
                Product(name = "Jute Basket", category = "Home", color = "Brown", price = 300.0, stock = 8)
            )
            samples.forEach { repository.insertProduct(it) }
            
            // Log some fake sales for the chart
            repeat(10) { repository.insertSale(Sale(productId = 1, productName = "Banana Fiber Bag", color = "Natural", price = 450.0)) }
            repeat(5) { repository.insertSale(Sale(productId = 2, productName = "Keychain", color = "Red", price = 50.0)) }
        }
    }

    fun getSalesForRange(days: Int): Flow<List<Sale>> {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -days)
        return repository.getSalesSince(calendar.timeInMillis)
    }
}

class ShopViewModelFactory(private val repository: ShopRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ShopViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ShopViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
