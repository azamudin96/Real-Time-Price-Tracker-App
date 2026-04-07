package com.azam.pricetracker.prices.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azam.pricetracker.prices.domain.PriceRepository
import com.azam.pricetracker.prices.domain.StockSymbols
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetailsViewModel(
    private val priceRepository: PriceRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val symbol: String = savedStateHandle.get<String>("symbol") ?: ""

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(DetailsState())
    val state = combine(
        _state,
        priceRepository.connectionState,
        priceRepository.isFeedActive,
    ) { currentState, connectionState, isFeedActive ->
        currentState.copy(
            connectionState = connectionState,
            isFeedActive = isFeedActive,
        )
    }
        .onStart {
            if (!hasLoadedInitialData) {
                loadSymbolInfo()
                observePrice()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = DetailsState()
        )

    fun onAction(action: DetailsAction) {
        when (action) {
            DetailsAction.OnBackClick -> Unit // Handled by Root
        }
    }

    private fun loadSymbolInfo() {
        val stockSymbol = StockSymbols.all.find { it.symbol == symbol } ?: return
        _state.update {
            it.copy(
                symbol = stockSymbol.symbol,
                companyName = stockSymbol.name,
                description = stockSymbol.description,
            )
        }
    }

    private fun observePrice() {
        viewModelScope.launch {
            priceRepository.observePriceForSymbol(symbol).collect { price ->
                if (price != null) {
                    _state.update {
                        it.copy(
                            currentPrice = price.price,
                            previousPrice = price.previousPrice,
                            priceChange = price.priceChange,
                            timestamp = price.timestamp,
                        )
                    }
                }
            }
        }
    }
}
