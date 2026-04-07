package com.azam.pricetracker.prices.presentation.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azam.pricetracker.prices.domain.PriceRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FeedViewModel(
    private val priceRepository: PriceRepository,
) : ViewModel() {

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(FeedState())
    val state = combine(
        _state,
        priceRepository.prices,
        priceRepository.connectionState,
        priceRepository.isFeedActive,
    ) { currentState, prices, connectionState, isFeedActive ->
        currentState.copy(
            prices = prices,
            connectionState = connectionState,
            isFeedActive = isFeedActive,
        )
    }
        .onStart {
            if (!hasLoadedInitialData) {
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = FeedState()
        )

    private val eventChannel = Channel<FeedEvent>()
    val events = eventChannel.receiveAsFlow()

    fun onAction(action: FeedAction) {
        when (action) {
            FeedAction.OnToggleFeed -> toggleFeed()
            is FeedAction.OnSymbolClick -> {
                viewModelScope.launch {
                    eventChannel.send(FeedEvent.NavigateToDetails(action.symbol))
                }
            }
        }
    }

    private fun toggleFeed() {
        viewModelScope.launch {
            if (state.value.isFeedActive) {
                priceRepository.stopFeed()
            } else {
                priceRepository.startFeed()
            }
        }
    }
}
