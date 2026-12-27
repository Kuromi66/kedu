package com.pulse.checkin.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pulse.checkin.domain.model.CheckInEvent
import com.pulse.checkin.domain.model.Habit
import com.pulse.checkin.ui.SyncRecordsUiState
import com.pulse.checkin.ui.components.GlassCard
import com.pulse.checkin.ui.components.HabitGlyph
import com.pulse.checkin.ui.components.PulseIconButton
import com.pulse.checkin.ui.components.PulseIconKind
import com.pulse.checkin.ui.components.ScreenHeader
import com.pulse.checkin.ui.i18n.LocalPulseStrings
import com.pulse.checkin.ui.util.toPulseColor
import com.pulse.checkin.ui.util.toUserMessage
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private const val SYNC_RECORDS_PAGE_SIZE = 50
private val syncRecordTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

private data class SyncRecordDay(
    val date: LocalDate,
    val records: List<CheckInEvent>,
)

@Composable
fun SyncRecordsScreen(
    records: List<CheckInEvent>,
    habits: List<Habit>,
    statusState: SyncRecordsUiState,
    onBack: () -> Unit,
    onLoadStatuses: (List<String>) -> Unit,
    onSyncEvent: (String) -> Unit,
) {
    val strings = LocalPulseStrings.current
    val compactLayout = LocalConfiguration.current.screenWidthDp <= 360
    val horizontalPadding = if (compactLayout) 16.dp else 20.dp
    val contentSpacing = if (compactLayout) 12.dp else 16.dp
    var selectedHabitId by rememberSaveable { mutableStateOf<String?>(null) }
    var pageIndex by rememberSaveable { mutableStateOf(0) }

    val habitById = remember(habits) { habits.associateBy { it.id } }
    val presentHabitIds = remember(records) { records.map { it.habitId }.toSet() }
    val filterHabits = remember(habits, presentHabitIds) {
        habits.filter { it.id in presentHabitIds }
    }
    val filteredRecords = remember(records, selectedHabitId) {
        selectedHabitId?.let { id -> records.filter { it.habitId == id } } ?: records
    }
    val dayGroups = remember(filteredRecords) {
        filteredRecords
            .groupBy { it.localDate }
            .map { (date, dayRecords) ->
                SyncRecordDay(
                    date = date,
                    records = dayRecords.sortedByDescending { it.occurredAtEpochMillis },
                )
            }
            .sortedByDescending { it.date }
    }
    val dayPages = remember(dayGroups) {
        val pages = mutableListOf<List<SyncRecordDay>>()
        val current = mutableListOf<SyncRecordDay>()
        var currentCount = 0
        dayGroups.forEach { day ->
            if (current.isNotEmpty() && currentCount + day.records.size > SYNC_RECORDS_PAGE_SIZE) {
                pages += current.toList()
                current.clear()
                currentCount = 0
            }
            current += day
            currentCount += day.records.size
        }
        if (current.isNotEmpty()) pages += current.toList()
        pages
    }
    val pageCount = dayPages.size.coerceAtLeast(1)
    val safePageIndex = pageIndex.coerceIn(0, pageCount - 1)
    val pageDays = remember(dayPages, safePageIndex) {
        dayPages.getOrElse(safePageIndex) { emptyList() }
    }
    val pageRecords = remember(pageDays) { pageDays.flatMap { it.records } }
    val pageIds = remember(pageRecords) { pageRecords.map { it.id } }
    val syncedCount = pageRecords.count { statusState.statuses[it.id] == true }
    val unsyncedCount = pageRecords.count { statusState.statuses[it.id] == false }
    val showInitialLoading = !statusState.isSignedOut && !statusState.hasLoaded &&
        (statusState.isLoading || statusState.error == null)

    LaunchedEffect(pageIds, statusState.isSignedOut) {
        onLoadStatuses(pageIds)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = strings.syncRecordsTitle,
            compactLayout = compactLayout,
            leading = {
                PulseIconButton(
                    kind = PulseIconKind.ArrowLeft,
                    onClick = onBack,
                    compactLayout = compactLayout,
                )
            },
            action = {
                TextButton(
                    onClick = { onLoadStatuses(pageIds) },
                    enabled = !statusState.isLoading,
                ) {
                    Text(
                        text = strings.syncRecordsRefresh,
                        color = if (statusState.isLoading) {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(
                start = horizontalPadding,
                end = horizontalPadding,
                top = contentSpacing,
                bottom = if (compactLayout) 84.dp else 92.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(contentSpacing),
        ) {
            if (statusState.isSignedOut) {
                item {
                    GlassCard {
                        Text(
                            text = strings.syncRecordsSignedOut,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            } else if (showInitialLoading) {
                item {
                    GlassCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp,
                            )
                        }
                    }
                }
            } else {
                if (records.isNotEmpty() && filterHabits.isNotEmpty()) {
                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(if (compactLayout) 8.dp else 10.dp),
                        ) {
                            item(key = "all") {
                                SyncFilterChip(
                                    label = strings.syncRecordsFilterAll,
                                    selected = selectedHabitId == null,
                                    accentColor = MaterialTheme.colorScheme.primary,
                                    onClick = {
                                        selectedHabitId = null
                                        pageIndex = 0
                                    },
                                )
                            }
                            items(filterHabits, key = { it.id }) { habit ->
                                SyncFilterChip(
                                    label = habit.name,
                                    selected = selectedHabitId == habit.id,
                                    accentColor = habit.colorArgb.toPulseColor(),
                                    onClick = {
                                        selectedHabitId = habit.id
                                        pageIndex = 0
                                    },
                                )
                            }
                        }
                    }
                }
                statusState.error?.let { error ->
                    item {
                        GlassCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "${strings.syncFailed}: ${error.toUserMessage(strings)}",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                if (!statusState.hasLoaded) {
                                    OutlinedButton(
                                        onClick = { onLoadStatuses(pageIds) },
                                        shape = RoundedCornerShape(18.dp),
                                    ) {
                                        Text(strings.syncRecordsRetry)
                                    }
                                }
                            }
                        }
                    }
                }
                if (statusState.hasLoaded) {
                    if (!statusState.isLoading) {
                        item {
                            Text(
                                text = strings.syncRecordsSummary(syncedCount, unsyncedCount),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                    if (pageCount > 1) {
                        item(key = "pager") {
                            SyncRecordPager(
                                pageIndex = safePageIndex,
                                pageCount = pageCount,
                                enabled = !statusState.isLoading,
                                onPrevious = {
                                    pageIndex = (safePageIndex - 1).coerceAtLeast(0)
                                },
                                onNext = {
                                    pageIndex = (safePageIndex + 1).coerceAtMost(pageCount - 1)
                                },
                            )
                        }
                    }
                    if (filteredRecords.isEmpty()) {
                        item {
                            GlassCard {
                                Text(
                                    text = if (records.isEmpty()) {
                                        strings.syncRecordsEmpty
                                    } else {
                                        strings.noRecordsForFilter
                                    },
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    } else {
                        items(pageDays, key = { it.date.toString() }) { day ->
                            SyncRecordDayCard(
                                day = day,
                                habitById = habitById,
                                statuses = statusState.statuses,
                                statusLoading = statusState.isLoading,
                                syncingEventIds = statusState.syncingEventIds,
                                onSyncEvent = onSyncEvent,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncFilterChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, fontWeight = FontWeight.Medium) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = accentColor,
            selectedLabelColor = Color.White,
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
            labelColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = if (selected) accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
            selectedBorderColor = accentColor,
            borderWidth = 1.dp,
            selectedBorderWidth = 1.dp,
        ),
    )
}

@Composable
private fun SyncRecordPager(
    pageIndex: Int,
    pageCount: Int,
    enabled: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    val strings = LocalPulseStrings.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        TextButton(
            onClick = onPrevious,
            enabled = enabled && pageIndex > 0,
        ) {
            Text(strings.syncRecordsPrevPage)
        }
        Text(
            text = strings.syncRecordsPageIndicator(pageIndex + 1, pageCount),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        TextButton(
            onClick = onNext,
            enabled = enabled && pageIndex < pageCount - 1,
        ) {
            Text(strings.syncRecordsNextPage)
        }
    }
}

@Composable
private fun SyncRecordDayCard(
    day: SyncRecordDay,
    habitById: Map<String, Habit>,
    statuses: Map<String, Boolean>,
    statusLoading: Boolean,
    syncingEventIds: Set<String>,
    onSyncEvent: (String) -> Unit,
) {
    val strings = LocalPulseStrings.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = strings.dayEventDateText(day.date),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        day.records.forEachIndexed { index, record ->
            if (index > 0) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                )
            }
            val status = statuses[record.id]
            SyncRecordRow(
                record = record,
                habit = habitById[record.habitId],
                synced = status == true,
                showStatusLoading = status == null && statusLoading,
                isSyncing = record.id in syncingEventIds,
                onSync = { onSyncEvent(record.id) },
            )
        }
    }
}

@Composable
private fun SyncRecordRow(
    record: CheckInEvent,
    habit: Habit?,
    synced: Boolean,
    showStatusLoading: Boolean,
    isSyncing: Boolean,
    onSync: () -> Unit,
) {
    val strings = LocalPulseStrings.current
    val accentColor = habit?.colorArgb?.toPulseColor() ?: MaterialTheme.colorScheme.primary

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            HabitGlyph(
                glyph = habit?.glyph ?: "P",
                color = accentColor,
                modifier = Modifier.size(18.dp),
                compactLayout = true,
                textStyle = MaterialTheme.typography.titleMedium,
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = habit?.name ?: record.habitId,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (record.isBackfilled) {
                    Text(
                        text = strings.backfilledRecord,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            Text(
                text = formatRecordTime(record),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
            record.note?.takeIf { it.isNotBlank() }?.let { note ->
                Text(
                    text = note,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (showStatusLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
            )
        } else {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                SyncStatusBadge(synced = synced)
                if (!synced) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        TextButton(
                            onClick = onSync,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        ) {
                            Text(
                                text = strings.syncRecordsSyncAction,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncStatusBadge(synced: Boolean) {
    val strings = LocalPulseStrings.current
    val color = if (synced) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = if (synced) strings.syncRecordsStatusSynced else strings.syncRecordsStatusUnsynced,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private fun formatRecordTime(record: CheckInEvent): String {
    return Instant.ofEpochMilli(record.occurredAtEpochMillis)
        .atZone(ZoneId.systemDefault())
        .toLocalTime()
        .format(syncRecordTimeFormatter)
}
