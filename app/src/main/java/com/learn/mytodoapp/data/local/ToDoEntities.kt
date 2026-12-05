package com.learn.mytodoapp.data.local

import androidx.room3.Embedded
import androidx.room3.Relation
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey
import androidx.room3.Index

@Entity(tableName = "todo_lists")
data class ToDoListEntity(
    @PrimaryKey val id: String,
    val title: String,
    val dateCreated: Long
)

@Entity(
    tableName = "todo_list_items",
    foreignKeys = [
        ForeignKey(
            entity = ToDoListEntity::class,
            parentColumns = ["id"],
            childColumns = ["todoListId"],
            onDelete = ForeignKey.CASCADE
        ),
    ],
    indices = [Index("todoListId")],
)
data class ToDoListItemEntity (
    @PrimaryKey val id: String,
    val todoListId: String,
    val text: String,
    val isDone: Boolean,
    val seq: Int,
    val dateCreated: Long,
    val dateModified: Long,
    val dateCompleted: Long,
)

data class ToDoListWithItems (
    @Embedded val list: ToDoListEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "todoListId"
    )
    val items: List<ToDoListItemEntity>,
)

