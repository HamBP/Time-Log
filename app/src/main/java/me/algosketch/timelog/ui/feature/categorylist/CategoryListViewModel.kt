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
                repository.getAllLogTypesFlow(),
            ) { categories, types ->
                val counts = types.groupingBy { it.categoryId }.eachCount()
                categories.map { CategoryItem(it.id, it.name, counts[it.id] ?: 0) }
            }.collect { items ->
                _uiState.update { it.copy(categories = items) }
            }
        }
    }

    /** 드래그 중 항목을 한 칸씩 옮긴다. 화면 순서만 바꾸고 저장은 [onDragEnd]에서 한다. */
    fun onMove(from: Int, to: Int) {
        _uiState.update { state ->
            val list = state.categories
            if (from !in list.indices || to !in list.indices) return@update state
            state.copy(categories = list.toMutableList().apply { add(to, removeAt(from)) })
        }
    }

    fun onDragEnd() {
        val orderedIds = _uiState.value.categories.map { it.id }
        viewModelScope.launch { repository.reorderCategories(orderedIds) }
    }
}
