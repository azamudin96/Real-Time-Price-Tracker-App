package com.azam.pricetracker.prices.presentation.feed

sealed interface FeedEvent {
    data class NavigateToDetails(val symbol: String) : FeedEvent
}
