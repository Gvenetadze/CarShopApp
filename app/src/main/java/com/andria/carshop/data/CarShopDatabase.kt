package com.andria.carshop.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Car::class, Order::class],
    version = 1,
    exportSchema = false
)
abstract class CarShopDatabase : RoomDatabase() {

    abstract fun carDao(): CarDao
    abstract fun orderDao(): OrderDao

    companion object {
        @Volatile
        private var INSTANCE: CarShopDatabase? = null

        fun getInstance(context: Context): CarShopDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CarShopDatabase::class.java,
                    "carshop_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}