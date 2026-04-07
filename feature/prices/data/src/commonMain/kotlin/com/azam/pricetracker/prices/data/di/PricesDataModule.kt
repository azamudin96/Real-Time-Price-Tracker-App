package com.azam.pricetracker.prices.data.di

import com.azam.pricetracker.prices.data.PriceRepositoryImpl
import com.azam.pricetracker.prices.data.WebSocketPriceService
import com.azam.pricetracker.prices.domain.PriceRepository
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.websocket.WebSockets
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

expect val platformPricesDataModule: Module

val pricesDataModule = module {
    includes(platformPricesDataModule)
    single {
        HttpClient(get()) {
            install(WebSockets) {
                pingIntervalMillis = 20_000L
            }
            install(HttpTimeout) {
                connectTimeoutMillis = 30_000L
                socketTimeoutMillis = 60_000L
                requestTimeoutMillis = 30_000L
            }
        }
    }
    singleOf(::WebSocketPriceService)
    singleOf(::PriceRepositoryImpl) bind PriceRepository::class
}
