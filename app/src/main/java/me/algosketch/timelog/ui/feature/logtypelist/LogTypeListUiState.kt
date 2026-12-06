package me.algosketch.timelog.ui.feature.logtypelist

import androidx.compose.ui.graphics.Color

data class LogType(
    val name: String,
    val icon: String,
    val color: Color,
    val includeEfficiency: Boolean,
    val id: Int = 0,
)

data class LogTypeListUiState(
    val logTypes: List<LogType> = emptyList(),
    val hiddenLogTypes: List<LogType> = emptyList(),
)
