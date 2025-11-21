package com.example.travelmoments.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AddMoment : Screen("add_moment")
    object MomentDetails : Screen("moment_details/{momentId}") {
        fun createRoute(momentId: Long) = "moment_details/$momentId"
    }
}
