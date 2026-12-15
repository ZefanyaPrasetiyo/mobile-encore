package com.example.mobile_encore.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_encore.core.model.Event
import com.example.mobile_encore.data.repository.EventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class EventFilter(val label: String) {
    ALL("Semua"),
    LATEST("Terbaru"),
    UPCOMING("Akan Datang")
}

data class HomeUiState(
    val isLoading: Boolean = false,
    val events: List<Event> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: EventFilter = EventFilter.ALL,
    val errorMessage: String? = null
) {
    val filteredEvents: List<Event>
        get() = if (searchQuery.isBlank()) {
            events
        } else {
            events.filter { event ->
                event.title.contains(searchQuery, ignoreCase = true) ||
                        (event.artist?.name?.contains(searchQuery, ignoreCase = true) == true) ||
                        (event.venue?.city?.contains(searchQuery, ignoreCase = true) == true) ||
                        (event.venue?.name?.contains(searchQuery, ignoreCase = true) == true)
            }
        }

    val displayedEvents: List<Event>
        get() = when (selectedFilter) {
            EventFilter.ALL -> filteredEvents
            EventFilter.LATEST -> filteredEvents.sortedByDescending { it.formattedDate }
            EventFilter.UPCOMING -> filteredEvents.sortedBy { it.startDate }
        }
}

class HomeViewModel(
    private val eventRepository: EventRepository = EventRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeEvents()
    }

    fun loadHomeEvents() {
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
                            errorMessage = throwable.localizedMessage ?: "Gagal memuat data konser"
                        )
                    }
                }
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }
    }

    fun onFilterSelected(filter: EventFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }
}