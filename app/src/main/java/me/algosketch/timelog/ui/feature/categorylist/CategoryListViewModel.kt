package me.algosketch.timelog.ui.feature.categorylist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.algosketch.timelog.data.LogRepository
import javax.inject.Inject

@HiltViewModel
class CategoryListViewModel @Inject constructor(
    private val repository: LogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryListUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.getCategoriesFlow(),
                repository.getLogTypesFlow(),
            ) { categories, activeTypes ->
                val counts = activeTypes.groupingBy { it.categoryId }.eachCount()
                categories.map { CategoryItem(it.id, it.name, counts[it.id] ?: 0) }
            }.collect { items ->
                _uiState.update { it.copy(categories = items) }
            }
        }
    }
}
