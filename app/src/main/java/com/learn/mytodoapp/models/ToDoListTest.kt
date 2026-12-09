// app/src/test/java/com/example/todo/models/ToDoListTest.kt
package com.example.todo.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.util.UUID

class ToDoListTest {

    private val t0: Instant = Instant.parse("2026-01-01T00:00:00Z")
    private val t1: Instant = Instant.parse("2026-01-02T00:00:00Z")

    @Test
    fun `createItem trims text and starts not done`() {
        val list = ToDoList.createList("Groceries", t0)

        val item = ToDoListItem.createItem(list.id, "  Milk  ", t0)

        assertEquals("Milk", item.text)
        assertFalse(item.isDone)
        assertNull(item.dateCompleted)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `blank item text is rejected`() {
        ToDoListItem.createItem(UUID.randomUUID(), "   ", t0)
    }

    @Test
    fun `markDone sets completion date and markUndone clears it`() {
        val item = ToDoListItem.createItem(UUID.randomUUID(), "Task", t0)

        item.markDone(t1)
        assertTrue(item.isDone)
        assertEquals(t1, item.dateCompleted)

        item.markUndone(t1)
        assertFalse(item.isDone)
        assertNull(item.dateCompleted)
    }

    @Test
    fun `addItemToList assigns increasing sequence numbers`() {
        val list = ToDoList.createList("Work", t0)
        val first = ToDoListItem.createItem(list.id, "First", t0)
        val second = ToDoListItem.createItem(list.id, "Second", t0)

        list.addItemToList(first)
        list.addItemToList(second)

        assertEquals(1, first.seq)
        assertEquals(2, second.seq)
    }

    @Test
    fun `renderList returns items ordered by seq`() {
        val listId = UUID.randomUUID()
        val second = ToDoListItem.restore(
            UUID.randomUUID(), listId, "B", false, 2, t0, t0, null,
        )
        val first = ToDoListItem.restore(
            UUID.randomUUID(), listId, "A", false, 1, t0, t0, null,
        )
        val list = ToDoList.restore(listId, "Mixed", t0, listOf(second, first))

        assertEquals(listOf("A", "B"), list.renderList().map { it.text })
    }

    @Test(expected = IllegalArgumentException::class)
    fun `addItemToList rejects an item from another list`() {
        val list = ToDoList.createList("Mine", t0)
        val foreign = ToDoListItem.createItem(UUID.randomUUID(), "Not mine", t0)

        list.addItemToList(foreign)
    }
}