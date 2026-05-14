package com.example.hastakalashop.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ShopDao {
    // Product queries
    @Query("SELECT * FROM products")
    fun getAllProducts(): Flow<List<Product>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    @Update
    suspend fun updateProduct(product: Product)

    @Delete
    suspend fun deleteProduct(product: Product)

    @Query("SELECT * FROM products WHERE stock <= 5")
    fun getLowStockProducts(): Flow<List<Product>>

    // Sale queries
    @Query("SELECT * FROM sales ORDER BY timestamp DESC")
    fun getAllSales(): Flow<List<Sale>>

    @Insert
    suspend fun insertSale(sale: Sale)

    @Query("SELECT * FROM sales WHERE timestamp >= :startTime")
    fun getSalesSince(startTime: Long): Flow<List<Sale>>
    
    @Query("SELECT productName, color, COUNT(*) as count FROM sales GROUP BY productName, color ORDER BY count DESC")
    fun getBestSellers(): Flow<List<BestSeller>>
}

data class BestSeller(
    val productName: String,
    val color: String,
    val count: Int
)
