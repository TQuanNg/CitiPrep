package com.wesleyng.citizenapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.wesleyng.citizenapp.ui.navigation.NavigationGraph
import com.wesleyng.citizenapp.ui.navigation.Screen
import com.wesleyng.citizenapp.ui.theme.CitizenAppTheme
import com.wesleyng.citizenapp.ui.screen.settings.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CitizenApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitizenApp(
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    // Use produceState to avoid blocking during initial composition
    val preferences by settingsViewModel.userPreferences.collectAsState()

    CitizenAppTheme(
        theme = preferences.theme,
        colorScheme = preferences.colorScheme
    ) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        val currentRoute = currentDestination?.route
        val currentScreen = Screen.allScreens.find { it.route == currentRoute } ?: Screen.Home

        val canNavigateBack = navController.previousBackStackEntry != null &&
                !Screen.bottomNavScreens.any { it.route == currentRoute }

        // Create scroll behavior for collapsible top bar
        // Use key on currentRoute to reset scroll state when navigating to a new screen
        val topAppBarState = androidx.compose.runtime.remember(currentRoute) {
            TopAppBarState(
                initialHeightOffsetLimit = -Float.MAX_VALUE,
                initialHeightOffset = 0f,
                initialContentOffset = 0f
            )
        }
        val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(state = topAppBarState)

        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                // Only render top bar when needed
                if (currentRoute != Screen.Splash.route && currentRoute != Screen.Onboarding.route) {
                    MyAppBar(
                        currentScreen = currentScreen,
                        canNavigateBack = canNavigateBack,
                        navigateUp = { navController.navigateUp() },
                        navController = navController,
                        scrollBehavior = scrollBehavior
                    )
                }
            },
            bottomBar = {
                // Only render bottom bar when needed
                if (currentRoute in Screen.bottomNavScreens.map { it.route }) {
                    MyBottomBar(navController = navController)
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                NavigationGraph(navController = navController)
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyAppBar(
    currentScreen: Screen,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior
) {
    TopAppBar(
        title = {
            Text(
                text = currentScreen.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            }
        },
        actions = {
            // Show settings icon only on Home screen
            if (currentScreen == Screen.Home) {
                IconButton(onClick = {
                    navController.navigate(Screen.Settings.route)
                }) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings"
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        ),
        scrollBehavior = scrollBehavior
    )
}

@Composable
fun MyBottomBar(
    navController: NavController
) {
    val items = listOf(
        Screen.Home,
        Screen.Dictionary,
        Screen.Question,
        Screen.Dashboard
    )
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        items.forEach { screen ->
            NavigationBarItem(
                selected = currentRoute == screen.route,
                onClick = {
                    if (currentRoute != screen.route) {
                        navController.navigate(screen.route) {
                            // For bottom navigation, keep Home as the stable root.
                            popUpTo(Screen.Home.route) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    screen.icon?.let {
                        Icon(
                            imageVector = it,
                            contentDescription = screen.title
                        )
                    }
                },
                label = { Text(screen.title) },
                modifier = Modifier.testTag("nav_${screen.route}")
            )
        }
    }
}