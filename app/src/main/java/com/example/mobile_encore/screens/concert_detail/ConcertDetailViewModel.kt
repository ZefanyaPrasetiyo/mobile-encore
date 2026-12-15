package com.example.mobile_encore.screens.concert_detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mobile_encore.core.model.Event
import com.example.mobile_encore.data.model.TicketCategory
import com.example.mobile_encore.data.repository.EventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ConcertDetailUiState(
    val isLoading: Boolean = true,
    val event: Event? = null,
    val ticketCategories: List<TicketCategory> = emptyList(),
    val selectedCategoryIndex: Int = 0,
    val errorMessage: String? = null
) {
    val selectedCategory: TicketCategory?
        get() = ticketCategories.getOrNull(selectedCategoryIndex)

    val totalTicketQuota: Int
        get() = ticketCategories.sumOf { it.quota }
}

class ConcertDetailViewModel(
    private val eventId: String,
    private val eventRepository: EventRepository = EventRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConcertDetailUiState(isLoading = true))
    val uiState: StateFlow<ConcertDetailUiState> = _uiState.asStateFlow()

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            eventRepository.getEventById(eventId)
                .onSuccess { fetchedEvent ->
                    val categories = fetchedEvent.ticketCategories.ifEmpty {
                        eventRepository.getTicketCategoriesByEvent(eventId).getOrDefault(emptyList())
                    }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            event = fetchedEvent,
                            ticketCategories = categories,
                            selectedCategoryIndex = 0,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.localizedMessage ?: "Gagal memuat detail konser"
                        )
                    }
                }
        }
    }

    fun onCategorySelected(index: Int) {
        if (index in _uiState.value.ticketCategories.indices) {
            _uiState.update { it.copy(selectedCategoryIndex = index) }
        }
    }

    companion object {
        fun provideFactory(
            eventId: String,
            repository: EventRepository = EventRepository()
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ConcertDetailViewModel(eventId, repository) as T
            }
        }
    }
}