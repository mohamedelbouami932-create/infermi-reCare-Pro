package com.example.ui.protocols

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.ClinicalProtocol
import com.example.data.model.ProtocolCategory
import com.example.data.repository.ClinicalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ProtocolFilterOption(val labelFr: String) {
    TOUS("Tous"),
    FAVORIS("Favoris"),
    NORMES_BIO("Normes Bio"),
    GESTES_SOINS("Gestes & Soins"),
    URGENCES("Urgences")
}

data class ProtocolsUiState(
    val searchQuery: String = "",
    val selectedFilter: ProtocolFilterOption = ProtocolFilterOption.TOUS,
    val protocols: List<ClinicalProtocol> = emptyList(),
    val favoriteIds: Set<String> = emptySet()
)

class ProtocolsViewModel(private val repository: ClinicalRepository) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow(ProtocolFilterOption.TOUS)

    val uiState: StateFlow<ProtocolsUiState> = combine(
        _searchQuery,
        _selectedFilter,
        repository.favoriteProtocolIds
    ) { query, filter, favorites ->
        val normalizedQuery = query.trim().lowercase()
        val filtered = repository.protocols.filter { protocol ->
            val matchesFilter = when (filter) {
                ProtocolFilterOption.TOUS -> true
                ProtocolFilterOption.FAVORIS -> protocol.id in favorites
                ProtocolFilterOption.NORMES_BIO ->
                    protocol.category == ProtocolCategory.NORMES_BIOLOGIQUES
                ProtocolFilterOption.GESTES_SOINS ->
                    protocol.category == ProtocolCategory.GESTES_SOINS
                ProtocolFilterOption.URGENCES ->
                    protocol.category == ProtocolCategory.URGENCES
            }
            val matchesQuery = normalizedQuery.isEmpty() ||
                protocol.title.lowercase().contains(normalizedQuery) ||
                protocol.subtitle.lowercase().contains(normalizedQuery) ||
                protocol.summary.lowercase().contains(normalizedQuery) ||
                protocol.keyValues.any {
                    it.label.lowercase().contains(normalizedQuery) ||
                        it.value.lowercase().contains(normalizedQuery)
                }
            matchesFilter && matchesQuery
        }
        ProtocolsUiState(
            searchQuery = query,
            selectedFilter = filter,
            protocols = filtered,
            favoriteIds = favorites
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = ProtocolsUiState(protocols = repository.protocols)
    )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.update { query }
    }

    fun selectFilter(filter: ProtocolFilterOption) {
        _selectedFilter.update { filter }
    }

    fun toggleFavorite(protocolId: String) {
        val isFav = protocolId in uiState.value.favoriteIds
        viewModelScope.launch {
            repository.toggleFavoriteProtocol(protocolId, isFav)
        }
    }

    class Factory(private val repository: ClinicalRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProtocolsViewModel(repository) as T
        }
    }
}
