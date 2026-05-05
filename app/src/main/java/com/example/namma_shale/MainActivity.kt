package com.example.namma_shale

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Summarize
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.namma_shale.ui.assets.add_edit.AddEditAssetScreen
import com.example.namma_shale.ui.assets.detail.AssetDetailScreen
import com.example.namma_shale.ui.assets.list.AssetListScreen
import com.example.namma_shale.ui.auth.LoginScreen
import com.example.namma_shale.ui.dashboard.DashboardScreen
import com.example.namma_shale.ui.healthcheck.monthly.HealthCheckWizardScreen
import com.example.namma_shale.ui.issues.IssueLogScreen
import com.example.namma_shale.ui.navigation.Screen
import com.example.namma_shale.ui.repair.RepairListScreen
import com.example.namma_shale.ui.report.ReportScreen
import com.example.namma_shale.ui.splash.SplashScreen
import com.example.namma_shale.ui.theme.*
import com.example.namma_shale.utils.DatabaseSeeder
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.launch

data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    @Inject
    lateinit var seeder: DatabaseSeeder

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        lifecycleScope.launch {
            seeder.seedIfEmpty()
        }
        
        setContent {
            NammaShaaleTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isDark = isSystemInDarkTheme()

    val hideBottomBar = listOf(
        Screen.Splash.route,
        Screen.Login.route,
        Screen.HealthCheckWizard.route
    ).contains(currentRoute)

    val navItems = listOf(
        BottomNavItem(Screen.Dashboard.route, "Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
        BottomNavItem(Screen.AssetList.route, "Assets", Icons.Filled.Inventory, Icons.Outlined.Inventory2),
        BottomNavItem(Screen.IssueLog.route, "Issues", Icons.Filled.ReportProblem, Icons.Outlined.ReportProblem),
        BottomNavItem(Screen.Report.route, "Report", Icons.Filled.Summarize, Icons.Outlined.Summarize)
    )

    Scaffold(
        bottomBar = {
            if (!hideBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    navItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(
                                    item.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = if (isDark) BottomNavSelectedDark else BottomNavSelected,
                                selectedTextColor = if (isDark) BottomNavSelectedDark else BottomNavSelected,
                                unselectedIconColor = if (isDark) BottomNavUnselectedDark else BottomNavUnselected,
                                unselectedTextColor = if (isDark) BottomNavUnselectedDark else BottomNavUnselected,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(navController)
            }
            composable(Screen.Login.route) {
                LoginScreen(onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                })
            }
            composable(Screen.Dashboard.route) {
                DashboardScreen(navController)
            }
            composable(Screen.AssetList.route) {
                AssetListScreen(navController)
            }
            composable(
                route = Screen.AssetDetail.route,
                arguments = listOf(navArgument("assetId") { type = NavType.IntType })
            ) {
                AssetDetailScreen(navController)
            }
            composable(
                route = Screen.AddEditAsset.route,
                arguments = listOf(navArgument("assetId") { 
                    type = NavType.IntType
                    defaultValue = -1 
                })
            ) {
                AddEditAssetScreen(navController)
            }
            composable(Screen.HealthCheckWizard.route) {
                HealthCheckWizardScreen(navController)
            }
            composable(Screen.IssueLog.route) {
                IssueLogScreen(navController)
            }
            composable(Screen.RepairList.route) {
                RepairListScreen(navController)
            }
            composable(Screen.Report.route) {
                ReportScreen(navController)
            }
        }
    }
}