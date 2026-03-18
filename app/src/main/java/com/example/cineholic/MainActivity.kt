package com.example.cineholic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.cineholic.ui.screens.MovieListScreen
import com.example.cineholic.ui.screens.RentalScreen
import com.example.cineholic.ui.theme.CineholicTheme
import com.example.cineholic.ui.viewmodel.MovieViewModel
import com.example.cineholic.ui.viewmodel.MovieViewModelFactory

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appContainer = (application as CineholicApplication).container
            val movieViewModel: MovieViewModel = viewModel(
                factory = MovieViewModelFactory(appContainer.repository)
            )

            CineholicTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                val rentals by movieViewModel.rentals.collectAsState()

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Movie Explorer") }
                        )
                    },
                    bottomBar = {
                        NavigationBar {
                            val items = listOf(
                                Screen.Explore,
                                Screen.Rentals
                            )
                            items.forEach { screen ->
                                val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                                
                                // Animating icon size as a demonstration of animateDpAsState for selection feedback
                                val iconSize by animateDpAsState(
                                    targetValue = if (selected) 28.dp else 24.dp,
                                    label = "iconSize"
                                )

                                NavigationBarItem(
                                    icon = {
                                        BadgedBox(
                                            badge = {
                                                if (screen == Screen.Rentals && rentals.isNotEmpty()) {
                                                    Badge {
                                                        Text(rentals.size.toString())
                                                    }
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = screen.icon,
                                                contentDescription = screen.label,
                                                modifier = Modifier.size(iconSize)
                                            )
                                        }
                                    },
                                    label = { Text(screen.label) },
                                    selected = selected,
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
                        navController = navController,
                        startDestination = Screen.Explore.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Explore.route) {
                            MovieListScreen(
                                viewModel = movieViewModel,
                                onNavigateToRentals = {
                                    navController.navigate(Screen.Rentals.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                        composable(Screen.Rentals.route) {
                            RentalScreen(viewModel = movieViewModel)
                        }
                    }
                }
            }
        }
    }
}

sealed class Screen(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Explore : Screen("movies", "Explore", Icons.Default.Explore)
    object Rentals : Screen("rentals", "Rentals", Icons.Default.LocalActivity)
}
