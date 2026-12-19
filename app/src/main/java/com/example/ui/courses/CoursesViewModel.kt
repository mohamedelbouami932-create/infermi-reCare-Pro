package com.example.ui.courses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.CourseCategory
import com.example.data.model.NursingCourse
import com.example.data.repository.ClinicalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class CourseFilterOption(val labelFr: String) {
    TOUS("Tous"),
    FAVORIS("Favoris"),
    SOINS_DE_BASE("Soins de base"),
    PARAMETRES_VITAUX("Paramètres vitaux"),
    SIGNES_CLINIQUES("Signes"),
    PATHOLOGIES("Pathologies"),
    MEDICAMENTS("Médicaments"),
    NORMES_BIOLOGIQUES("Normes Bio"),
    GESTES_SOINS("Gestes & Soins"),
    URGENCES("Urgences")
}

data class CoursesUiState(
    val searchQuery: String = "",
    val selectedFilter: CourseFilterOption = CourseFilterOption.TOUS,
    val courses: List<NursingCourse> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val completedIds: Set<String> = emptySet(),
    val categoryCounts: Map<CourseCategory, Int> = emptyMap(),
    val totalCoursesCount: Int = 0
) {
    val completedCount: Int
        get() = completedIds.size
    val progressFraction: Float
        get() = if (totalCoursesCount > 0) {
            (completedCount.toFloat() / totalCoursesCount.toFloat()).coerceIn(0f, 1f)
        } else 0f
}

class CoursesViewModel(private val repository: ClinicalRepository) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    private val _selectedFilter = MutableStateFlow(CourseFilterOption.TOUS)

    private val countsByCategory: Map<CourseCategory, Int> =
        CourseCategory.entries.associateWith { cat ->
            repository.courses.count { it.category == cat }
        }
    private val validCourseIds: Set<String> = repository.courses.map { it.id }.toSet()
    private val totalCount = repository.courses.size

    val uiState: StateFlow<CoursesUiState> = combine(
        _searchQuery,
        _selectedFilter,
        repository.favoriteProtocolIds,
        repository.completedCourseIds
    ) { query, filter, favorites, rawCompleted ->
        val completed = rawCompleted.intersect(validCourseIds)
        val normalizedQuery = query.trim().lowercase()
        val filtered = repository.courses.filter { course ->
            val matchesFilter = when (filter) {
                CourseFilterOption.TOUS -> true
                CourseFilterOption.FAVORIS -> course.id in favorites
                CourseFilterOption.SOINS_DE_BASE -> course.category == CourseCategory.SOINS_DE_BASE
                CourseFilterOption.PARAMETRES_VITAUX -> course.category == CourseCategory.PARAMETRES_VITAUX
                CourseFilterOption.SIGNES_CLINIQUES -> course.category == CourseCategory.SIGNES_CLINIQUES
                CourseFilterOption.PATHOLOGIES -> course.category == CourseCategory.PATHOLOGIES
                CourseFilterOption.MEDICAMENTS -> course.category == CourseCategory.MEDICAMENTS
                CourseFilterOption.NORMES_BIOLOGIQUES -> course.category == CourseCategory.NORMES_BIOLOGIQUES
                CourseFilterOption.GESTES_SOINS -> course.category == CourseCategory.GESTES_SOINS
                CourseFilterOption.URGENCES -> course.category == CourseCategory.URGENCES
            }
            val matchesQuery = normalizedQuery.isEmpty() ||
                course.title.lowercase().contains(normalizedQuery) ||
                course.subtitle.lowercase().contains(normalizedQuery) ||
                course.category.labelFr.lowercase().contains(normalizedQuery) ||
                course.essentialTakeaway.lowercase().contains(normalizedQuery) ||
                course.sections.any { section ->
                    section.heading.lowercase().contains(normalizedQuery) ||
                        section.bullets.any { it.lowercase().contains(normalizedQuery) } ||
                        section.keyValues.any {
                            it.label.lowercase().contains(normalizedQuery) ||
                                it.value.lowercase().contains(normalizedQuery)
                        }
                }
            matchesFilter && matchesQuery
        }
        CoursesUiState(
            searchQuery = query,
            selectedFilter = filter,
            courses = filtered,
            favoriteIds = favorites,
            completedIds = completed,
            categoryCounts = countsByCategory,
            totalCoursesCount = totalCount
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = CoursesUiState(
            courses = repository.courses,
            completedIds = repository.completedCourseIds.value.intersect(validCourseIds),
            categoryCounts = countsByCategory,
            totalCoursesCount = totalCount
        )
    )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.update { query }
    }

    fun selectFilter(filter: CourseFilterOption) {
        _selectedFilter.update { filter }
    }

    fun toggleFavorite(courseId: String) {
        val isFav = courseId in uiState.value.favoriteIds
        viewModelScope.launch {
            repository.toggleFavoriteProtocol(courseId, isFav)
        }
    }

    fun toggleCompleted(courseId: String) {
        repository.toggleCourseCompleted(courseId)
    }

    class Factory(private val repository: ClinicalRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CoursesViewModel(repository) as T
        }
    }
}
