package com.learn.mytodoapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learn.mytodoapp.data.repository.ToDoRepository
import com.learn.mytodoapp.models.ToDoList
import com.learn.mytodoapp.models.ToDoListItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class ToDoListDetailUiState(
    val title: String = "",
    val items: List<ToDoListItem> = emptyList(),
    val isLoading: Boolean = true
)

class ToDoListDetailViewModel(
    private val repository: ToDoRepository,
    private val listId: UUID,
) : ViewModel() {

    val uiState: StateFlow<ToDoListDetailUiState> = repository.observeList(listId)
        .map { list ->
            ToDoListDetailUiState(
                title = list?.title.orEmpty(),
                items = list?.renderList().orEmpty(),
                isLoading = false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = ToDoListDetailUiState(),
        )

    fun addItem(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val list = currentList() ?: return@launch
            list.addItemToList(ToDoListItem.createItem(list.id, text))
            repository.saveList(list)
        }
    }

    fun toggleDone(itemId: UUID) {
        updateItem(itemId) { item ->
            if (item.isDone) item.markUndone() else item.markDone()
        }
    }

    fun editItemText(itemId: UUID, newText: String) {
        if (newText.isBlank()) return
        updateItem(itemId) { item -> item.editItemText(newText) }
    }

    fun deleteItem(itemId: UUID) {
        viewModelScope.launch {
            repository.deleteItem(itemId)
        }
    }

    private fun updateItem(itemId: UUID, change: (ToDoListItem) -> Unit) {
        viewModelScope.launch {
            val item = currentList()?.items?.find { it.id == itemId } ?: return@launch
            change(item)
            repository.saveItem(item)
        }
    }

    private suspend fun currentList(): ToDoList? = repository.observeList(listId).first()

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}