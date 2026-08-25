# HK Stock 物語

<img src="app/src/main/res/drawable/ic_launcher_foreground.png" width="120" align="right" alt="App Logo">

A beautiful Android app for Hong Kong stock analysis, crafted with a **Studio Ghibli-inspired** design theme. Every stock has a story.

![Platform](https://img.shields.io/badge/platform-Android-green.svg)
![Kotlin](https://img.shields.io/badge/kotlin-1.9.20-blue.svg)
![License](https://img.shields.io/badge/license-MIT-orange.svg)

---

## Features

| Feature | Description |
|---------|-------------|
| **User Authentication** | Login & registration with email/password, SHA-256 hashed |
| **Fingerprint Login** | Biometric authentication via `BiometricPrompt` |
| **SQLite Database** | Room persistence for user data, watchlist, and price history |
| **HK Stock Search** | Search 50+ popular HK stocks by symbol or name |
| **Watchlist** | Add/remove stocks, real-time price simulation |
| **Charts** | Beautiful line charts with 1D/1W/1M/3M/1Y time ranges |
| **Price Alerts** | Background service monitors stocks, notifies at >10% change |
| **Ghibli UI** | Warm earth tones, soft rounded cards, whimsical design |

---

## Screenshots

The app uses a **Studio Ghibli-inspired** color palette:
- 🌿 Forest Green `#5B8C5A`
- 🌤️ Sky Blue `#87CEEB`
- 🌅 Sunset Orange `#E8A87C`
- 🏔️ Earth Brown `#8B7355`
- ☁️ Cloud White `#F5F0E8`
- 💫 Warm Cream `#FFF8E7`

---

## Architecture

```
MVVM (Model-View-ViewModel)
├── Model: Room Entities + Repositories
├── View: Activities + Fragments + XML Layouts
└── ViewModel: AndroidViewModel + LiveData
```

### Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin 1.9.20 |
| UI | Material 3 + ViewBinding |
| Database | Room 2.6.1 (SQLite) |
| Networking | Retrofit 2.9.0 + OkHttp 4.12.0 |
| Charts | MPAndroidChart 3.1.0 |
| Auth | Biometric 1.1.0 |
| Async | Kotlin Coroutines 1.7.3 |
| Background | Foreground Service + WorkManager |

---

## Project Structure

```
app/src/main/java/com/hkstock/app/
├── HKStockApp.kt              # Application class + notification channels
├── auth/
│   ├── AuthManager.kt         # Session management (SharedPreferences)
│   └── FingerprintHelper.kt   # Biometric authentication
├── data/
│   ├── model/
│   │   ├── User.kt            # User entity
│   │   ├── Stock.kt           # Watchlist stock entity
│   │   └── StockPrice.kt      # Price history entity
│   ├── db/
│   │   ├── AppDatabase.kt     # Room database singleton
│   │   ├── UserDao.kt         # User DAO
│   │   └── StockDao.kt        # Stock DAO
│   └── repository/
│       ├── UserRepository.kt  # User operations
│       └── StockRepository.kt # Stock operations
├── network/
│   ├── dto/                   # Data transfer objects
│   ├── StockApiService.kt     # Retrofit interface
│   ├── RetrofitClient.kt      # Retrofit singleton
│   └── StockDataSource.kt     # Stock data provider (50+ HK stocks)
├── notification/
│   ├── NotificationHelper.kt  # Price alert notifications
│   ├── PriceAlertService.kt   # Background monitoring service
│   └── BootReceiver.kt        # Auto-start on boot
└── ui/
    ├── login/                 # Login screen + ViewModel
    ├── register/              # Registration screen + ViewModel
    ├── main/                  # Main watchlist + ViewModel
    └── stock/                 # Stock detail + chart + ViewModel
```

---

## Build & Run

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 34
- Gradle 8.4

### Build Debug APK

```bash
./gradlew assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

### Build Release APK

```bash
./gradlew assembleRelease
```

### Install on Device

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
adb install app/build/outputs/apk/release/app-release.apk
```

---

## Signing Configuration

The app uses a release signing key:

| Property | Value |
|----------|-------|
| Keystore | `app/hkstock-release-key.jks` |
| Alias | `hkstock-key` |
| Validity | 10,000 days |
| Algorithm | RSA 2048-bit |

> **Note:** For production, replace with your own keystore and update `app/build.gradle.kts`.

---

## Database Schema

### Users Table
| Column | Type | Description |
|--------|------|-------------|
| id | INTEGER PK | Auto-generated |
| email | TEXT | Unique email |
| passwordHash | TEXT | SHA-256 hash |
| displayName | TEXT | User display name |
| createdAt | INTEGER | Registration timestamp |
| lastLoginAt | INTEGER | Last login timestamp |

### Watchlist Stocks Table
| Column | Type | Description |
|--------|------|-------------|
| id | INTEGER PK | Auto-generated |
| userId | INTEGER FK | References users |
| symbol | TEXT | Stock symbol (e.g. 0700.HK) |
| name | TEXT | Company name |
| addedAt | INTEGER | Added timestamp |
| lastPrice | REAL | Last known price |
| previousClose | REAL | Previous closing price |
| alertThreshold | REAL | Alert threshold % (default 10) |

### Stock Prices Table
| Column | Type | Description |
|--------|------|-------------|
| id | INTEGER PK | Auto-generated |
| stockId | INTEGER FK | References watchlist_stocks |
| symbol | TEXT | Stock symbol |
| price | REAL | Current price |
| open/high/low | REAL | OHLC prices |
| volume | INTEGER | Trading volume |
| timestamp | INTEGER | Price timestamp |

---

## Stock Data

The app includes **50+ popular Hong Kong stocks** with simulated real-time pricing:

| Symbol | Name |
|--------|------|
| 0700.HK | Tencent Holdings |
| 9988.HK | Alibaba Group |
| 0005.HK | HSBC Holdings |
| 1299.HK | AIA Group |
| 3690.HK | Meituan |
| 9618.HK | JD.com |
| 1810.HK | Xiaomi Corp |
| 1211.HK | BYD Company |
| 2318.HK | Ping An Insurance |
| 0388.HK | HKEX |
| ...and 40+ more |

> The data source uses a random-walk simulation for demo purposes. Replace `StockDataSource` with a real API (e.g. Yahoo Finance, Alpha Vantage) for production.

---

## Price Alert System

The `PriceAlertService` runs as a **foreground service** that:
1. Monitors your watchlist every **60 seconds**
2. Calculates percentage change from previous close
3. Triggers a notification when change exceeds the **10% threshold**
4. Includes stock name, current price, and percentage change
5. Survives device reboot via `BootReceiver`

Notification channels:
- **Stock Alerts** (HIGH importance) — price movement alerts
- **Background Service** (LOW importance) — foreground service notification

---

## Security

- Passwords are hashed with **SHA-256** before storage
- Biometric auth uses Android's **BiometricPrompt** API
- Session stored in encrypted SharedPreferences
- Network config allows cleartext only for development (update for production)

---

## License

This project is for educational purposes. See [LICENSE](LICENSE) for details.

---

## Credits

- Charts: [MPAndroidChart](https://github.com/PhilJay/MPAndroidChart)
- Design inspiration: Studio Ghibli films 🎬
- Built with ❤️ using Kotlin and Android
