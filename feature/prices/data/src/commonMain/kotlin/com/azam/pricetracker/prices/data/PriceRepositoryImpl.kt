package com.azam.pricetracker.prices.data

import com.azam.pricetracker.prices.domain.ConnectionState
import com.azam.pricetracker.prices.domain.PriceRepository
import com.azam.pricetracker.prices.domain.StockPrice
import com.azam.pricetracker.prices.domain.StockSymbols
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PriceRepositoryImpl(
    private val priceService: WebSocketPriceService,
    private val scope: CoroutineScope,
) : PriceRepository {

    private val _prices = MutableStateFlow(
        StockSymbols.all.map { symbol ->
            StockPrice(
                symbol = symbol.symbol,
                price = symbol.basePrice,
                previousPrice = symbol.basePrice,
                timestamp = 0L,
            )
        }.sortedByDescending { it.price }
    )
    override val prices: StateFlow<List<StockPrice>> = _prices.asStateFlow()

    override val connectionState: StateFlow<ConnectionState> = priceService.connectionState

    private val _isFeedActive = MutableStateFlow(false)
    override val isFeedActive: StateFlow<Boolean> = _isFeedActive.asStateFlow()

    init {
        scope.launch {
            priceService.priceUpdates.collect { update ->
                _prices.update { currentList ->
                    val existing = currentList.find { it.symbol == update.symbol }
                    val updatedPrice = StockPrice(
                        symbol = update.symbol,
                        price = update.price,
                        previousPrice = existing?.price ?: update.price,
                        timestamp = update.timestamp,
                    )
                    currentList
                        .map { if (it.symbol == update.symbol) updatedPrice else it }
                        .sortedByDescending { it.price }
                }
            }
        }
    }

    override fun observePriceForSymbol(symbol: String): Flow<StockPrice?> {
        return prices
            .map { list -> list.find { it.symbol == symbol } }
            .distinctUntilChanged()
    }

    override suspend fun startFeed() {
        _isFeedActive.value = true
        priceService.start()
    }

    override suspend fun stopFeed() {
        _isFeedActive.value = false
        priceService.stop()
    }
}
