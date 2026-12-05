package com.learn.mytodoapp.models

import java.time.Instant
import java.util.UUID

class ToDoList private constructor(
    val id: UUID,
    val title: String,
    val dateCreated: Instant,
    initialItems: List<ToDoListItem>,
) {
    private val _items: MutableList<ToDoListItem> = initialItems.sortedBy { it.seq }.toMutableList()

    val items: List<ToDoListItem> get() = _items.toList()

    fun addItemToList(item: ToDoListItem) {
        require(item.todoListId == id) { "Items belongs to a different list" }
        item.seq = (_items.maxOfOrNull { it.seq } ?: 0 ) + 1
        _items.add(item)
    }

    fun renderList(): List<ToDoListItem> = _items.sortedBy { it.seq }

    companion object {

        fun createList(title: String, now: Instant = Instant.now()) : ToDoList =
            ToDoList(
                id = UUID.randomUUID(),
                title = validTitle(title),
                dateCreated = now,
                initialItems = emptyList(),
            )

        fun restore(id: UUID, title: String, dateCreated: Instant, items: List<ToDoListItem>) =
            ToDoList(id, title, dateCreated, items)

        private fun validTitle(raw: String): String {
            val trimmed = raw.trim()
            require(trimmed.isNotEmpty()) { "List title must not be blank" }
            return trimmed
        }
    }
}