package com.azam.pricetracker.prices.domain

data class StockSymbol(
    val symbol: String,
    val name: String,
    val description: String,
    val basePrice: Double,
)
