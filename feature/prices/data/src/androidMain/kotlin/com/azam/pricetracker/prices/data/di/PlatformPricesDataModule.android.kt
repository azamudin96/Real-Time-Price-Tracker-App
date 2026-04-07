package com.azam.pricetracker.prices.data.di

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.dsl.module

actual val platformPricesDataModule = module {
    single<HttpClientEngine> { OkHttp.create() }
}
