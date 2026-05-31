# 🐟 AQUA SMART IoT – Tilapia Monitoring System

A complete native Android application for smart aquaculture monitoring, allowing tilapia fish farmers to monitor water temperature from an ESP32 device in real time.

---

## 📱 Features

| Feature | Status |
|---|---|
| User Registration | ✅ |
| User Login (JWT) | ✅ |
| Auto Login (Remember Me) | ✅ |
| Dashboard with Device Status | ✅ |
| ESP32 Device Connection | ✅ |
| Real-Time Temperature Monitoring | ✅ |
| Temperature Alerts (< 24°C / > 32°C) | ✅ |
| Temperature History with Charts | ✅ |
| Push Notifications | ✅ |
| User Profile Management | ✅ |
| Change Password | ✅ |
| Dark Mode Support | ✅ |
| Offline Data (Room DB) | ✅ |
| Background Monitoring (WorkManager) | ✅ |

---

## 🏗️ Architecture

```
MVVM Architecture
├── UI Layer (Activities / Fragments)
│   ├── SplashActivity
│   ├── LoginActivity
│   ├── RegisterActivity
│   ├── DashboardActivity
│   │   ├── HomeFragment (Dashboard)
│   │   ├── HistoryFragment (Temperature Charts)
│   │   ├── DeviceFragment (Connect ESP32)
│   │   └── ProfileFragment (User Profile)
├── ViewModel Layer
│   ├── AuthViewModel
│   ├── DashboardViewModel
│   ├── DeviceViewModel
│   ├── HistoryViewModel
│   └── ProfileViewModel
├── Repository Layer
│   ├── AuthRepository
│   ├── DeviceRepository
│   └── TemperatureRepository
└── Data Layer
    ├── API (Retrofit + OkHttp)
    │   └── ApiService
    └── Local DB (Room)
        ├── UserDao
        ├── DeviceDao
        └── TemperatureDao
```

---

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| **Kotlin** | Primary language |
| **Material Design 3** | UI components |
| **MVVM + ViewModel** | Architecture |
| **LiveData / StateFlow** | Reactive state |
| **Navigation Component** | Fragment navigation |
| **Retrofit + OkHttp** | REST API calls |
| **Room Database** | Local data persistence |
| **Hilt** | Dependency injection |
| **Coroutines** | Async operations |
| **DataStore** | JWT token storage |
| **MPAndroidChart** | Temperature graphs |
| **WorkManager** | Background monitoring |

---

## 🌡️ Temperature Alert Thresholds

| Status | Range | Alert |
|---|---|---|
| ❄️ Too Cold | < 24°C | Warning: Water Too Cold |
| ✅ Normal | 24°C – 32°C | Optimal for Tilapia |
| 🔥 Too Hot | > 32°C | Warning: Water Too Hot |

---

## 🚀 Setup Instructions

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- Android SDK 34
- JDK 17
- Kotlin 1.9.x

### Steps
1. Clone the repository
2. Open `AquaSmartIoT/` in Android Studio
3. Update `BASE_URL` in `AppModule.kt` to your API server
4. Sync Gradle dependencies
5. Build and run on device/emulator (API 24+)

### ESP32 Setup
1. Flash AQUA SMART firmware to your ESP32
2. Connect ESP32 to your WiFi network
3. Note the Device ID and API Key from serial monitor
4. In the app: Navigate to **Device** tab → Enter device details → **Connect Device**

---

## 📡 API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/register` | User registration |
| POST | `/auth/login` | User login |
| GET | `/auth/profile` | Get user profile |
| PUT | `/auth/profile` | Update profile |
| PUT | `/auth/change-password` | Change password |
| GET | `/devices` | List devices |
| POST | `/devices/connect` | Connect new device |
| GET | `/devices/{id}/status` | Device status |
| GET | `/temperature/{id}/current` | Current temperature |
| GET | `/temperature/{id}/history` | Temperature history |

---

## 🎨 Design

- **Primary Color**: Aqua Blue (#0077B6)
- **Dark Blue**: #023E8A
- **Light Aqua**: #00B4D8
- **Style**: Modern IoT Dashboard with Material Design 3
- **Cards**: Rounded corners (16dp)
- **Dark Mode**: Full support

---

## 📁 Project Structure

```
app/src/main/
├── java/com/aquasmart/iot/
│   ├── AquaSmartApplication.kt
│   ├── data/
│   │   ├── api/          (Retrofit, NetworkResult)
│   │   ├── db/           (Room Database, DAOs, Entities)
│   │   ├── models/       (Data classes)
│   │   └── repository/   (Repositories)
│   ├── di/               (Hilt modules)
│   ├── ui/
│   │   ├── auth/         (Login, Register, Splash)
│   │   ├── dashboard/    (Home, DashboardActivity)
│   │   ├── device/       (ESP32 connection)
│   │   ├── history/      (Temperature charts)
│   │   └── profile/      (User profile)
│   └── utils/            (Extensions, SessionManager, Notifications)
└── res/
    ├── layout/           (XML layouts)
    ├── navigation/       (Nav graph)
    ├── menu/             (Bottom nav menu)
    ├── drawable/         (Icons, shapes)
    └── values/           (Colors, strings, themes, dimens)
```
