package com.azam.pricetracker.prices.presentation.feed

import com.azam.pricetracker.prices.domain.ConnectionState
import com.azam.pricetracker.prices.domain.StockPrice

data class FeedState(
    val prices: List<StockPrice> = emptyList(),
    val connectionState: ConnectionState = ConnectionState.DISCONNECTED,
    val isFeedActive: Boolean = false,
)
