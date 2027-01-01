package com.eberjohns.memento.app.feature.plan

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.location.Geocoder
import android.location.LocationManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eberjohns.memento.app.ui.MementoMarkdownText
import com.eberjohns.memento.core.model.Event
import com.eberjohns.memento.core.model.Proposal
import com.eberjohns.memento.designsystem.component.AppleInsetDivider
import com.eberjohns.memento.designsystem.component.AppleLargeTitleHeader
import com.eberjohns.memento.designsystem.component.AppleSegmentedControl
import com.eberjohns.memento.designsystem.component.MementoCard
import com.eberjohns.memento.designsystem.component.MementoSectionLabel
import com.eberjohns.memento.designsystem.theme.AppleColors
import com.eberjohns.memento.designsystem.theme.LifeOsSpacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.compose.koinViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val DEFAULT_EVENT_CATEGORIES = listOf("personal", "event", "robotics", "commuting", "college")
private val STATUS_FILTERS = listOf("all", "scheduled", "completed", "overdue", "cancelled")

@Composable
fun CalendarRoute(
    modifier: Modifier = Modifier,
    viewModel: PlanViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CalendarScreen(
        state = state,
        onSelectDate = viewModel::onSelectCalendarDate,
        onPreviousMonth = viewModel::onPreviousMonth,
        onNextMonth = viewModel::onNextMonth,
        onJumpToToday = viewModel::onJumpToTodayCalendar,
        onEventSearchChange = viewModel::onEventSearchChange,
        onSelectCategory = viewModel::onSelectCategory,
        onSelectStatus = viewModel::onSelectStatus,
        onCreateEvent = viewModel::onCreateEvent,
        onUpdateEventStatus = viewModel::onUpdateEventStatus,
        onRescheduleEvent = viewModel::onRescheduleEvent,
        onAddEventComment = viewModel::onAddEventComment,
        onAddEventPhoto = viewModel::onAddEventPhoto,
        onDeleteEvent = viewModel::onDeleteEvent,
        onConfirmProposal = viewModel::onConfirmProposal,
        onDismissProposal = viewModel::onDismissProposal,
        modifier = modifier,
    )
}

@Composable
fun CalendarScreen(
    state: PlanUiState,
    onSelectDate: (String) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToToday: () -> Unit,
    onEventSearchChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSelectStatus: (String) -> Unit,
    onCreateEvent: (String, Long, Long?, String?, String, String?, Int?) -> Unit,
    onUpdateEventStatus: (String, String) -> Unit,
    onRescheduleEvent: (String, Long) -> Unit,
    onAddEventComment: (String, String) -> Unit,
    onAddEventPhoto: (String, String) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onConfirmProposal: (Proposal, String, Long, String?, String?, String) -> Unit,
    onDismissProposal: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dateFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.US) }
    val fullDateFmt = remember { SimpleDateFormat("EEE, MMM d • HH:mm", Locale.US) }
    val monthHeaderFmt = remember { SimpleDateFormat("MMMM yyyy", Locale.US) }
    val isDark = isSystemInDarkTheme()
    val appleRed = if (isDark) AppleColors.systemRedDark else AppleColors.systemRedLight
    val appleGreen = if (isDark) AppleColors.systemGreenDark else AppleColors.systemGreenLight
    val appleOrange = Color(0xFFFF9500)

    var viewMode by remember { mutableIntStateOf(0) } // 0 = Month, 1 = Week, 2 = Agenda
    var expandGlance by remember { mutableStateOf(false) }
    var showSearchPanel by remember { mutableStateOf(false) }
    var showAllUpcoming by remember { mutableStateOf(false) }
    var showNewEventDialog by remember { mutableStateOf(false) }
    var selectedEventForAction by remember { mutableStateOf<Event?>(null) }

    val availableCategories = remember(state.events) {
        (DEFAULT_EVENT_CATEGORIES + state.events.map { it.category.lowercase(Locale.US) }).distinct()
    }

    val query = state.eventSearchQuery.trim()
    val hasActiveFilter = showSearchPanel && (
        query.isNotBlank() || state.selectedCategory != "all" || state.selectedStatus != "all"
    )

    val weekDatesList = remember(state.selectedCalendarDate) {
        val base = Calendar.getInstance().apply {
            runCatching { dateFmt.parse(state.selectedCalendarDate)?.let { time = it } }
            set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        }
        (0..6).map { offset ->
            (base.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }
                .let { dateFmt.format(it.time) }
        }
    }
    val weekDatesSet = remember(weekDatesList) { weekDatesList.toSet() }

    val nowMs = System.currentTimeMillis()
    val filteredEvents = remember(
        state.events,
        state.selectedCalendarDate,
        showAllUpcoming,
        viewMode,
        weekDatesSet,
        query,
        state.selectedCategory,
        state.selectedStatus,
    ) {
        state.events.filter { ev ->
            val matchesCat = state.selectedCategory == "all" ||
                ev.category.equals(state.selectedCategory, ignoreCase = true)
            val isOverdue = (ev.status == "scheduled" || ev.status == "confirmed") && ev.startAt < nowMs
            val matchesStatus = when (state.selectedStatus) {
                "all" -> true
                "completed" -> ev.status == "completed"
                "cancelled" -> ev.status == "cancelled"
                "overdue" -> isOverdue
                "scheduled" -> (ev.status == "scheduled" || ev.status == "confirmed") && !isOverdue
                else -> true
            }
            val matchesQuery = query.isBlank() ||
                ev.title.contains(query, ignoreCase = true) ||
                (ev.location?.contains(query, ignoreCase = true) == true) ||
                (ev.notes?.contains(query, ignoreCase = true) == true) ||
                ev.category.contains(query, ignoreCase = true)
            val matchesWindow = when {
                hasActiveFilter || showAllUpcoming || viewMode == 2 -> true
                viewMode == 1 -> weekDatesSet.any { d -> eventSpansDate(ev, d, dateFmt) }
                else -> eventSpansDate(ev, state.selectedCalendarDate, dateFmt)
            }
            matchesCat && matchesStatus && matchesQuery && matchesWindow
        }
    }

    val monthCal = remember(state.displayedYear, state.displayedMonth) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, state.displayedYear)
            set(Calendar.MONTH, state.displayedMonth)
            set(Calendar.DAY_OF_MONTH, 1)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 84.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "large_title") {
                AppleLargeTitleHeader(title = "Calendar") {
                    IconButton(onClick = { showSearchPanel = !showSearchPanel }) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search & Filter",
                            tint = if (showSearchPanel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (showSearchPanel) {
                item(key = "search_and_categories") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = state.eventSearchQuery,
                            onValueChange = onEventSearchChange,
                            placeholder = { Text("Search events, location, notes...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (state.eventSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onEventSearchChange("") }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear")
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            (listOf("all") + availableCategories).forEach { cat ->
                                FilterChip(
                                    selected = state.selectedCategory == cat,
                                    onClick = { onSelectCategory(cat) },
                                    label = { Text(cat.replaceFirstChar { it.uppercase() }) },
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            STATUS_FILTERS.forEach { st ->
                                FilterChip(
                                    selected = state.selectedStatus == st,
                                    onClick = { onSelectStatus(st) },
                                    label = { Text(st.replaceFirstChar { it.uppercase() }) },
                                )
                            }
                        }
                    }
                }
            }

            if (state.pendingProposals.isNotEmpty()) {
                item(key = "proposals_section") {
                    MementoSectionLabel("Shared Proposals (${state.pendingProposals.size})")
                    state.pendingProposals.forEach { proposal ->
                        ProposalReviewCard(
                            proposal = proposal,
                            categories = availableCategories,
                            dateFmt = dateFmt,
                            onConfirm = onConfirmProposal,
                            onDismiss = onDismissProposal,
                        )
                    }
                }
            }

            item(key = "view_mode_tabs") {
                AppleSegmentedControl(
                    options = listOf("Month", "Week", "Agenda"),
                    selectedIndex = viewMode,
                    onSelect = { viewMode = it },
                )
            }

            if (viewMode == 0) {
                item(key = "month_grid") {
                    MementoCard(
                        modifier = Modifier.pointerInput(Unit) {
                            detectVerticalDragGestures { _, dragAmount ->
                                if (dragAmount > 18f) expandGlance = true
                                else if (dragAmount < -18f) expandGlance = false
                            }
                        },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = monthHeaderFmt.format(monthCal.time),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = { expandGlance = !expandGlance }) {
                                    Text(if (expandGlance) "Compact" else "Glance")
                                }
                                TextButton(onClick = onPreviousMonth) { Text("‹") }
                                TextButton(onClick = onJumpToToday) { Text("Today") }
                                TextButton(onClick = onNextMonth) { Text("›") }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("S", "M", "T", "W", "T", "F", "S").forEach { dayName ->
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = dayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))

                        val firstDayOfWeek = monthCal.get(Calendar.DAY_OF_WEEK) - 1
                        val daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
                        val totalCells = ((firstDayOfWeek + daysInMonth + 6) / 7) * 7

                        for (weekStart in 0 until totalCells step 7) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                for (offset in 0 until 7) {
                                    val cellIndex = weekStart + offset
                                    val dayNum = cellIndex - firstDayOfWeek + 1
                                    if (dayNum in 1..daysInMonth) {
                                        val cellCal = (monthCal.clone() as Calendar).apply {
                                            set(Calendar.DAY_OF_MONTH, dayNum)
                                        }
                                        val cellDateStr = dateFmt.format(cellCal.time)
                                        val isToday = cellDateStr == state.todayDate
                                        val isSelected = cellDateStr == state.selectedCalendarDate
                                        val dayEvents = state.events.filter { eventSpansDate(it, cellDateStr, dateFmt) }
                                        val hasEvents = dayEvents.isNotEmpty()

                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .then(
                                                    if (expandGlance) Modifier.heightIn(min = 66.dp)
                                                    else Modifier.aspectRatio(1f)
                                                )
                                                .padding(2.dp)
                                                .clip(if (expandGlance) RoundedCornerShape(8.dp) else CircleShape)
                                                .clickable {
                                                    showAllUpcoming = false
                                                    onSelectDate(cellDateStr)
                                                },
                                            shape = if (expandGlance) RoundedCornerShape(8.dp) else CircleShape,
                                            color = when {
                                                isToday -> appleRed
                                                isSelected -> MaterialTheme.colorScheme.primaryContainer
                                                else -> Color.Transparent
                                            },
                                            border = if (isSelected && !isToday) {
                                                BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                                            } else null,
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = if (expandGlance) Arrangement.Top else Arrangement.Center,
                                                modifier = Modifier.padding(vertical = if (expandGlance) 4.dp else 0.dp, horizontal = 2.dp),
                                            ) {
                                                Text(
                                                    text = dayNum.toString(),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = if (isToday || isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                    color = when {
                                                        isToday -> Color.White
                                                        isSelected -> MaterialTheme.colorScheme.primary
                                                        else -> MaterialTheme.colorScheme.onSurface
                                                    },
                                                )
                                                if (expandGlance && hasEvents) {
                                                    dayEvents.take(2).forEach { ev ->
                                                        Text(
                                                            text = ev.title,
                                                            fontSize = 9.sp,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            color = if (isToday) Color.White else MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(top = 1.dp)
                                                                .background(
                                                                    color = if (isToday) Color.White.copy(alpha = 0.2f)
                                                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                                                    shape = RoundedCornerShape(3.dp),
                                                                )
                                                                .padding(horizontal = 2.dp),
                                                        )
                                                    }
                                                } else if (hasEvents) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (isToday) Color.White
                                                                else MaterialTheme.colorScheme.onSurfaceVariant
                                                            ),
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Spacer(
                                            modifier = Modifier
                                                .weight(1f)
                                                .then(if (expandGlance) Modifier.height(66.dp) else Modifier.aspectRatio(1f))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (viewMode == 1) {
                item(key = "week_timeline") {
                    TimedWeekScheduleCard(
                        weekDates = weekDatesList,
                        todayDate = state.todayDate,
                        selectedDate = state.selectedCalendarDate,
                        events = state.events,
                        dateFmt = dateFmt,
                        onSelectDate = onSelectDate,
                        onEventClick = { selectedEventForAction = it },
                    )
                }
            }

            // Agenda Section
            item(key = "agenda_section") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MementoSectionLabel(
                        when {
                            hasActiveFilter -> "Matching Events (${filteredEvents.size})"
                            viewMode == 1 -> "Week Events (${filteredEvents.size})"
                            showAllUpcoming || viewMode == 2 -> "All Events (${filteredEvents.size})"
                            else -> state.selectedCalendarDate
                        }
                    )
                    if (!hasActiveFilter && viewMode == 0) {
                        TextButton(onClick = { showAllUpcoming = !showAllUpcoming }) {
                            Text(if (showAllUpcoming) "Selected Day" else "Show All")
                        }
                    }
                }

                if (filteredEvents.isEmpty()) {
                    MementoCard {
                        Text(
                            text = "No events scheduled. Tap + below or share a poster to Memento.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    MementoCard(contentPadding = false) {
                        filteredEvents.forEachIndexed { idx, event ->
                            val isDone = event.status == "completed"
                            val isCancelled = event.status == "cancelled"
                            val isOverdue = (event.status == "scheduled" || event.status == "confirmed") && event.startAt < nowMs
                            val accentColor = when {
                                isDone -> appleGreen
                                isCancelled -> MaterialTheme.colorScheme.outline
                                isOverdue -> appleOrange
                                else -> MaterialTheme.colorScheme.primary
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedEventForAction = event }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(38.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(accentColor),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = event.title,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            textDecoration = if (isDone || isCancelled) TextDecoration.LineThrough else TextDecoration.None,
                                        ),
                                        color = if (isCancelled) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                    )
                                    val meta = buildString {
                                        append(event.category.replaceFirstChar { it.uppercase() })
                                        if (!event.location.isNullOrBlank()) append(" • ${event.location}")
                                        if (event.endAt != null) append(" • Multi-day")
                                        if (isDone) append(" • Done")
                                        else if (isCancelled) append(" • Cancelled")
                                        else if (isOverdue) append(" • Past due")
                                    }
                                    Text(
                                        text = meta,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isOverdue) appleOrange else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = if (showAllUpcoming || hasActiveFilter || viewMode != 0) {
                                        fullDateFmt.format(Date(event.startAt))
                                    } else {
                                        timeFmt.format(Date(event.startAt))
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (idx < filteredEvents.lastIndex) AppleInsetDivider()
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showNewEventDialog = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = "New Event")
        }
    }

    if (showNewEventDialog) {
        NewEventDialog(
            initialDateStr = state.selectedCalendarDate.ifBlank { state.todayDate },
            categories = availableCategories,
            onDismiss = { showNewEventDialog = false },
            onSave = { title, startMs, endMs, location, category, photoPath, reminderMins ->
                showNewEventDialog = false
                onCreateEvent(title, startMs, endMs, location, category, photoPath, reminderMins)
            },
        )
    }

    selectedEventForAction?.let { ev ->
        val latest = state.events.find { it.id == ev.id } ?: ev
        EventActionDialog(
            event = latest,
            fullDateFmt = fullDateFmt,
            onDismiss = { selectedEventForAction = null },
            onMarkDone = {
                selectedEventForAction = null
                onUpdateEventStatus(latest.id, "completed")
            },
            onCancelEvent = {
                selectedEventForAction = null
                onUpdateEventStatus(latest.id, "cancelled")
            },
            onRescheduleTomorrow = {
                selectedEventForAction = null
                onRescheduleEvent(latest.id, latest.startAt + 86_400_000L)
            },
            onAddComment = { comment -> onAddEventComment(latest.id, comment) },
            onAddPhoto = { path -> onAddEventPhoto(latest.id, path) },
            onDelete = {
                selectedEventForAction = null
                onDeleteEvent(latest.id)
            },
        )
    }
}

private fun eventSpansDate(event: Event, dateStr: String, dateFmt: SimpleDateFormat): Boolean {
    val startStr = dateFmt.format(Date(event.startAt))
    val endStr = event.endAt?.let { dateFmt.format(Date(it)) } ?: startStr
    return dateStr >= startStr && dateStr <= endStr
}

@Composable
private fun TimedWeekScheduleCard(
    weekDates: List<String>,
    todayDate: String,
    selectedDate: String,
    events: List<Event>,
    dateFmt: SimpleDateFormat,
    onSelectDate: (String) -> Unit,
    onEventClick: (Event) -> Unit,
) {
    val dayNames = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    val slots = listOf(8, 10, 12, 14, 16, 18, 20)
    val cal = remember { Calendar.getInstance() }

    MementoCard {
        Row(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.width(38.dp))
            weekDates.forEachIndexed { idx, dStr ->
                val dayNum = dStr.takeLast(2).toIntOrNull()?.toString() ?: dStr
                val isSelected = dStr == selectedDate
                val isToday = dStr == todayDate
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            when {
                                isToday -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                                isSelected -> MaterialTheme.colorScheme.primaryContainer
                                else -> Color.Transparent
                            }
                        )
                        .clickable { onSelectDate(dStr) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(dayNames.getOrElse(idx) { "" }, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = dayNum,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        slots.forEach { slotHour ->
            AppleInsetDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 38.dp)
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = "%02d:00".format(slotHour),
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(38.dp).padding(top = 4.dp),
                )
                weekDates.forEach { dStr ->
                    val slotEvents = events.filter { ev ->
                        if (!eventSpansDate(ev, dStr, dateFmt)) return@filter false
                        cal.timeInMillis = ev.startAt
                        val h = cal.get(Calendar.HOUR_OF_DAY)
                        h in slotHour until (slotHour + 2)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 1.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        slotEvents.forEach { ev ->
                            Text(
                                text = ev.title,
                                fontSize = 9.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .clickable { onEventClick(ev) }
                                    .padding(horizontal = 3.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProposalReviewCard(
    proposal: Proposal,
    categories: List<String>,
    dateFmt: SimpleDateFormat,
    onConfirm: (Proposal, String, Long, String?, String?, String) -> Unit,
    onDismiss: (String) -> Unit,
) {
    val initialCal = remember(proposal.id) {
        Calendar.getInstance().apply {
            timeInMillis = proposal.startAt ?: (System.currentTimeMillis() + 3_600_000L)
        }
    }
    var editTitle by remember(proposal.id) { mutableStateOf(proposal.title) }
    var editLocation by remember(proposal.id) { mutableStateOf(proposal.location ?: "") }
    var editDescription by remember(proposal.id) { mutableStateOf(proposal.sourceText ?: "") }
    var editCategory by remember(proposal.id) { mutableStateOf(proposal.category) }
    var selectedDateMs by remember(proposal.id) { mutableStateOf(initialCal.timeInMillis) }
    var selectedHour by remember(proposal.id) { mutableStateOf(initialCal.get(Calendar.HOUR_OF_DAY)) }
    var selectedMinute by remember(proposal.id) { mutableStateOf(initialCal.get(Calendar.MINUTE)) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    MementoCard(modifier = Modifier.padding(bottom = 8.dp)) {
        Text(
            text = "Shared Event",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        AttachmentImagePreview(proposal.attachmentUri)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = editTitle,
            onValueChange = { editTitle = it },
            label = { Text("Title") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.weight(1f),
            ) {
                Text(dateFmt.format(Date(selectedDateMs)))
            }
            OutlinedButton(
                onClick = { showTimePicker = true },
                modifier = Modifier.weight(1f),
            ) {
                Text("%02d:%02d".format(selectedHour, selectedMinute))
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = editLocation,
            onValueChange = { editLocation = it },
            label = { Text("Location (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = editDescription,
            onValueChange = { editDescription = it },
            label = { Text("Description") },
            minLines = 2,
            maxLines = 5,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            categories.forEach { cat ->
                FilterChip(
                    selected = editCategory == cat,
                    onClick = { editCategory = cat },
                    label = { Text(cat.replaceFirstChar { it.uppercase() }) },
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                enabled = editTitle.isNotBlank(),
                onClick = {
                    val cal = Calendar.getInstance().apply {
                        timeInMillis = selectedDateMs
                        set(Calendar.HOUR_OF_DAY, selectedHour)
                        set(Calendar.MINUTE, selectedMinute)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    onConfirm(
                        proposal,
                        editTitle,
                        cal.timeInMillis,
                        editLocation.ifBlank { null },
                        editDescription.ifBlank { null },
                        editCategory,
                    )
                },
            ) {
                Text("Add to Calendar")
            }
            TextButton(onClick = { onDismiss(proposal.id) }) {
                Text("Dismiss")
            }
        }
    }

    if (showDatePicker) {
        val dpState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMs)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dpState.selectedDateMillis?.let { selectedDateMs = it }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = dpState)
        }
    }

    if (showTimePicker) {
        val tpState = rememberTimePickerState(initialHour = selectedHour, initialMinute = selectedMinute)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Time") },
            text = { TimePicker(state = tpState) },
            confirmButton = {
                TextButton(onClick = {
                    selectedHour = tpState.hour
                    selectedMinute = tpState.minute
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun AttachmentImagePreview(path: String?) {
    if (path.isNullOrBlank()) return
    val bitmap = remember(path) {
        runCatching {
            val f = File(path)
            if (f.exists()) BitmapFactory.decodeFile(f.absolutePath) else null
        }.getOrNull()
    } ?: return
    var showFullImage by remember { mutableStateOf(false) }

    Spacer(modifier = Modifier.height(8.dp))
    Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = "Event attachment (tap to enlarge)",
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 260.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { showFullImage = true },
    )

    if (showFullImage) {
        AlertDialog(
            onDismissRequest = { showFullImage = false },
            text = {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Full event attachment",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = { showFullImage = false }) { Text("Close") }
            },
        )
    }
}

@Composable
private fun EventActionDialog(
    event: Event,
    fullDateFmt: SimpleDateFormat,
    onDismiss: () -> Unit,
    onMarkDone: () -> Unit,
    onCancelEvent: () -> Unit,
    onRescheduleTomorrow: () -> Unit,
    onAddComment: (String) -> Unit,
    onAddPhoto: (String) -> Unit,
    onDelete: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var newComment by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = copyUriToEventPhotos(context, uri)
                if (saved != null) onAddPhoto(saved)
            }
        }
    }

    val allPhotos = remember(event.attachmentUri, event.extraPhotos) {
        buildList {
            if (!event.attachmentUri.isNullOrBlank()) add(event.attachmentUri!!)
            event.extraPhotos?.split("\n")?.filter { it.isNotBlank() }?.forEach { add(it) }
        }.distinct()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(event.title) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = buildString {
                        append(fullDateFmt.format(Date(event.startAt)))
                        if (event.endAt != null) append(" → ${fullDateFmt.format(Date(event.endAt!!))}")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (!event.location.isNullOrBlank()) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                val mapIntent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("geo:0,0?q=${Uri.encode(event.location)}"),
                                )
                                runCatching { context.startActivity(mapIntent) }
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Open in Maps",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "${event.location} (tap for Maps)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            textDecoration = TextDecoration.Underline,
                        )
                    }
                }
                Text(
                    text = "Category: ${event.category} • Status: ${event.status}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                allPhotos.forEach { photoPath ->
                    AttachmentImagePreview(photoPath)
                }

                if (!event.notes.isNullOrBlank()) {
                    MementoMarkdownText(
                        text = event.notes!!,
                        baseStyle = MaterialTheme.typography.bodySmall,
                    )
                }

                if (!event.comments.isNullOrBlank()) {
                    Text("Comments & Highlights", style = MaterialTheme.typography.labelMedium)
                    MementoMarkdownText(
                        text = event.comments!!,
                        baseStyle = MaterialTheme.typography.bodySmall,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OutlinedTextField(
                        value = newComment,
                        onValueChange = { newComment = it },
                        label = { Text("Add comment (e.g. got first)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(
                        enabled = newComment.isNotBlank(),
                        onClick = {
                            onAddComment(newComment)
                            newComment = ""
                        },
                    ) { Text("+") }
                }

                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("+ Add Photo from Gallery / Google Photos")
                }

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (event.status != "completed") {
                        Button(
                            onClick = onMarkDone,
                            modifier = Modifier.weight(1f),
                        ) { Text("Complete") }
                    }
                    OutlinedButton(
                        onClick = onRescheduleTomorrow,
                        modifier = Modifier.weight(1f),
                    ) { Text("+1 Day") }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (event.status != "cancelled") {
                        TextButton(onClick = onCancelEvent) { Text("Cancel Event") }
                    }
                    TextButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun NewEventDialog(
    initialDateStr: String,
    categories: List<String>,
    onDismiss: () -> Unit,
    onSave: (String, Long, Long?, String?, String, String?, Int?) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dateFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val initialCal = remember(initialDateStr) {
        Calendar.getInstance().apply {
            runCatching { dateFmt.parse(initialDateStr)?.let { time = it } }
            set(Calendar.HOUR_OF_DAY, 10)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    var title by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("personal") }
    var customCategory by remember { mutableStateOf("") }
    var selectedDateMs by remember { mutableStateOf(initialCal.timeInMillis) }
    var selectedHour by remember { mutableStateOf(10) }
    var selectedMinute by remember { mutableStateOf(0) }
    var isMultiDay by remember { mutableStateOf(false) }
    var endDateMs by remember { mutableStateOf(initialCal.timeInMillis + 86_400_000L) }
    var attachedPhotoPath by remember { mutableStateOf<String?>(null) }
    var reminderMinutes by remember { mutableStateOf<Int?>(30) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                attachedPhotoPath = copyUriToEventPhotos(context, uri)
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { granted ->
        if (granted.values.any { it }) {
            scope.launch {
                fetchCurrentLocationLabel(context)?.let { location = it }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Event") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("Location") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = {
                            val hasFine = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            val hasCoarse = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasFine || hasCoarse) {
                                scope.launch {
                                    fetchCurrentLocationLabel(context)?.let { location = it }
                                }
                            } else {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                    )
                                )
                            }
                        },
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = "Use current location")
                    }
                }
                Text("Category", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat && customCategory.isBlank(),
                            onClick = {
                                category = cat
                                customCategory = ""
                            },
                            label = { Text(cat.replaceFirstChar { it.uppercase() }) },
                        )
                    }
                }
                OutlinedTextField(
                    value = customCategory,
                    onValueChange = { customCategory = it },
                    label = { Text("Or custom category") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xs),
                ) {
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(dateFmt.format(Date(selectedDateMs)))
                    }
                    OutlinedButton(
                        onClick = { showTimePicker = true },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("%02d:%02d".format(selectedHour, selectedMinute))
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = isMultiDay,
                        onClick = { isMultiDay = !isMultiDay },
                        label = { Text("Multi-day") },
                    )
                    if (isMultiDay) {
                        OutlinedButton(onClick = { showEndDatePicker = true }) {
                            Text("Ends: ${dateFmt.format(Date(endDateMs))}")
                        }
                    }
                }
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (attachedPhotoPath != null) "Photo Attached (Tap to change)" else "+ Add Photo")
                }
                AttachmentImagePreview(attachedPhotoPath)
                Text("Alert", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(LifeOsSpacing.xxs)) {
                    listOf(
                        null to "None",
                        15 to "15m",
                        30 to "30m",
                        60 to "1h",
                        1440 to "1 day",
                    ).forEach { (mins, label) ->
                        FilterChip(
                            selected = reminderMinutes == mins,
                            onClick = { reminderMinutes = mins },
                            label = { Text(label) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cal = Calendar.getInstance().apply {
                        timeInMillis = selectedDateMs
                        set(Calendar.HOUR_OF_DAY, selectedHour)
                        set(Calendar.MINUTE, selectedMinute)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    val finalCategory = customCategory.trim().lowercase(Locale.US).ifBlank { category }
                    val finalEndMs = if (isMultiDay) endDateMs.coerceAtLeast(cal.timeInMillis) else null
                    onSave(
                        title,
                        cal.timeInMillis,
                        finalEndMs,
                        location.ifBlank { null },
                        finalCategory,
                        attachedPhotoPath,
                        reminderMinutes,
                    )
                },
                enabled = title.isNotBlank(),
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )

    if (showDatePicker) {
        val dpState = rememberDatePickerState(initialSelectedDateMillis = selectedDateMs)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dpState.selectedDateMillis?.let { selectedDateMs = it }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = dpState)
        }
    }

    if (showEndDatePicker) {
        val dpState = rememberDatePickerState(initialSelectedDateMillis = endDateMs)
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dpState.selectedDateMillis?.let { endDateMs = it }
                    showEndDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showEndDatePicker = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = dpState)
        }
    }

    if (showTimePicker) {
        val tpState = rememberTimePickerState(initialHour = selectedHour, initialMinute = selectedMinute)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Time") },
            text = { TimePicker(state = tpState) },
            confirmButton = {
                TextButton(onClick = {
                    selectedHour = tpState.hour
                    selectedMinute = tpState.minute
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            },
        )
    }
}

private suspend fun copyUriToEventPhotos(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
    runCatching {
        val dir = File(context.filesDir, "event_photos").apply { mkdirs() }
        val dest = File(dir, "ev_${System.nanoTime()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            dest.outputStream().use { output -> input.copyTo(output) }
        } ?: return@runCatching null
        dest.absolutePath
    }.getOrNull()
}

@Suppress("DEPRECATION")
private suspend fun fetchCurrentLocationLabel(context: Context): String? = withContext(Dispatchers.IO) {
    val hasFine = ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val hasCoarse = ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    if (!hasFine && !hasCoarse) return@withContext null

    runCatching {
        val lm = context.getSystemService(LocationManager::class.java) ?: return@runCatching null
        val loc = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            ?: return@runCatching null
        val geocoder = Geocoder(context, Locale.getDefault())
        val addr = geocoder.getFromLocation(loc.latitude, loc.longitude, 1)?.firstOrNull()
        val label = listOfNotNull(addr?.featureName, addr?.subLocality, addr?.locality)
            .distinct()
            .joinToString(", ")
        label.ifBlank { "%.5f, %.5f".format(loc.latitude, loc.longitude) }
    }.getOrNull()
}
