package com.andria.carshop.repository

import com.andria.carshop.data.Car
import com.andria.carshop.data.CarDao
import com.andria.carshop.data.Order
import com.andria.carshop.data.OrderDao
import kotlinx.coroutines.flow.Flow

class CarShopRepository(
    private val carDao: CarDao,
    private val orderDao: OrderDao
) {

    fun getAllCars(): Flow<List<Car>> = carDao.getAllCars()

    suspend fun getCarById(carId: Int): Car? = carDao.getCarById(carId)

    suspend fun seedCarsIfEmpty() {
        if (carDao.getCount() == 0) {
            carDao.insertCars(initialCars)
        }
    }

    fun getAllOrders(): Flow<List<Order>> = orderDao.getAllOrders()

    suspend fun placeOrder(order: Order) {
        orderDao.insertOrder(order)
    }

    companion object {
        private val initialCars = listOf(
            Car(name = "BMW M3 (F80)", price = 38000.0, imageName = "bmw"),
            Car(name = "Mercedes-Benz CLA-Class", price = 46400.0, imageName = "mercedes"),
            Car(name = "Porsche 911 GT3 RS", price = 189000.0, imageName = "porsche"),
            Car(name = "Ferrari 488 Spider", price = 260000.0, imageName = "ferrari")
        )
    }
}