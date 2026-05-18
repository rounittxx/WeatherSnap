# WeatherSnap

> **Android Internship Assignment** — A production-quality weather app built with modern Android best practices.

![WeatherSnap Banner](screenshots/banner.png)

---

## 📱 App Overview

**WeatherSnap** is a fully functional Android application that allows users to:

1. **Search weather** for any city using Open-Meteo's free APIs
2. **View live weather** — temperature, condition, humidity, wind speed, pressure
3. **Create weather reports** with a photo captured via a custom CameraX camera screen
4. **Save and view reports** persisted in a local Room database

---

## 🚀 Setup Instructions

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 35
- Minimum device: API 26 (Android 8.0)

### Steps

```bash
# 1. Clone the repository
git clone https://github.com/yourorg/WeatherSnap.git
cd WeatherSnap

# 2. Open in Android Studio
# File > Open > Select the WeatherSnap folder

# 3. Sync Gradle
# Android Studio will auto-sync. If not: File > Sync Project with Gradle Files

# 4. Run on device/emulator
# Select a device and click ▶ Run
```

> **No API key required** — WeatherSnap uses the completely free [Open-Meteo API](https://open-meteo.com/) which requires no authentication.

---

## 🏗️ Architecture Overview

```
WeatherSnap
├── data/
│   ├── local/
│   │   ├── dao/          # Room DAOs (ReportDao, DraftDao)
│   │   ├── database/     # WeatherSnapDatabase (Room)
│   │   └── entity/       # ReportEntity, DraftReportEntity
│   ├── remote/
│   │   ├── api/          # Retrofit interfaces (GeocodingApiService, WeatherApiService)
│   │   └── dto/          # Network DTOs (CityDto, WeatherResponseDto)
│   └── repository/       # Repository implementations
│
├── domain/
│   ├── model/            # Domain models (City, Weather, WeatherReport, DraftReport)
│   ├── repository/       # Repository interfaces (contracts)
│   └── usecase/          # Business logic (SearchCitiesUseCase, GetWeatherUseCase, etc.)
│
├── presentation/
│   ├── camera/           # CameraScreen + CameraViewModel
│   ├── create_report/    # CreateReportScreen + CreateReportViewModel
│   ├── reports/          # SavedReportsScreen + SavedReportsViewModel
│   ├── weather/          # WeatherScreen + WeatherViewModel
│   ├── navigation/       # NavGraph, Screen sealed class
│   └── ui/theme/         # Material 3 Color, Typography, Theme
│
├── di/                   # Hilt modules (DatabaseModule, NetworkModule, RepositoryModule)
└── util/                 # ImageCompressor, Extensions
```

### Pattern: Clean MVVM + Repository

```
UI (Compose) ──▶ ViewModel ──▶ UseCase ──▶ Repository ──▶ Data Source
                    ▲                           ▲
               StateFlow                  Room / Retrofit
```

- **ViewModels** expose `StateFlow<UiState>` — UI collects with `collectAsStateWithLifecycle`
- **Use Cases** are single-responsibility and testable in isolation
- **Repositories** abstract data sources behind interfaces — easy to mock in tests
- **DTOs** are separate from domain models — network changes don't ripple to UI

---

## 📚 Libraries Used

| Library | Version | Purpose |
|---|---|---|
| Jetpack Compose | BOM 2024.06.00 | UI framework |
| Material 3 | via Compose BOM | Design system |
| Hilt | 2.51.1 | Dependency Injection |
| Navigation Compose | 2.7.7 | Screen navigation |
| Retrofit | 2.11.0 | HTTP client |
| Gson Converter | 2.11.0 | JSON parsing |
| OkHttp Logging | 4.12.0 | Debug network logging |
| Room | 2.6.1 | Local database |
| CameraX | 1.3.4 | Camera preview + capture |
| Coil | 2.6.0 | Async image loading |
| Accompanist Permissions | 0.34.0 | Runtime permissions |
| Coroutines | 1.8.1 | Async/concurrency |
| Lifecycle Compose | 2.8.3 | Lifecycle-aware collectors |
| MockK | 1.13.11 | Mocking for unit tests |
| Turbine | 1.1.0 | Flow testing |

---

## 🔄 Lifecycle Recovery Strategy

### Problem

The user might:
1. Open Create Report screen
2. Capture a photo
3. Type notes
4. Rotate the device or send the app to background
5. Return later — expecting all data intact

### Solution: Room-backed Draft Persistence

Every draft gets a **unique UUID** (`draftId`) generated when the user clicks "Create Report" on the Weather screen. This ID is passed through Navigation args and stored in `SavedStateHandle`.

**Flow:**
```
User action → ViewModel updates state → Immediately persists to DraftReportEntity in Room
                                                    ↓
                On next launch/rotation → ViewModel restores draft from Room using draftId
```

**Key components:**
- `DraftReportEntity` — Room entity with all draft fields (weather, imageUri, notes, sizes)
- `DraftDao` — insert/replace/select/delete draft by ID
- `CreateReportViewModel.persistDraft()` — called after every state mutation
- `CreateReportViewModel.restoreDraft()` — called on `init`
- `SavedStateHandle` — ensures `draftId` survives process death

**Cleanup strategy:**
- On `saveReport()` success → `draftRepository.deleteDraft(draftId)` + navigate away
- On `discardDraft()` → delete draft + delete temp image files
- No duplicate reports — the final save is idempotent; UI navigates away after save

---

## 📸 Image Compression Approach

**Implementation:** `ImageCompressor.kt` (Hilt Singleton)

```
Original JPEG (from CameraX)
        │
        ▼
BitmapFactory.Options.inJustDecodeBounds = true  ← measure without loading
        │
        ▼
calculateInSampleSize()  ← power-of-2 downscaling if > 1920px
        │
        ▼
BitmapFactory.decodeFile() with inSampleSize  ← memory-safe decode
        │
        ▼
bitmap.compress(JPEG, quality=75, fileOutputStream)  ← 75% quality
        │
        ▼
Compressed JPEG saved to cacheDir/compressed_images/
Original raw file deleted
```

**Why 75% quality?**
- Visually indistinguishable from full quality for weather photos
- Typically reduces file size by 40–70%
- Avoids OOM for high-res sensors (12–50MP)

**Results shown in UI:**
- Camera screen shows original vs compressed size after capture
- Report cards in Saved Reports show both sizes

---

## 🌐 API Details

### Geocoding (City Search)
```
GET https://geocoding-api.open-meteo.com/v1/search?name={query}&count=10
```

### Weather Forecast
```
GET https://api.open-meteo.com/v1/forecast
    ?latitude={lat}&longitude={lon}
    &current=temperature_2m,weather_code,relative_humidity_2m,wind_speed_10m,surface_pressure
```

**No API key required.**

---

## ⚡ Assumptions

1. **No offline weather caching** — weather data is always fetched fresh; only city suggestions are cached in memory
2. **Single user** — no authentication or multi-user support
3. **Portrait + Landscape** — layout adapts, draft state preserved
4. **Images stored in app cache** — not in gallery; permission to write external storage not needed on API 29+
5. **FileProvider** configured for sharing image URIs safely with CameraX

---

## 📋 Screen Recording Checklist

Test the following scenarios before submission:

- [ ] App launches on fresh install
- [ ] City search shows suggestions after 2+ characters
- [ ] Tapping suggestion loads weather
- [ ] Weather card shows temperature, condition, humidity, wind, pressure
- [ ] Tapping "Create Report" navigates to report screen
- [ ] Camera screen shows live preview
- [ ] Capture button takes photo (ring animation plays)
- [ ] Image appears in Create Report with original + compressed sizes
- [ ] Notes can be typed
- [ ] Save creates report and navigates to Saved Reports
- [ ] Saved report card shows image, metrics, notes, timestamp
- [ ] Rotating device on Create Report screen restores all state
- [ ] Backgrounding app and returning to Create Report preserves draft
- [ ] Delete report shows confirmation dialog and removes entry

---

## 📷 Screenshots

| Weather Screen | Create Report | Camera | Saved Reports |
|---|---|---|---|
| *(add screenshot)* | *(add screenshot)* | *(add screenshot)* | *(add screenshot)* |

---

## 🧪 Tests

```bash
# Run unit tests
./gradlew test

# Run instrumented tests
./gradlew connectedAndroidTest
```

Tests cover:
- `WeatherViewModelTest` — state transitions, city selection, error handling
- `SearchCitiesUseCaseTest` — input validation, repository delegation, error propagation

---

## 🔒 Security Notes

- Network calls use HTTPS only
- OkHttp logging interceptor only active in **debug** builds
- No API keys stored in source code
- Images stored in app-private cache directory (not exposed to other apps)

---

*Built with ❤️ using Kotlin, Jetpack Compose, and Clean Architecture.*
