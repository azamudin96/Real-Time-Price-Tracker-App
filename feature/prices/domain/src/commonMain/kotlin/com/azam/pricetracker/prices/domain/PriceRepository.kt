package com.azam.pricetracker.prices.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface PriceRepository {
    val prices: StateFlow<List<StockPrice>>
    val connectionState: StateFlow<ConnectionState>
    val isFeedActive: StateFlow<Boolean>

    fun observePriceForSymbol(symbol: String): Flow<StockPrice?>

    suspend fun startFeed()
    suspend fun stopFeed()
}
