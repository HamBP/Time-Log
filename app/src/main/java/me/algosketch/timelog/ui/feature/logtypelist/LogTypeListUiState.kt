package me.algosketch.timelog.ui.feature.logtypelist

import androidx.compose.ui.graphics.Color

data class LogType(
    val name: String,
    val icon: String,
    val color: Color,
    val includeEfficiency: Boolean,
    val id: Int = 0,
    val categoryId: Int = 0,
)

data class CategoryHeader(
    val id: Int,
    val name: String,
)

/** 세션 관리에서 카테고리 이름 아래에 묶어 보여주는 활성 타입 묶음. 접기 기능은 없다. */
data class LogTypeGroup(
    val categoryName: String,
    val logTypes: List<LogType>,
)

data class LogTypeListUiState(
    val logTypes: List<LogType> = emptyList(),
    val hiddenLogTypes: List<LogType> = emptyList(),
    val categories: List<CategoryHeader> = emptyList(),
) {
    /** 카테고리 순서대로 활성 타입을 묶는다. 활성 타입이 없는 카테고리는 숨긴다. */
    val groups: List<LogTypeGroup> = categories.mapNotNull { category ->
        val types = logTypes.filter { it.categoryId == category.id }
        if (types.isEmpty()) null else LogTypeGroup(category.name, types)
    }
}
