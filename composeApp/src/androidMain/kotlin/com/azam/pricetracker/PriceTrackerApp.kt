package com.azam.pricetracker

import android.app.Application
import com.azam.pricetracker.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class PriceTrackerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@PriceTrackerApp)
            androidLogger()
        }
    }
}
