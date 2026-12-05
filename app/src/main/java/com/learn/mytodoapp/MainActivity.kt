package com.learn.mytodoapp

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.learn.mytodoapp.di.LocalAppContainer
import com.learn.mytodoapp.views.navigation.ToDoNavHost
import androidx.compose.ui.tooling.preview.Preview
import com.learn.mytodoapp.ui.theme.MyTodoAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as TodoApplication).container

        setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalAppContainer provides container) {
                    Surface(modifier = Modifier.fullMaxSize()) {
                        ToDoNavHost()
                    }
                }
            }
        }
    }
}