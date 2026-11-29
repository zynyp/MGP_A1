package app.gdt.csgocaseopeningsim.ui.components

import androidx.compose.material3.NavigationBar

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

import androidx.navigation.NavController

import androidx.compose.ui.graphics.Color

import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.runtime.getValue

import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.rememberNavController

import app.gdt.csgocaseopeningsim.ui.theme.ThemeMain
import app.gdt.csgocaseopeningsim.utils.Screen

@Composable
fun NavBar(controller: NavController) {
    val entry by controller.currentBackStackEntryAsState()
    val routeCurrent = entry?.destination?.route

    NavigationBar(containerColor = Color.Transparent) {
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

@Preview
@Composable
fun NavBarPreview() {
    ThemeMain {
        NavBar(rememberNavController())
    }
}
