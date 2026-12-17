package com.example.mobile_encore.screens.event

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_encore.core.model.Event
import com.example.mobile_encore.data.repository.EventRepository
import com.example.mobile_encore.screens.home.EventFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EventUiState(
    val isLoading: Boolean = false,
    val events: List<Event> = emptyList(),
    val selectedFilter: EventFilter = EventFilter.ALL,
    val errorMessage: String? = null
) {
    val featuredEvent: Event?
        get() = events.firstOrNull()

    val displayedEvents: List<Event>
        get() = when (selectedFilter) {
            EventFilter.ALL -> events
            EventFilter.LATEST -> events.sortedByDescending { it.formattedDate }
            EventFilter.UPCOMING -> events.sortedBy { it.startDate }
        }
}

class EventViewModel(
    private val eventRepository: EventRepository = EventRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(EventUiState(isLoading = true))
    val uiState: StateFlow<EventUiState> = _uiState.asStateFlow()

    init {
        loadEvents()
    }

    fun loadEvents() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            eventRepository.getPublishedEvents()
                .onSuccess { fetchedEvents ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            events = fetchedEvents,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            errorMessage = throwable.localizedMessage ?: "Gagal memuat data event"
                        )
                    }
                }
        }
    }

    fun onFilterSelected(filter: EventFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }
}
