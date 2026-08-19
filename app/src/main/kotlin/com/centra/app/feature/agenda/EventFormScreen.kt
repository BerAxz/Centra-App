package com.centra.app.feature.agenda

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventFormRoute(
    eventId: Long? = null,
    prefillDay: DayOfWeek? = null,
    prefillTime: LocalTime? = null,
    onSaved: () -> Unit = {},
    viewModel: EventViewModel = viewModel(factory = EventViewModel.Factory)
) {
    LaunchedEffect(eventId) {
        if (eventId != null && eventId > 0) viewModel.loadForEdit(eventId)
        else if (prefillDay != null && prefillTime != null) viewModel.prefillDay(prefillDay, prefillTime)
    }

    val formState by viewModel.formState.collectAsState()
    val message by viewModel.message.collectAsState()

    LaunchedEffect(formState.saved) { if (formState.saved) onSaved() }

    EventFormContent(
        formState = formState,
        message = message,
        onConsumeMessage = viewModel::consumeMessage,
        onNameChange = viewModel::updateName,
        onDescriptionChange = viewModel::updateDescription,
        onToggleDay = viewModel::toggleDay,
        onDayTimeChange = viewModel::updateDayTime,
        onStartDateChange = viewModel::updateStartDate,
        onEndDateChange = viewModel::updateEndDate,
        onActiveChange = viewModel::updateIsActive,
        onSave = viewModel::save,
        onDelete = viewModel::delete
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventFormContent(
    formState: EventFormState,
    message: String?,
    onConsumeMessage: () -> Unit,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onToggleDay: (DayOfWeek) -> Unit,
    onDayTimeChange: (DayOfWeek, LocalTime, LocalTime) -> Unit,
    onStartDateChange: (LocalDate) -> Unit,
    onEndDateChange: (LocalDate?) -> Unit,
    onActiveChange: (Boolean) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var showTimePickerFor by remember { mutableStateOf<Pair<DayOfWeek, Boolean>?>(null) }

    val isEditing = formState.eventId != null
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(message) { message?.let { snackbarHostState.showSnackbar(it); onConsumeMessage() } }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Editar evento" else "Nuevo evento") },
                actions = { if (isEditing) { IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = "Eliminar") } } }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onSave, modifier = Modifier.fillMaxWidth().padding(16.dp), enabled = !formState.isSaving) {
                    Text(if (isEditing) "Guardar cambios" else "Crear evento")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)
        ) {
            OutlinedTextField(
                value = formState.name, onValueChange = onNameChange, label = { Text("Nombre") },
                isError = formState.errors.containsKey("name"),
                supportingText = formState.errors["name"]?.let { t -> { Text(t) } },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = formState.description, onValueChange = onDescriptionChange,
                label = { Text("Descripcion (opcional)") }, modifier = Modifier.fillMaxWidth(), minLines = 2
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text("Dias", style = MaterialTheme.typography.titleSmall)
            if (formState.errors.containsKey("days")) {
                Text(formState.errors["days"]!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                DayOfWeek.entries.forEach { day ->
                    FilterChip(
                        selected = day in formState.selectedDays,
                        onClick = { onToggleDay(day) },
                        label = { Text(day.getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("es"))) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            formState.selectedDays.sortedBy { it.value }.forEach { day ->
                val (start, end) = formState.daySchedules[day] ?: return@forEach
                val errorKey = "time_${day.value}"
                val hasError = formState.errors.containsKey(errorKey)
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(day.getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("es")), modifier = Modifier.width(40.dp))
                    OutlinedTextField(
                        value = start.format(DateTimeFormatter.ofPattern("HH:mm")), onValueChange = {}, readOnly = true,
                        enabled = false,
                        modifier = Modifier.weight(1f).clickable { showTimePickerFor = day to true },
                        isError = hasError, singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledBorderColor = if (hasError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    Text(" - ", modifier = Modifier.padding(horizontal = 4.dp))
                    OutlinedTextField(
                        value = end.format(DateTimeFormatter.ofPattern("HH:mm")), onValueChange = {}, readOnly = true,
                        enabled = false,
                        modifier = Modifier.weight(1f).clickable { showTimePickerFor = day to false },
                        isError = hasError, singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledBorderColor = if (hasError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
                if (hasError) { Text(formState.errors[errorKey]!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(start = 44.dp)) }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = formState.startDate.toString(), onValueChange = {}, readOnly = true,
                    enabled = false,
                    label = { Text("Fecha inicio") },
                    modifier = Modifier.weight(1f).clickable { showDatePicker = true }, singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                OutlinedTextField(
                    value = formState.endDate?.toString() ?: "Sin fin", onValueChange = {}, readOnly = true,
                    enabled = false,
                    label = { Text("Fecha fin (opcional)") }, isError = formState.errors.containsKey("endDate"),
                    modifier = Modifier.weight(1f).clickable { showEndDatePicker = true }, singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                        disabledBorderColor = if (formState.errors.containsKey("endDate")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
            if (formState.errors.containsKey("endDate")) {
                Text(formState.errors["endDate"]!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Activo", modifier = Modifier.weight(1f))
                Switch(checked = formState.isActive, onCheckedChange = onActiveChange)
            }
        }
    }

    if (showDatePicker) {
        val dpState = rememberDatePickerState(initialSelectedDateMillis = formState.startDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli())
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = { TextButton(onClick = { dpState.selectedDateMillis?.let { onStartDateChange(java.time.Instant.ofEpochMilli(it).atZone(java.time.ZoneId.systemDefault()).toLocalDate()) }; showDatePicker = false }) { Text("OK") } },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") } }
        ) { DatePicker(state = dpState) }
    }

    if (showEndDatePicker) {
        val endMillis = formState.endDate?.atStartOfDay(java.time.ZoneId.systemDefault())?.toInstant()?.toEpochMilli()
        val dpState = rememberDatePickerState(initialSelectedDateMillis = endMillis)
        DatePickerDialog(
            onDismissRequest = { showEndDatePicker = false },
            confirmButton = { TextButton(onClick = { dpState.selectedDateMillis?.let { onEndDateChange(java.time.Instant.ofEpochMilli(it).atZone(java.time.ZoneId.systemDefault()).toLocalDate()) } ?: onEndDateChange(null); showEndDatePicker = false }) { Text("OK") } },
            dismissButton = { Row { TextButton(onClick = { onEndDateChange(null); showEndDatePicker = false }) { Text("Quitar") }; TextButton(onClick = { showEndDatePicker = false }) { Text("Cancelar") } } }
        ) { DatePicker(state = dpState) }
    }

    if (showTimePickerFor != null) {
        val (day, isStart) = showTimePickerFor!!
        val currentTime = formState.daySchedules[day]?.let { if (isStart) it.first else it.second } ?: LocalTime.NOON
        
        val timePickerState = rememberTimePickerState(
            initialHour = currentTime.hour,
            initialMinute = currentTime.minute,
            is24Hour = true
        )

        AlertDialog(
            onDismissRequest = { showTimePickerFor = null },
            title = { Text("${if (isStart) "Inicio" else "Fin"} - ${day.getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es"))}") },
            text = {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val newTime = LocalTime.of(timePickerState.hour, timePickerState.minute)
                    val current = formState.daySchedules[day] ?: (newTime to newTime.plusHours(1))
                    val updated = if (isStart) newTime to current.second else current.first to newTime
                    onDayTimeChange(day, updated.first, updated.second)
                    showTimePickerFor = null
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showTimePickerFor = null }) { Text("Cancelar") } }
        )
    }
}