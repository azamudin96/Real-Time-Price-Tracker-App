package com.azam.pricetracker.prices.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StockSymbolsTest {

    @Test
    fun `contains exactly 25 symbols`() {
        assertEquals(25, StockSymbols.all.size)
    }

    @Test
    fun `all symbols are unique`() {
        val symbols = StockSymbols.all.map { it.symbol }
        assertEquals(symbols.size, symbols.distinct().size)
    }

    @Test
    fun `all symbols have non-empty descriptions`() {
        StockSymbols.all.forEach { symbol ->
            assertTrue(symbol.description.isNotBlank(), "${symbol.symbol} has blank description")
        }
    }

    @Test
    fun `all symbols have positive base prices`() {
        StockSymbols.all.forEach { symbol ->
            assertTrue(symbol.basePrice > 0, "${symbol.symbol} has non-positive base price")
        }
    }

    @Test
    fun `contains well-known tech stocks`() {
        val symbols = StockSymbols.all.map { it.symbol }
        assertTrue("AAPL" in symbols)
        assertTrue("GOOG" in symbols)
        assertTrue("TSLA" in symbols)
        assertTrue("NVDA" in symbols)
        assertTrue("MSFT" in symbols)
    }
}
