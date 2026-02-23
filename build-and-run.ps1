# TV Video Player - Build and Run Script
# This script helps you build and optionally install the apps

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "   TV Video Player - Build & Run Script" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

# Check if Android SDK is available
$androidHome = $env:ANDROID_HOME
if (-not $androidHome) {
    $androidHome = $env:ANDROID_SDK_ROOT
}

if (-not $androidHome) {
    Write-Host "WARNING: ANDROID_HOME or ANDROID_SDK_ROOT not set!" -ForegroundColor Yellow
    Write-Host "This is OK if you're using Android Studio." -ForegroundColor Yellow
    Write-Host "For command-line builds, set ANDROID_HOME to your SDK path." -ForegroundColor Yellow
    Write-Host ""
}

# Menu
Write-Host "What would you like to do?" -ForegroundColor Green
Write-Host ""
Write-Host "1. Build Phone App (Debug)" -ForegroundColor White
Write-Host "2. Build TV App (Debug)" -ForegroundColor White
Write-Host "3. Build Both Apps" -ForegroundColor White
Write-Host "4. Install Phone App (requires connected device)" -ForegroundColor White
Write-Host "5. Install TV App (requires connected TV)" -ForegroundColor White
Write-Host "6. Build and Install Both" -ForegroundColor White
Write-Host "7. Clean Build" -ForegroundColor White
Write-Host "8. Open in Android Studio (recommended for first time)" -ForegroundColor White
Write-Host "9. Check Prerequisites" -ForegroundColor White
Write-Host "0. Exit" -ForegroundColor White
Write-Host ""

$choice = Read-Host "Enter your choice (0-9)"

switch ($choice) {
    "1" {
        Write-Host "`nBuilding Phone App..." -ForegroundColor Cyan
        .\gradlew.bat :phone-app:assembleDebug
        Write-Host "`nAPK location: phone-app\build\outputs\apk\debug\phone-app-debug.apk" -ForegroundColor Green
    }
    "2" {
        Write-Host "`nBuilding TV App..." -ForegroundColor Cyan
        .\gradlew.bat :tv-app:assembleDebug
        Write-Host "`nAPK location: tv-app\build\outputs\apk\debug\tv-app-debug.apk" -ForegroundColor Green
    }
    "3" {
        Write-Host "`nBuilding Both Apps..." -ForegroundColor Cyan
        .\gradlew.bat assembleDebug
        Write-Host "`nPhone APK: phone-app\build\outputs\apk\debug\phone-app-debug.apk" -ForegroundColor Green
        Write-Host "TV APK: tv-app\build\outputs\apk\debug\tv-app-debug.apk" -ForegroundColor Green
    }
    "4" {
        Write-Host "`nBuilding and Installing Phone App..." -ForegroundColor Cyan
        .\gradlew.bat :phone-app:installDebug
    }
    "5" {
        Write-Host "`nBuilding and Installing TV App..." -ForegroundColor Cyan
        .\gradlew.bat :tv-app:installDebug
    }
    "6" {
        Write-Host "`nBuilding and Installing Both Apps..." -ForegroundColor Cyan
        Write-Host "Make sure both phone and TV are connected!" -ForegroundColor Yellow
        .\gradlew.bat installDebug
    }
    "7" {
        Write-Host "`nCleaning build..." -ForegroundColor Cyan
        .\gradlew.bat clean
        Write-Host "`nClean completed!" -ForegroundColor Green
    }
    "8" {
        Write-Host "`nOpening in Android Studio..." -ForegroundColor Cyan
        Write-Host ""
        Write-Host "Please:" -ForegroundColor Yellow
        Write-Host "1. Open Android Studio" -ForegroundColor White
        Write-Host "2. Select 'Open' and choose this folder:" -ForegroundColor White
        Write-Host "   $PWD" -ForegroundColor Cyan
        Write-Host "3. Wait for Gradle sync to complete" -ForegroundColor White
        Write-Host "4. Click 'Run' to build and install" -ForegroundColor White
        Write-Host ""
        Start-Sleep -Seconds 2
    }
    "9" {
        Write-Host "`nChecking Prerequisites..." -ForegroundColor Cyan
        Write-Host ""
        
        # Check Java
        Write-Host "Checking Java..." -ForegroundColor Yellow
        try {
            $javaVersion = java -version 2>&1 | Select-String "version"
            Write-Host "✓ Java found: $javaVersion" -ForegroundColor Green
        } catch {
            Write-Host "✗ Java not found! Install JDK 17" -ForegroundColor Red
        }
        
        # Check Android SDK
        Write-Host "`nChecking Android SDK..." -ForegroundColor Yellow
        if ($androidHome) {
            Write-Host "✓ ANDROID_HOME: $androidHome" -ForegroundColor Green
        } else {
            Write-Host "✗ ANDROID_HOME not set" -ForegroundColor Red
            Write-Host "  This is OK if using Android Studio" -ForegroundColor Yellow
        }
        
        # Check ADB
        Write-Host "`nChecking ADB..." -ForegroundColor Yellow
        try {
            $adbVersion = adb version 2>&1 | Select-String "Android Debug Bridge"
            Write-Host "✓ ADB found: $adbVersion" -ForegroundColor Green
            
            Write-Host "`nConnected Devices:" -ForegroundColor Yellow
            adb devices
        } catch {
            Write-Host "✗ ADB not found" -ForegroundColor Red
            Write-Host "  Add Android SDK platform-tools to PATH" -ForegroundColor Yellow
        }
        
        Write-Host ""
        Write-Host "Next Steps:" -ForegroundColor Cyan
        Write-Host "- If using Android Studio: Choose option 8" -ForegroundColor White
        Write-Host "- If all prerequisites met: Choose option 3 to build" -ForegroundColor White
    }
    "0" {
        Write-Host "`nExiting..." -ForegroundColor Cyan
        exit
    }
    default {
        Write-Host "`nInvalid choice!" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "For more help, see:" -ForegroundColor White
Write-Host "  - QUICKSTART.md for 5-minute guide" -ForegroundColor Cyan
Write-Host "  - BUILD_GUIDE.md for detailed instructions" -ForegroundColor Cyan
Write-Host "  - NEXT_STEPS.md for what to do next" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
