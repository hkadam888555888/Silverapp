package com.chandilab.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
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
import com.chandilab.app.ui.screens.BusinessHubScreen
import com.chandilab.app.ui.screens.CustomerDetailScreen
import com.chandilab.app.ui.screens.CustomersScreen
import com.chandilab.app.ui.screens.FullScreenImageViewer
import com.chandilab.app.ui.screens.HomeScreen
import com.chandilab.app.ui.screens.NewTestScreen
import com.chandilab.app.ui.screens.RecordsScreen
import com.chandilab.app.ui.screens.SampleDetailScreen
import com.chandilab.app.ui.screens.SettingsScreen
import com.chandilab.app.ui.viewmodel.MainViewModel
import com.chandilab.app.ui.viewmodel.NewTestViewModel
import kotlinx.coroutines.launch

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Records : Screen("records")
    data object Business : Screen("business/{tab}") { fun create(tab: Int = 0) = "business/$tab" }
    data object Customers : Screen("customers")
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
            BottomTab("Business", Icons.Default.Assessment, Screen.Business.create(0), "business"),
            BottomTab("Customers", Icons.Default.People, Screen.Customers.route, "customers"),
            BottomTab("Settings", Icons.Default.Settings, Screen.Settings.route, "settings")
        )
    }
    val showChrome = bottomTabs.any { curRoute.startsWith(it.matchPrefix) }
    val showFab = curRoute == Screen.Home.route || curRoute == Screen.Records.route

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showChrome) NavigationBar {
                bottomTabs.forEach { tab ->
                    NavigationBarItem(
                        selected = curRoute.startsWith(tab.matchPrefix),
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(Screen.Home.route) { saveState = true }
                                launchSingleTop = true; restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (showFab) ExtendedFloatingActionButton(
                onClick = { navController.navigate(Screen.NewTest.create()) },
                icon = { Icon(Icons.Default.Add, null) }, text = { Text("New Test") }
            )
        }
    ) { padding ->
        NavHost(navController = navController, startDestination = Screen.Home.route, modifier = Modifier.padding(padding)) {
            composable(Screen.Home.route) {
                HomeScreen(mainViewModel, { navController.navigate(Screen.NewTest.create()) }, { navController.navigate(Screen.SampleDetail.create(it)) }, { navController.navigate(Screen.Business.create(3)) }, { navController.navigate(Screen.Records.route) })
            }
            composable(Screen.Records.route) { RecordsScreen(mainViewModel) { navController.navigate(Screen.SampleDetail.create(it)) } }
            composable(Screen.Business.route, arguments = listOf(navArgument("tab") { type = NavType.IntType; defaultValue = 0 })) { entry ->
                BusinessHubScreen(mainViewModel, entry.arguments?.getInt("tab") ?: 0) { start, end ->
                    mainViewModel.resetFilter(); mainViewModel.updateFilter { it.copy(dateStartMillis = start, dateEndMillis = end) }
                    navController.navigate(Screen.Records.route)
                }
            }
            composable(Screen.Customers.route) { CustomersScreen(mainViewModel) { navController.navigate(Screen.CustomerDetail.create(it)) } }
            composable(Screen.Settings.route) { SettingsScreen(mainViewModel) }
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
                NewTestScreen(vm, mainViewModel) { navController.popBackStack() }
            }
            composable(Screen.SampleDetail.route, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: return@composable
                SampleDetailScreen(id, mainViewModel, { navController.popBackStack() }, { navController.navigate(Screen.NewTest.create(editId = it)) }, { navController.navigate(Screen.NewTest.create(dupId = it)) }, { navController.navigate(Screen.CustomerDetail.create(it)) }, { sId, idx -> navController.navigate(Screen.ImageViewer.create(sId, idx)) })
            }
            composable(Screen.CustomerDetail.route, arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
                val id = entry.arguments?.getLong("id") ?: return@composable
                CustomerDetailScreen(id, mainViewModel, { navController.popBackStack() }) { navController.navigate(Screen.SampleDetail.create(it)) }
            }
            composable(Screen.ImageViewer.route, arguments = listOf(navArgument("sampleId") { type = NavType.LongType }, navArgument("index") { type = NavType.IntType })) { entry ->
                FullScreenImageViewer(entry.arguments?.getLong("sampleId") ?: return@composable, entry.arguments?.getInt("index") ?: 0, mainViewModel) { navController.popBackStack() }
            }
        }
    }
}
