package com.gtavi.companion.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gtavi.companion.core.auth.AuthHelper
import com.gtavi.companion.core.data.model.MapLocation
import com.gtavi.companion.core.data.repository.MapRepository
import com.gtavi.companion.core.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MapUiState(
    val locations: List<MapLocation> = emptyList(),
    val isPro: Boolean = false,
    val searchQuery: String = "",
    val selectedCategory: String = "all",
    val bookmarkedIds: Set<String> = emptySet(),
    val selectedLocation: MapLocation? = null,
    val isLoading: Boolean = true
)

@HiltViewModel
class MapViewModel @Inject constructor(
    private val mapRepository: MapRepository,
    private val userRepository: UserRepository,
    private val authHelper: AuthHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    val filteredLocations: StateFlow<List<MapLocation>> = _uiState.map { state ->
        val query = state.searchQuery.trim().lowercase()
        val cat = state.selectedCategory.lowercase()
        state.locations.filter { loc ->
            val matchesCategory = (cat == "all" || loc.category.lowercase() == cat)
            val matchesQuery = query.isBlank() ||
                loc.name.lowercase().contains(query) ||
                loc.description.lowercase().contains(query)
            matchesCategory && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        observeLocations()
        observeUser()
    }

    private fun observeLocations() {
        viewModelScope.launch {
            mapRepository.getFreeLocations().collect { locs ->
                _uiState.update { it.copy(locations = locs, isLoading = false) }
            }
        }
    }

    private fun observeUser() {
        val uid = authHelper.currentUid ?: return
        viewModelScope.launch {
            userRepository.observeUserById(uid).collect { user ->
                val isPro = user?.isPro ?: false
                _uiState.update { it.copy(isPro = isPro) }
                if (isPro) {
                    mapRepository.getAllLocations().collect { locs ->
                        _uiState.update { s -> s.copy(locations = locs) }
                    }
                }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun selectLocation(location: MapLocation?) {
        _uiState.update { it.copy(selectedLocation = location) }
    }

    fun toggleBookmark(id: String) {
        _uiState.update { state ->
            val newBookmarks = if (id in state.bookmarkedIds) {
                state.bookmarkedIds - id
            } else {
                state.bookmarkedIds + id
            }
            state.copy(bookmarkedIds = newBookmarks)
        }
    }
}
