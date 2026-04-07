package com.azam.pricetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.azam.pricetracker.prices.domain.PriceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.java.KoinJavaComponent.inject

class MainActivity : ComponentActivity() {

    private val priceRepository: PriceRepository by inject(PriceRepository::class.java)
    private val appScope: CoroutineScope by inject(CoroutineScope::class.java)

    private val lifecycleObserver = object : DefaultLifecycleObserver {
        private var wasActiveBeforeBackground = false

        override fun onStop(owner: LifecycleOwner) {
            // App going to background — pause WebSocket to save battery
            wasActiveBeforeBackground = priceRepository.isFeedActive.value
            if (wasActiveBeforeBackground) {
                appScope.launch { priceRepository.stopFeed() }
            }
        }

        override fun onStart(owner: LifecycleOwner) {
            // App returning to foreground — resume if it was active before
            if (wasActiveBeforeBackground) {
                appScope.launch { priceRepository.startFeed() }
                wasActiveBeforeBackground = false
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ProcessLifecycleOwner.get().lifecycle.addObserver(lifecycleObserver)
        enableEdgeToEdge()
        setContent {
            App()
        }
    }
}
