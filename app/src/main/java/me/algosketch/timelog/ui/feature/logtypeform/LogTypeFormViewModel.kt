package me.algosketch.timelog.ui.feature.logtypeform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.algosketch.timelog.data.LogRepository
import me.algosketch.timelog.ui.theme.toHex
import javax.inject.Inject

@HiltViewModel
class LogTypeFormViewModel @Inject constructor(
    private val repository: LogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LogTypeFormUiState())
    val uiState = _uiState.asStateFlow()

    private var editingId: Int? = null

    init {
        viewModelScope.launch {
            repository.getCategoriesFlow().collect { categories ->
                _uiState.update { state ->
                    // 기본 카테고리는 삭제됐을 수 있으므로, 선택값이 목록에 없으면 첫 번째 카테고리를 고른다.
                    val selected = state.selectedCategoryId.takeIf { id -> categories.any { it.id == id } }
                        ?: categories.firstOrNull()?.id
                        ?: state.selectedCategoryId
                    state.copy(
                        categories = categories.map { CategoryOption(it.id, it.name) },
                        selectedCategoryId = selected,
                    )
                }
            }
        }
    }

    /** typeId가 null이면 추가 모드, 값이 있으면 해당 타입을 불러와 수정 모드로 채운다. */
    fun load(typeId: Int?) {
        if (typeId == null) return
        editingId = typeId
        viewModelScope.launch {
            val entity = repository.getLogType(typeId) ?: return@launch
            val colorIndex = colorOptions
                .indexOfFirst { it.toHex().equals(entity.colorHex, ignoreCase = true) }
                .coerceAtLeast(0)
            val iconIndex = iconOptions.indexOf(entity.icon).coerceAtLeast(0)
            _uiState.update {
                it.copy(
                    name = entity.name,
                    selectedIconIndex = iconIndex,
                    selectedColorIndex = colorIndex,
                    includeEfficiency = entity.includeEfficiency,
                    selectedCategoryId = entity.categoryId,
                    isEditMode = true,
                    isHidden = !entity.isActive,
                )
            }
        }
    }

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    fun onIconSelect(index: Int) {
        _uiState.update { it.copy(selectedIconIndex = index) }
    }

    fun onColorSelect(index: Int) {
        _uiState.update { it.copy(selectedColorIndex = index) }
    }

    fun onEfficiencyChange(includeEfficiency: Boolean) {
        _uiState.update { it.copy(includeEfficiency = includeEfficiency) }
    }

    fun onCategorySelect(categoryId: Int) {
        _uiState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun onSave(onSaved: () -> Unit) {
        val state = _uiState.value
        if (state.name.isBlank()) return
        val colorHex = colorOptions[state.selectedColorIndex].toHex()
        val icon = iconOptions[state.selectedIconIndex]
        viewModelScope.launch {
            val id = editingId
            if (id == null) {
                repository.addLogType(state.name, colorHex, icon, state.includeEfficiency, state.selectedCategoryId)
            } else {
                repository.updateLogType(
                    id, state.name, colorHex, icon, state.includeEfficiency, state.selectedCategoryId,
                )
            }
            onSaved()
        }
    }

    /** 관련 기록 유무에 따라 삭제 또는 숨김 확인 다이얼로그를 띄운다. */
    fun onDeleteClick() {
        val id = editingId ?: return
        viewModelScope.launch {
            val dialog = if (repository.hasRelatedRecords(id)) DeleteDialog.Hide else DeleteDialog.Delete
            _uiState.update { it.copy(deleteDialog = dialog) }
        }
    }

    fun onDeleteDismiss() {
        _uiState.update { it.copy(deleteDialog = null) }
    }

    fun onDeleteConfirm(onDone: () -> Unit) {
        val id = editingId ?: return
        _uiState.update { it.copy(deleteDialog = null) }
        viewModelScope.launch {
            repository.deleteOrHideLogType(id)
            onDone()
        }
    }

    /** 숨김 타입을 화면에서 고친 내용과 함께 다시 활성화한다. */
    fun onRestore(onDone: () -> Unit) {
        val id = editingId ?: return
        val state = _uiState.value
        if (state.name.isBlank()) return
        val colorHex = colorOptions[state.selectedColorIndex].toHex()
        val icon = iconOptions[state.selectedIconIndex]
        viewModelScope.launch {
            repository.updateLogType(
                    id, state.name, colorHex, icon, state.includeEfficiency, state.selectedCategoryId,
                )
            repository.restoreLogType(id)
            onDone()
        }
    }
}
