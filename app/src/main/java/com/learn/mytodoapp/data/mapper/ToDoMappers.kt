package com.learn.mytodoapp.data.mapper

import com.learn.mytodoapp.data.local.ToDoListEntity
import com.learn.mytodoapp.data.local.ToDoListItemEntity
import com.learn.mytodoapp.data.local.ToDoListWithItems
import com.learn.mytodoapp.models.ToDoList
import com.learn.mytodoapp.models.ToDoListItem
import java.time.Instant
import java.util.UUID

fun ToDoListWithItems.toDomain(): ToDoList = ToDoList.restore(
    id = UUID.fromString(list.id),
    title = list.title,
    dateCreated = Instant.ofEpochMilli(list.dateCreated),
    items = items.map { it.toDomain() }
)

fun ToDoListItemEntity.toDomain(): ToDoListItem = ToDoListItem.restore(
    id = UUID.fromString(id),
    todoListId = UUID.fromString(todoListId),
    text = text,
    isDone = isDone,
    seq = seq,
    dateCreated = Instant.ofEpochMilli(dateCreated),
    dateModified = Instant.ofEpochMilli(dateModified),
    dateCompleted = dateCompleted?.let(Instant::ofEpochMilli),
)

fun ToDoList.toEntity(): ToDoListEntity = ToDoListEntity(
    id = id.toString(),
    title = title,
    dateCreated = dateCreated.toEpochMilli(),
)

fun ToDoListItem.toEntity(): ToDoListItemEntity = ToDoListItemEntity(
    id = id.toString(),
    todoListId = todoListId.toString(),
    text = text,
    isDone = isDone,
    seq = seq,
    dateCreated = dateCreated.toEpochMilli(),
    dateModified = dateModified.toEpochMilli(),
    dateCompleted = dateCompleted?.toEpochMilli(),
)