# Salary Tracker Pro - Build Instructions

## Prerequisites

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17
- Android SDK 35
- Gradle 8.9

## Setup

1. **Open project in Android Studio:**
   ```
   File → Open → select SalaryTrackerPro/
   ```

2. **Sync Gradle:**
   Android Studio will auto-sync. If not, click `File → Sync Project with Gradle Files`.

3. **Required SDK:**
   - Min SDK: 26 (Android 8.0)
   - Target SDK: 35 (Android 15)

## Build Commands

### Debug APK
```bash
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

### Release APK (requires signing key)
```bash
./gradlew assembleRelease
# Output: app/build/outputs/apk/release/app-release-unsigned.apk
```

### Signing for Release
1. Generate keystore:
   ```bash
   keytool -genkey -v -keystore release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias salary_tracker
   ```

2. Add to `app/build.gradle.kts`:
   ```kotlin
   signingConfigs {
       create("release") {
           storeFile = file("release.jks")
           storePassword = "your_store_password"
           keyAlias = "salary_tracker"
           keyPassword = "your_key_password"
       }
   }
   ```

### Run Tests
```bash
./gradlew test                    # Unit tests
./gradlew connectedAndroidTest    # Instrumented tests (device required)
```

## Security Notes

- **SQLCipher**: Database is AES-256 encrypted automatically on first launch
- **PIN**: Stored as SHA-256 hash in EncryptedSharedPreferences (AES256_GCM)
- **Database key**: Generated using Android Keystore (AES-256) and stored encrypted
- **Screenshot protection**: Enabled in release builds via FLAG_SECURE
- **Root detection**: Active in release builds, warns and blocks rooted devices
- **No internet permission**: App is fully offline

## Architecture Overview

```
app/
├── data/
│   ├── db/               # Room + SQLCipher encrypted database
│   │   ├── entities/     # 6 database entities
│   │   └── dao/          # 6 Data Access Objects
│   ├── repository/       # Repository pattern (6 repos)
│   └── preferences/      # EncryptedSharedPreferences + DataStore
├── domain/
│   └── model/            # Domain models + mappers
├── ui/
│   ├── screens/          # 12 Compose screens
│   ├── navigation/       # Navigation Compose graph
│   └── theme/            # Material Design 3 theme
├── viewmodel/            # 8 HiltViewModels
├── security/             # CryptoManager, BiometricAuth, RootDetector
├── notification/         # WorkManager-based reminders
├── backup/               # Encrypted JSON backup/restore
└── di/                   # Hilt dependency injection modules
```

## Database Schema

| Table          | Key Fields                                                |
|----------------|-----------------------------------------------------------|
| salaries       | id, companyName, amount, salaryDate, bonus, deductions    |
| expenses       | id, title, amount, category, date, isRecurring            |
| savings_goals  | id, name, goalAmount, currentAmount, deadline             |
| loans          | id, name, loanType, principalAmount, emiAmount, dueDate   |
| investments    | id, name, investmentType, amountInvested, currentValue    |
| budgets        | id, category, budgetAmount, month, year                   |

## OWASP Mobile Security Compliance

- [x] M1: No credentials in code
- [x] M2: Insecure data storage — SQLCipher + EncryptedSharedPreferences
- [x] M3: Insecure communication — No network used
- [x] M4: Insecure authentication — PIN + Biometric
- [x] M5: Insufficient cryptography — AES-256, AndroidKeyStore
- [x] M6: Insecure authorization — Local PIN gate
- [x] M7: Client code quality — ProGuard enabled in release
- [x] M8: Code tampering — Root detection
- [x] M9: Reverse engineering — ProGuard/R8 obfuscation
- [x] M10: Extraneous functionality — No debug backdoors in release
