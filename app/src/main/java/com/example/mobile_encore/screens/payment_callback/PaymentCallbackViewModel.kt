package com.example.mobile_encore.screens.payment_callback

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_encore.data.repository.AuthRepository
import com.example.mobile_encore.data.repository.OrderRepository
import com.example.mobile_encore.data.repository.PaymentRepository
import com.example.mobile_encore.data.repository.TicketRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PaymentStatus {
    SUCCESS,
    FAILED,
    PENDING,
    UNKNOWN
}

data class PaymentCallbackUiState(
    val isLoading: Boolean = true,
    val paymentStatus: PaymentStatus? = null,
    val orderId: String? = null,
    val ticketId: String? = null,
    val errorMessage: String? = null
)

class PaymentCallbackViewModel(
    private val paymentRepository: PaymentRepository,
    private val orderRepository: OrderRepository,
    private val authRepository: AuthRepository,
    private val ticketRepository: TicketRepository = TicketRepository()
): ViewModel() {

    private val _uiState = MutableStateFlow(PaymentCallbackUiState())
    val uiState: StateFlow<PaymentCallbackUiState> = _uiState.asStateFlow()

    fun loadPaymentStatus(orderId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val token = authRepository.getAccessToken()
            val result = if (!token.isNullOrBlank()) {
                paymentRepository.getPaymentByOrderIdAuth(orderId, token)
            } else {
                paymentRepository.getPaymentByOrderId(orderId)
            }

            result.onSuccess { payment ->
                val status = when (payment.status) {
                    "paid" -> PaymentStatus.SUCCESS
                    "failed" -> PaymentStatus.FAILED
                    "expired" -> PaymentStatus.FAILED
                    "pending" -> PaymentStatus.PENDING
                    "cancel" -> PaymentStatus.FAILED
                    else -> PaymentStatus.UNKNOWN
                }

                // If paid, fetch first ticket
                var ticketId: String? = null
                if (status == PaymentStatus.SUCCESS && !token.isNullOrBlank()) {
                    val ticketsResult = ticketRepository.getTicketsByOrderId(orderId, token)
                    ticketsResult.onSuccess { tickets ->
                        ticketId = tickets.firstOrNull()?.id
                        android.util.Log.d("PaymentCallbackViewModel", "Found ticket: $ticketId")
                    }.onFailure { err ->
                        android.util.Log.e("PaymentCallbackViewModel", "Failed to fetch tickets: ${err.message}")
                    }
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        paymentStatus = status,
                        orderId = orderId,
                        ticketId = ticketId
                    )
                }
            }.onFailure { err ->
                android.util.Log.e("PaymentCallbackViewModel", "Failed to load payment: ${err.message}")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        paymentStatus = PaymentStatus.UNKNOWN,
                        errorMessage = err.message
                    )
                }
            }
        }
    }

    fun retryPayment(orderId: String) {
        loadPaymentStatus(orderId)
    }

    companion object {
        fun provideFactory(
            application: Application,
            paymentRepo: PaymentRepository = PaymentRepository(),
            orderRepo: OrderRepository = OrderRepository(),
            authRepo: AuthRepository = AuthRepository(application.applicationContext)
        ) = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return PaymentCallbackViewModel(paymentRepo, orderRepo, authRepo) as T
            }
        }
    }
}
