package com.azam.pricetracker.prices.presentation.feed

sealed interface FeedAction {
    data object OnToggleFeed : FeedAction
    data class OnSymbolClick(val symbol: String) : FeedAction
}
