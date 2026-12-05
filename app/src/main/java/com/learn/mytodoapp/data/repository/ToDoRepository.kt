package com.learn.mytodoapp.data.repository

import com.learn.mytodoapp.models.ToDoList
import com.learn.mytodoapp.models.ToDoListItem
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface ToDoRepository {

    fun observeLists(): Flow<List<ToDoList>>

    suspend fun observeList(listId: UUID): Flow<ToDoList?>

    suspend fun saveList(list: ToDoList)

    suspend fun deleteList(listId: UUID)

    suspend fun saveItem(item: ToDoListItem)

    suspend fun deleteItem(itemId: UUID)
}