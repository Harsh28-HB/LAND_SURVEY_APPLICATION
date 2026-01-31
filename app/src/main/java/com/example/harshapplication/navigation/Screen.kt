package com.example.harshapplication.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TableView
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Represents the screens in the app.
 */
sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    // Main navigation
    object Home : Screen("home", "Home", Icons.Default.Home)
    object UserManual : Screen("user_manual", "User Manual", Icons.Default.Description)
    object About : Screen("about", "About", Icons.Default.Info)
    object Disclaimer : Screen("disclaimer", "Disclaimer", Icons.Default.Shield)

    // Home screen actions
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    object DataCollection : Screen("data_collection", "Data Collection", Icons.Default.Edit)
    object DataView : Screen("data_view", "Data View", Icons.Default.TableView)
    object DataSync : Screen("data_sync", "Data Sync", Icons.Default.Sync)

    // Data Collection Flow
    object DataCollectionLocation : Screen("data_collection_location", "Location Verification", Icons.Default.LocationOn)
}
