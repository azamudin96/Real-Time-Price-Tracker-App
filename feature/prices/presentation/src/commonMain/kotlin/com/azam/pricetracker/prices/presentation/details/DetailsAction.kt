package com.azam.pricetracker.prices.presentation.details

sealed interface DetailsAction {
    data object OnBackClick : DetailsAction
}
