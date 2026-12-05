package com.learn.mytodoapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learn.mytodoapp.data.repository.ToDoRepository
import com.learn.mytodoapp.models.ToDoList
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID


data class ToDoListsUiState(
    val lists: List<ToDoList> = emptyList(),
    val isLoading: Boolean = true
)

class ToDoListsViewModel(
    private val repository: ToDoRepository,
) : ViewModel() {

    val uiState: StateFlow<ToDoListsUiState> = repository.observeLists()
        .map { lists -> ToDoListsUiState(lists = lists, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = ToDoListsUiState(),
        )

    fun createList(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.saveList(ToDoList.createList(title))
        }
    }

    fun deleteList(listId: UUID) {
        viewModelScope.launch {
            repository.deleteList(listId)
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
