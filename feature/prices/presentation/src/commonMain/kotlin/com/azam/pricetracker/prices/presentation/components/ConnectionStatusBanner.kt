package com.azam.pricetracker.prices.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.azam.pricetracker.prices.domain.ConnectionState

@Composable
fun ConnectionStatusBanner(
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
