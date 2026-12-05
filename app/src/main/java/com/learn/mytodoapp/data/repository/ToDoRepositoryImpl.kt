package com.learn.mytodoapp.data.repository

import androidx.room3.immediateTransaction
import androidx.room3.useWriterConnection
import com.learn.mytodoapp.data.mapper.toEntity
import com.learn.mytodoapp.data.mapper.toDomain
import com.learn.mytodoapp.data.local.ToDoDatabase
import com.learn.mytodoapp.models.ToDoList
import com.learn.mytodoapp.models.ToDoListItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class ToDoRepositoryImpl(
    private val database: ToDoDatabase,
) : ToDoRepository {

    private val dao = database.toDoDao()

    override fun observeLists(): Flow<List<ToDoList>> =
        dao.observeListsWithItems().map { rows -> rows.map { it.toDomain() } }

    override suspend fun observeList(listId: UUID): Flow<ToDoList> =
        dao.observeListWithItems(listId.toString()).map { it?.toDomain() as ToDoList }

    override suspend fun saveList(list: ToDoList) {
        database.useWriterConnection { transactor ->
            transactor.immediateTransaction {
                dao.upsertList(list.toEntity())
                dao.upsertItems(list.items.map { it.toEntity() })
            }
        }
    }

    override suspend fun saveItem(item: ToDoListItem) {
        dao.upsertItems(listOf(item.toEntity()))
    }

    override suspend fun deleteList(listId: UUID) {
        dao.deleteList(listId.toString())
    }

    override suspend fun deleteItem(itemId: UUID) {
        dao.deleteItem(itemId.toString())
    }
}