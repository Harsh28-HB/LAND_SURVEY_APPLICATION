package com.example.harshapplication.ui.main

import android.app.Activity
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.harshapplication.SplashActivity
import com.example.harshapplication.datacollection.DataCollectionLocationScreen
import com.example.harshapplication.datacollection.DataCollectionScreen
import com.example.harshapplication.datasync.DataSyncScreen
import com.example.harshapplication.dataview.DataViewScreen
import com.example.harshapplication.home.HomeScreen
import com.example.harshapplication.navigation.AppDrawer
import com.example.harshapplication.navigation.Screen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentScreen = navBackStackEntry?.destination?.route
    val context = LocalContext.current

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawer(
                navController = navController,
                onDrawerItemClick = { scope.launch { drawerState.close() } },
                onLogoutClick = {
                    scope.launch { drawerState.close() }
                    val intent = Intent(context, SplashActivity::class.java)
                    context.startActivity(intent)
                    (context as? Activity)?.finish()
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                if (currentScreen == Screen.Home.route) {
                    TopAppBar(
                        title = { Text("Home") },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu")
                            }
                        }
                    )
                }
            }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                composable(Screen.Home.route) { HomeScreen(navController = navController) }
                composable(Screen.Dashboard.route) { PlaceholderScreen("Dashboard", navController) }
                composable(Screen.DataCollection.route) { DataCollectionScreen(navController = navController) }
                composable(Screen.DataView.route) { DataViewScreen(navController = navController) }
                composable(Screen.DataSync.route) { DataSyncScreen(navController = navController) }
                composable(Screen.DataCollectionLocation.route) { DataCollectionLocationScreen(navController = navController) }
                composable(Screen.UserManual.route) { PlaceholderScreen("User Manual", navController) }
                composable(Screen.About.route) { PlaceholderScreen("About", navController) }
                composable(Screen.Disclaimer.route) { PlaceholderScreen("Disclaimer", navController) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceholderScreen(screenTitle: String, navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(screenTitle) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "$screenTitle Screen")
        }
    }
}
