package com.learn.mytodoapp.views.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.learn.mytodoapp.views.detail.ToDoListDetailScreen
import com.learn.mytodoapp.views.lists.ToDoListsScreen
import java.util.UUID

private object Routes {
    const val LISTS = "lists"
    const val DETAIL = "list/{listId}"
    const val ARG_LIST_ID = "listId"

    fun detail(listId: UUID) = "list/$listId"
}

@Composable
fun ToDoNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.LISTS) {
        composable(Routes.LISTS) {
            ToDoListsScreen(
                onListClick = { listId -> navController.navigate(Routes.detail(listId))}
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.ARG_LIST_ID) { type = NavType.StringType }),
        ) { backStackEntry ->
            val listId = UUID.fromString(
                checkNotNull(backStackEntry.arguments?.getString(Routes.ARG_LIST_ID)),
            )
            ToDoListDetailScreen(
                listId = listId,
                onBack = { navController.popBackStack() },
            )
        }
    }
}