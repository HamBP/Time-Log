package me.algosketch.timelog.ui.feature.categoryform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import me.algosketch.timelog.data.LogRepository
import javax.inject.Inject

@HiltViewModel
class CategoryFormViewModel @Inject constructor(
    private val repository: LogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryFormUiState())
    val uiState = _uiState.asStateFlow()

    private var editingId: Int? = null

    /** categoryId가 null이면 추가 모드, 값이 있으면 해당 카테고리를 불러와 수정 모드로 채운다. */
    fun load(categoryId: Int?) {
        if (categoryId == null) return
        editingId = categoryId
        viewModelScope.launch {
            val entity = repository.getCategory(categoryId) ?: return@launch
            _uiState.update { it.copy(name = entity.name, isEditMode = true) }
        }
    }

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name) }
    }

    fun onSave(onSaved: () -> Unit) {
        val name = _uiState.value.name.trim()
        if (name.isEmpty()) return
        viewModelScope.launch {
            val id = editingId
            if (id == null) repository.addCategory(name) else repository.updateCategory(id, name)
            onSaved()
        }
    }
}
