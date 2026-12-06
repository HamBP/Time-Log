package me.algosketch.timelog.ui.feature.categorylist

data class CategoryItem(
    val id: Int,
    val name: String,
    // 이 카테고리에 속한 활성 로그 타입 수 (숨김 타입 제외)
    val typeCount: Int,
)

data class CategoryListUiState(
    val categories: List<CategoryItem> = emptyList(),
)
