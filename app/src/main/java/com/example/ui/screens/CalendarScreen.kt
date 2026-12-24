package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DateKey
import com.example.data.DoseRecord
import com.example.data.DoseStatus
import com.example.i18n.AppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.extraStringsFor
import com.example.i18n.localizeDigits
import com.example.ui.ArtCareUiState
import com.example.ui.components.Soft3DCircleIconButton
import com.example.ui.components.Soft3DPillSurface
import com.example.ui.components.hoverScaleAndCursor
import com.example.ui.components.isArtDarkTheme
import com.example.ui.components.rememberHoverPressState
import com.example.ui.theme.statusColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalendarScreen(
    state: ArtCareUiState,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToToday: () -> Unit,
    onDayTap: (DateKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val language = state.settings.language
    val extras = remember(language) { extraStringsFor(language) }
    val status = MaterialTheme.statusColors
    val monthTitle = DateKey.formatMonthYear(state.visibleYear, state.visibleMonth, strings, language)
    val isCurrentMonth = state.visibleYear == state.today.year && state.visibleMonth == state.today.month

    val progressValue by animateFloatAsState(
        targetValue = (state.monthStats.adherencePercent ?: 0) / 100f,
        animationSpec = spring(stiffness = 180f),
        label = "month_progress"
    )

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Monthly adherence summary card
            item {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier.height(16.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = strings.statMonthlyRate,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                Box(
                                    modifier = Modifier.height(34.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = state.monthStats.adherencePercent?.let { "${it.localizeDigits(language)}%" } ?: "—",
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                MiniCountChip(
                                    label = strings.statTakenCount,
                                    countText = state.monthStats.takenCount.localizeDigits(language),
                                    fg = status.takenFg,
                                    bg = status.takenBg
                                )
                                MiniCountChip(
                                    label = strings.statMissedCount,
                                    countText = state.monthStats.missedCount.localizeDigits(language),
                                    fg = status.missedFg,
                                    bg = status.missedBg
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { progressValue },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = status.takenFg,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }

            // Interactive Monthly Calendar Card
            item {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        // Month Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val prevHover = rememberHoverPressState(hoverScale = 1.06f)
                            Soft3DCircleIconButton(
                                icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = extras.previousMonthDesc,
                                iconTint = MaterialTheme.colorScheme.primary,
                                onClick = onPrevMonth,
                                visualSize = 38.dp,
                                iconSize = 22.dp,
                                testTag = "calendar_prev_month",
                                modifier = Modifier.hoverScaleAndCursor(prevHover)
                            )

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                AnimatedContent(
                                    targetState = monthTitle,
                                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                                    label = "month_title"
                                ) { label ->
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (!isCurrentMonth) {
                                    val todayLinkInk = if (isArtDarkTheme()) Color(0xFFF0F3F8) else MaterialTheme.colorScheme.primary
                                    Soft3DPillSurface(
                                        shape = RoundedCornerShape(50),
                                        elevation = 4.dp,
                                        borderWidth = 1.3.dp,
                                        onClick = onJumpToToday,
                                        rippleColor = todayLinkInk,
                                        testTag = "calendar_jump_today",
                                        modifier = Modifier
                                            .padding(top = 4.dp)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CalendarToday,
                                                contentDescription = null,
                                                tint = todayLinkInk,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = strings.jumpToToday,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = todayLinkInk,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            val nextHover = rememberHoverPressState(hoverScale = 1.06f)
                            Soft3DCircleIconButton(
                                icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = extras.nextMonthDesc,
                                iconTint = MaterialTheme.colorScheme.primary,
                                onClick = onNextMonth,
                                visualSize = 38.dp,
                                iconSize = 22.dp,
                                testTag = "calendar_next_month",
                                modifier = Modifier.hoverScaleAndCursor(nextHover)
                            )
                        }

                        // Localized Weekday Row (uniform 20.dp height across all scripts)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            strings.weekdayShort.forEach { dayLabel ->
                                Text(
                                    text = dayLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Clip,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Days Grid
                        val firstDayOffset = DateKey.firstDayOfWeekIndex(state.visibleYear, state.visibleMonth)
                        val totalDays = DateKey.daysInMonth(state.visibleYear, state.visibleMonth)
                        val totalCells = firstDayOffset + totalDays
                        val rows = (totalCells + 6) / 7

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (row in 0 until rows) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    for (col in 0 until 7) {
                                        val cellIndex = row * 7 + col
                                        val dayNumber = cellIndex - firstDayOffset + 1
                                        if (dayNumber in 1..totalDays) {
                                            val dateKey = DateKey(state.visibleYear, state.visibleMonth, dayNumber)
                                            val record = state.recordsByDate[dateKey.key]
                                            val isToday = dateKey == state.today
                                            val isFuture = dateKey > state.today
                                            CalendarDayCell(
                                                dateKey = dateKey,
                                                language = language,
                                                record = record,
                                                isToday = isToday,
                                                isFuture = isFuture,
                                                onClick = { onDayTap(dateKey) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f).aspectRatio(1.16f))
                                        }
                                    }
                                }
                            }
                        }

                        // Localized Legend Row including Upcoming
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LegendItem(color = status.takenFg, bg = status.takenBg, label = strings.legendTaken)
                            LegendItem(color = status.missedFg, bg = status.missedBg, label = strings.legendMissed)
                            LegendItem(color = status.pendingFg, bg = status.pendingBg, label = strings.legendPending)
                            LegendItem(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                                bg = MaterialTheme.colorScheme.surfaceVariant,
                                label = extras.legendUpcoming
                            )
                        }
                    }
                }
            }

            // Helpful tip card
            item {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = strings.emptyHistoryTip,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    dateKey: DateKey,
    language: AppLanguage,
    record: DoseRecord?,
    isToday: Boolean,
    isFuture: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val status = MaterialTheme.statusColors
    val hover = rememberHoverPressState(
        hoverScale = 1.08f,
        pressScale = 0.92f
    )
    val onTakenSolid = if (status.takenFg.luminance() > 0.45f) Color(0xFF062619) else Color.White
    val onMissedSolid = if (status.missedFg.luminance() > 0.45f) Color(0xFF330A13) else Color.White
    val bgColor = when {
        record?.parsedStatus == DoseStatus.TAKEN -> status.takenFg
        record?.parsedStatus == DoseStatus.MISSED -> status.missedFg
        isToday -> status.pendingBg
        isFuture -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        hover.isHovered -> MaterialTheme.colorScheme.primaryContainer
        else -> Color.Transparent
    }
    val borderStroke = when {
        isToday -> BorderStroke(2.2.dp, if (record?.parsedStatus == DoseStatus.TAKEN) status.takenBorder else MaterialTheme.colorScheme.primary)
        hover.isHovered && !isFuture -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        else -> null
    }
    val textColor = when {
        record?.parsedStatus == DoseStatus.TAKEN -> onTakenSolid
        record?.parsedStatus == DoseStatus.MISSED -> onMissedSolid
        isToday -> status.pendingFg
        isFuture -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier
            .aspectRatio(1.16f)
            .hoverScaleAndCursor(hover)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = hover.interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .testTag("calendar_day_${dateKey.key}"),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = borderStroke
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = dateKey.day.localizeDigits(language),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isToday || record != null) FontWeight.Bold else FontWeight.Medium,
                    color = textColor
                )
                if (record != null) {
                    Icon(
                        imageVector = if (record.parsedStatus == DoseStatus.TAKEN) {
                            Icons.Rounded.Check
                        } else {
                            Icons.Rounded.Close
                        },
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
            if (!record?.note.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }
    }
}

@Composable
private fun MiniCountChip(
    label: String,
    countText: String,
    fg: Color,
    bg: Color
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f)),
        modifier = Modifier.height(50.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
        ) {
            Text(
                text = countText,
                style = MaterialTheme.typography.titleMedium,
                color = fg,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg.copy(alpha = 0.85f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LegendItem(color: Color, bg: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(bg)
                .padding(3.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
