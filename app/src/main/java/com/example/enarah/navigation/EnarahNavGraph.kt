package com.example.enarah.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.enarah.ui.screens.*
import com.example.enarah.ui.viewmodel.AppViewModelProvider
import com.example.enarah.ui.viewmodel.SCHOOL_ID_ARG
import com.example.enarah.ui.viewmodel.SearchViewModel

// The NavGraph only connects the routes. Screen data and logic are in the ViewModels,
// and the data is saved in the Room database (see data/local).
@Composable
fun EnarahNavGraph(navController: NavHostController) {
    // Shared by Home, Search Schools, Filters, Search Results, Autism Level Guide and Profile,
    // because they all read or change the same search text and filters.
    val searchViewModel: SearchViewModel = viewModel(factory = AppViewModelProvider.Factory)

    val safeNavigateBack: () -> Unit = {
        val popped = navController.popBackStack()
        if (!popped) {
            navController.navigate(ScreenRoutes.Home.route) {
                launchSingleTop = true
            }
        }
    }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(ScreenRoutes.Home.route) {
                saveState = false
            }
            launchSingleTop = true
            restoreState = false
        }
    }

    val openSchoolDetails: (String) -> Unit = { id ->
        navController.navigate(ScreenRoutes.SchoolDetails.createRoute(id))
    }

    val schoolIdArgument = listOf(navArgument(SCHOOL_ID_ARG) { type = NavType.StringType })

    NavHost(
        navController = navController,
        startDestination = ScreenRoutes.Welcome.route,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(260)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(260)
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(260)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(260)
            )
        }
    ) {
        composable(ScreenRoutes.Welcome.route) {
            WelcomeRoute(
                onGetStarted = { navController.navigate(ScreenRoutes.ProfileSetup.route) }
            )
        }

        composable(ScreenRoutes.ProfileSetup.route) {
            ProfileSetupRoute(
                onBack = safeNavigateBack,
                onProfileSaved = { profile ->
                    searchViewModel.usePreferredCity(profile.city)
                    navController.navigate(ScreenRoutes.Home.route) {
                        popUpTo(ScreenRoutes.Welcome.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(ScreenRoutes.Home.route) {
            HomeRoute(
                onNavigate = navigateToTab,
                onEditProfile = { navController.navigate(ScreenRoutes.ProfileSetup.route) },
                onQuickLevelSelect = { level ->
                    searchViewModel.selectLevel(level)
                    navController.navigate(ScreenRoutes.SearchResults.route)
                },
                onOpenLevelsGuide = { navController.navigate(ScreenRoutes.AutismLevelGuide.route) },
                onOpenSchoolDetails = openSchoolDetails
            )
        }

        composable(ScreenRoutes.SearchSchools.route) {
            SearchSchoolsRoute(
                viewModel = searchViewModel,
                onBack = safeNavigateBack,
                onEditFilters = { navController.navigate(ScreenRoutes.Filters.route) },
                onSearchSubmit = { navController.navigate(ScreenRoutes.SearchResults.route) },
                onNavigate = navigateToTab
            )
        }

        composable(ScreenRoutes.Filters.route) {
            FiltersRoute(
                viewModel = searchViewModel,
                onBack = safeNavigateBack,
                onFiltersApplied = safeNavigateBack
            )
        }

        composable(ScreenRoutes.SearchResults.route) {
            SearchResultsRoute(
                viewModel = searchViewModel,
                onBack = safeNavigateBack,
                onModifyFilters = { navController.navigate(ScreenRoutes.Filters.route) },
                onOpenSchoolDetails = openSchoolDetails,
                onNavigate = navigateToTab
            )
        }

        composable(
            route = ScreenRoutes.SchoolDetails.route,
            arguments = schoolIdArgument
        ) {
            SchoolDetailsRoute(
                onBack = safeNavigateBack,
                onViewOnMap = { id ->
                    navController.navigate(ScreenRoutes.SchoolLocation.createRoute(id))
                },
                onViewAllServices = { id ->
                    navController.navigate(ScreenRoutes.ServicesSpecialists.createRoute(id))
                },
                onOpenReviews = { id ->
                    navController.navigate(ScreenRoutes.Reviews.createRoute(id))
                },
                onContactSchool = { id ->
                    navController.navigate(ScreenRoutes.ContactSchool.createRoute(id))
                }
            )
        }

        composable(
            route = ScreenRoutes.Reviews.route,
            arguments = schoolIdArgument
        ) {
            ReviewsRoute(
                onBack = safeNavigateBack,
                onNavigate = navigateToTab
            )
        }

        composable(
            route = ScreenRoutes.ServicesSpecialists.route,
            arguments = schoolIdArgument
        ) {
            ServicesSpecialistsRoute(
                onBack = safeNavigateBack,
                onNavigate = navigateToTab
            )
        }

        composable(
            route = ScreenRoutes.ContactSchool.route,
            arguments = schoolIdArgument
        ) {
            ContactSchoolRoute(
                onBack = safeNavigateBack,
                onNavigate = navigateToTab
            )
        }

        composable(
            route = ScreenRoutes.SchoolLocation.route,
            arguments = schoolIdArgument
        ) {
            SchoolLocationRoute(
                onBack = safeNavigateBack,
                onNavigate = navigateToTab
            )
        }

        composable(ScreenRoutes.Favorites.route) {
            FavoritesRoute(
                onOpenSchoolDetails = openSchoolDetails,
                onExploreSchools = { navigateToTab(ScreenRoutes.SearchSchools.route) },
                onNavigate = navigateToTab
            )
        }

        composable(ScreenRoutes.AutismLevelGuide.route) {
            AutismLevelGuideRoute(
                onBack = safeNavigateBack,
                onFindSchoolsForLevel = { level ->
                    searchViewModel.selectLevel(level)
                    navController.navigate(ScreenRoutes.SearchResults.route)
                },
                onNavigate = navigateToTab
            )
        }

        composable(
            route = ScreenRoutes.Map.route,
            arguments = listOf(
                navArgument(SCHOOL_ID_ARG) {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) {
            MapRoute(
                onOpenSchoolDetails = openSchoolDetails,
                onNavigate = navigateToTab
            )
        }
    }
}
