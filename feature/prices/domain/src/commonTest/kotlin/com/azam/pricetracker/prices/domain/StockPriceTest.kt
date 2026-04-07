package com.azam.pricetracker.prices.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class StockPriceTest {

    @Test
    fun `priceChange returns UP when price is higher than previous`() {
        val stockPrice = StockPrice(
            symbol = "AAPL",
            price = 190.0,
            previousPrice = 185.0,
            timestamp = 1000L,
        )
        assertEquals(PriceChange.UP, stockPrice.priceChange)
    }

    @Test
    fun `priceChange returns DOWN when price is lower than previous`() {
        val stockPrice = StockPrice(
            symbol = "AAPL",
            price = 180.0,
            previousPrice = 185.0,
            timestamp = 1000L,
        )
        assertEquals(PriceChange.DOWN, stockPrice.priceChange)
    }

    @Test
    fun `priceChange returns UNCHANGED when price equals previous`() {
        val stockPrice = StockPrice(
            symbol = "AAPL",
            price = 185.0,
            previousPrice = 185.0,
            timestamp = 1000L,
        )
        assertEquals(PriceChange.UNCHANGED, stockPrice.priceChange)
    }
}
