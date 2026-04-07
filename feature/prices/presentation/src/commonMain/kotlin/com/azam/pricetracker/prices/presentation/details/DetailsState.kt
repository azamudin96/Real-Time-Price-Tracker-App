package com.azam.pricetracker.prices.presentation.details

import com.azam.pricetracker.prices.domain.ConnectionState
import com.azam.pricetracker.prices.domain.PriceChange

data class DetailsState(
    val symbol: String = "",
    val companyName: String = "",
    val description: String = "",
    val currentPrice: Double = 0.0,
    val previousPrice: Double = 0.0,
    val priceChange: PriceChange = PriceChange.UNCHANGED,
    val timestamp: Long = 0L,
    val connectionState: ConnectionState = ConnectionState.DISCONNECTED,
    val isFeedActive: Boolean = false,
)
