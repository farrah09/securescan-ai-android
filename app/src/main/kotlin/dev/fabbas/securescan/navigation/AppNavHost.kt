package dev.fabbas.securescan.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.fabbas.securescan.feature.history.HistoryScreen
import dev.fabbas.securescan.feature.scan.NewScanScreen
import dev.fabbas.securescan.feature.settings.SettingsScreen
import dev.fabbas.securescan.feature.summary.SummaryScreen
import dev.fabbas.securescan.ui.home.HomeScreen

private const val ROUTE_SUMMARY = "summary/{reportId}"

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val topLevelRoutes = TopLevelDestination.entries.map { it.route }

    fun navigateToTopLevel(destination: TopLevelDestination) {
        navController.navigate(destination.route) {
            popUpTo(TopLevelDestination.HOME.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (currentRoute in topLevelRoutes) {
                NavigationBar {
                    TopLevelDestination.entries.forEach { destination ->
                        val selected = currentRoute == destination.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTopLevel(destination) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) destination.selectedIcon
                                                  else destination.unselectedIcon,
                                    contentDescription = stringResource(destination.labelRes),
                                )
                            },
                            label = { Text(stringResource(destination.labelRes)) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.HOME.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            enterTransition = { fadeIn() + slideInVertically { it / 20 } },
            exitTransition = { fadeOut() },
            popEnterTransition = { fadeIn() },
            popExitTransition = { fadeOut() + slideOutVertically { it / 20 } },
        ) {
            composable(TopLevelDestination.HOME.route) {
                HomeScreen(
                    onStartScan = { navigateToTopLevel(TopLevelDestination.SCAN) },
                )
            }
            composable(TopLevelDestination.SCAN.route) {
                NewScanScreen(
                    onNavigateToSummary = { reportId ->
                        navController.navigate("summary/$reportId")
                    },
                )
            }
            composable(TopLevelDestination.HISTORY.route) {
                HistoryScreen(
                    onNavigateToSummary = { reportId ->
                        navController.navigate("summary/$reportId")
                    },
                )
            }
            composable(TopLevelDestination.SETTINGS.route) {
                SettingsScreen()
            }
            composable(
                route = ROUTE_SUMMARY,
                arguments = listOf(navArgument("reportId") { type = NavType.LongType }),
            ) { entry ->
                val reportId = entry.arguments?.getLong("reportId") ?: return@composable
                SummaryScreen(
                    reportId = reportId,
                    onNavigateBack = { navController.popBackStack() },
                    onAnalyzeAnother = { navigateToTopLevel(TopLevelDestination.SCAN) },
                )
            }
        }
    }
}
