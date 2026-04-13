package com.example.ampix

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.ampix.data.MagnetometerRepository
import com.example.ampix.data.SettingsRepository
import com.example.ampix.data.db.AppDatabase
import com.example.ampix.ui.dashboard.DashboardScreen
import com.example.ampix.ui.dashboard.DashboardViewModel
import com.example.ampix.ui.history.HistoryScreen
import com.example.ampix.ui.history.HistoryViewModel
import com.example.ampix.ui.settings.SettingsScreen
import com.example.ampix.ui.settings.SettingsViewModel
import com.example.ampix.ui.theme.AmpixTheme
import com.example.ampix.util.AlertManager
import com.example.ampix.util.ViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Manual DI
        val settingsRepository = SettingsRepository(applicationContext)
        val magnetometerRepository = MagnetometerRepository(applicationContext)
        val database = AppDatabase.getDatabase(applicationContext)
        val alertManager = AlertManager(applicationContext, settingsRepository)
        val viewModelFactory = ViewModelFactory(
            magnetometerRepository,
            settingsRepository,
            database,
            alertManager
        )

        enableEdgeToEdge()
        setContent {
            AmpixTheme {
                val navController = rememberNavController()
                
                Scaffold(
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.primary
                        ) {
                            val navBackStackEntry by navController.currentBackStackEntryAsState()
                            val currentDestination = navBackStackEntry?.destination
                            
                            val items = listOf(
                                Screen.Dashboard,
                                Screen.History,
                                Screen.Settings
                            )
                            
                            items.forEach { screen ->
                                NavigationBarItem(
                                    icon = { Icon(screen.icon, contentDescription = null) },
                                    label = { Text(screen.title) },
                                    selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                                    onClick = {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController, 
                        startDestination = Screen.Dashboard.route, 
                        Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Dashboard.route) {
                            val viewModel: DashboardViewModel = viewModel(factory = viewModelFactory)
                            DashboardScreen(viewModel)
                        }
                        composable(Screen.History.route) {
                            val viewModel: HistoryViewModel = viewModel(factory = viewModelFactory)
                            HistoryScreen(viewModel)
                        }
                        composable(Screen.Settings.route) {
                            val viewModel: SettingsViewModel = viewModel(factory = viewModelFactory)
                            // We need current scale for calibration
                            val dashboardViewModel: DashboardViewModel = viewModel(factory = viewModelFactory)
                            val reading by dashboardViewModel.reading.collectAsState()
                            SettingsScreen(viewModel, reading.magnitude)
                        }
                    }
                }
            }
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Home)
    object History : Screen("history", "History", Icons.Default.List)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}