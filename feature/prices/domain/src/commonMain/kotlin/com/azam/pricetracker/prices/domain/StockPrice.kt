package com.azam.pricetracker.prices.domain

data class StockPrice(
    val symbol: String,
    val price: Double,
    val previousPrice: Double,
    val timestamp: Long,
) {
    val priceChange: PriceChange
        get() = when {
            price > previousPrice -> PriceChange.UP
            price < previousPrice -> PriceChange.DOWN
            else -> PriceChange.UNCHANGED
        }
}

enum class PriceChange {
    UP,
    DOWN,
    UNCHANGED,
}
