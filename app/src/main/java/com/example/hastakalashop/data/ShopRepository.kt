package com.example.hastakalashop.data

import kotlinx.coroutines.flow.Flow

class ShopRepository(private val shopDao: ShopDao) {
    val allProducts: Flow<List<Product>> = shopDao.getAllProducts()
    val allSales: Flow<List<Sale>> = shopDao.getAllSales()
    val lowStockProducts: Flow<List<Product>> = shopDao.getLowStockProducts()
    val bestSellers: Flow<List<BestSeller>> = shopDao.getBestSellers()

    suspend fun insertProduct(product: Product) = shopDao.insertProduct(product)
    suspend fun updateProduct(product: Product) = shopDao.updateProduct(product)
    suspend fun deleteProduct(product: Product) = shopDao.deleteProduct(product)
    suspend fun insertSale(sale: Sale) = shopDao.insertSale(sale)

    fun getSalesSince(startTime: Long): Flow<List<Sale>> = shopDao.getSalesSince(startTime)
}
