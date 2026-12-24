package com.shafin.spendr.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.shafin.spendr.R
import com.shafin.spendr.ui.screens.AddTransactionScreen
import com.shafin.spendr.ui.screens.HistoryScreen
import com.shafin.spendr.ui.screens.HomeScreen
import com.shafin.spendr.ui.screens.ReportsScreen
import com.shafin.spendr.ui.screens.SettingsScreen

private enum class Tab(val route: String, @StringRes val label: Int, val icon: ImageVector) {
    Home("home", R.string.tab_home, Icons.Outlined.Home),
    History("history", R.string.tab_history, Icons.Outlined.History),
    Reports("reports", R.string.tab_reports, Icons.Outlined.PieChart),
    Settings("settings", R.string.tab_settings, Icons.Outlined.Settings)
}

private const val ADD_ROUTE = "add"

@Composable
fun SpendrRoot() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route

    Scaffold(
        bottomBar = {
            if (route != ADD_ROUTE) {
                NavigationBar {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = backStack?.destination?.hierarchy?.any { it.route == tab.route } == true,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(stringResource(tab.label)) }
                        )
                    }
                }
            }
        }
    ) { pad ->
        NavHost(
            navController = nav,
            startDestination = Tab.Home.route,
            modifier = Modifier.padding(pad).consumeWindowInsets(pad)
        ) {
            composable(Tab.Home.route) { HomeScreen(onAdd = { nav.navigate(ADD_ROUTE) }) }
            composable(Tab.History.route) { HistoryScreen() }
            composable(Tab.Reports.route) { ReportsScreen() }
            composable(Tab.Settings.route) { SettingsScreen() }
            composable(ADD_ROUTE) { AddTransactionScreen(onDone = { nav.popBackStack() }) }
        }
    }
}
