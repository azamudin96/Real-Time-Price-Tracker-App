package com.azam.pricetracker.core.presentation.util

import com.azam.pricetracker.core.domain.util.DataError

sealed interface UiText {
    data class DynamicString(val value: String) : UiText
}

fun DataError.toUiText(): UiText {
    return when (this) {
        DataError.Connection.NOT_CONNECTED -> UiText.DynamicString("No internet connection")
        DataError.Connection.CONNECTION_LOST -> UiText.DynamicString("Connection lost")
        DataError.Connection.UNKNOWN -> UiText.DynamicString("An unknown error occurred")
    }
}
