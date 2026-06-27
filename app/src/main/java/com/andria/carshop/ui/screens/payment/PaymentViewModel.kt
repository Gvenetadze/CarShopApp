package com.andria.carshop.ui.screens.payment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.andria.carshop.data.Order
import com.andria.carshop.repository.CarShopRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PaymentViewModel(
    private val repository: CarShopRepository,
    carId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaymentUiState())
    val uiState: StateFlow<PaymentUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val car = repository.getCarById(carId)
            _uiState.update { it.copy(car = car, isLoading = false) }
        }
    }

    fun selectDelivery(type: DeliveryType) {
        _uiState.update { it.copy(delivery = type) }
    }

    fun placeOrder(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val state = _uiState.value
            val car = state.car ?: return@launch
            val order = Order(
                carName = car.name,
                originalPrice = state.originalPrice,
                finalPrice = state.finalPrice,
                deliveryType = state.delivery.label,
                timestamp = System.currentTimeMillis()
            )
            repository.placeOrder(order)
            onSuccess()
        }
    }
}