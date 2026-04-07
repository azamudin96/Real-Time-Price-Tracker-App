package com.azam.pricetracker.prices.presentation.util

import kotlin.math.round

fun Double.formatPrice(): String {
    val rounded = round(this * 100) / 100.0
    val str = rounded.toString()
    val dotIndex = str.indexOf('.')
    return if (dotIndex == -1) {
        "$str.00"
    } else {
        str.padEnd(dotIndex + 3, '0').substring(0, dotIndex + 3)
    }
}
