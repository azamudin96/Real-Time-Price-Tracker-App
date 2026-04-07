package com.azam.pricetracker.core.domain.util

sealed interface DataError : Error {
    enum class Connection : DataError {
        NOT_CONNECTED,
        CONNECTION_LOST,
        UNKNOWN
    }
}
