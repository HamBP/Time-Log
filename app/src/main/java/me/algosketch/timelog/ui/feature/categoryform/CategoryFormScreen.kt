package me.algosketch.timelog.ui.feature.categoryform

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.algosketch.timelog.R
import me.algosketch.timelog.ui.component.TimeLogAppBar
import me.algosketch.timelog.ui.theme.Background
import me.algosketch.timelog.ui.theme.Surface
import me.algosketch.timelog.ui.theme.TextPrimary
import me.algosketch.timelog.ui.theme.TextTertiary
import me.algosketch.timelog.ui.theme.WorkGreen

private val cardBorderColor = Color.White.copy(alpha = 0.06f)

@Composable
fun CategoryFormScreen(
    categoryId: Int? = null,
    onBack: () -> Unit = {},
    viewModel: CategoryFormViewModel = hiltViewModel(),
) {
    LaunchedEffect(categoryId) { viewModel.load(categoryId) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CategoryFormContent(
        uiState = uiState,
        onBack = onBack,
        onNameChange = viewModel::onNameChange,
        onSave = { viewModel.onSave(onBack) },
    )
}

@Composable
private fun CategoryFormContent(
    uiState: CategoryFormUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    val title = stringResource(
        if (uiState.isEditMode) R.string.category_edit_title else R.string.category_add_title
    )
    val canSave = uiState.name.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
    ) {
        TimeLogAppBar(title = title, onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Surface)
                    .border(1.dp, cardBorderColor, RoundedCornerShape(12.dp))
                    .padding(17.dp)
            ) {
                Text(
                    text = stringResource(R.string.field_name),
                    fontSize = 12.sp,
                    letterSpacing = 0.72.sp,
                    color = TextTertiary,
                    lineHeight = 18.sp,
                )
                Spacer(modifier = Modifier.height(10.dp))
                BasicTextField(
                    value = uiState.name,
                    onValueChange = onNameChange,
                    singleLine = true,
                    textStyle = TextStyle(fontSize = 14.sp, color = TextPrimary),
                    cursorBrush = SolidColor(WorkGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(43.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Background)
                        .border(1.dp, cardBorderColor, RoundedCornerShape(8.dp))
                        .padding(horizontal = 13.dp, vertical = 11.dp),
                    decorationBox = { innerTextField ->
                        Box {
                            if (uiState.name.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.category_name_hint),
                                    fontSize = 14.sp,
                                    color = TextPrimary.copy(alpha = 0.5f),
                                )
                            }
                            innerTextField()
                        }
                    }
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (canSave) 1f else 0.4f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(WorkGreen.copy(alpha = 0.08f))
                    .border(1.dp, WorkGreen.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .clickable(enabled = canSave, onClick = onSave)
                    .padding(15.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(if (uiState.isEditMode) R.string.btn_save else R.string.btn_add),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = WorkGreen,
                    lineHeight = 22.5.sp,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F0F11)
@Composable
private fun PreviewCategoryForm() {
    CategoryFormContent(
        uiState = CategoryFormUiState(name = "공부", isEditMode = true),
        onBack = {}, onNameChange = {}, onSave = {},
    )
}
