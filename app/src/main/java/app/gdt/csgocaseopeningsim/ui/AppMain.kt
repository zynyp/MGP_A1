package app.gdt.csgocaseopeningsim.ui

import androidx.compose.material3.Scaffold

import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

import androidx.navigation.compose.rememberNavController

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding

import androidx.compose.runtime.Composable

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.navigation.NavBackStackEntry

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween

import app.gdt.csgocaseopeningsim.ui.components.NavBar
import app.gdt.csgocaseopeningsim.ui.screens.*

import app.gdt.csgocaseopeningsim.Screen

@Composable
fun AppMain() {
    val controller = rememberNavController()

    Scaffold(
        bottomBar = { NavBar(controller) }
    ) { padding ->
        NavHost(
            modifier = Modifier.padding(padding),

            navController = controller,
            startDestination = Screen.Home.route,

               enterTransition = { createTransitionEnter() },
                exitTransition = { createTransitionExit () },
            popEnterTransition = { createTransitionEnter() },
             popExitTransition = { createTransitionExit () }
        ) {
            composable(Screen.Home       .route) { ScreenHome       () }
            composable(Screen.Tokens     .route) { ScreenTokens     () }
            composable(Screen.Inventory  .route) { ScreenInventory  () }
            composable(Screen.Leaderboard.route) { ScreenLeaderboard() }
        }
    }
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.createTransitionEnter(): EnterTransition {
    return slideIntoContainer(
        towards =
            if (isPrevFromLeft()) AnimatedContentTransitionScope.SlideDirection.Left
            else                  AnimatedContentTransitionScope.SlideDirection.Right,

        animationSpec = tween(400)
    )
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.createTransitionExit(): ExitTransition {
    return slideOutOfContainer(
        towards =
            if (isPrevFromLeft()) AnimatedContentTransitionScope.SlideDirection.Left
            else                  AnimatedContentTransitionScope.SlideDirection.Right,

        animationSpec = tween(400)
    )
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.isPrevFromLeft(): Boolean {
    return (
        Screen.screens.indexOfFirst { it.route == initialState.destination.route } <
        Screen.screens.indexOfFirst { it.route ==  targetState.destination.route }
    )
}
