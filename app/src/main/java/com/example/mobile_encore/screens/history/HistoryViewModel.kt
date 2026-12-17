package com.example.mobile_encore.screens.history

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_encore.data.model.OrderItem
import com.example.mobile_encore.data.model.Ticket
import com.example.mobile_encore.data.model.TicketCategory
import com.example.mobile_encore.data.repository.AuthRepository
import com.example.mobile_encore.data.repository.OrderRepository
import com.example.mobile_encore.data.repository.TicketRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HistoryUiState(
    val isLoading: Boolean = true,
    val orders: List<OrderItem> = emptyList(),
    val ticketsByOrder: Map<String, List<Ticket>> = emptyMap(),
    val categories: Map<String, TicketCategory> = emptyMap(),
    val errorMessage: String? = null
)

class HistoryViewModel(
    private val orderRepository: OrderRepository,
    private val ticketRepository: TicketRepository,
    private val authRepository: AuthRepository
): ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    fun loadHistory() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val token = authRepository.getAccessToken()
            if (token == null) {
                _uiState.update { it.copy(isLoading = false) }
                return@launch
            }

            // Get orders
            val ordersResult = orderRepository.getOrdersWithAuth(token)
            ordersResult.onSuccess { orders ->
                android.util.Log.d("HistoryViewModel", "Loaded ${orders.size} orders")

                // Get tickets for each order
                val ticketsMap = mutableMapOf<String, List<Ticket>>()
                val categoriesMap = mutableMapOf<String, TicketCategory>()
                orders.forEach { order ->
                    val ticketsResult = ticketRepository.getTicketsByOrderId(order.id, token)
                    ticketsResult.onSuccess { tickets ->
                        // Filter tickets with QR code (paid or used)
                        val displayTickets = tickets.filter { (it.status == "paid" || it.status == "used") && !it.qrCode.isNullOrBlank() }
                        ticketsMap[order.id] = displayTickets

                        // Load category for each ticket
                        displayTickets.forEach { ticket ->
                            if (!categoriesMap.containsKey(ticket.categoryId)) {
                                ticketRepository.getCategoryById(ticket.categoryId, token).onSuccess { category ->
                                    categoriesMap[ticket.categoryId] = category
                                }
                            }
                        }
                    }.onFailure { err ->
                        android.util.Log.e("HistoryViewModel", "Failed to load tickets for order ${order.id}: ${err.message}")
                    }
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        orders = orders,
                        ticketsByOrder = ticketsMap,
                        categories = categoriesMap
                    )
                }
            }.onFailure { err ->
                android.util.Log.e("HistoryViewModel", "Failed to load orders: ${err.message}")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message
                    )
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            application: Application,
            orderRepo: OrderRepository = OrderRepository(),
            ticketRepo: TicketRepository = TicketRepository(),
            authRepo: AuthRepository = AuthRepository(application.applicationContext)
        ) = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return HistoryViewModel(orderRepo, ticketRepo, authRepo) as T
            }
        }
    }
}
