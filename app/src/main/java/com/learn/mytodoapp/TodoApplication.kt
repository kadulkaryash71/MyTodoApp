package com.learn.mytodoapp

import android.app.Application
import com.learn.mytodoapp.di.AppContainer

class TodoApplication: Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}