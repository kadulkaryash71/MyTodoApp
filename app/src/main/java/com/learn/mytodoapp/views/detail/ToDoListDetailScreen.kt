package com.learn.mytodoapp.views.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.learn.mytodoapp.di.LocalAppContainer
import com.learn.mytodoapp.models.ToDoListItem
import com.learn.mytodoapp.viewmodel.ToDoListDetailUiState
import com.learn.mytodoapp.viewmodel.ToDoListDetailViewModel
import com.learn.mytodoapp.views.common.TextInputDialog
import java.util.UUID

@Composable
fun ToDoListDetailScreen(
    listId: UUID,
    onBack: () -> Unit,
) {
    val repository = LocalAppContainer.current.toDoRepository
    val viewModel: ToDoListDetailViewModel = viewModel(
        key = listId.toString(),
        factory = viewModelFactory {
            initializer { ToDoListDetailViewModel(repository, listId) }
        }
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ToDoListDetailContent(
        state = state,
        onBack = onBack,
        onAddItem = viewModel::addItem,
        onToggleDone = viewModel::toggleDone,
        onEditItem = viewModel::editItemText,
        onDeleteItem = viewModel::deleteItem,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToDoListDetailContent(
    state: ToDoListDetailUiState,
    onBack: () -> Unit,
    onAddItem: (String) -> Unit,
    onToggleDone: (UUID) -> Unit,
    onEditItem: (UUID, String) -> Unit,
    onDeleteItem: (UUID) -> Unit,
) {
    var newItemText by rememberSaveable { mutableStateOf("") }
    var itemBeingEdited by remember { mutableStateOf<ToDoListItem?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = newItemText,
                    onValueChange = { newItemText = it },
                    placeholder = { Text("New item") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        onAddItem(newItemText)
                        newItemText = ""
                    },
                    enabled = newItemText.isNotBlank(),
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add item")
                }
            }
        },
    ) { padding ->
        if (!state.isLoading) {
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(horizontal = 16.dp),
                verticalAlignment = Arrangement.spacedBy(4.dp),
            ) {
                items(items = state.items, key = { it.id }) { item ->
                    ItemRow(
                        item = item,
                        onToggle = { onToggleDone(item.id) },
                        onClick = { itemBeingEdited = item },
                        onDelete = { onDeleteItem(item.id) },
                    )
                }
            }
        }
    }

    itemBeingEdited?.let { item ->
        TextInputDialog(
            title = "Edit item",
            confirmLabel = "Save",
            initialText = item.text,
            onConfirm = { newText ->
                onEditItem(item.id, newText)
                itemBeingEdited = null
            },
            onDismiss = { itemBeingEdited = null }
        )
    }
}

@Composable
private fun ItemRow(
    item: ToDoListItem,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier.fullMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = item.isDone, onCheckedChange = { onToggle() })
        Text(
            text = item.text,
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onClick),
            style = MaterialTheme.typography.bodyLarge,
            textDecoration = if (item.isDone) TextDecoration.LineThrough else null,
        )
        IconButton(onClick = OnDelete) {
            Icon(Icons.Default.Delete, contentDescription = "Delete item")
        }
    }
}