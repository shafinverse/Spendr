package com.shafin.spendr.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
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

private fun NavHostController.goTab(tab: Tab) {
    navigate(tab.route) {
        popUpTo(graph.startDestinationId) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpendrRoot() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (route != ADD_ROUTE) {
                SpendrBottomBar(
                    isSelected = { tab -> backStack?.destination?.hierarchy?.any { it.route == tab.route } == true },
                    onTab = { nav.goTab(it) },
                    onAdd = { nav.navigate(ADD_ROUTE) }
                )
            }
        }
    ) { pad ->
        NavHost(
            navController = nav,
            startDestination = Tab.Home.route,
            modifier = Modifier.padding(pad).consumeWindowInsets(pad)
        ) {
            composable(Tab.Home.route) {
                HomeScreen(
                    onSeeAll = { nav.goTab(Tab.History) },
                    onOpenReports = { nav.goTab(Tab.Reports) }
                )
            }
            composable(Tab.History.route) { HistoryScreen() }
            composable(Tab.Reports.route) { ReportsScreen() }
            composable(Tab.Settings.route) { SettingsScreen() }
            composable(ADD_ROUTE) { AddTransactionScreen(onDone = { nav.popBackStack() }) }
        }
    }
}

@Composable
private fun SpendrBottomBar(
    isSelected: (Tab) -> Boolean,
    onTab: (Tab) -> Unit,
    onAdd: () -> Unit
) {
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(Modifier.fillMaxWidth().height(96.dp + navPad)) {
        Surface(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(68.dp + navPad),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shadowElevation = 12.dp
        ) {
            Row(Modifier.fillMaxWidth().height(68.dp), verticalAlignment = Alignment.CenterVertically) {
                BarItem(Tab.Home, isSelected(Tab.Home), Modifier.weight(1f)) { onTab(Tab.Home) }
                BarItem(Tab.History, isSelected(Tab.History), Modifier.weight(1f)) { onTab(Tab.History) }
                Spacer(Modifier.weight(1f))
                BarItem(Tab.Reports, isSelected(Tab.Reports), Modifier.weight(1f)) { onTab(Tab.Reports) }
                BarItem(Tab.Settings, isSelected(Tab.Settings), Modifier.weight(1f)) { onTab(Tab.Settings) }
            }
        }
        Surface(
            onClick = onAdd,
            modifier = Modifier.align(Alignment.TopCenter).size(62.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            shadowElevation = 8.dp,
            border = BorderStroke(4.dp, MaterialTheme.colorScheme.background)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = stringResource(R.string.add_expense),
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

@Composable
private fun BarItem(tab: Tab, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier.fillMaxHeight().clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(tab.icon, contentDescription = null, tint = color)
        Text(
            stringResource(tab.label),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
