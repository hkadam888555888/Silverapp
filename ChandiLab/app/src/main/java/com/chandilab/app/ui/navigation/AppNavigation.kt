package com.chandilab.app.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.chandilab.app.AppContainer
import com.chandilab.app.ui.screens.AnalyticsScreen
import com.chandilab.app.ui.screens.CustomerDetailScreen
import com.chandilab.app.ui.screens.CustomersScreen
import com.chandilab.app.ui.screens.DaybookScreen
import com.chandilab.app.ui.screens.DuesScreen
import com.chandilab.app.ui.screens.ExpensesScreen
import com.chandilab.app.ui.screens.FullScreenImageViewer
import com.chandilab.app.ui.screens.HomeScreen
import com.chandilab.app.ui.screens.MenuScreen
import com.chandilab.app.ui.screens.NewTestScreen
import com.chandilab.app.ui.screens.RecordsScreen
import com.chandilab.app.ui.screens.RegisterSummaryScreen
import com.chandilab.app.ui.screens.SampleDetailScreen
import com.chandilab.app.ui.screens.SettingsScreen
import com.chandilab.app.ui.viewmodel.MainViewModel
import com.chandilab.app.ui.viewmodel.NewTestViewModel
import kotlinx.coroutines.launch

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Records : Screen("records")
    data object Customers : Screen("customers")
    data object Menu : Screen("menu")
    data object Analytics : Screen("analytics")
    data object RegisterSummary : Screen("register_summary")
    data object Dues : Screen("dues")
    data object Expenses : Screen("expenses")
    data object Daybook : Screen("daybook")
    data object Settings : Screen("settings")
    data object NewTest : Screen("new_test?editId={editId}&dupId={dupId}") {
        fun create(editId: Long = -1L, dupId: Long = -1L) = "new_test?editId=$editId&dupId=$dupId"
    }
    data object SampleDetail : Screen("sample/{id}") { fun create(id: Long) = "sample/$id" }
    data object CustomerDetail : Screen("customer/{id}") { fun create(id: Long) = "customer/$id" }
    data object ImageViewer : Screen("images/{sampleId}/{index}") {
        fun create(sampleId: Long, index: Int) = "images/$sampleId/$index"
    }
}

private data class BottomTab(val label: String, val icon: ImageVector, val route: String, val matchPrefix: String)

@Composable
fun AppNavigation(mainViewModel: MainViewModel, container: AppContainer) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val dueGroups by mainViewModel.dueGroups.collectAsStateWithLifecycle()
    val dueCustomerCount = dueGroups.size

    LaunchedEffect(Unit) { mainViewModel.toastMessage.collect { snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short) } }
    LaunchedEffect(Unit) {
        mainViewModel.undoEvent.collect { ev ->
            val res = snackbarHostState.showSnackbar(ev.message, actionLabel = "UNDO", duration = SnackbarDuration.Long)
            if (res == SnackbarResult.ActionPerformed) scope.launch { ev.action() }
        }
    }

    val backStack by navController.currentBackStackEntryAsState()
    val curRoute = backStack?.destination?.route.orEmpty()
    val bottomTabs = remember {
        listOf(
            BottomTab("Home", Icons.Default.Home, Screen.Home.route, "home"),
            BottomTab("Records", Icons.Default.ListAlt, Screen.Records.route, "records"),
            BottomTab("Customers", Icons.Default.People, Screen.Customers.route, "customers"),
            BottomTab("Menu", Icons.Default.Menu, Screen.Menu.route, "menu")
        )
    }
    val showChrome = bottomTabs.any { curRoute.startsWith(it.matchPrefix) }
    val showFab = curRoute == Screen.Home.route || curRoute == Screen.Records.route

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showChrome) NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                bottomTabs.forEach { tab ->
                    NavigationBarItem(
                        selected = curRoute.startsWith(tab.matchPrefix),
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            navController.navigate(tab.route) {
                                popUpTo(Screen.Home.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            if (tab.matchPrefix == "menu" && dueCustomerCount > 0) {
                                BadgedBox(badge = { Badge { Text("$dueCustomerCount") } }) {
                                    Icon(tab.icon, tab.label)
                                }
                            } else {
                                Icon(tab.icon, tab.label)
                            }
                        },
                        label = { Text(tab.label, maxLines = 1) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (showFab) ExtendedFloatingActionButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    navController.navigate(Screen.NewTest.create())
                },
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("New Test") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(padding),
            enterTransition = { fadeIn(animationSpec = tween(180)) },
            exitTransition = { fadeOut(animationSpec = tween(140)) }
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = mainViewModel,
                    onNewTest = { navController.navigate(Screen.NewTest.create()) },
                    onSampleClick = { navController.navigate(Screen.SampleDetail.create(it)) },
                    onOpenDues = { navController.navigate(Screen.Dues.route) },
                    onOpenRecords = { navController.navigate(Screen.Records.route) },
                    onOpenAnalytics = { navController.navigate(Screen.Analytics.route) }
                )
            }
            composable(Screen.Records.route) {
                RecordsScreen(mainViewModel) { navController.navigate(Screen.SampleDetail.create(it)) }
            }
            composable(Screen.Customers.route) {
                CustomersScreen(mainViewModel) { navController.navigate(Screen.CustomerDetail.create(it)) }
            }
            composable(Screen.Menu.route) {
                MenuScreen(
                    viewModel = mainViewModel,
                    onOpenAnalytics = { navController.navigate(Screen.Analytics.route) },
                    onOpenRegister = { navController.navigate(Screen.RegisterSummary.route) },
                    onOpenDues = { navController.navigate(Screen.Dues.route) },
                    onOpenExpenses = { navController.navigate(Screen.Expenses.route) },
                    onOpenDaybook = { navController.navigate(Screen.Daybook.route) },
                    onOpenSettings = { navController.navigate(Screen.Settings.route) }
                )
            }
            composable(Screen.Analytics.route) {
                AnalyticsScreen(mainViewModel) { navController.popBackStack() }
            }
            composable(Screen.RegisterSummary.route) {
                RegisterSummaryScreen(
                    viewModel = mainViewModel,
                    onBack = { navController.popBackStack() },
                    onDrillDownDateRange = { start, end ->
                        mainViewModel.resetFilter()
                        mainViewModel.updateFilter { it.copy(dateStartMillis = start, dateEndMillis = end) }
                        navController.navigate(Screen.Records.route)
                    }
                )
            }
            composable(Screen.Dues.route) {
                DuesScreen(mainViewModel) { navController.popBackStack() }
            }
            composable(Screen.Expenses.route) {
                ExpensesScreen(mainViewModel) { navController.popBackStack() }
            }
            composable(Screen.Daybook.route) {
                DaybookScreen(mainViewModel) { navController.popBackStack() }
            }
            composable(Screen.Settings.route) {
                SettingsScreen(mainViewModel) { navController.popBackStack() }
            }
            composable(
                Screen.NewTest.route,
                arguments = listOf(navArgument("editId") { type = NavType.LongType; defaultValue = -1L }, navArgument("dupId") { type = NavType.LongType; defaultValue = -1L })
            ) { entry ->
                val editId = entry.arguments?.getLong("editId")?.takeIf { it > 0L }
                val dupId = entry.arguments?.getLong("dupId")?.takeIf { it > 0L }
                val vm: NewTestViewModel = viewModel(
                    key = "new_test_${editId}_${dupId}",
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
                            NewTestViewModel(extras.createSavedStateHandle(), container, editId, dupId) as T
                    }
                )
                NewTestScreen(
                    viewModel = vm,
                    mainViewModel = mainViewModel,
                    onBack = { navController.popBackStack() },
                    onDone = { navController.popBackStack() }
                )
            }
            composable(Screen.SampleDetail.route, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: return@composable
                SampleDetailScreen(
                    id, mainViewModel,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(Screen.NewTest.create(editId = it)) },
                    onDuplicate = { navController.navigate(Screen.NewTest.create(dupId = it)) },
                    onOpenCustomer = { navController.navigate(Screen.CustomerDetail.create(it)) },
                    onOpenImageViewer = { sId, idx -> navController.navigate(Screen.ImageViewer.create(sId, idx)) }
                )
            }
            composable(Screen.CustomerDetail.route, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: return@composable
                CustomerDetailScreen(
                    id, mainViewModel,
                    onBack = { navController.popBackStack() },
                    onSampleClick = { sId -> navController.navigate(Screen.SampleDetail.create(sId)) },
                    onNewTest = { navController.navigate(Screen.NewTest.create()) }
                )
            }
            composable(Screen.ImageViewer.route, arguments = listOf(navArgument("sampleId") { type = NavType.LongType }, navArgument("index") { type = NavType.IntType })) { entry ->
                FullScreenImageViewer(entry.arguments?.getLong("sampleId") ?: return@composable, entry.arguments?.getInt("index") ?: 0, mainViewModel) { navController.popBackStack() }
            }
        }
    }
}
