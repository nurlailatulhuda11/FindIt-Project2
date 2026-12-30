package com.example.project2

import android.net.Uri
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

object Routes {
    const val HOME = "home"
    const val REPORT_FORM = "report_form"
    const val MESSAGES = "messages?chat={chat}"
    const val DETAIL = "detail/{id}"
    const val MY_LISTINGS = "my_listings"
    const val SETTINGS = "settings"
    const val COMMUNITY = "community"

    fun detail(id: String) = "detail/${Uri.encode(id)}"
    fun messages(chat: String? = null) =
        if (chat == null) "messages" else "messages?chat=${Uri.encode(chat)}"
}

private fun NavHostController.navigateTab(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME)
        launchSingleTop = true
    }
}

@Composable
fun AppNavigation(darkMode: Boolean, onDarkModeChange: (Boolean) -> Unit) {
    val navController = rememberNavController()
    val vm: LostFoundViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                vm = vm,
                onReport = { isLost ->
                    vm.startReport(isLost)
                    navController.navigate(Routes.REPORT_FORM) { launchSingleTop = true }
                },
                onViewItem = { id -> navController.navigate(Routes.detail(id)) },
                onNavigateToListings = { navController.navigateTab(Routes.MY_LISTINGS) },
                onNavigateToCommunity = { navController.navigateTab(Routes.COMMUNITY) },
                onNavigateToMessages = { navController.navigateTab(Routes.messages()) },
                onNavigateToSettings = { navController.navigateTab(Routes.SETTINGS) }
            )
        }

        composable(Routes.COMMUNITY) {
            CommunityScreen(
                vm = vm,
                onBack = { navController.popBackStack() },
                onNavigateHome = { navController.navigateTab(Routes.HOME) },
                onNavigateToListings = { navController.navigateTab(Routes.MY_LISTINGS) },
                onNavigateToMessages = { navController.navigateTab(Routes.messages()) },
                onNavigateToSettings = { navController.navigateTab(Routes.SETTINGS) }
            )
        }

        composable(Routes.MY_LISTINGS) {
            MyListingsScreen(
                vm = vm,
                onBack = { navController.popBackStack() },
                onViewItem = { id -> navController.navigate(Routes.detail(id)) },
                onNavigateHome = { navController.navigateTab(Routes.HOME) },
                onNavigateToCommunity = { navController.navigateTab(Routes.COMMUNITY) },
                onNavigateToMessages = { navController.navigateTab(Routes.messages()) },
                onNavigateToSettings = { navController.navigateTab(Routes.SETTINGS) }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                vm = vm,
                darkMode = darkMode,
                onDarkModeChange = onDarkModeChange,
                onBack = { navController.popBackStack() },
                onNavigateHome = { navController.navigateTab(Routes.HOME) },
                onNavigateToListings = { navController.navigateTab(Routes.MY_LISTINGS) },
                onNavigateToCommunity = { navController.navigateTab(Routes.COMMUNITY) },
                onNavigateToMessages = { navController.navigateTab(Routes.messages()) }
            )
        }

        composable(Routes.REPORT_FORM) {
            ReportScreen(
                vm = vm,
                onBack = { navController.popBackStack() },
                onSubmit = { vm.submit(); navController.popBackStack(Routes.HOME, inclusive = false) }
            )
        }

        composable(
            route = Routes.MESSAGES,
            arguments = listOf(navArgument("chat") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { entry ->
            MessagesScreen(
                initialChat = entry.arguments?.getString("chat"),
                onNavigateHome = { navController.navigateTab(Routes.HOME) },
                onNavigateToListings = { navController.navigateTab(Routes.MY_LISTINGS) },
                onNavigateToCommunity = { navController.navigateTab(Routes.COMMUNITY) },
                onNavigateToSettings = { navController.navigateTab(Routes.SETTINGS) }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { entry ->
            val id = entry.arguments?.getString("id") ?: ""
            val report = vm.myReports.firstOrNull { it.id == id }
            DetailScreen(
                listing = vm.findListing(id),
                onBack = { navController.popBackStack() },
                onMessage = { name -> navController.navigate(Routes.messages(name)) },
                onDelete = report?.let { r ->
                    {
                        navController.popBackStack()
                        vm.delete(r)
                    }
                }
            )
        }
    }
}