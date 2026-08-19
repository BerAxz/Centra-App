package com.centra.app.feature.agenda

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.centra.app.domain.model.CalendarItem
import com.centra.app.domain.model.CalendarItemType
import com.centra.app.navigation.CentraRoutes
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun AgendaScreen(navController: NavController? = null) {
    AgendaCalendarRoute(navController)
}

@Composable
private fun AgendaCalendarRoute(navController: NavController? = null) {
    AgendaCalendarContent(
        onNavigateToHabit = { habitId, day, time ->
            navController?.navigate(
                CentraRoutes.habitForm(habitId, day?.name, time?.format(DateTimeFormatter.ofPattern("HH:mm")))
            )
        },
        onNavigateToEvent = { eventId, day, time ->
            navController?.navigate(
                CentraRoutes.eventForm(eventId, day?.name, time?.format(DateTimeFormatter.ofPattern("HH:mm")))
            )
        }
    )
}

@Composable
fun AgendaCalendarContent(
    onNavigateToHabit: (Long?, DayOfWeek?, LocalTime?) -> Unit,
    onNavigateToEvent: (Long?, DayOfWeek?, LocalTime?) -> Unit,
    viewModel: AgendaViewModel = viewModel(factory = AgendaViewModel.Factory)
) {
    val items by viewModel.calendarItems.collectAsState()
    val weekDays by viewModel.weekDays.collectAsState()
    val weekStart by viewModel.currentWeekStart.collectAsState()
    val today = LocalDate.now()

    var isListView by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var addDay by remember { mutableStateOf<LocalDate?>(null) }
    var addTime by remember { mutableStateOf(LocalTime.of(9, 0)) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Week navigation header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isListView) {
                IconButton(onClick = { viewModel.previousWeek() }) {
                    Icon(Icons.Filled.ChevronLeft, contentDescription = null)
                }
            }
            Text(
                text = "${weekStart.format(DateTimeFormatter.ofPattern("d MMM"))} - ${weekStart.plusDays(6).format(DateTimeFormatter.ofPattern("d MMM, yyyy"))}",
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleSmall
            )
            if (!isListView) {
                IconButton(onClick = { viewModel.goToCurrentWeek() }) {
                    Text("Hoy", style = MaterialTheme.typography.labelMedium)
                }
                IconButton(onClick = { viewModel.nextWeek() }) {
                    Icon(Icons.Filled.ChevronRight, contentDescription = null)
                }
            }
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "Menu")
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(
                        text = { Text(if (isListView) "Vista calendario" else "Vista lista") },
                        onClick = { isListView = !isListView; showMenu = false }
                    )
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize().weight(1f)) {
            if (isListView) {
                ListViewContent(items, weekDays, today, viewModel, onNavigateToHabit, onNavigateToEvent)
            } else {
                CalendarGridView(
                    weekDays, today, items, viewModel,
                    onNavigateToHabit, onNavigateToEvent,
                    onEmptySlotTap = { day, time ->
                        addDay = day; addTime = time; showAddDialog = true
                    }
                )
            }

            FloatingActionButton(
                onClick = { addDay = null; addTime = LocalTime.of(9, 0); showAddDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Añadir")
            }
        }
    }

    if (showAddDialog) {
        AddItemDialog(
            initialDay = addDay?.dayOfWeek,
            initialTime = addTime,
            onDismiss = { showAddDialog = false; addDay = null; addTime = LocalTime.of(9, 0) },
            onAddHabit = { day, time ->
                showAddDialog = false
                addDay = null; addTime = LocalTime.of(9, 0)
                onNavigateToHabit(null, day, time)
            },
            onAddEvent = { day, time ->
                showAddDialog = false
                addDay = null; addTime = LocalTime.of(9, 0)
                onNavigateToEvent(null, day, time)
            }
        )
    }
}

@Composable
private fun AddItemDialog(
    initialDay: DayOfWeek? = null,
    initialTime: LocalTime? = null,
    onDismiss: () -> Unit,
    onAddHabit: (DayOfWeek?, LocalTime?) -> Unit,
    onAddEvent: (DayOfWeek?, LocalTime?) -> Unit
) {
    var selectedDay by remember { mutableStateOf<DayOfWeek?>(initialDay ?: LocalDate.now().dayOfWeek) }
    var hour by remember { mutableIntStateOf(initialTime?.hour ?: LocalTime.now().hour) }
    var minute by remember { mutableIntStateOf(initialTime?.minute ?: 0) }
    var showDayPicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Añadir al calendario") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Dia:", modifier = Modifier.weight(0.4f))
                    TextButton(onClick = { showDayPicker = true }) {
                        Text(selectedDay?.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es")) ?: "Seleccionar")
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Hora:", modifier = Modifier.weight(0.4f))
                    TextButton(onClick = { showTimePicker = true }) {
                        Text("%02d:%02d".format(hour, minute))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onAddHabit(selectedDay, LocalTime.of(hour, minute)) }) {
                Text("Habito")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onAddEvent(selectedDay, LocalTime.of(hour, minute)) }) {
                    Text("Evento")
                }
                TextButton(onClick = onDismiss) { Text("Cancelar") }
            }
        }
    )

    if (showDayPicker) {
        AlertDialog(
            onDismissRequest = { showDayPicker = false },
            title = { Text("Seleccionar dia") },
            text = {
                Column {
                    DayOfWeek.entries.forEach { day ->
                        TextButton(
                            onClick = { selectedDay = day; showDayPicker = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(day.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es")))
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showDayPicker = false }) { Text("Cancelar") } }
        )
    }

    if (showTimePicker) {
        var h by remember { mutableIntStateOf(hour) }
        var m by remember { mutableIntStateOf(minute) }
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Seleccionar hora") },
            text = {
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = h.toString().padStart(2, '0'),
                        onValueChange = { v -> v.toIntOrNull()?.let { if (it in 0..23) h = it } },
                        label = { Text("Hora") },
                        singleLine = true,
                        modifier = Modifier.width(80.dp)
                    )
                    Text("  :  ", style = MaterialTheme.typography.headlineSmall)
                    OutlinedTextField(
                        value = m.toString().padStart(2, '0'),
                        onValueChange = { v -> v.toIntOrNull()?.let { if (it in 0..59) m = it } },
                        label = { Text("Min") },
                        singleLine = true,
                        modifier = Modifier.width(80.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    hour = h; minute = m; showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showTimePicker = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun ListViewContent(
    items: List<CalendarItem>,
    weekDays: List<LocalDate>,
    today: LocalDate,
    viewModel: AgendaViewModel,
    onNavigateToHabit: (Long?, DayOfWeek?, LocalTime?) -> Unit,
    onNavigateToEvent: (Long?, DayOfWeek?, LocalTime?) -> Unit
) {
    var selectedItem by remember { mutableStateOf<CalendarItem?>(null) }
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        for (day in weekDays) {
            val dayItems = items.filter { it.startDateTime.toLocalDate() == day }
            val isToday = day == today

            item(key = "header-${day}") {
                Surface(
                    color = if (isToday) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${day.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es"))} ${day.dayOfMonth}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            if (dayItems.isEmpty()) {
                item(key = "empty-${day}") {
                    Text(
                        "Sin actividades",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 32.dp, vertical = 8.dp)
                    )
                }
            } else {
                items(dayItems, key = { it.id }) { item ->
                    val blockColor = when (item.type) {
                        CalendarItemType.HABIT -> Color(item.categoryColor ?: 0xFFD0D0D0)
                        CalendarItemType.EVENT -> Color(0xFFD0D0D0)
                    }
                    ListItem(
                        headlineContent = {
                            Text(
                                item.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (item.isCompleted) FontWeight.Normal else FontWeight.Medium,
                                color = if (item.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                            )
                        },
                        supportingContent = {
                            Text(
                                "${item.startDateTime.format(timeFormatter)} - ${item.endDateTime.format(timeFormatter)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        leadingContent = {
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(40.dp)
                                    .padding(start = 8.dp)
                                    .background(blockColor.takeIf { !item.isCompleted } ?: MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.small)
                            )
                        },
                        modifier = Modifier.clickable { selectedItem = item }
                    )
                }
            }
        }
    }

    selectedItem?.let { item ->
        ItemActionDialog(
            item = item,
            onDismiss = { selectedItem = null },
            onComplete = { viewModel.setCompleted(item.sourceId, item.startDateTime.toLocalDate(), !item.isCompleted) },
            onEdit = {
                if (item.type == CalendarItemType.HABIT) onNavigateToHabit(item.sourceId, null, null)
                else onNavigateToEvent(item.sourceId, null, null)
            },
            onDelete = {
                if (item.type == CalendarItemType.HABIT) viewModel.deleteHabit(item.sourceId)
                else viewModel.deleteEvent(item.sourceId)
            }
        )
    }
}

@Composable
private fun CalendarGridView(
    weekDays: List<LocalDate>,
    today: LocalDate,
    items: List<CalendarItem>,
    viewModel: AgendaViewModel,
    onNavigateToHabit: (Long?, DayOfWeek?, LocalTime?) -> Unit,
    onNavigateToEvent: (Long?, DayOfWeek?, LocalTime?) -> Unit,
    onEmptySlotTap: (LocalDate, LocalTime) -> Unit
) {
    val horizontalScrollState = rememberScrollState()
    val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
    var selectedItem by remember { mutableStateOf<CalendarItem?>(null) }

    Row(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.width(42.dp), horizontalAlignment = Alignment.End) {
            Spacer(modifier = Modifier.height(36.dp))
            for (hour in 6..23) {
                Box(modifier = Modifier.height(60.dp).padding(end = 4.dp), contentAlignment = Alignment.TopEnd) {
                    Text("$hour", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Row(modifier = Modifier.horizontalScroll(horizontalScrollState)) {
            for (day in weekDays) {
                val isToday = day == today
                val dayItems = items.filter { it.startDateTime.toLocalDate() == day }
                val headerColor = if (isToday) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                val textColor = if (isToday) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface

                Column(modifier = Modifier.width(105.dp)) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(36.dp).background(headerColor, MaterialTheme.shapes.small).padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(day.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("es")), fontSize = 11.sp, fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal, color = textColor)
                            Text(day.dayOfMonth.toString(), fontSize = 13.sp, fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal, color = textColor)
                        }
                    }

                    Box(modifier = Modifier.fillMaxWidth().height(60.dp * 17)) {
                        for (hour in 6..23) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(60.dp)
                                    .offset(y = ((hour - 6) * 60).dp)
                                    .clickable { onEmptySlotTap(day, LocalTime.of(hour, 0)) }
                            ) {
                                HorizontalDivider(modifier = Modifier.align(Alignment.TopCenter), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            }
                        }
                        if (isToday) {
                            Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)))
                        }
                        for (item in dayItems) {
                            CalendarBlock(item = item, timeFormatter = timeFormatter, columnWidth = 105.dp, onClick = { selectedItem = item })
                        }
                    }
                }
            }
        }
    }

    selectedItem?.let { item ->
        ItemActionDialog(
            item = item,
            onDismiss = { selectedItem = null },
            onComplete = { viewModel.setCompleted(item.sourceId, item.startDateTime.toLocalDate(), !item.isCompleted) },
            onEdit = {
                if (item.type == CalendarItemType.HABIT) onNavigateToHabit(item.sourceId, null, null)
                else onNavigateToEvent(item.sourceId, null, null)
            },
            onDelete = {
                if (item.type == CalendarItemType.HABIT) viewModel.deleteHabit(item.sourceId)
                else viewModel.deleteEvent(item.sourceId)
            }
        )
    }
}

@Composable
private fun CalendarBlock(
    item: CalendarItem,
    timeFormatter: DateTimeFormatter,
    columnWidth: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    val startHour = item.startDateTime.hour + item.startDateTime.minute / 60.0
    val endHour = item.endDateTime.hour + item.endDateTime.minute / 60.0
    val topOffset = ((startHour - 6) * 60).dp
    val height = ((endHour - startHour) * 60).dp.coerceAtLeast(24.dp)

    val blockColor = when (item.type) {
        CalendarItemType.HABIT -> if (item.isCompleted) Color(0xFFE0DED8) else Color(item.categoryColor ?: 0xFFD0D0D0)
        CalendarItemType.EVENT -> Color(0xFFD0D0D0)
    }

    Box(
        modifier = Modifier
            .width(columnWidth - 4.dp)
            .height(height)
            .offset(y = topOffset)
            .padding(horizontal = 1.dp, vertical = 0.5.dp)
            .clip(MaterialTheme.shapes.extraSmall)
            .background(blockColor)
            .clickable { onClick() }
            .padding(2.dp)
    ) {
        Column {
            Text(item.title, fontSize = 10.sp, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (height > 30.dp) {
                Text("${item.startDateTime.format(timeFormatter)}", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ItemActionDialog(
    item: CalendarItem,
    onDismiss: () -> Unit,
    onComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(item.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "${item.startDateTime.format(DateTimeFormatter.ofPattern("HH:mm"))} - ${item.endDateTime.format(DateTimeFormatter.ofPattern("HH:mm"))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                if (item.type == CalendarItemType.HABIT) {
                    TextButton(
                        onClick = { onComplete(); onDismiss() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (item.isCompleted) "Marcar no completado" else "Marcar completado")
                    }
                }
                TextButton(
                    onClick = { onEdit(); onDismiss() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Editar")
                }
                TextButton(
                    onClick = { onDelete(); onDismiss() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}