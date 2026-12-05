package com.learn.mytodoapp.data.local

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ToDoDao {

    @Transaction
    @Query("SELECT * FROM todo_lists ORDER BY dateCreated DESC")
    fun observeListsWithItems(): Flow<List<ToDoListWithItems>>

    @Transaction
    @Query("SELECT * FROM todo_list_items WHERE id = :listId")
    suspend fun observeListWithItems(listId: String): Flow<ToDoListWithItems?>

    @Upsert
    suspend fun upsertList(list: ToDoListEntity)

    @Upsert
    suspend fun upsertItems(items: List<ToDoListItemEntity>)

    @Query("DELETE FROM todo_lists WHERE id = :listId")
    suspend fun deleteList(listId: String)

    @Query("DELETE FROM todo_list_items WHERE id = :itemId")
    suspend fun deleteItem(itemId: String)
}