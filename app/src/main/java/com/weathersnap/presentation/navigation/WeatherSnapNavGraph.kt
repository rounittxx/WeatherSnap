package com.weathersnap.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.weathersnap.presentation.camera.CameraScreen
import com.weathersnap.presentation.create_report.CreateReportScreen
import com.weathersnap.presentation.reports.SavedReportsScreen
import com.weathersnap.presentation.weather.WeatherScreen

private const val NAV_ANIM_DURATION = 400

@Composable
fun WeatherSnapNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Weather.route,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(NAV_ANIM_DURATION),
            ) + fadeIn(tween(NAV_ANIM_DURATION))
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(NAV_ANIM_DURATION),
            ) + fadeOut(tween(NAV_ANIM_DURATION))
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(NAV_ANIM_DURATION),
            ) + fadeIn(tween(NAV_ANIM_DURATION))
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(NAV_ANIM_DURATION),
            ) + fadeOut(tween(NAV_ANIM_DURATION))
        },
    ) {
        composable(Screen.Weather.route) {
            WeatherScreen(
                onNavigateToCreateReport = { draftId ->
                    navController.navigate(Screen.CreateReport.createRoute(draftId))
                },
                onNavigateToSavedReports = {
                    navController.navigate(Screen.SavedReports.route)
                },
            )
        }

        composable(
            route = Screen.CreateReport.route,
            arguments = listOf(navArgument("draftId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val draftId = backStackEntry.arguments?.getString("draftId") ?: ""
            CreateReportScreen(
                draftId = draftId,
                onNavigateToCamera = { id ->
                    navController.navigate(Screen.Camera.createRoute(id))
                },
                onNavigateToSavedReports = {
                    navController.navigate(Screen.SavedReports.route) {
                        popUpTo(Screen.Weather.route)
                    }
                },
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable(
            route = Screen.Camera.route,
            arguments = listOf(navArgument("draftId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val draftId = backStackEntry.arguments?.getString("draftId") ?: ""
            CameraScreen(
                draftId = draftId,
                onImageCaptured = { navController.popBackStack() },
                onClose = { navController.popBackStack() },
            )
        }

        composable(Screen.SavedReports.route) {
            SavedReportsScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}
