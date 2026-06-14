# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

```bash
# Debug APK
./gradlew assembleDebug

# Release APK (unsigned)
./gradlew assembleRelease

# Run unit tests
./gradlew test

# Run a single test class
./gradlew test --tests "com.salarytracker.pro.LoanViewModelTest"

# Run instrumented tests (requires connected device/emulator)
./gradlew connectedAndroidTest

# Clean build
./gradlew clean assembleDebug
```

**Requirements:** JDK 17, Android SDK 35, Android Studio Hedgehog (2023.1.1+).

## Architecture

**MVVM + Clean Architecture** with three layers:

- **Data**: Room DAOs + repositories + `AppPreferences` (DataStore/EncryptedSharedPreferences)
- **Domain**: Data classes and enums in `domain/model/Models.kt`, entity↔domain mappers in `Mappers.kt`
- **Presentation**: Jetpack Compose screens + Hilt ViewModels

**DI**: Hilt (`@HiltViewModel` on all ViewModels). `AppModule` provides Context/PackageManager; `DatabaseModule` provides `AppDatabase` and all DAOs.

**Database**: Room 2.6.1 with SQLCipher (AES-256) encryption. The passphrase is generated at first launch, stored in `EncryptedSharedPreferences` via `CryptoManager`, and loaded by `SalaryTrackerApp` before Room initialization. Six entities: `salaries`, `expenses`, `savings_goals`, `loans`, `investments`, `budgets`.

**State management**: All ViewModels expose `StateFlow`. Screens collect with `collectAsStateWithLifecycle()`. Repository methods return `Flow<List<...>>` for reactive list queries and `suspend fun` for writes.

## Navigation

`NavGraph.kt` defines all routes as a sealed class. Entry point is `Auth` (PIN/biometric gate) → `SetupPin` (first launch) → `Dashboard`. Bottom nav appears on all screens except `Auth` and `SetupPin`.

Add/edit screens accept an optional `id: Long?` parameter — `null` means "create new", non-null means "edit existing".

## Security Constraints

- **`FLAG_SECURE`** is set in `MainActivity` for release builds — screenshots/screen recording are blocked. Debug builds have it disabled.
- **Root detection** (`RootDetector.kt`) blocks app launch on rooted devices in release; disabled in debug.
- **PIN** is stored as a SHA-256 hash in `EncryptedSharedPreferences`. Never store plaintext PINs.
- **Build config flags** `ENABLE_ROOT_DETECTION` and `ENABLE_SCREENSHOT_PROTECTION` control security behavior per build type.

## Build Type Differences

| Feature | Debug | Release |
|---|---|---|
| Root detection | Off | On |
| Screenshot protection | Off | On |
| ProGuard/R8 | Off | On (minify + shrink resources) |
| App ID suffix | `.debug` | (none) |

## Key Directories

```
app/src/main/java/com/salarytracker/pro/
├── data/db/          # Room database, DAOs, SQLCipher setup
├── data/preferences/ # AppPreferences (DataStore + EncryptedSharedPreferences)
├── data/repository/  # One repository per feature domain
├── domain/model/     # Domain models, enums, entity↔domain mappers
├── di/               # Hilt modules (AppModule, DatabaseModule)
├── ui/screens/       # Compose screens, one folder per feature
├── ui/navigation/    # NavGraph and route definitions
├── ui/theme/         # Material3 theme, colors, typography
├── viewmodel/        # HiltViewModels (one per screen/feature)
├── security/         # CryptoManager, BiometricAuthManager, RootDetector
├── notification/     # NotificationManager, ReminderWorker (WorkManager), BootReceiver
├── backup/           # BackupManager (.stpbak encrypted JSON format)
└── util/             # Extension functions
```

## Testing

Unit tests live in `app/src/test/` and use JUnit 4 + MockK for mocking + Turbine for Flow testing. Instrumented tests use Espresso.

When writing ViewModel tests, use `TestCoroutineDispatcher` / `UnconfinedTestDispatcher` and Turbine's `test {}` block for collecting Flows. Mock repositories with MockK.

## Dependency Versions

Managed via `gradle/libs.versions.toml`. Update versions there, not inline in `build.gradle.kts`. KSP version must match Kotlin version exactly (currently Kotlin 2.0.21 → KSP 2.0.21-1.0.27).

## Background Work

`ReminderWorker` (WorkManager) checks EMI due dates (alerts 3 days ahead) and savings goal milestones (25%, 50%, 75%). It's scheduled in `SalaryTrackerApp` and rescheduled on boot via `BootReceiver`. WorkManager uses `HiltWorkerFactory` — don't initialize it the default way.

## Backup Format

`.stpbak` files: 6-byte magic "STPBAK" + 2-byte IV length (little-endian) + IV + AES-encrypted JSON (`BackupData`). When restoring, always insert with `id = 0` so Room auto-generates new IDs.
