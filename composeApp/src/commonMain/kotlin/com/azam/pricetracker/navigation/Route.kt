package com.azam.pricetracker.navigation

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable
    data object Feed : Route

    @Serializable
    data class SymbolDetails(val symbol: String) : Route
}
