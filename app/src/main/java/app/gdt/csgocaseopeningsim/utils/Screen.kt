package app.gdt.csgocaseopeningsim.utils

import androidx.compose.ui.graphics.vector.ImageVector

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Leaderboard

sealed interface Screen {
    val route: String get() = this::class.qualifiedName!!

    val label: String
    val  icon: ImageVector

    data object        Home: Screen{ override val label = "Home"       ; override val icon = Icons.Default.Home        }
    data object      Tokens: Screen{ override val label = "Tokens"     ; override val icon = Icons.Default.AttachMoney }
    data object   Inventory: Screen{ override val label = "Inventory"  ; override val icon = Icons.Default.Inventory   }
    data object Leaderboard: Screen{ override val label = "Leaderboard"; override val icon = Icons.Default.Leaderboard }

    companion object {
        val screens = listOf(Home, Tokens, Inventory, Leaderboard)

        private val route2Screen = screens.associateBy { it.route }
        fun route2Screen(route: String?) = if (route == null) Home else route2Screen[route] ?: Home
    }
}
