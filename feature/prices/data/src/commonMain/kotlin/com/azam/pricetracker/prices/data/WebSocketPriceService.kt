package com.azam.pricetracker.prices.data

import co.touchlab.kermit.Logger
import com.azam.pricetracker.prices.data.util.currentTimeMillis
import com.azam.pricetracker.prices.domain.ConnectionState
import com.azam.pricetracker.prices.domain.PriceUpdate
import com.azam.pricetracker.prices.domain.StockSymbols
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.websocket.Frame
import io.ktor.websocket.WebSocketSession
import io.ktor.websocket.close
import io.ktor.websocket.readText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class WebSocketPriceService(
    private val httpClient: HttpClient,
    private val scope: CoroutineScope,
) {
    private val json = Json { ignoreUnknownKeys = true }

    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()

    private val _priceUpdates = MutableSharedFlow<PriceUpdate>(extraBufferCapacity = 100)
    val priceUpdates: SharedFlow<PriceUpdate> = _priceUpdates.asSharedFlow()

    private var session: WebSocketSession? = null
    private var sendJob: Job? = null
    private var receiveJob: Job? = null
    private var connectionJob: Job? = null

    // Thread-safe running flag
    private val _isRunning = MutableStateFlow(false)

    // Thread-safe price state
    private val priceMutex = Mutex()
    private val currentPrices = mutableMapOf<String, Double>().apply {
        StockSymbols.all.forEach { put(it.symbol, it.basePrice) }
    }

    fun start() {
        if (connectionJob?.isActive == true) return
        _isRunning.value = true
        connectionJob = scope.launch {
            connectWithRetry()
        }
    }

    fun stop() {
        _isRunning.value = false
        sendJob?.cancel()
        receiveJob?.cancel()
        connectionJob?.cancel()
        // Close session synchronously — don't launch on a potentially-cancelled scope
        val currentSession = session
        session = null
        _connectionState.value = ConnectionState.DISCONNECTED
        if (currentSession != null) {
            scope.launch {
                try { currentSession.close() } catch (_: Exception) { }
            }
        }
    }

    private suspend fun connectWithRetry() {
        var retryDelay = INITIAL_RETRY_DELAY_MS

        while (_isRunning.value) {
            try {
                connect()
                retryDelay = INITIAL_RETRY_DELAY_MS
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e(e) { "WebSocket connection error" }
                _connectionState.value = ConnectionState.ERROR
            }

            if (!_isRunning.value) break

            Logger.d { "Reconnecting in ${retryDelay / 1000}s..." }
            _connectionState.value = ConnectionState.DISCONNECTED
            delay(retryDelay)
            retryDelay = (retryDelay * 2).coerceAtMost(MAX_RETRY_DELAY_MS)
        }
    }

    private suspend fun connect() {
        _connectionState.value = ConnectionState.CONNECTING
        Logger.d { "Connecting to WebSocket..." }

        val ws = httpClient.webSocketSession(WS_URL)
        session = ws
        _connectionState.value = ConnectionState.CONNECTED
        Logger.d { "WebSocket connected" }

        receiveJob = scope.launch {
            try {
                for (frame in ws.incoming) {
                    if (frame is Frame.Text) {
                        val text = frame.readText()
                        try {
                            val update = json.decodeFromString<PriceUpdate>(text)
                            _priceUpdates.emit(update)
                        } catch (_: Exception) {
                            Logger.d { "Ignoring non-JSON frame: ${text.take(50)}" }
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e(e) { "WebSocket receive error" }
            }
        }

        sendJob = scope.launch {
            while (isActive) {
                sendPriceUpdates(ws)
                delay(SEND_INTERVAL_MS)
            }
        }

        receiveJob?.join()
        sendJob?.cancel()
        Logger.d { "WebSocket connection closed" }
    }

    private suspend fun sendPriceUpdates(ws: WebSocketSession) {
        for (symbol in StockSymbols.all) {
            val newPrice = priceMutex.withLock {
                val currentPrice = currentPrices[symbol.symbol] ?: symbol.basePrice
                val changePercent = (kotlin.random.Random.nextDouble() - 0.5) * 0.04
                val price = (currentPrice * (1 + changePercent))
                    .coerceAtLeast(0.01)
                    .let { (it * 100).toLong() / 100.0 }
                currentPrices[symbol.symbol] = price
                price
            }

            val update = PriceUpdate(
                symbol = symbol.symbol,
                price = newPrice,
                timestamp = currentTimeMillis(),
            )

            try {
                val message = json.encodeToString(update)
                ws.send(Frame.Text(message))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.w { "Failed to send update for ${symbol.symbol}: ${e.message}" }
                return
            }
        }
    }

    companion object {
        private const val WS_URL = "wss://ws.postman-echo.com/raw"
        private const val SEND_INTERVAL_MS = 2000L
        private const val INITIAL_RETRY_DELAY_MS = 2000L
        private const val MAX_RETRY_DELAY_MS = 30000L
    }
}
