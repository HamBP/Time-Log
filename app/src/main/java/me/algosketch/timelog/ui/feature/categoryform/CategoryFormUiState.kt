package me.algosketch.timelog.ui.feature.categoryform

data class CategoryFormUiState(
    val name: String = "",
    val isEditMode: Boolean = false,
    // 속한 로그 타입(숨김 포함)이 없고 마지막 카테고리가 아닐 때만 삭제할 수 있다.
    val canDelete: Boolean = false,
    val showDeleteDialog: Boolean = false,
)
