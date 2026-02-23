# Building and Deployment Guide

## Prerequisites

### Development Environment
- **Android Studio**: Hedgehog (2023.1.1) or later
- **JDK**: Version 17
- **Android SDK**: 
  - Minimum SDK: 21 (Android 5.0)
  - Target SDK: 34 (Android 14)
  - Build Tools: 34.0.0

### Hardware Requirements
- **Phone**: Android 7.0 (API 24) or later
- **TV**: Android 5.0 (API 21) or later with Android TV OS
- **WiFi**: Both devices on same network (5GHz recommended)

## Setup Instructions

### 1. Clone or Download the Project
```bash
cd "d:\Work\AI\TV Video Player"
```

### 2. Open in Android Studio
1. Launch Android Studio
2. Select "Open an Existing Project"
3. Navigate to project directory
4. Wait for Gradle sync to complete

### 3. Install Dependencies
Dependencies will be automatically downloaded during Gradle sync. If needed, manually sync:
```bash
# From project root
./gradlew build --refresh-dependencies
```

## Building the Apps

### Build Phone App (Debug)
```bash
# Command line
./gradlew :phone-app:assembleDebug

# Output location
phone-app/build/outputs/apk/debug/phone-app-debug.apk
```

### Build TV App (Debug)
```bash
# Command line
./gradlew :tv-app:assembleDebug

# Output location
tv-app/build/outputs/apk/debug/tv-app-debug.apk
```

### Build Both Apps
```bash
./gradlew assembleDebug
```

### Build Release Versions

#### 1. Generate Keystore (First Time Only)
```bash
keytool -genkey -v -keystore videocast-release.keystore \
  -alias videocast -keyalg RSA -keysize 2048 -validity 10000
```

#### 2. Create keystore.properties
Create `keystore.properties` in project root:
```properties
storeFile=../videocast-release.keystore
storePassword=YOUR_STORE_PASSWORD
keyAlias=videocast
keyPassword=YOUR_KEY_PASSWORD
```

#### 3. Build Release APKs
```bash
./gradlew assembleRelease
```

## Installation

### Install on Phone via USB

#### Using Android Studio
1. Connect phone via USB
2. Enable USB debugging on phone
3. In Android Studio: Run > Run 'phone-app'

#### Using ADB
```bash
# Enable USB debugging on phone first
adb devices  # Verify device connected
adb install phone-app/build/outputs/apk/debug/phone-app-debug.apk
```

### Install on TV via USB

```bash
adb devices  # Verify TV connected
adb install tv-app/build/outputs/apk/debug/tv-app-debug.apk
```

### Install on TV Wirelessly

#### Method 1: ADB over WiFi
```bash
# On TV (via settings or terminal)
# Enable Developer Options > Network Debugging

# On computer
adb connect TV_IP_ADDRESS:5555
adb install tv-app/build/outputs/apk/debug/tv-app-debug.apk
```

#### Method 2: USB Transfer + File Manager
1. Copy `tv-app-debug.apk` to USB drive
2. Insert USB into TV
3. Use TV file manager to install APK
4. Enable "Install from Unknown Sources" if prompted

### Install via Play Store (Future)
When ready for production:
1. Create Google Play Developer account
2. Prepare store listings
3. Upload AAB (Android App Bundle)
4. Submit for review

## Testing

### Run Tests
```bash
# Unit tests
./gradlew test

# Instrumented tests (requires device)
./gradlew connectedAndroidTest

# Specific module
./gradlew :phone-app:test
```

### Manual Testing Checklist

#### Phone App
- [ ] Permissions granted successfully
- [ ] Discovers TV on network
- [ ] Selects TV from list
- [ ] Selects local video file
- [ ] Enters web video URL
- [ ] Starts casting to TV
- [ ] Shows casting notification
- [ ] Stops casting successfully

#### TV App
- [ ] Launches on TV home screen
- [ ] Shows correct device name/IP
- [ ] Receives cast request from phone
- [ ] Plays video smoothly
- [ ] ExoPlayer controls work
- [ ] Seek/pause/resume work
- [ ] Handles network errors gracefully
- [ ] Returns to home screen after playback

#### Network Testing
- [ ] Works on 2.4GHz WiFi
- [ ] Works on 5GHz WiFi
- [ ] Handles WiFi disconnection
- [ ] Reconnects after interruption
- [ ] Multiple TVs discovered correctly

## Common Build Issues

### Issue: Gradle Sync Failed
**Solution:**
```bash
# Clear Gradle cache
./gradlew clean
rm -rf .gradle/
# In Android Studio: File > Invalidate Caches > Restart
```

### Issue: Dependency Resolution Error
**Solution:**
```bash
# Update Gradle wrapper
./gradlew wrapper --gradle-version=8.2
# Sync again
./gradlew build --refresh-dependencies
```

### Issue: SDK Not Found
**Solution:**
1. Open SDK Manager in Android Studio
2. Install required SDK versions (21, 24, 34)
3. Install required build tools (34.0.0)

### Issue: NDK Required (for TDLib)
**Solution:**
1. Open SDK Manager
2. Go to SDK Tools tab
3. Install NDK (Side by side)
4. Sync project again

### Issue: Out of Memory During Build
**Solution:**
Edit `gradle.properties`:
```properties
org.gradle.jvmargs=-Xmx4096m -Dfile.encoding=UTF-8
```

## Debugging

### Enable Debug Logging

#### Phone App
Add to `MainActivity`:
```kotlin
companion object {
    private const val DEBUG = true
}
```

#### TV App
Check logcat for ExoPlayer events:
```bash
adb logcat | grep ExoPlayer
```

### Network Debugging
```bash
# Monitor network traffic
adb shell tcpdump -i any -w /sdcard/capture.pcap

# View HTTP requests
adb logcat | grep "NanoHTTPD"
```

### Performance Profiling
1. In Android Studio: View > Tool Windows > Profiler
2. Select device and app
3. Monitor CPU, Memory, Network

## Continuous Integration (CI)

### GitHub Actions Example
Create `.github/workflows/build.yml`:
```yaml
name: Build

on: [push, pull_request]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'
          distribution: 'temurin'
      - name: Build with Gradle
        run: ./gradlew build
      - name: Run tests
        run: ./gradlew test
```

## Deployment Checklist

### Pre-Release
- [ ] All tests passing
- [ ] No lint errors
- [ ] ProGuard rules tested
- [ ] Release notes prepared
- [ ] Version number updated
- [ ] Keystore secured

### Play Store Submission
- [ ] Screenshots prepared (phone + TV)
- [ ] Store listing written
- [ ] Privacy policy URL provided
- [ ] AAB signed and uploaded
- [ ] Beta testing completed
- [ ] Production release scheduled

## Version Management

### Update Version
Edit both `phone-app/build.gradle.kts` and `tv-app/build.gradle.kts`:
```kotlin
defaultConfig {
    versionCode = 2  // Increment for each release
    versionName = "1.1.0"  // Semantic versioning
}
```

### Git Tagging
```bash
git tag -a v1.1.0 -m "Release version 1.1.0"
git push origin v1.1.0
```

## Distribution Methods

### 1. GitHub Releases
1. Create release on GitHub
2. Upload APK files
3. Write release notes
4. Publish release

### 2. Direct APK
1. Share APK file directly
2. Users enable "Unknown Sources"
3. Install manually

### 3. F-Droid
For open-source distribution:
1. Submit to F-Droid repository
2. Follow F-Droid guidelines
3. Automated builds by F-Droid

### 4. Amazon Appstore
For Fire TV support:
1. Create Amazon Developer account
2. Submit to Amazon Appstore
3. Test on Fire TV devices

## Monitoring & Analytics

### Crashlytics Setup
```kotlin
// Add to build.gradle.kts
plugins {
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
}

dependencies {
    implementation("com.google.firebase:firebase-crashlytics")
    implementation("com.google.firebase:firebase-analytics")
}
```

### Usage Analytics
```kotlin
// Track casting events
analytics.logEvent("video_cast_started") {
    param("source_type", sourceType)
    param("video_duration", duration)
}
```

## Performance Optimization

### APK Size Reduction
```kotlin
// In build.gradle.kts
android {
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
        }
    }
}
```

### Proguard Rules
Create `proguard-rules.pro`:
```proguard
# Keep ExoPlayer classes
-keep class com.google.android.exoplayer2.** { *; }

# Keep NanoHTTPD
-keep class fi.iki.elonen.** { *; }

# Keep TDLib
-keep class org.drinkless.tdlib.** { *; }
```

## Troubleshooting Installation

### Phone App Won't Install
1. Check minimum Android version (7.0+)
2. Verify sufficient storage space
3. Uninstall previous version
4. Clear Google Play Store cache

### TV App Won't Install
1. Enable "Install from Unknown Sources"
2. Check TV has Android TV OS (not regular Android)
3. Verify TV meets minimum API level (21+)
4. Try sideloading via ADB

### Apps Installed But Can't Connect
1. Verify both on same WiFi network
2. Check router settings (disable AP isolation)
3. Enable multicast on router
4. Check firewall settings
5. Restart both apps

## Support & Resources

- **Bug Reports**: Create GitHub issue
- **Feature Requests**: Open discussion on GitHub
- **Documentation**: Check README.md and wiki
- **Community**: Join Discord/Telegram group
