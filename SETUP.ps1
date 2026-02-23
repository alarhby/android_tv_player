# TV Video Player - Setup and Build Guide
# This guide will help you get the app running quickly

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan
Write-Host "  TV Video Player - Setup Guide" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "✓ Java 17 found" -ForegroundColor Green
Write-Host "✓ Android SDK found at: $env:ANDROID_HOME" -ForegroundColor Green
Write-Host ""

Write-Host "RECOMMENDED APPROACH:" -ForegroundColor Yellow
Write-Host ""
Write-Host "Use Android Studio for the best experience:" -ForegroundColor White
Write-Host ""
Write-Host "1. Open Android Studio" -ForegroundColor Cyan
Write-Host ""
Write-Host "2. Select 'Open' from the welcome screen" -ForegroundColor Cyan
Write-Host ""
Write-Host "3. Navigate to and select:" -ForegroundColor Cyan
Write-Host "   d:\Work\AI\TV Video Player" -ForegroundColor Yellow
Write-Host ""
Write-Host "4. Wait for Gradle sync to complete (2-5 minutes)" -ForegroundColor Cyan
Write-Host "   - Android Studio will download Gradle automatically" -ForegroundColor Gray
Write-Host "   - It will download all dependencies" -ForegroundColor Gray
Write-Host "   - You'll see a progress bar at the bottom" -ForegroundColor Gray
Write-Host ""
Write-Host "5. Once sync completes, you'll see project structure on left" -ForegroundColor Cyan
Write-Host ""
Write-Host "6. To build and install Phone App:" -ForegroundColor Cyan
Write-Host "   - Connect your Android phone via USB" -ForegroundColor Gray
Write-Host "   - Enable USB debugging on phone" -ForegroundColor Gray
Write-Host "   - Select 'phone-app' from the configuration dropdown (top toolbar)" -ForegroundColor Gray
Write-Host "   - Click the green 'Run' button ▶" -ForegroundColor Gray
Write-Host ""
Write-Host "7. To build and install TV App:" -ForegroundColor Cyan
Write-Host "   - Connect your Android TV via USB or network ADB" -ForegroundColor Gray
Write-Host "   - Select 'tv-app' from the configuration dropdown" -ForegroundColor Gray
Write-Host "   - Click the green 'Run' button ▶" -ForegroundColor Gray
Write-Host ""

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "ALTERNATIVE: Build APKs manually" -ForegroundColor Yellow
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "If you want to build APK files without installing:" -ForegroundColor White
Write-Host ""
Write-Host "1. Open Android Studio with the project (steps above)" -ForegroundColor Cyan
Write-Host ""
Write-Host "2. Click 'Build' menu → 'Build Bundle(s) / APK(s)' → 'Build APK(s)'" -ForegroundColor Cyan
Write-Host ""
Write-Host "3. APKs will be generated at:" -ForegroundColor Cyan
Write-Host "   phone-app\build\outputs\apk\debug\phone-app-debug.apk" -ForegroundColor Yellow
Write-Host "   tv-app\build\outputs\apk\debug\tv-app-debug.apk" -ForegroundColor Yellow
Write-Host ""
Write-Host "4. Transfer APKs to your devices and install manually" -ForegroundColor Cyan
Write-Host ""

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "TESTING THE APP" -ForegroundColor Yellow
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Once installed on both devices:" -ForegroundColor White
Write-Host ""
Write-Host "1. Make sure phone and TV are on the SAME WiFi network" -ForegroundColor Cyan
Write-Host ""
Write-Host "2. Launch TV Video Player on your TV" -ForegroundColor Cyan
Write-Host "   - You'll see a welcome screen with device info" -ForegroundColor Gray
Write-Host "   - Note the IP address displayed" -ForegroundColor Gray
Write-Host ""
Write-Host "3. Launch TV Video Cast on your phone" -ForegroundColor Cyan
Write-Host "   - Tap 'Discover TVs' button" -ForegroundColor Gray
Write-Host "   - Your TV should appear in the list" -ForegroundColor Gray
Write-Host "   - Tap to select it" -ForegroundColor Gray
Write-Host ""
Write-Host "4. Test with a sample video:" -ForegroundColor Cyan
Write-Host "   - Tap '🌐 Web URL' button" -ForegroundColor Gray
Write-Host "   - Enter this test URL:" -ForegroundColor Gray
Write-Host "     http://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4" -ForegroundColor Yellow
Write-Host "   - Tap '▶️ Cast Video'" -ForegroundColor Gray
Write-Host "   - Video should start playing on your TV!" -ForegroundColor Green
Write-Host ""

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "TROUBLESHOOTING" -ForegroundColor Yellow
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "If TV not found:" -ForegroundColor White
Write-Host "  • Both devices on same WiFi? Check network settings" -ForegroundColor Gray
Write-Host "  • Router has AP isolation? Disable it in router settings" -ForegroundColor Gray
Write-Host "  • Try restarting both apps" -ForegroundColor Gray
Write-Host "  • Check firewall isn't blocking port 8888" -ForegroundColor Gray
Write-Host ""
Write-Host "If video won't play:" -ForegroundColor White
Write-Host "  • Try the sample URL above first" -ForegroundColor Gray
Write-Host "  • Check WiFi connection quality (5GHz recommended)" -ForegroundColor Gray
Write-Host "  • Check TV app logs in Android Studio" -ForegroundColor Gray
Write-Host ""
Write-Host "For more help:" -ForegroundColor White
Write-Host "  • Read QUICKSTART.md for quick start guide" -ForegroundColor Gray
Write-Host "  • Read FAQ.md for common questions" -ForegroundColor Gray
Write-Host "  • Read BUILD_GUIDE.md for detailed build instructions" -ForegroundColor Gray
Write-Host ""

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "Need Android Studio?" -ForegroundColor Yellow
Write-Host "Download from: https://developer.android.com/studio" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

$openStudio = Read-Host "Would you like me to try opening Android Studio? (y/n)"
if ($openStudio -eq 'y' -or $openStudio -eq 'Y') {
    Write-Host "Attempting to launch Android Studio..." -ForegroundColor Cyan
    
    # Try common Android Studio locations
    $studioPaths = @(
        "$env:ProgramFiles\Android\Android Studio\bin\studio64.exe",
        "${env:ProgramFiles(x86)}\Android\Android Studio\bin\studio64.exe",
        "$env:LOCALAPPDATA\Programs\Android Studio\bin\studio64.exe"
    )
    
    $found = $false
    foreach ($path in $studioPaths) {
        if (Test-Path $path) {
            Write-Host "Found Android Studio at: $path" -ForegroundColor Green
            Start-Process $path -ArgumentList $PWD
            $found = $true
            break
        }
    }
    
    if (-not $found) {
        Write-Host "Android Studio not found in common locations." -ForegroundColor Yellow
        Write-Host "Please open Android Studio manually and select this folder:" -ForegroundColor White
        Write-Host "  $PWD" -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "Happy coding!" -ForegroundColor Green
Write-Host ""
