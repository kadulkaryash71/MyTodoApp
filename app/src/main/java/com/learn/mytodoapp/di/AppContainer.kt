package com.learn.mytodoapp.di

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import com.learn.mytodoapp.data.local.ToDoDatabase
import com.learn.mytodoapp.data.repository.ToDoRepository
import com.learn.mytodoapp.data.repository.ToDoRepositoryImpl

class AppContainer(context: Context) {

    private val database: ToDoDatabase = ToDoDatabase.build(context)

    val toDoRepository: ToDoRepository = ToDoRepositoryImpl(database)
}

val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("No AppContainer provided. Wrap the content in CompositionLocalProvider")
}