package com.example.mobile_encore.screens.payment

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_encore.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PaymentViewModel(
    private val authRepository: AuthRepository
): ViewModel() {

    private val _uiState = MutableStateFlow(PaymentUiState())
    val uiState: StateFlow<PaymentUiState> = _uiState.asStateFlow()

    fun setPaymentUrl(url: String) {
        viewModelScope.launch {
            _uiState.value = PaymentUiState(paymentUrl = url)
        }
    }

    companion object {
        fun provideFactory(
            application: Application,
            authRepo: AuthRepository = AuthRepository(application.applicationContext)
        ) = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return PaymentViewModel(authRepo) as T
            }
        }
    }
}

data class PaymentUiState(
    val paymentUrl: String? = null
)
