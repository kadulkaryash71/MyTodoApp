package com.learn.mytodoapp.models

import java.time.Instant
import java.util.UUID

class ToDoListItem private constructor(
    val id: UUID,
    val todoListId: UUID,
    text: String,
    isDone: Boolean,
    seq: Int,
    val dateCreated: Instant,
    dateModified: Instant,
    dateCompleted: Instant?,
) {
    var text: String = text
        private set

    var isDone: Boolean = isDone
        private set

    var seq: Int = seq
        internal set

    var dateModified: Instant = dateModified
        private set

    var dateCompleted: Instant? = dateCompleted
        private set

    fun markDone(now: Instant = Instant.now()) {
        if (isDone) return
        isDone = true
        dateCompleted = now
        dateModified = now
    }

    fun markUndone(now: Instant = Instant.now()) {
        if (!isDone) return
        isDone = false
        dateCompleted = null
        dateModified = now
    }

    fun editItemText(newText: String, now: Instant = Instant.now()) : ToDoListItem {
        text = validText(newText)
        dateModified = now
        return this
    }

    companion object {

        fun createItem(
            todoListId: UUID,
            text: String,
            now: Instant = Instant.now(),
        ) : ToDoListItem = ToDoListItem(
            id = UUID.randomUUID(),
            todoListId = todoListId,
            text = validText(text),
            isDone = false,
            seq = 0,
            dateCreated = now,
            dateModified = now,
            dateCompleted = null,
        )

        fun restore(
            id: UUID,
            todoListId: UUID,
            text: String,
            isDone: Boolean,
            seq: Int,
            dateCreated: Instant,
            dateModified: Instant,
            dateCompleted: Instant?
        ): ToDoListItem = ToDoListItem(
            id, todoListId, text, isDone, seq, dateCreated, dateModified, dateCompleted
        )

        internal fun validText(raw: String): String {
            val trimmed = raw.trim()
            require(trimmed.isNotEmpty()) {
                "Item text must not be blank"
            }
            return trimmed
        }
    }
}