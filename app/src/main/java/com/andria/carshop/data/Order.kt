package com.andria.carshop.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val carName: String,
    val originalPrice: Double,
    val finalPrice: Double,
    val deliveryType: String,
    val timestamp: Long
)