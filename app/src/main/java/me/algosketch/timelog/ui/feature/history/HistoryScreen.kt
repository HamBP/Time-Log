package me.algosketch.timelog.ui.feature.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import me.algosketch.timelog.R
import me.algosketch.timelog.ui.component.TabTitle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import me.algosketch.timelog.ui.theme.Background
import me.algosketch.timelog.ui.theme.RestOrange
import me.algosketch.timelog.ui.theme.Surface
import me.algosketch.timelog.ui.theme.TextPrimary
import me.algosketch.timelog.ui.theme.TextSecondary
import me.algosketch.timelog.ui.theme.TextTertiary
import me.algosketch.timelog.ui.theme.WorkGreen

@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel = hiltViewModel(),
    onRecordClick: (String) -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HistoryContent(
        uiState = uiState,
        onRecordClick = onRecordClick,
        onPrevMonthClick = viewModel::onPrevMonthClick,
        onNextMonthClick = viewModel::onNextMonthClick,
    )
}

@Composable
private fun HistoryContent(
    uiState: HistoryUiState,
    onRecordClick: (String) -> Unit = {},
    onPrevMonthClick: () -> Unit = {},
    onNextMonthClick: () -> Unit = {},
) {
    val totalWorkHours = uiState.totalWorkTime / 60
    val totalWorkMins = uiState.totalWorkTime % 60
    val totalWorkDisplay = if (totalWorkMins == 0)
        stringResource(R.string.duration_hours_only, totalWorkHours)
    else
        stringResource(R.string.duration_hours_and_minutes, totalWorkHours, totalWorkMins)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
    ) {
        item {
            // 탭 이름과 같은 문구를 제목으로 쓴다.
            TabTitle(text = stringResource(R.string.nav_history))
        }
        item {
            // 선택한 달을 가운데에 두고 양옆 화살표로 달을 옮긴다.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MonthArrowButton(
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.cd_prev_month),
                    enabled = uiState.canGoPrevMonth,
                    onClick = onPrevMonthClick,
                )
                Text(
                    text = uiState.monthLabel,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    lineHeight = 24.sp,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                MonthArrowButton(
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.cd_next_month),
                    enabled = uiState.canGoNextMonth,
                    onClick = onNextMonthClick,
                )
            }
        }
        item {
            MonthSummaryCard(
                avgEfficiency = "${uiState.monthlyEfficiency}%",
                totalWork = totalWorkDisplay,
                recordedDays = stringResource(R.string.recorded_days_value, uiState.recordedDays),
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 12.dp)
            )
        }
        item {
            DailyRecordSection(
                records = uiState.records,
                onRecordClick = onRecordClick,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp)
            )
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun MonthArrowButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(32.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) TextSecondary else TextTertiary.copy(alpha = 0.3f)
        )
    }
}

@Composable
private fun MonthSummaryCard(
    avgEfficiency: String,
    totalWork: String,
    recordedDays: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Surface)
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
            .padding(17.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SummaryStatItem(
            label = stringResource(R.string.label_avg_efficiency),
            value = avgEfficiency,
            valueColor = WorkGreen,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(52.dp)
                .background(Color.White.copy(alpha = 0.06f))
        )
        SummaryStatItem(
            label = stringResource(R.string.label_total_work),
            value = totalWork,
            valueColor = TextPrimary,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(52.dp)
                .background(Color.White.copy(alpha = 0.06f))
        )
        SummaryStatItem(
            label = stringResource(R.string.label_recorded_days),
            value = recordedDays,
            valueColor = TextPrimary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SummaryStatItem(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            color = TextTertiary,
            textAlign = TextAlign.Center,
            lineHeight = 16.5.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            fontSize = 20.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Normal,
            color = valueColor,
            textAlign = TextAlign.Center,
            lineHeight = 30.sp
        )
    }
}

@Composable
private fun DailyRecordSection(
    records: List<DailyRecord>,
    onRecordClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.daily_record_title),
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.66.sp,
            color = TextTertiary,
            lineHeight = 16.5.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (records.isEmpty()) {
            Text(
                text = stringResource(R.string.history_month_empty),
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = TextTertiary,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp)
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            records.forEach { record ->
                DailyRecordCard(
                    record = record,
                    onClick = { onRecordClick(record.rawDate) }
                )
            }
        }
    }
}

@Composable
private fun DailyRecordCard(
    record: DailyRecord,
    onClick: () -> Unit,
) {
    val efficiencyColor = if (record.efficiency >= 80) WorkGreen else RestOrange
    val efficiencyRatio = record.efficiency / 100f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Surface)
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(17.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = record.date,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    lineHeight = 21.sp
                )
                Text(
                    text = stringResource(R.string.session_count, record.sessionCount),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = TextTertiary,
                    lineHeight = 16.5.sp
                )
            }
            Text(
                text = "${record.efficiency}%",
                fontSize = 18.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Normal,
                color = efficiencyColor,
                lineHeight = 27.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.05f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(efficiencyRatio)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(efficiencyColor)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = stringResource(R.string.label_work),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal,
                    color = WorkGreen,
                    lineHeight = 15.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = record.workTime,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = TextSecondary,
                    lineHeight = 18.sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(R.string.label_rest),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal,
                    color = RestOrange,
                    textAlign = TextAlign.End,
                    lineHeight = 15.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = record.restTime,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = TextSecondary,
                    textAlign = TextAlign.End,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F0F11)
@Composable
private fun PreviewHistoryScreen() {
    HistoryContent(
        uiState = HistoryUiState(
            monthLabel = "6월",
            canGoPrevMonth = true,
            canGoNextMonth = false,
            records = listOf(
                DailyRecord("6월 6일 (토)", 8, 80, "4시간 0분", "1시간 0분"),
                DailyRecord("6월 5일 (금)", 12, 77, "5시간 0분", "1시간 30분"),
                DailyRecord("6월 4일 (목)", 6, 81, "3시간 30분", "50분"),
                DailyRecord("6월 3일 (수)", 10, 79, "4시간 30분", "1시간 10분"),
            )
        )
    )
}
