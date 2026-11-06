package app.gdt.csgocaseopeningsim.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.NavigationBarItem

import androidx.compose.material3.Text
import androidx.compose.material3.Icon

import androidx.compose.material3.MaterialTheme

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp

import app.gdt.csgocaseopeningsim.Screen

@Composable
fun RowScope.NavTab(screen: Screen, selected: Boolean = false, onClick: () -> Unit = {}) {
    NavigationBarItem(
        label = { Text(screen.label, style = MaterialTheme.typography.labelSmall, fontSize = 9.5.sp) },
         icon = { Icon(screen.icon, screen.label) },

        selected = selected,
        onClick = onClick
    )
}
