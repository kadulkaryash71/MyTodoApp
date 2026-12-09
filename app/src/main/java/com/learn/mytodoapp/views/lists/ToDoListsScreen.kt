package com.learn.mytodoapp.views.lists

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.learn.mytodoapp.di.LocalAppContainer
import com.learn.mytodoapp.models.ToDoList
import com.learn.mytodoapp.viewmodel.ToDoListsUiState
import com.learn.mytodoapp.viewmodel.ToDoListsViewModel
import com.learn.mytodoapp.views.common.TextInputDialog
import java.util.UUID

@Composable
fun ToDoListsScreen(
    onListClick: (UUID) -> Unit,
) {
    val repository = LocalAppContainer.current.toDoRepository
    val viewModel: ToDoListsViewModel = viewModel(
        factory = viewModelFactory {
            initializer { ToDoListsViewModel(repository) }
        },
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ToDoListsContent(
        state = state,
        onListClick = onListClick,
        onCreateList = viewModel::createList,
        onDeleteList = viewModel::deleteList,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToDoListsContent(
    state: ToDoListsUiState,
    onListClick: (UUID) -> Unit,
    onCreateList: (String) -> Unit,
    onDeleteList (UUID) -> Unit,
) {

    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("My Lists") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "New list")
            }
        },
    ) { padding ->
        if (!state.isLoading) {
            if (state.lists.isEmpty()) {
                EmptyLists(modifier = Modifier.padding(padding))
            } else {
                LazyColumn(
                    modifier = (Modifier.padding(padding)),
                    contentPadding = PaddingValues(16.dp),
                    verticalAlignment = Arrangement.spacedBy(12.dp),
                ) {
                    items(items = state.lists, key = { it.id }) { list ->
                        ToDoListCard(
                            list = list,
                            onClick = { onListClick(list.id) },
                            onDelete = { onDeleteList(list.id) },
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        TextDialogInput(
            title = "New List",
            confirmLabel = "Create",
            onConfirm = { title ->
                onCreateList(title)
                showCreateDialog = false
            },
            onDismiss = { showCreateDialog = false },
        )
    }
}

@Composable
private fun ToDoListCard(
    list: ToDoList,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val total = list.items.size
    val done = list.items.count { it.isDone }

    Card(onClick = onClick, modifier = Modifier.fullMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(list.title, style = MaterialTheme.typography.titleMedium)
                Text("$done of $total done", style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete list")
            }
        }
    }
}

@Composable
fun EmptyLists(
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fullMaxSize(), contentAlignment = Alignment.Center) {
        Text("No lists yet. Tap + to create one.")
    }
}