package me.algosketch.timelog.ui.feature.categorylist

data class CategoryItem(
    val id: Int,
    val name: String,
    // 이 카테고리에 속한 로그 타입 수 (숨김 타입 포함. 0이어야 삭제할 수 있다)
    val typeCount: Int,
)

data class CategoryListUiState(
    // 화면에 보이는 순서. 드래그 중에는 DB보다 먼저 바뀌고, 드래그를 놓을 때 저장한다.
    val categories: List<CategoryItem> = emptyList(),
)
