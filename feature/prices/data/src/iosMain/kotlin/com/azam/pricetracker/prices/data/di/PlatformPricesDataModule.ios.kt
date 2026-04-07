package com.azam.pricetracker.prices.data.di

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import org.koin.dsl.module

actual val platformPricesDataModule = module {
    single<HttpClientEngine> { Darwin.create() }
}
