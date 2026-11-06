package app.gdt.csgocaseopeningsim.ui

import androidx.compose.material3.Scaffold

import androidx.compose.material3.Surface

import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

import android.content.SharedPreferences

import androidx.navigation.compose.rememberNavController

import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.runtime.getValue

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding

import androidx.compose.runtime.Composable

import androidx.compose.animation.Crossfade
import androidx.compose.runtime.LaunchedEffect

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.navigation.NavBackStackEntry

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween

import app.gdt.csgocaseopeningsim.ui.components.NavBar
import app.gdt.csgocaseopeningsim.ui.components.ImageBackground

import app.gdt.csgocaseopeningsim.Screen
import app.gdt.csgocaseopeningsim.ui.screens.*

@Composable
fun AppMain(prefs: SharedPreferences?) {
    val controller = rememberNavController()

    val entry by controller.currentBackStackEntryAsState()

    val routeCurr = entry?.destination?.route
    var routePrev: String? = null

    Scaffold(
        bottomBar = { NavBar(controller) }
    ) { padding ->
        Surface {
            ImageBackground(Screen.route2Screen(routePrev))

            Crossfade(targetState = routeCurr, animationSpec = tween(360)) { route ->
                LaunchedEffect(route) { routePrev = route }
                ImageBackground(Screen.route2Screen(route))
            }

            NavHost(
                modifier = Modifier.padding(padding),

                navController = controller,
                startDestination = Screen.Home.route,

                   enterTransition = { createTransitionEnter() },
                    exitTransition = { createTransitionExit () },
                popEnterTransition = { createTransitionEnter() },
                 popExitTransition = { createTransitionExit () }
            ) {
                composable(Screen.Home       .route) { ScreenHome       (prefs) }
                composable(Screen.Tokens     .route) { ScreenTokens     (     ) }
                composable(Screen.Inventory  .route) { ScreenInventory  (     ) }
                composable(Screen.Leaderboard.route) { ScreenLeaderboard(     ) }
            }
        }
    }
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.createTransitionEnter(): EnterTransition {
    return slideIntoContainer(
        towards =
            if (isPrevFromLeft()) AnimatedContentTransitionScope.SlideDirection.Left
            else                  AnimatedContentTransitionScope.SlideDirection.Right,

        animationSpec = tween(360)
    )
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.createTransitionExit(): ExitTransition {
    return slideOutOfContainer(
        towards =
            if (isPrevFromLeft()) AnimatedContentTransitionScope.SlideDirection.Left
            else                  AnimatedContentTransitionScope.SlideDirection.Right,

        animationSpec = tween(360)
    )
}

fun AnimatedContentTransitionScope<NavBackStackEntry>.isPrevFromLeft(): Boolean {
    return (
        Screen.screens.indexOfFirst { it.route == initialState.destination.route } <
        Screen.screens.indexOfFirst { it.route ==  targetState.destination.route }
    )
}
