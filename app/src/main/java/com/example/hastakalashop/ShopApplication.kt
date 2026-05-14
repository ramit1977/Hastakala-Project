package com.example.hastakalashop

import android.app.Application
import com.example.hastakalashop.data.AppDatabase
import com.example.hastakalashop.data.ShopRepository
import com.google.firebase.FirebaseApp

class ShopApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { ShopRepository(database.shopDao()) }

    override fun onCreate() {
        super.onCreate()
        // Initialize Firebase
        FirebaseApp.initializeApp(this)
    }
}
