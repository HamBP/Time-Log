package me.algosketch.timelog.ui.feature.categorylist

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.algosketch.timelog.R
import me.algosketch.timelog.ui.component.TimeLogAppBar
import me.algosketch.timelog.ui.theme.Background
import me.algosketch.timelog.ui.theme.Surface
import me.algosketch.timelog.ui.theme.TextPrimary
import me.algosketch.timelog.ui.theme.TextSecondary
import me.algosketch.timelog.ui.theme.TextTertiary

private val cardBorderColor = Color.White.copy(alpha = 0.06f)

@Composable
fun CategoryListScreen(
    onBack: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onEditClick: (Int) -> Unit = {},
    viewModel: CategoryListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CategoryListContent(
        uiState = uiState,
        onBack = onBack,
        onAddClick = onAddClick,
        onEditClick = onEditClick,
        onMove = viewModel::onMove,
        onDragEnd = viewModel::onDragEnd,
    )
}

@Composable
private fun CategoryListContent(
    uiState: CategoryListUiState,
    onBack: () -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (Int) -> Unit,
    onMove: (from: Int, to: Int) -> Unit,
    onDragEnd: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
    ) {
        TimeLogAppBar(title = stringResource(R.string.manage_category_title), onBack = onBack)

        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            Text(
                text = stringResource(R.string.category_section_title),
                fontSize = 12.sp,
                letterSpacing = 0.72.sp,
                color = TextTertiary,
                lineHeight = 18.sp,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReorderableCategoryList(
                    categories = uiState.categories,
                    itemSpacingPx = with(LocalDensity.current) { 8.dp.toPx() },
                    onEditClick = onEditClick,
                    onMove = onMove,
                    onDragEnd = onDragEnd,
                )

                AddCategoryButton(onClick = onAddClick)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * 햄버거 핸들을 끌어 순서를 바꾸는 목록. 끄는 항목은 손가락을 따라 움직이고, 이웃 항목 높이의 절반을 넘으면
 * 그 자리와 바꾼다. 항목은 id로 key를 잡아 순서가 바뀌어도 드래그 제스처가 끊기지 않게 한다.
 */
@Composable
private fun ReorderableCategoryList(
    categories: List<CategoryItem>,
    itemSpacingPx: Float,
    onEditClick: (Int) -> Unit,
    onMove: (from: Int, to: Int) -> Unit,
    onDragEnd: () -> Unit,
) {
    val currentCategories by rememberUpdatedState(categories)
    val heights = remember { mutableStateMapOf<Int, Int>() }
    var draggingId by remember { mutableStateOf<Int?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        categories.forEach { category ->
            key(category.id) {
                val isDragging = draggingId == category.id
                CategoryCard(
                    category = category,
                    onEditClick = { onEditClick(category.id) },
                    modifier = Modifier
                        .onSizeChanged { heights[category.id] = it.height }
                        .zIndex(if (isDragging) 1f else 0f)
                        .graphicsLayer {
                            translationY = if (isDragging) dragOffset else 0f
                            shadowElevation = if (isDragging) 8.dp.toPx() else 0f
                            shape = RoundedCornerShape(12.dp)
                        },
                    handleModifier = Modifier.pointerInput(category.id) {
                        detectDragGestures(
                            onDragStart = {
                                draggingId = category.id
                                dragOffset = 0f
                            },
                            onDragEnd = {
                                draggingId = null
                                dragOffset = 0f
                                onDragEnd()
                            },
                            onDragCancel = {
                                draggingId = null
                                dragOffset = 0f
                                onDragEnd()
                            },
                            onDrag = { change, amount ->
                                change.consume()
                                dragOffset += amount.y
                                val list = currentCategories
                                val index = list.indexOfFirst { it.id == category.id }
                                if (index < 0) return@detectDragGestures
                                if (dragOffset > 0 && index < list.lastIndex) {
                                    val step = (heights[list[index + 1].id] ?: 0) + itemSpacingPx
                                    if (dragOffset > step / 2) {
                                        onMove(index, index + 1)
                                        dragOffset -= step
                                    }
                                } else if (dragOffset < 0 && index > 0) {
                                    val step = (heights[list[index - 1].id] ?: 0) + itemSpacingPx
                                    if (-dragOffset > step / 2) {
                                        onMove(index, index - 1)
                                        dragOffset += step
                                    }
                                }
                            },
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun CategoryCard(
    category: CategoryItem,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
    handleModifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Surface)
            .border(1.dp, cardBorderColor, RoundedCornerShape(12.dp))
            .padding(17.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 드래그 핸들. 터치 영역을 넉넉히 잡는다.
        Box(
            modifier = handleModifier.size(40.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = stringResource(R.string.cd_reorder),
                modifier = Modifier.size(20.dp),
                tint = TextTertiary
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = category.name,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                lineHeight = 22.5.sp
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = stringResource(R.string.category_type_count, category.typeCount),
                fontSize = 12.sp,
                color = TextTertiary,
                lineHeight = 18.sp
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Color.White.copy(alpha = 0.03f))
                .border(1.dp, cardBorderColor, RoundedCornerShape(6.dp))
                .clickable(onClick = onEditClick)
                .padding(horizontal = 13.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.btn_edit),
                fontSize = 12.sp,
                color = TextSecondary,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun AddCategoryButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.02f),
                    cornerRadius = CornerRadius(12.dp.toPx())
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.15f),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(8.dp.toPx(), 4.dp.toPx())
                        )
                    ),
                    cornerRadius = CornerRadius(12.dp.toPx())
                )
            }
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(15.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.btn_add_category),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = TextSecondary,
            lineHeight = 19.5.sp
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F0F11)
@Composable
private fun PreviewCategoryList() {
    CategoryListContent(
        uiState = CategoryListUiState(
            categories = listOf(
                CategoryItem(1, "기본", 2),
                CategoryItem(2, "공부", 0),
            )
        ),
        onBack = {}, onAddClick = {}, onEditClick = {}, onMove = { _, _ -> }, onDragEnd = {},
    )
}
