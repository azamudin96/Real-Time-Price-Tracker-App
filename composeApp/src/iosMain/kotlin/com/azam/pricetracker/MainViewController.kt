package com.azam.pricetracker

import androidx.compose.ui.window.ComposeUIViewController
import com.azam.pricetracker.di.initKoin

fun MainViewController() = ComposeUIViewController(
    configure = { initKoin() }
) {
    App()
}
