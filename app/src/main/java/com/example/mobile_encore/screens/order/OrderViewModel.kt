package com.example.mobile_encore.screens.order

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_encore.core.model.Event
import com.example.mobile_encore.data.model.OrderItemRequest
import com.example.mobile_encore.data.model.PaymentData
import com.example.mobile_encore.data.model.TicketCategory
import com.example.mobile_encore.data.repository.EventRepository
import com.example.mobile_encore.data.repository.OrderRepository
import com.example.mobile_encore.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OrderUiState(
    val isLoading: Boolean = false,
    val event: Event? = null,
    val ticketCategories: List<TicketCategory> = emptyList(),
    val selectedQuantities: Map<String, Int> = emptyMap(),
    val paymentData: PaymentData? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val selectedItems: List<OrderItemRequest>
        get() = selectedQuantities.map { (categoryId, quantity) ->
            OrderItemRequest(categoryId = categoryId, quantity = quantity)
        }.filter { it.quantity > 0 }

    val totalItems: Int
        get() = selectedItems.sumOf { it.quantity }

    val totalAmount: Long
        get() = ticketCategories.sumOf { category ->
            category.price * selectedQuantities.getOrDefault(category.id, 0)
        }

    val totalAmountFormatted: String
        get() = if (totalAmount <= 0L) {
            "Rp 0"
        } else {
            val formatted = totalAmount.toString().reversed().chunked(3).joinToString(".").reversed()
            "Rp $formatted"
        }
}

class OrderViewModel(
    private val eventRepository: EventRepository,
    private val orderRepository: OrderRepository,
    private val authRepository: AuthRepository
): ViewModel() {

    private val _uiState = MutableStateFlow(OrderUiState())
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()

    fun loadOrderData(eventId: String, preselectedCategoryId: String = "") {
        android.util.Log.d("OrderViewModel", "loadOrderData called with eventId: $eventId, preselectedCategoryId: $preselectedCategoryId")
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            eventRepository.getEventById(eventId)
                .onSuccess { event ->
                    android.util.Log.d("OrderViewModel", "API success, event: ${event.title}, categories: ${event.ticketCategories.size}")

                    // Follow ConcertDetail pattern: ifEmpty fallback in single chain
                    val categories = event.ticketCategories.ifEmpty {
                        eventRepository.getTicketCategoriesByEvent(eventId).getOrDefault(emptyList())
                    }

                    android.util.Log.d("OrderViewModel", "Final categories count: ${categories.size}")

                    // Preselect the category passed from ConcertDetail
                    val initialQuantities = if (preselectedCategoryId.isNotBlank() && categories.any { it.id == preselectedCategoryId }) {
                        mapOf(preselectedCategoryId to 1)
                    } else {
                        categories.map { it.id to 0 }.toMap()
                    }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            event = event,
                            ticketCategories = categories,
                            selectedQuantities = initialQuantities
                        )
                    }
                }
                .onFailure { err ->
                    android.util.Log.e("OrderViewModel", "API failed: ${err.message}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal memuat data event"
                        )
                    }
                }
        }
    }

    fun updateSelectedCategory(categoryId: String, quantity: Int) {
        if (quantity < 0) return

        _uiState.update { state ->
            val newQuantities = state.selectedQuantities.toMutableMap()
            if (quantity == 0) {
                newQuantities.remove(categoryId)
            } else {
                // Check quota
                val category = state.ticketCategories.find { it.id == categoryId }
                val maxQty = category?.quota ?: 10
                newQuantities[categoryId] = minOf(quantity, maxQty)
            }
            state.copy(selectedQuantities = newQuantities)
        }
    }

    fun getSelectedQuantity(categoryId: String): Int {
        return _uiState.value.selectedQuantities[categoryId] ?: 0
    }

    val selectedItems: List<OrderItemRequest>
        get() = uiState.value.selectedItems

    val totalItems: Int
        get() = uiState.value.totalItems

    val totalAmountFormatted: String
        get() = uiState.value.totalAmountFormatted

    fun createOrder(onPaymentUrl: (String) -> Unit) {
        val state = _uiState.value
        val items = state.selectedItems

        android.util.Log.d("OrderViewModel", "createOrder called - items: ${items.size}")
        if (items.isEmpty()) {
            android.util.Log.w("OrderViewModel", "No items, returning early")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            android.util.Log.d("OrderViewModel", "Starting order creation for event: ${state.event?.id}")

            val token = authRepository.getAccessToken()
            android.util.Log.d("OrderViewModel", "Token present: ${!token.isNullOrBlank()}")

            val result = if (!token.isNullOrBlank()) {
                android.util.Log.d("OrderViewModel", "Creating order with auth")
                orderRepository.createOrderWithAuth(state.event?.id ?: "", items, token)
            } else {
                android.util.Log.d("OrderViewModel", "Creating guest order")
                orderRepository.createOrder(state.event?.id ?: "", items)
            }

            result.onSuccess { payment ->
                android.util.Log.d("OrderViewModel", "Order success! Payment URL: ${payment.checkoutUrl}")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        paymentData = payment,
                        successMessage = "Order berhasil! Mengalihkan ke pembayaran..."
                    )
                }

                // Callback to screen to handle URL opening
                payment.checkoutUrl?.let { url ->
                    android.util.Log.d("OrderViewModel", "Calling onPaymentUrl callback with: $url")
                    onPaymentUrl(url)
                }
            }.onFailure { err ->
                android.util.Log.e("OrderViewModel", "Order failed: ${err.message}", err)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Gagal membuat order"
                    )
                }
            }
        }
    }

    fun reset() {
        _uiState.update { OrderUiState() }
    }

    companion object {
        fun provideFactory(
            application: Application,
            eventRepo: EventRepository = EventRepository(),
            orderRepo: OrderRepository = OrderRepository(),
            authRepo: AuthRepository = AuthRepository(application.applicationContext)
        ) = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return OrderViewModel(eventRepo, orderRepo, authRepo) as T
            }
        }
    }
}
