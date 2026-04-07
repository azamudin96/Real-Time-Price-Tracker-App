package com.azam.pricetracker.prices.presentation.feed

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.azam.pricetracker.core.presentation.util.ObserveAsEvents
import com.azam.pricetracker.prices.domain.ConnectionState
import com.azam.pricetracker.prices.domain.PriceChange
import com.azam.pricetracker.prices.domain.StockPrice
import kotlinx.coroutines.delay
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FeedRoot(
    viewModel: FeedViewModel = koinViewModel(),
    onSymbolClick: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is FeedEvent.NavigateToDetails -> onSymbolClick(event.symbol)
        }
    }

    FeedScreen(
        state = state,
        onAction = { action ->
            viewModel.onAction(action)
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    state: FeedState,
    onAction: (FeedAction) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Price Tracker") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                navigationIcon = {
                    ConnectionIndicator(
                        connectionState = state.connectionState,
                        modifier = Modifier.padding(start = 16.dp),
                    )
                },
                actions = {
                    IconButton(onClick = { onAction(FeedAction.OnToggleFeed) }) {
                        Icon(
                            imageVector = if (state.isFeedActive) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (state.isFeedActive) "Stop feed" else "Start feed",
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            // Connection status banner
            ConnectionStatusBanner(
                connectionState = state.connectionState,
                isFeedActive = state.isFeedActive,
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
            ) {
                items(
                    items = state.prices,
                    key = { it.symbol },
                ) { stockPrice ->
                    PriceRow(
                        stockPrice = stockPrice,
                        onClick = { onAction(FeedAction.OnSymbolClick(stockPrice.symbol)) },
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        thickness = 0.5.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun ConnectionStatusBanner(
    connectionState: ConnectionState,
    isFeedActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val showBanner = isFeedActive && connectionState != ConnectionState.CONNECTED

    AnimatedVisibility(
        visible = showBanner,
        enter = expandVertically(),
        exit = shrinkVertically(),
    ) {
        val (backgroundColor, message) = when (connectionState) {
            ConnectionState.CONNECTING -> Color(0xFFFFF3E0) to "Connecting to server..."
            ConnectionState.ERROR -> Color(0xFFFFEBEE) to "Connection failed. Retrying..."
            ConnectionState.DISCONNECTED -> Color(0xFFFFEBEE) to "Disconnected. Retrying..."
            ConnectionState.CONNECTED -> Color.Transparent to ""
        }
        val textColor = when (connectionState) {
            ConnectionState.CONNECTING -> Color(0xFFE65100)
            else -> Color(0xFFC62828)
        }

        Row(
            modifier = modifier
                .fillMaxWidth()
                .background(backgroundColor)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val dotColor = when (connectionState) {
                ConnectionState.CONNECTING -> Color(0xFFFFC107)
                else -> Color(0xFFF44336)
            }
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = textColor,
            )
        }
    }
}

@Composable
private fun ConnectionIndicator(
    connectionState: ConnectionState,
    modifier: Modifier = Modifier,
) {
    val color = when (connectionState) {
        ConnectionState.CONNECTED -> Color(0xFF4CAF50)
        ConnectionState.CONNECTING -> Color(0xFFFFC107)
        ConnectionState.DISCONNECTED -> Color(0xFFF44336)
        ConnectionState.ERROR -> Color(0xFFF44336)
    }
    Box(
        modifier = modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(color),
    )
}

@Composable
private fun PriceRow(
    stockPrice: StockPrice,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Flash animation: background flashes green/red for 1s on price change
    var flashColor by remember { mutableStateOf(Color.Transparent) }
    val animatedBgColor by animateColorAsState(
        targetValue = flashColor,
        animationSpec = tween(durationMillis = 300),
        label = "flash",
    )

    LaunchedEffect(stockPrice.price, stockPrice.timestamp) {
        if (stockPrice.timestamp > 0L) {
            flashColor = when (stockPrice.priceChange) {
                PriceChange.UP -> Color(0xFF4CAF50).copy(alpha = 0.15f)
                PriceChange.DOWN -> Color(0xFFF44336).copy(alpha = 0.15f)
                PriceChange.UNCHANGED -> Color.Transparent
            }
            delay(1000L)
            flashColor = Color.Transparent
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(animatedBgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stockPrice.symbol,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "$${String.format("%.2f", stockPrice.price)}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )
            Spacer(modifier = Modifier.width(8.dp))
            PriceChangeIcon(priceChange = stockPrice.priceChange)
        }
    }
}

@Composable
private fun PriceChangeIcon(priceChange: PriceChange) {
    val (icon, tint) = when (priceChange) {
        PriceChange.UP -> Icons.Default.ArrowUpward to Color(0xFF4CAF50)
        PriceChange.DOWN -> Icons.Default.ArrowDownward to Color(0xFFF44336)
        PriceChange.UNCHANGED -> Icons.Default.Remove to Color.Gray
    }
    Icon(
        imageVector = icon,
        contentDescription = priceChange.name,
        tint = tint,
        modifier = Modifier.size(20.dp),
    )
}
