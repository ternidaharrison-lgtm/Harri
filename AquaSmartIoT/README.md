# 🐟 AQUA SMART IoT – Tilapia Monitoring System

A complete native Android application for smart aquaculture monitoring, allowing tilapia fish farmers to monitor water temperature from an ESP32 device in real time.

---

## 📱 Features

| Feature | Status |
|---------|--------|
| User Registration | ✅ |
| User Login (JWT) | ✅ |
| Auto Login (Remember Me) | ✅ |
| Dashboard with Real-Time Temperature | ✅ |
| ESP32 Device Connection | ✅ |
| Real-Time Temperature Monitoring | ✅ |
| Temperature History with Charts | ✅ |
| Push Notifications & Alerts | ✅ |
| User Profile Management | ✅ |
| Edit Profile & Change Password | ✅ |
| Dark Mode Support | ✅ |
| Room Database (Offline Support) | ✅ |
| Retrofit API Integration | ✅ |
| Material Design 3 UI | ✅ |
| MVVM Architecture | ✅ |

---

## 🏗️ Architecture

```
AQUA SMART IoT
├── MVVM Architecture
├── Repository Pattern
├── LiveData / StateFlow
├── Navigation Component
└── Dependency Injection (Hilt)
```

## 📁 Project Structure

```
app/src/main/java/com/aquasmart/iot/
├── AquaSmartApplication.kt          # Application class
├── data/
│   ├── local/
│   │   ├── AquaSmartDatabase.kt     # Room Database
│   │   ├── dao/                     # Data Access Objects
│   │   │   ├── UserDao.kt
│   │   │   ├── DeviceDao.kt
│   │   │   ├── TemperatureDao.kt
│   │   │   └── NotificationDao.kt
│   │   └── entities/                # Room Entities
│   │       ├── UserEntity.kt
│   │       ├── DeviceEntity.kt
│   │       ├── TemperatureEntity.kt
│   │       └── NotificationEntity.kt
│   ├── remote/
│   │   ├── api/
│   │   │   ├── ApiService.kt        # Retrofit API Interface
│   │   │   └── RetrofitClient.kt    # Retrofit Configuration
│   │   └── models/                  # API Data Models
│   │       ├── AuthModels.kt
│   │       └── DeviceModels.kt
│   └── repository/
│       ├── AuthRepository.kt        # Auth Business Logic
│       └── DeviceRepository.kt     # Device & Temperature Logic
├── ui/
│   ├── SplashActivity.kt
│   ├── MainActivity.kt
│   ├── auth/
│   │   ├── AuthActivity.kt
│   │   ├── LoginFragment.kt
│   │   └── RegisterFragment.kt
│   ├── dashboard/
│   │   └── DashboardFragment.kt
│   ├── esp32/
│   │   ├── ConnectEsp32Fragment.kt
│   │   └── DeviceAdapter.kt
│   ├── history/
│   │   ├── TemperatureHistoryFragment.kt
│   │   └── HistoryAdapter.kt
│   ├── profile/
│   │   └── ProfileFragment.kt
│   └── notifications/
│       ├── NotificationsFragment.kt
│       └── NotificationAdapter.kt
├── viewmodel/
│   ├── AuthViewModel.kt
│   ├── DeviceViewModel.kt
│   └── ViewModelFactory.kt
└── utils/
    ├── SessionManager.kt            # JWT Token & User Session
    ├── Resource.kt                  # Sealed class for API states
    ├── Extensions.kt               # Kotlin Extension Functions
    ├── NotificationHelper.kt       # Push Notification Manager
    └── BootReceiver.kt             # Boot Broadcast Receiver
```

---

## 🌡️ Temperature Alert System

| Temperature | Status | Alert |
|-------------|--------|-------|
| Below 24°C | 🔵 Too Cold | Warning: Water Too Cold |
| 24°C – 32°C | ✅ Normal | No Alert |
| Above 32°C | 🔴 Too Hot | Warning: Water Too Hot |

---

## 🔧 Setup Instructions

### 1. Open in Android Studio
```
File → Open → Select AquaSmartIoT folder
```

### 2. Configure Backend URL
Edit `RetrofitClient.kt`:
```kotlin
private const val BASE_URL = "http://YOUR_SERVER_IP:8000/api/v1/"
```

### 3. Build & Run
```
Build → Make Project (Ctrl+F9)
Run → Run 'app' (Shift+F10)
```

### 4. Demo Mode
The app includes a **Demo Mode** that works without a backend server:
- Login with any email/password
- Simulated temperature readings (20°C – 38°C)
- Generated 7/14/30-day history data
- Local device storage

---

## 🛠️ Technology Stack

| Technology | Version | Purpose |
|-----------|---------|---------|
| Kotlin | 1.9.23 | Primary Language |
| Android SDK | 34 | Target Platform |
| Material Design 3 | 1.12.0 | UI Components |
| Navigation Component | 2.7.7 | Screen Navigation |
| Room Database | 2.6.1 | Local Storage |
| Retrofit | 2.11.0 | REST API Client |
| OkHttp | 4.12.0 | HTTP Client |
| Coroutines | 1.8.1 | Async Operations |
| Hilt | 2.51.1 | Dependency Injection |
| MPAndroidChart | 3.1.0 | Temperature Charts |
| Security Crypto | 1.1.0 | Encrypted SharedPrefs |
| WorkManager | 2.9.0 | Background Tasks |

---

## 📡 API Endpoints

```
POST   /api/v1/auth/login
POST   /api/v1/auth/register
POST   /api/v1/auth/logout
GET    /api/v1/auth/profile
PUT    /api/v1/auth/profile
PUT    /api/v1/auth/change-password

GET    /api/v1/devices
POST   /api/v1/devices/connect
DELETE /api/v1/devices/{deviceId}
GET    /api/v1/devices/{deviceId}/status

GET    /api/v1/devices/{deviceId}/temperature/current
GET    /api/v1/devices/{deviceId}/temperature/history?days=7
GET    /api/v1/devices/{deviceId}/temperature/readings?limit=50
```

---

## 🎨 Design System

- **Primary Color**: Aqua Blue `#0077B6`
- **Secondary Color**: `#00B4D8`
- **Background**: `#F0F8FF`
- **Dark Mode**: Full support
- **Typography**: Material Design 3
- **Components**: Rounded Cards, Chips, FAB

---

## 📄 License

MIT License – Free to use for educational and commercial purposes.
