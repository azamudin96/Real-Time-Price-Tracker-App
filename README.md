# Real-Time Price Tracker App

A Kotlin Multiplatform (KMP) application that displays real-time stock price updates for 25 symbols using WebSocket communication. Built with Compose Multiplatform, following Clean Architecture and MVI pattern.

## Features

- **Live Price Tracking** — Real-time price updates for 25 stock symbols via WebSocket
- **WebSocket Echo Integration** — Connects to `wss://ws.postman-echo.com/raw`, sends price updates every 2 seconds, and processes echoed responses
- **Sorted Price Feed** — Prices displayed in a LazyColumn, sorted by value (highest first)
- **Price Change Indicators** — Green arrow (up) / Red arrow (down) with 1-second flash animation
- **Connection Status** — Visual indicator showing WebSocket connection state
- **Start/Stop Control** — Toggle button to control the price feed
- **Symbol Details** — Tap any symbol to view detailed info with live-updating price
- **Deep Links** — `stocks://symbol/{symbol}` opens the details screen directly
- **Light & Dark Theme** — Follows system theme preference

## Architecture

```
┌─────────────────────────────────────────────────┐
│                   composeApp                     │
│         (App, Navigation, DI Assembly)           │
├────────────────────┬────────────────────────────┤
│   core/domain      │   core/presentation         │
│   (Result, Error)  │   (ObserveAsEvents, UiText) │
├────────────────────┴────────────────────────────┤
│              feature/prices                       │
│  ┌──────────┬───────────┬─────────────────┐      │
│  │  domain  │   data    │  presentation   │      │
│  │ Models   │ WebSocket │ Feed Screen     │      │
│  │ Repo IF  │ Repo Impl │ Details Screen  │      │
│  └──────────┴───────────┴─────────────────┘      │
└──────────────────────────────────────────────────┘
```

### Layers

| Layer | Responsibility |
|-------|---------------|
| **domain** | Pure Kotlin models, repository interfaces, business rules |
| **data** | WebSocket client, repository implementation, platform-specific code |
| **presentation** | Compose UI, ViewModels (MVI), State/Action/Event |

### Key Patterns

- **MVI (Model-View-Intent)** — Unidirectional data flow with `State`, `Action`, `Event`
- **Root + Screen split** — Root composable handles ViewModel/navigation; Screen is pure UI
- **StateFlow with `onStart`/`stateIn`** — Lazy initialization, lifecycle-aware collection
- **Repository pattern** — Single source of truth via `StateFlow<List<StockPrice>>`
- **expect/actual** — Platform-specific Ktor engines and time utilities

## Tech Stack

| Technology | Version | Purpose |
|-----------|---------|---------|
| Kotlin | 2.3.20 | Language |
| Compose Multiplatform | 1.10.3 | UI Framework |
| Navigation Compose | 2.9.0-beta04 | NavHost navigation |
| Ktor | 3.4.2 | WebSocket client |
| Koin | 4.2.0 | Dependency injection |
| Kotlinx Serialization | 1.10.0 | JSON parsing |
| Kermit | 2.1.0 | Multiplatform logging |

## Project Structure

```
Real-Time-Price-Tracker-App/
├── composeApp/                          # App entry point
│   ├── src/commonMain/                  # App.kt, NavigationRoot, Routes
│   ├── src/androidMain/                 # MainActivity, Application
│   └── src/iosMain/                     # MainViewController
├── core/
│   ├── domain/                          # Result<T,E>, DataError, Error
│   └── presentation/                    # ObserveAsEvents, UiText
├── feature/prices/
│   ├── domain/                          # StockSymbol, StockPrice, PriceRepository
│   ├── data/                            # WebSocketPriceService, PriceRepositoryImpl
│   └── presentation/
│       ├── feed/                        # FeedScreen, FeedViewModel, FeedState/Action/Event
│       └── details/                     # DetailsScreen, DetailsViewModel, DetailsState/Action
├── gradle/libs.versions.toml           # Version catalog
└── iosApp/                              # Xcode project wrapper
```

## Building & Running

### Prerequisites

- Android Studio Ladybug or later
- JDK 17+
- Android SDK (API 26+)

### Build

```bash
./gradlew composeApp:assembleDebug
```

### Run Tests

```bash
./gradlew allTests
```

### Install on Device/Emulator

```bash
./gradlew composeApp:installDebug
```

## WebSocket Flow

```
┌──────────┐    JSON     ┌───────────────────┐    Echo     ┌──────────┐
│ Generate │───────────>│ ws.postman-echo.com │───────────>│  Parse   │
│  Price   │            │      /raw           │            │ Response │
└──────────┘            └───────────────────┘            └──────────┘
     │                                                         │
     │  Every 2s per symbol                                    │
     │  {"symbol":"AAPL","price":185.23,"timestamp":...}       │
     │                                                         │
     └──── Price Generation ──────── Echo ──── UI Update ──────┘
```

## Deep Links

Open the details screen directly:

```bash
adb shell am start -a android.intent.action.VIEW -d "stocks://symbol/AAPL"
```
