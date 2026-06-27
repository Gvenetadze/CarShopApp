package com.andria.carshop

import android.app.Application
import com.andria.carshop.data.CarShopDatabase
import com.andria.carshop.repository.CarShopRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CarShopApp : Application() {

    val database by lazy { CarShopDatabase.getInstance(this) }
    val repository by lazy {
        CarShopRepository(database.carDao(), database.orderDao())
    }

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            repository.seedCarsIfEmpty()
        }
    }
}