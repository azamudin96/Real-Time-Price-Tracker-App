package com.azam.pricetracker.prices.presentation.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azam.pricetracker.prices.domain.PriceRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FeedViewModel(
    private val priceRepository: PriceRepository,
) : ViewModel() {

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
            // Read directly from repository to avoid stale stateIn value
            if (priceRepository.isFeedActive.value) {
                priceRepository.stopFeed()
            } else {
                priceRepository.startFeed()
            }
        }
    }
}
