package app.gdt.csgocaseopeningsim.ui.components

import androidx.navigation.NavController

import androidx.compose.material3.NavigationBar

import androidx.compose.runtime.Composable

import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.compose.runtime.getValue

import app.gdt.csgocaseopeningsim.Screen

@Composable
fun NavBar(controller: NavController) {
    val entry by controller.currentBackStackEntryAsState()
    val routeCurrent = entry?.destination?.route

    NavigationBar {
        Screen.screens.forEach { screen ->
            val route = screen.route

            NavTab(
                screen,

                routeCurrent == route,
                onClick = {
                    controller.navigate(route) {
                        // preserves any state when they click the back button (<)
                        popUpTo(controller.graph.findStartDestination().id) { saveState = true }
                        restoreState = true

                        launchSingleTop = true // checks whether the clicked tab is already the selected one
                    }
                }
            )
        }
    }
}
