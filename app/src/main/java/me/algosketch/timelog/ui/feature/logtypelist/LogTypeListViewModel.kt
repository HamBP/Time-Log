package me.algosketch.timelog.ui.feature.logtypelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.algosketch.timelog.data.LogRepository
import me.algosketch.timelog.data.local.entity.LogTypeEntity
import me.algosketch.timelog.ui.theme.toComposeColor
import javax.inject.Inject

@HiltViewModel
class LogTypeListViewModel @Inject constructor(
    private val repository: LogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LogTypeListUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getLogTypesFlow().collect { entities ->
                _uiState.update { state ->
                    state.copy(logTypes = entities.map { it.toDomain() })
                }
            }
        }
        viewModelScope.launch {
            repository.getCategoriesFlow().collect { categories ->
                _uiState.update { state ->
                    state.copy(categories = categories.map { CategoryHeader(it.id, it.name) })
                }
            }
        }
        viewModelScope.launch {
            repository.getHiddenLogTypesFlow().collect { entities ->
                _uiState.update { state ->
                    state.copy(hiddenLogTypes = entities.map { it.toDomain() })
                }
            }
        }
    }
}

private fun LogTypeEntity.toDomain() = LogType(
    id = id,
    name = name,
    icon = icon,
    color = colorHex.toComposeColor(),
    includeEfficiency = includeEfficiency,
    categoryId = categoryId,
)
