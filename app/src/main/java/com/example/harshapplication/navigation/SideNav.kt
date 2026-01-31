package com.example.harshapplication.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

/**
 * The content of the app's navigation drawer.
 */
@Composable
fun AppDrawer(
    navController: NavController,
    onDrawerItemClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val slateBlue = Color(0xFF5A6D7C)
    val mutedRed = Color(0xFFD32F2F)

    val navItems = listOf(Screen.Home, Screen.UserManual, Screen.About, Screen.Disclaimer)

    ModalDrawerSheet(modifier = Modifier.width(250.dp)) {
        Spacer(modifier = Modifier.height(12.dp))
        navItems.forEach { screen ->
            val isSelected = currentRoute == screen.route
            NavigationDrawerItem(
                icon = { Icon(screen.icon, contentDescription = screen.label) },
                label = { Text(screen.label) },
                selected = isSelected,
                onClick = {
                    navController.navigate(screen.route)
                    onDrawerItemClick()
                },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Divider(modifier = Modifier.padding(horizontal = 16.dp))

        // Logout Button
        NavigationDrawerItem(
            icon = { Icon(Icons.Default.Logout, contentDescription = "Logout", tint = mutedRed) },
            label = { Text("Logout", color = mutedRed, fontWeight = FontWeight.Bold) },
            selected = false,
            onClick = onLogoutClick,
            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
        )
    }
}
