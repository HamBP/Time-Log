package me.algosketch.timelog.ui.feature.stopwatch

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FreeBreakfast
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.runtime.Composable
import me.algosketch.timelog.R
import me.algosketch.timelog.ui.component.TabTitle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import me.algosketch.timelog.ui.theme.Background
import me.algosketch.timelog.ui.theme.RestOrange
import me.algosketch.timelog.ui.theme.Surface
import me.algosketch.timelog.ui.theme.TextPrimary
import me.algosketch.timelog.ui.theme.TextSecondary
import me.algosketch.timelog.ui.theme.TextTertiary
import me.algosketch.timelog.ui.theme.WorkGreen
import me.algosketch.timelog.ui.util.toMaterialIcon

@Composable
fun StopWatchScreen(
    viewModel: StopWatchViewModel = hiltViewModel(),
    onSessionClick: (Int) -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleResumeEffect(viewModel) {
        viewModel.onResume()
        onPauseOrDispose { }
    }
    val context = LocalContext.current
    // 백그라운드 기록 알림용 권한. 기록을 처음 시작할 때 요청한다.
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    val startType: (Int) -> Unit = { typeId ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        viewModel.onTypeClick(typeId)
    }
    StopWatchContent(
        uiState = uiState,
        onTypeClick = startType,
        onStopClick = viewModel::onStopClick,
        onCategoryToggle = viewModel::onCategoryToggle,
        onSessionClick = onSessionClick,
    )
}

@Composable
private fun StopWatchContent(
    uiState: StopWatchUiState,
    onTypeClick: (Int) -> Unit,
    onStopClick: () -> Unit,
    onCategoryToggle: (Int) -> Unit,
    onSessionClick: (Int) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
    ) {
        item {
            // 탭 이름과 같은 문구를 제목으로 쓴다.
            TabTitle(text = stringResource(R.string.nav_timer))
        }
        item {
            TimerDisplay(
                activeType = uiState.logTypes.firstOrNull { it.isActive },
                lastType = uiState.logTypes.firstOrNull { it.id == uiState.lastTypeId },
                currentSessionTime = uiState.currentSessionTime,
                todayWorkTime = uiState.todaySummary?.workTime ?: "00:00",
                onStartClick = onTypeClick,
                onStopClick = onStopClick,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp)
            )
        }
        if (uiState.todaySummary != null) {
            item {
                TodaySummaryCard(
                    summary = uiState.todaySummary,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp)
                )
            }
        }
        item {
            CategoryAccordionList(
                groups = uiState.categoryGroups,
                onTypeClick = onTypeClick,
                onCategoryToggle = onCategoryToggle,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp)
            )
        }
        if (uiState.sessions.isNotEmpty()) {
            item {
                SessionLogSection(
                    sessions = uiState.sessions,
                    onSessionClick = onSessionClick,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp)
                )
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun TimerDisplay(
    activeType: LogTypeUiItem?,
    lastType: LogTypeUiItem?,
    currentSessionTime: String,
    todayWorkTime: String,
    onStartClick: (Int) -> Unit,
    onStopClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 정지 상태에서도 마지막으로 기록한 타입의 모습을 그대로 보여준다.
    val displayType = activeType ?: lastType
    val accentColor = displayType?.color ?: TextTertiary
    val bgColor = if (displayType != null) accentColor.copy(alpha = 0.08f) else TextTertiary.copy(alpha = 0.06f)
    val borderColor = if (displayType != null) accentColor.copy(alpha = 0.25f) else TextTertiary.copy(alpha = 0.15f)
    val statusLabel = displayType?.name ?: stringResource(R.string.status_waiting)
    val dotAlpha = if (activeType != null) 0.35f else 1f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .padding(horizontal = 25.dp, vertical = 29.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(accentColor.copy(alpha = dotAlpha))
            )
            Text(
                text = statusLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = accentColor,
                letterSpacing = 0.72.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            // 기록 중이면 현재 세션 경과 시간, 정지 상태면 마지막 세션 길이
            text = currentSessionTime,
            fontSize = 54.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Normal,
            color = accentColor,
            letterSpacing = (-1.08).sp,
            textAlign = TextAlign.Center,
            lineHeight = 54.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        // 효율 포함(작업) 타입의 오늘 합계
        Text(
            text = todayWorkTime,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            color = Color.White,
            textAlign = TextAlign.Center,
            lineHeight = 21.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        when {
            activeType != null -> TimerControlButton(
                icon = Icons.Default.Stop,
                label = stringResource(R.string.btn_stop),
                color = accentColor,
                onClick = onStopClick,
            )
            // 정지 상태에서는 마지막으로 기록한 타입으로 다시 시작한다.
            lastType != null -> TimerControlButton(
                icon = Icons.Default.PlayArrow,
                label = stringResource(R.string.btn_start),
                color = lastType.color,
                onClick = { onStartClick(lastType.id) },
            )
            else -> Text(
                text = stringResource(R.string.hint_tap_to_start),
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = TextTertiary,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
private fun TimerControlButton(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = color
        )
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = color,
            lineHeight = 21.sp
        )
    }
}

/** 로그 타입 버튼을 카테고리별 아코디언으로 묶어 보여준다. */
@Composable
private fun CategoryAccordionList(
    groups: List<CategoryGroup>,
    onTypeClick: (Int) -> Unit,
    onCategoryToggle: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        groups.forEach { group ->
            CategoryHeader(group = group, onClick = { onCategoryToggle(group.id) })
            AnimatedVisibility(visible = group.isExpanded) {
                ActionButtonList(
                    logTypes = group.logTypes,
                    onTypeClick = onTypeClick,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun CategoryHeader(
    group: CategoryGroup,
    onClick: () -> Unit,
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (group.isExpanded) 0f else -90f,
        label = "categoryChevron",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.ExpandMore,
            contentDescription = stringResource(
                if (group.isExpanded) R.string.cd_collapse else R.string.cd_expand
            ),
            modifier = Modifier
                .size(18.dp)
                .rotate(chevronRotation),
            tint = TextTertiary
        )
        Text(
            text = group.name,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = TextSecondary,
            lineHeight = 19.5.sp,
            modifier = Modifier.weight(1f)
        )
        // 기록 중인 타입이 이 카테고리에 있으면 접혀 있어도 알 수 있도록 색 점을 표시한다.
        group.activeType?.let { active ->
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(active.color)
            )
        }
        Text(
            text = group.logTypes.size.toString(),
            fontSize = 12.sp,
            color = TextTertiary,
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun ActionButtonList(
    logTypes: List<LogTypeUiItem>,
    onTypeClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        logTypes.forEach { logType ->
            TimerActionButton(
                icon = logType.icon.toMaterialIcon(),
                title = logType.name,
                subtitle = if (logType.includeEfficiency) stringResource(R.string.label_focus_record) else stringResource(R.string.label_rest_record),
                time = logType.accumulatedTime,
                isActive = logType.isActive,
                activeColor = logType.color,
                onClick = { onTypeClick(logType.id) }
            )
        }
    }
}

@Composable
private fun TimerActionButton(
    icon: ImageVector,
    title: String,
    subtitle: String,
    time: String,
    isActive: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
) {
    val bgColor = if (isActive) activeColor.copy(alpha = 0.10f) else Surface
    val borderColor = if (isActive) activeColor.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.06f)
    val iconBgColor = if (isActive) activeColor.copy(alpha = 0.13f) else Color.White.copy(alpha = 0.04f)
    val textColor = if (isActive) activeColor else TextSecondary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 17.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = textColor
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = textColor,
                lineHeight = 21.sp
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = textColor.copy(alpha = 0.55f),
                lineHeight = 16.5.sp
            )
        }
        Text(
            text = time,
            fontSize = 13.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            color = textColor,
            lineHeight = 19.5.sp
        )
    }
}

@Composable
private fun TodaySummaryCard(
    summary: TodaySummary,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Surface)
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
            .padding(17.dp)
    ) {
        Text(
            text = stringResource(R.string.today_summary_title),
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            color = TextTertiary,
            letterSpacing = 0.66.sp,
            lineHeight = 16.5.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.06f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(summary.efficiencyRatio)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(WorkGreen)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                Text(text = stringResource(R.string.label_work), fontSize = 11.sp, fontWeight = FontWeight.Normal, color = WorkGreen, lineHeight = 16.5.sp)
                Spacer(modifier = Modifier.height(3.dp))
                Text(text = summary.workTime, fontSize = 15.sp, fontFamily = FontFamily.Monospace, color = TextPrimary, lineHeight = 22.5.sp)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = stringResource(R.string.label_efficiency), fontSize = 11.sp, fontWeight = FontWeight.Normal, color = TextTertiary, textAlign = TextAlign.Center, lineHeight = 16.5.sp)
                Spacer(modifier = Modifier.height(3.dp))
                Text(text = summary.efficiency, fontSize = 15.sp, fontFamily = FontFamily.Monospace, color = TextSecondary, textAlign = TextAlign.Center, lineHeight = 22.5.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = stringResource(R.string.label_rest), fontSize = 11.sp, fontWeight = FontWeight.Normal, color = RestOrange, textAlign = TextAlign.End, lineHeight = 16.5.sp)
                Spacer(modifier = Modifier.height(3.dp))
                Text(text = summary.restTime, fontSize = 15.sp, fontFamily = FontFamily.Monospace, color = TextPrimary, textAlign = TextAlign.End, lineHeight = 22.5.sp)
            }
        }
    }
}

@Composable
private fun SessionLogSection(
    sessions: List<SessionLogItem>,
    onSessionClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.session_log_title),
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            color = TextTertiary,
            letterSpacing = 0.66.sp,
            lineHeight = 16.5.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            sessions.forEach { item ->
                when (item) {
                    is SessionEntry -> SessionItem(session = item, onClick = { onSessionClick(item.id) })
                    is SessionGap -> SessionGapItem(gap = item)
                }
            }
        }
    }
}

/** 세션 사이 공백. 카드 없이 가는 선과 간격 시간만 표시한다. */
@Composable
private fun SessionGapItem(gap: SessionGap) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 13.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(Color.White.copy(alpha = 0.06f))
        )
        Text(
            text = gap.duration,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            color = TextTertiary,
            lineHeight = 18.sp
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(Color.White.copy(alpha = 0.06f))
        )
    }
}

@Composable
private fun SessionItem(session: SessionEntry, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.02f))
            .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(session.color)
        )
        Text(
            text = session.typeName,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            color = TextSecondary,
            modifier = Modifier.weight(1f),
            lineHeight = 18.sp
        )
        Text(
            text = session.time,
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            color = TextTertiary,
            lineHeight = 16.5.sp
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = session.duration,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Normal,
            color = session.color,
            lineHeight = 18.sp
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F0F11, name = "Inactive")
@Composable
private fun PreviewInactive() {
    StopWatchContent(
        uiState = StopWatchUiState(
            categories = listOf(CategoryUiItem(1, "기본")),
            logTypes = listOf(
                LogTypeUiItem(1, "일하는 중", "▶", Color(0xFF4ADE80), "00:00", false, true, 1),
                LogTypeUiItem(2, "쉬는 중", "☕", Color(0xFFFB923C), "00:00", false, false, 1),
            )
        ),
        onTypeClick = {}, onStopClick = {}, onCategoryToggle = {}, onSessionClick = {}
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0F0F11, name = "Stopped - Resume")
@Composable
private fun PreviewStoppedResume() {
    StopWatchContent(
        uiState = StopWatchUiState(
            categories = listOf(CategoryUiItem(1, "기본")),
            lastTypeId = 1,
            logTypes = listOf(
                LogTypeUiItem(1, "일하는 중", "▶", Color(0xFF4ADE80), "00:42", false, true, 1),
                LogTypeUiItem(2, "쉬는 중", "☕", Color(0xFFFB923C), "00:00", false, false, 1),
            )
        ),
        onTypeClick = {}, onStopClick = {}, onCategoryToggle = {}, onSessionClick = {}
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0F0F11, name = "Active - Work")
@Composable
private fun PreviewActiveWork() {
    StopWatchContent(
        uiState = StopWatchUiState(
            categories = listOf(CategoryUiItem(1, "기본")),
            activeTypeId = 1,
            logTypes = listOf(
                LogTypeUiItem(1, "일하는 중", "▶", Color(0xFF4ADE80), "00:02", true, true, 1),
                LogTypeUiItem(2, "쉬는 중", "☕", Color(0xFFFB923C), "00:00", false, false, 1),
            )
        ),
        onTypeClick = {}, onStopClick = {}, onCategoryToggle = {}, onSessionClick = {}
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0F0F11, name = "Logged")
@Composable
private fun PreviewLogged() {
    StopWatchContent(
        uiState = StopWatchUiState(
            categories = listOf(CategoryUiItem(1, "기본")),
            logTypes = listOf(
                LogTypeUiItem(1, "일하는 중", "▶", Color(0xFF4ADE80), "00:03", false, true, 1),
                LogTypeUiItem(2, "쉬는 중", "☕", Color(0xFFFB923C), "00:03", false, false, 1),
            ),
            todaySummary = TodaySummary("00:03", "48%", "00:03", 0.48f),
            sessions = listOf(
                SessionEntry(4, "일하는 중", Color(0xFF4ADE80), "오전 03:23 - 오전 03:24", "00:01"),
                SessionGap("12분"),
                SessionEntry(3, "쉬는 중", Color(0xFFFB923C), "오전 03:23 - 오전 03:24", "00:00"),
                SessionEntry(2, "쉬는 중", Color(0xFFFB923C), "오전 03:23 - 오전 03:24", "00:03"),
                SessionEntry(1, "일하는 중", Color(0xFF4ADE80), "오전 03:23 - 오전 03:24", "00:02"),
            )
        ),
        onTypeClick = {}, onStopClick = {}, onCategoryToggle = {}, onSessionClick = {}
    )
}
