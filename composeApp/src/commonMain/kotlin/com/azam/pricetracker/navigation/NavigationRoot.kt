package com.azam.pricetracker.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.azam.pricetracker.prices.presentation.details.DetailsRoot
import com.azam.pricetracker.prices.presentation.feed.FeedRoot

@Composable
fun NavigationRoot(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Route.Feed,
    ) {
        composable<Route.Feed> {
            FeedRoot(
                onSymbolClick = { symbol ->
                    navController.navigate(Route.SymbolDetails(symbol = symbol)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<Route.SymbolDetails> {
            DetailsRoot(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
