package com.ogrencitasarruf.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ogrencitasarruf.app.data.repository.DefterRepository
import com.ogrencitasarruf.app.ui.screens.analysis.AnalysisScreen
import com.ogrencitasarruf.app.ui.screens.analysis.AnalysisViewModel
import com.ogrencitasarruf.app.ui.screens.categories.CategoriesScreen
import com.ogrencitasarruf.app.ui.screens.categories.CategoriesViewModel
import com.ogrencitasarruf.app.ui.screens.changelog.ChangelogScreen
import com.ogrencitasarruf.app.ui.screens.dashboard.DashboardScreen
import com.ogrencitasarruf.app.ui.screens.dashboard.DashboardViewModel
import com.ogrencitasarruf.app.ui.screens.goals.GoalsScreen
import com.ogrencitasarruf.app.ui.screens.goals.GoalsViewModel
import com.ogrencitasarruf.app.ui.screens.learn.LearnScreen
import com.ogrencitasarruf.app.ui.screens.learn.LearnViewModel
import com.ogrencitasarruf.app.ui.screens.onboarding.OnboardingScreen
import com.ogrencitasarruf.app.ui.screens.onboarding.OnboardingViewModel
import com.ogrencitasarruf.app.ui.screens.settings.AboutScreen
import com.ogrencitasarruf.app.ui.screens.settings.SettingsScreen
import com.ogrencitasarruf.app.ui.screens.settings.SettingsViewModel
import com.ogrencitasarruf.app.ui.screens.transactions.TransactionsScreen
import com.ogrencitasarruf.app.ui.screens.transactions.TransactionsViewModel

sealed class Dest(val route: String, val label: String, val icon: ImageVector? = null) {
    data object Onboarding : Dest("onboarding", "Kurulum")
    data object Dashboard : Dest("dashboard", "Ana Sayfa", Icons.Outlined.Home)
    data object Transactions : Dest("transactions", "İşlemler", Icons.Outlined.ListAlt)
    data object Analysis : Dest("analysis", "Analiz", Icons.Outlined.BarChart)
    data object Goals : Dest("goals", "Hedefler", Icons.Outlined.Flag)
    data object Learn : Dest("learn", "Öğren", Icons.Outlined.MenuBook)
    data object Settings : Dest("settings", "Ayarlar")
    data object About : Dest("about", "Hakkında")
    data object Categories : Dest("categories", "Kategoriler")
    data object Changelog : Dest("changelog", "Sürüm Notları")
}

private val bottomTabs = listOf(
    Dest.Dashboard,
    Dest.Transactions,
    Dest.Analysis,
    Dest.Goals,
    Dest.Learn
)

@Composable
fun DefterNavHost(
    repository: DefterRepository,
    onboardingCompleted: Boolean,
    startDestinationPreference: String = "DASHBOARD"
) {
    val navController = rememberNavController()
    val defaultTab = if (startDestinationPreference == "TRANSACTIONS") Dest.Transactions.route else Dest.Dashboard.route
    val startDestination = if (onboardingCompleted) defaultTab else Dest.Onboarding.route
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = bottomTabs.any { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    bottomTabs.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(tab.route) },
                            icon = { Icon(tab.icon!!, contentDescription = tab.label) },
                            label = { Text(tab.label, maxLines = 1) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Dest.Onboarding.route) {
                val vm: OnboardingViewModel = viewModel(factory = OnboardingViewModel.Factory(repository))
                OnboardingScreen(
                    viewModel = vm,
                    onCompleted = {
                        navController.navigate(Dest.Dashboard.route) {
                            popUpTo(Dest.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Dest.Dashboard.route) {
                val vm: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory(repository))
                DashboardScreen(
                    viewModel = vm,
                    onOpenSettings = { navController.navigate(Dest.Settings.route) },
                    onOpenTransactions = { navigateToTab(Dest.Transactions.route) },
                    onOpenGoals = { navigateToTab(Dest.Goals.route) },
                    onOpenAnalysis = { navigateToTab(Dest.Analysis.route) }
                )
            }
            composable(Dest.Transactions.route) {
                val vm: TransactionsViewModel = viewModel(factory = TransactionsViewModel.Factory(repository))
                TransactionsScreen(
                    viewModel = vm,
                    onOpenCategories = { navController.navigate(Dest.Categories.route) }
                )
            }
            composable(Dest.Analysis.route) {
                val vm: AnalysisViewModel = viewModel(factory = AnalysisViewModel.Factory(repository))
                AnalysisScreen(viewModel = vm)
            }
            composable(Dest.Goals.route) {
                val vm: GoalsViewModel = viewModel(factory = GoalsViewModel.Factory(repository))
                GoalsScreen(viewModel = vm)
            }
            composable(Dest.Learn.route) {
                val vm: LearnViewModel = viewModel(factory = LearnViewModel.Factory(repository))
                LearnScreen(viewModel = vm)
            }
            composable(Dest.Settings.route) {
                val vm: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory(repository))
                SettingsScreen(
                    viewModel = vm,
                    onOpenCategories = { navController.navigate(Dest.Categories.route) },
                    onOpenAbout = { navController.navigate(Dest.About.route) },
                    onOpenChangelog = { navController.navigate(Dest.Changelog.route) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Dest.About.route) {
                AboutScreen(
                    onOpenChangelog = { navController.navigate(Dest.Changelog.route) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Dest.Categories.route) {
                val vm: CategoriesViewModel = viewModel(factory = CategoriesViewModel.Factory(repository))
                CategoriesScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Dest.Changelog.route) {
                ChangelogScreen(
                    isManualView = true,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
