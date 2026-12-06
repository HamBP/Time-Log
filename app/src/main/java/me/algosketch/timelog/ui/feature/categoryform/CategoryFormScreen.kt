package me.algosketch.timelog.ui.feature.categoryform

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import me.algosketch.timelog.ui.theme.ErrorRed
import me.algosketch.timelog.ui.theme.Surface
import me.algosketch.timelog.ui.theme.TextPrimary
import me.algosketch.timelog.ui.theme.TextSecondary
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
        onDeleteClick = viewModel::onDeleteClick,
        onDeleteDismiss = viewModel::onDeleteDismiss,
        onDeleteConfirm = { viewModel.onDeleteConfirm(onBack) },
    )
}

@Composable
private fun CategoryFormContent(
    uiState: CategoryFormUiState,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onSave: () -> Unit,
    onDeleteClick: () -> Unit,
    onDeleteDismiss: () -> Unit,
    onDeleteConfirm: () -> Unit,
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

            if (uiState.isEditMode) {
                // 수정 모드: 삭제 버튼은 글자 크기만큼, 나머지는 저장 버튼이 차지한다.
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DeleteButton(enabled = uiState.canDelete, onClick = onDeleteClick)
                        SaveButton(
                            label = stringResource(R.string.btn_save),
                            enabled = canSave,
                            onClick = onSave,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (!uiState.canDelete) {
                        Text(
                            text = stringResource(R.string.category_delete_disabled_hint),
                            fontSize = 12.sp,
                            color = TextTertiary,
                            lineHeight = 18.sp,
                        )
                    }
                }
            } else {
                SaveButton(
                    label = stringResource(R.string.btn_add),
                    enabled = canSave,
                    onClick = onSave,
                )
            }
        }
    }

    if (uiState.showDeleteDialog) {
        AlertDialog(
            onDismissRequest = onDeleteDismiss,
            containerColor = Surface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = {
                Text(
                    text = stringResource(R.string.dialog_delete_category_title),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.dialog_delete_category_message),
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                )
            },
            confirmButton = {
                TextButton(onClick = onDeleteConfirm) {
                    Text(text = stringResource(R.string.btn_delete), fontSize = 14.sp, color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = onDeleteDismiss) {
                    Text(text = stringResource(R.string.btn_cancel), fontSize = 14.sp, color = TextSecondary)
                }
            },
        )
    }
}

/** 글자 크기만큼만 차지하는 삭제 버튼. 삭제할 수 없으면 흐리게 비활성화한다. */
@Composable
private fun DeleteButton(enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .alpha(if (enabled) 1f else 0.4f)
            .clip(RoundedCornerShape(12.dp))
            .background(ErrorRed.copy(alpha = 0.08f))
            .border(1.dp, ErrorRed.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(15.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.btn_delete),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = ErrorRed,
            lineHeight = 22.5.sp,
        )
    }
}

@Composable
private fun SaveButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.4f)
            .clip(RoundedCornerShape(12.dp))
            .background(WorkGreen.copy(alpha = 0.08f))
            .border(1.dp, WorkGreen.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(15.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = WorkGreen,
            lineHeight = 22.5.sp,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F0F11)
@Composable
private fun PreviewCategoryForm() {
    CategoryFormContent(
        uiState = CategoryFormUiState(name = "공부", isEditMode = true),
        onBack = {}, onNameChange = {}, onSave = {},
        onDeleteClick = {}, onDeleteDismiss = {}, onDeleteConfirm = {},
    )
}
