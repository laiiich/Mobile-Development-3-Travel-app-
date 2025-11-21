package com.example.travelmoments.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.travelmoments.ui.screens.AddMomentScreen
import com.example.travelmoments.ui.screens.HomeScreen
import com.example.travelmoments.ui.screens.MomentDetailsScreen
import com.example.travelmoments.viewmodel.MomentsViewModel

@Composable
fun AppNavigation(
    navController: NavHostController,
    viewModel: MomentsViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onAddMoment = {
                    navController.navigate(Screen.AddMoment.route)
                },
                onMomentClick = { momentId ->
                    navController.navigate(Screen.MomentDetails.createRoute(momentId))
                }
            )
        }
        
        composable(Screen.AddMoment.route) {
            AddMomentScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Screen.MomentDetails.route,
            arguments = listOf(
                navArgument("momentId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val momentId = backStackEntry.arguments?.getLong("momentId") ?: 0L
            MomentDetailsScreen(
                momentId = momentId,
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
