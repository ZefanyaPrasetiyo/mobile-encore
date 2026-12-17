package com.example.mobile_encore.screens.ticket_qr

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_encore.core.model.Event
import com.example.mobile_encore.data.model.Ticket
import com.example.mobile_encore.data.model.TicketCategory
import com.example.mobile_encore.data.repository.AuthRepository
import com.example.mobile_encore.data.repository.TicketRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TicketQrUiState(
    val isLoading: Boolean = true,
    val ticket: Ticket? = null,
    val event: Event? = null,
    val category: TicketCategory? = null,
    val errorMessage: String? = null
)

class TicketQrViewModel(
    private val ticketRepository: TicketRepository,
    private val authRepository: AuthRepository
): ViewModel() {

    private val _uiState = MutableStateFlow(TicketQrUiState())
    val uiState: StateFlow<TicketQrUiState> = _uiState.asStateFlow()

    fun loadTicketData(ticketId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val token = authRepository.getAccessToken()
            if (token == null) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Sesi habis, silakan login ulang") }
                return@launch
            }

            val result = ticketRepository.getTicketById(ticketId, token)

            result.onSuccess { ticket ->
                android.util.Log.d("TicketQrViewModel", "Ticket loaded: ${ticket.ticketCode}")

                // Load event
                val eventResult = ticketRepository.getEventById(ticket.eventId ?: "", token)
                eventResult.onSuccess { event ->
                    android.util.Log.d("TicketQrViewModel", "Event loaded: ${event.title}")

                    // Load category
                    val categoryResult = ticketRepository.getCategoryById(ticket.categoryId ?: "", token)
                    categoryResult.onSuccess { category ->
                        android.util.Log.d("TicketQrViewModel", "Category loaded: ${category.name}")

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                ticket = ticket,
                                event = event,
                                category = category
                            )
                        }
                    }.onFailure { err ->
                        android.util.Log.e("TicketQrViewModel", "Category load failed: ${err.message}")
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                ticket = ticket,
                                event = event,
                                errorMessage = "Gagal memuat kategori tiket"
                            )
                        }
                    }
                }.onFailure { err ->
                    android.util.Log.e("TicketQrViewModel", "Event load failed: ${err.message}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            ticket = ticket,
                            errorMessage = "Gagal memuat data event"
                        )
                    }
                }
            }.onFailure { err ->
                android.util.Log.e("TicketQrViewModel", "Ticket load failed: ${err.message}")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Gagal memuat tiket"
                    )
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            application: Application,
            repository: TicketRepository = TicketRepository(),
            authRepo: AuthRepository = AuthRepository(application.applicationContext)
        ) = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return TicketQrViewModel(repository, authRepo) as T
            }
        }
    }
}
