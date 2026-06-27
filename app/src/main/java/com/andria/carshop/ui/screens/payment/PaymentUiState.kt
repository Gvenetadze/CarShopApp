package com.andria.carshop.ui.screens.payment

import com.andria.carshop.data.Car

enum class DeliveryType(val label: String, val fee: Double) {
    STANDARD("Standard", 0.0),
    EXPRESS("Express", 1700.0)
}

data class PaymentUiState(
    val car: Car? = null,
    val delivery: DeliveryType = DeliveryType.STANDARD,
    val isLoading: Boolean = true
) {
    val originalPrice: Double get() = car?.price ?: 0.0
    val discount: Double get() = originalPrice * 0.05
    val discountedPrice: Double get() = originalPrice - discount
    val deliveryFee: Double get() = delivery.fee
    val finalPrice: Double get() = discountedPrice + deliveryFee
}