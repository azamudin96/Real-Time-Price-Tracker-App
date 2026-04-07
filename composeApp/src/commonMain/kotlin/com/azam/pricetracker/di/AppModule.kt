package com.azam.pricetracker.di

import com.azam.pricetracker.prices.data.di.pricesDataModule
import com.azam.pricetracker.prices.presentation.di.pricesPresentationModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.dsl.module

val appModule = module {
    single { CoroutineScope(SupervisorJob() + Dispatchers.Default) }
}

fun initKoin(config: (KoinApplication.() -> Unit)? = null) {
    startKoin {
        config?.invoke(this)
        modules(
            appModule,
            pricesDataModule,
            pricesPresentationModule,
        )
    }
}
