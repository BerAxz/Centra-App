package com.centra.app.feature.agenda

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.centra.app.domain.model.DefaultCategories
import com.centra.app.domain.model.HabitCategory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryRoute(viewModel: CategoryViewModel = viewModel(factory = CategoryViewModel.Factory)) {
    val categories by viewModel.categories.collectAsState()
    val message by viewModel.message.collectAsState()

    LaunchedEffect(message) {
        message?.let {
            kotlinx.coroutines.delay(3000)
            viewModel.consumeMessage()
        }
    }

    CategoryScreen(
        categories = categories,
        message = message,
        onConsumeMessage = viewModel::consumeMessage,
        onAdd = viewModel::addCategory,
        onUpdate = viewModel::updateCategory,
        onDelete = viewModel::deleteCategory
    )
}

@Composable
fun CategoryScreen(
    categories: List<HabitCategory>,
    message: String?,
    onConsumeMessage: () -> Unit,
    onAdd: (String, Long) -> Unit,
    onUpdate: (HabitCategory) -> Unit,
    onDelete: (HabitCategory) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<HabitCategory?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Categorias",
                    style = MaterialTheme.typography.headlineSmall
                )
                IconButton(onClick = {
                    editingCategory = null
                    showDialog = true
                }) {
                    Icon(Icons.Filled.Add, contentDescription = "Añadir categoria")
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(categories, key = { it.id }) { category ->
                    CategoryRow(
                        category = category,
                        onClick = {
                            if (!category.isDefault) {
                                editingCategory = category
                                showDialog = true
                            }
                        }
                    )
                }
            }
        }

        if (showDialog) {
            CategoryDialog(
                category = editingCategory,
                onDismiss = { showDialog = false },
                onSave = { name, color ->
                    if (editingCategory != null) {
                        onUpdate(editingCategory!!.copy(name = name, color = color))
                    } else {
                        onAdd(name, color)
                    }
                    showDialog = false
                }
            )
        }
    }
}

@Composable
private fun CategoryRow(category: HabitCategory, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(10.dp),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color(category.color))
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                category.name,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            if (category.isDefault) {
                Text(
                    "por defecto",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryDialog(
    category: HabitCategory?,
    onDismiss: () -> Unit,
    onSave: (name: String, color: Long) -> Unit
) {
    val isEditing = category != null
    var name by remember { mutableStateOf(category?.name ?: "") }
    var selectedColor by remember { mutableStateOf(category?.color ?: DefaultCategories.customPalette.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEditing) "Editar categoria" else "Nueva categoria") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("Color", style = MaterialTheme.typography.bodySmall)
                Spacer(modifier = Modifier.height(6.dp))
                Column {
                    DefaultCategories.customPalette.chunked(5).forEach { rowColors ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            rowColors.forEach { color ->
                                val isSelected = color == selectedColor
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color(color))
                                        .then(
                                            if (isSelected) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                            else Modifier
                                        )
                                        .clickable { selectedColor = color }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(name, selectedColor) },
                enabled = name.isNotBlank()
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}