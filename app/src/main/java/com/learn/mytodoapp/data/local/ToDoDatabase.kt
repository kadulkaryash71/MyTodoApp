package com.learn.mytodoapp.data.local

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase

@Database(
    entities = [ToDoListEntity::class, ToDoListItemEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class ToDoDatabase : RoomDatabase() {

    abstract fun toDoDao(): ToDoDao

    companion object {
        private const val DATABASE_NAME = "todo.db"

        fun build(context: Context): ToDoDatabase =
            Room.databaseBuilder(context, ToDoDatabase::class.java, DATABASE_NAME).build()
    }
}