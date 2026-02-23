# Quick Build & Run Reference

## Your System Status
✓ Java 17 - Installed  
✓ Android SDK - Found at `C:\Users\alarh\AppData\Local\Android\Sdk`  
⚠ ADB - Not in PATH (will be available in Android Studio)

---

## BUILD THE APP - Choose One Method:

### Method 1: Android Studio (EASIEST - Recommended)

**Step-by-Step:**

1. **Open Android Studio**
   - Launch Android Studio on your computer

2. **Open Project**
   - Click "Open" on the welcome screen
   - Navigate to: `d:\Work\AI\TV Video Player`
   - Click OK

3. **Wait for Gradle Sync**
   - Progress bar will show at the bottom
   - First time: 2-5 minutes (downloads Gradle & dependencies)
   - Let it complete - you'll see "Sync successful"

4. **Build Phone App**
   - Connect your Android phone via USB
   - Enable "USB Debugging" on phone (Settings → Developer Options)
   - In Android Studio toolbar, select `phone-app` from dropdown
   - Click green ▶ "Run" button
   - App installs and launches on phone!

5. **Build TV App**
   - Connect Android TV via USB or enable network ADB
   - In Android Studio toolbar, select `tv-app` from dropdown
   - Click green ▶ "Run" button
   - App installs and launches on TV!

**Done!** Both apps are now installed.

---

### Method 2: Build APK Files Only

If you just want APK files to share/install manually:

1. Open project in Android Studio (steps above)
2. Menu: `Build` → `Build Bundle(s) / APK(s)` → `Build APK(s)`
3. Wait for build to complete
4. APKs created at:
   - Phone: `phone-app\build\outputs\apk\debug\phone-app-debug.apk`
   - TV: `tv-app\build\outputs\apk\debug\tv-app-debug.apk`

---

## TEST THE APP

### Prerequisites
- Both devices on **SAME WiFi network** (very important!)
- Apps installed on both phone and TV

### Testing Steps

**1. Launch TV App First**
```
On Android TV:
→ Open "TV Video Player" app
→ You'll see a black screen with:
  - Device name
  - IP address (e.g., 192.168.1.100)
  - "Waiting for connection..." message
→ Leave this app running
```

**2. Launch Phone App**
```
On Android Phone:
→ Open "TV Video Cast" app
→ Grant permissions when asked
→ Tap "Discover TVs" button
→ Wait 3-5 seconds
→ Your TV should appear in the list
→ Tap your TV name to select it
```

**3. Cast a Test Video**
```
On Phone:
→ Tap "🌐 Web URL" button
→ In the dialog, paste this URL:
  http://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4
→ Tap OK
→ Tap "▶️ Cast Video" button

On TV:
→ Video should start playing automatically!
→ Use TV remote to pause/play/seek
```

**Success!** You're now streaming phone to TV! 🎉

---

## TROUBLESHOOTING

### "Can't find TV"
- ✓ Both devices on same WiFi?
- ✓ TV app is running?
- ✓ Try tapping "Discover TVs" again
- ✓ Restart both apps
- ✓ Check router doesn't have "AP Isolation" enabled

### "Video won't play"
- ✓ Try the sample URL above first
- ✓ Check WiFi signal strength
- ✓ Use 5GHz WiFi if available
- ✓ Check if video format is supported (MP4 works best)

### "Build failed in Android Studio"
- ✓ Check internet connection (needs to download dependencies)
- ✓ Try: File → Invalidate Caches → Restart
- ✓ Try: Build → Clean Project, then Build → Rebuild Project

---

## NEXT STEPS

### Try Other Features
- **Local Files**: Tap "📁 Local File" to cast videos from phone storage
- **Telegram**: See `TELEGRAM_INTEGRATION.md` for setup

### Learn More
- `QUICKSTART.md` - 5-minute walkthrough
- `README.md` - Complete feature list
- `FAQ.md` - Common questions answered
- `ARCHITECTURE.md` - How it works technically

### Customize
- Change app name in `strings.xml`
- Modify UI colors
- Add your own video sources
- See `CONTRIBUTING.md` for guidelines

---

## QUICK COMMANDS

```powershell
# Navigate to project
cd "d:\Work\AI\TV Video Player"

# View all documentation
Get-ChildItem *.md

# Open in Android Studio (if in PATH)
studio .

# Read quick start
type QUICKSTART.md
```

---

## SAMPLE VIDEO URLs FOR TESTING

**SD (Good for slow WiFi)**
```
http://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4
```

**HD (Recommended)**
```
http://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4
```

**Full HD (Fast WiFi needed)**
```
http://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4
```

---

## GET HELP

- Check `FAQ.md` first
- Read error messages in Android Studio's Logcat
- GitHub Issues for bugs
- All docs in project folder

---

**You're all set! Happy streaming!** 📱📺

Remember: The key is having both devices on the **same WiFi network**!
