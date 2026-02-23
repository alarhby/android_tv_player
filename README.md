# Android Phone to TV Video Streaming Solution

## Overview
A comprehensive video streaming solution that allows you to cast videos from your Android phone to your Android TV over local WiFi network.

## Features
- ✅ Stream videos from multiple sources:
  - Local files on phone
  - Web URLs (YouTube, streaming sites)
  - Telegram files (groups, channels, chats)
- ✅ Automatic device discovery on same WiFi
- ✅ Smooth playback with adaptive streaming
- ✅ Remote control from phone
- ✅ Support for multiple video formats

## Architecture

### Components
1. **Phone App (Sender)**: Controller and streaming source
2. **TV App (Receiver)**: Player with ExoPlayer
3. **Discovery Service**: NSD-based device discovery
4. **Streaming Server**: HTTP server on phone
5. **Source Handlers**: Web, Local, Telegram adapters

### Technology Stack
- **Language**: Kotlin
- **Player**: ExoPlayer (Android TV)
- **Networking**: NanoHTTPD for streaming server
- **Discovery**: Android NSD (Network Service Discovery)
- **Telegram**: TDLib (Telegram Database Library)
- **Architecture**: MVVM with Coroutines

## How It Works

```
[Phone App]                          [Android TV]
    |                                     |
    |-- 1. Start NSD Broadcast ----------|
    |                                     |
    |<------ 2. TV Discovery Response ----|
    |                                     |
    |-- 3. Start HTTP Server -------------|
    |                                     |
    |-- 4. Send Stream URL -------------->|
    |                                     |
    |                                     |-- 5. Request Stream
    |<-------- HTTP GET Request ----------|
    |                                     |
    |-------- Video Chunks -------------->|
    |                                     |-- 6. Play with ExoPlayer
    |                                     |
    |<------ Control Commands (pause) ----|
```

## Project Structure
```
TV Video Player/
├── phone-app/              # Android phone sender app
│   ├── src/main/
│   │   ├── java/com/videocast/phone/
│   │   │   ├── MainActivity.kt
│   │   │   ├── discovery/
│   │   │   │   └── TVDiscoveryService.kt
│   │   │   ├── server/
│   │   │   │   └── StreamingServer.kt
│   │   │   ├── sources/
│   │   │   │   ├── LocalFileSource.kt
│   │   │   │   ├── WebVideoSource.kt
│   │   │   │   └── TelegramSource.kt
│   │   │   └── ui/
│   │   │       ├── SourceSelectorFragment.kt
│   │   │       └── PlayerControlFragment.kt
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
│
├── tv-app/                 # Android TV receiver app
│   ├── src/main/
│   │   ├── java/com/videocast/tv/
│   │   │   ├── MainActivity.kt
│   │   │   ├── player/
│   │   │   │   └── VideoPlayerManager.kt
│   │   │   ├── discovery/
│   │   │   │   └── PhoneDiscoveryService.kt
│   │   │   └── receiver/
│   │   │       └── CommandReceiver.kt
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
│
├── shared/                 # Shared library
│   ├── src/main/
│   │   └── java/com/videocast/shared/
│   │       ├── models/
│   │       │   ├── CastMessage.kt
│   │       │   └── VideoMetadata.kt
│   │       └── protocol/
│   │           └── StreamProtocol.kt
│   └── build.gradle.kts
│
├── build.gradle.kts        # Root build file
├── settings.gradle.kts     # Project settings
└── gradle.properties       # Gradle properties
```

## Setup Instructions

### Prerequisites
- Android Studio Hedgehog or later
- Android SDK 24+ (Phone)  
- Android SDK 21+ (TV)
- Two devices on same WiFi network

### Build & Install

#### Option 1: Build on GitHub (Recommended - No Android Studio needed!)
The project includes GitHub Actions workflow that builds APKs automatically:

1. Push code to GitHub
2. Go to **Actions** tab in your repository
3. Wait for build to complete (3-8 minutes)
4. Download APKs from **Artifacts** section
5. Install APKs on your devices

**See [GITHUB_BUILD.md](GITHUB_BUILD.md) for detailed instructions.**

#### Option 2: Build Locally with Android Studio
```bash
# Build all modules
./gradlew build

# Install on phone
./gradlew :phone-app:installDebug

# Install on TV
./gradlew :tv-app:installDebug
```

**See [BUILD_AND_RUN.md](BUILD_AND_RUN.md) for detailed local build instructions.**

## Usage

### 1. Setup TV App
- Install and launch the TV app
- TV will start broadcasting its availability on the network
- Note the TV name displayed on screen

### 2. Setup Phone App
- Install and launch the phone app
- App will automatically discover available TVs
- Select your TV from the list

### 3. Cast Video
- Choose video source (Local/Web/Telegram)
- Select video file or enter URL
- Tap "Cast to TV"
- Control playback from phone

## Video Source Configuration

### Local Files
- Grant storage permission
- Browse and select video files
- Supported formats: MP4, MKV, AVI, WebM

### Web URLs
- Paste video URL
- Supports: Direct links, YouTube, Vimeo, etc.
- Auto-detection of video format

### Telegram Files
- Login with your Telegram account
- Browse chats, groups, channels
- Select video/file to stream
- Uses TDLib for authentication

## Advanced Features

### Adaptive Streaming
- Automatically adjusts quality based on network
- Buffer optimization for smooth playback

### Remote Control
- Play/Pause
- Seek forward/backward
- Volume control
- Video information display

## Security Considerations
- Streaming only works on local network
- No external internet exposure
- Telegram credentials stored securely (encrypted)
- Optional PIN protection for TV pairing

## Troubleshooting

### TV Not Found
- Ensure both devices on same WiFi
- Check WiFi is not configured for AP isolation
- Restart both apps
- Check firewall settings

### Buffering Issues
- Move devices closer to WiFi router
- Reduce video quality
- Close other network-heavy apps

### Telegram Login Issues
- Verify phone number
- Check Telegram API credentials
- Ensure internet connection available

## Performance Tips
- Use 5GHz WiFi for better bandwidth
- Keep phone plugged in during streaming
- Clear app cache periodically
- Use hardware acceleration

## Future Enhancements
- [ ] Multi-room streaming
- [ ] Playlist support
- [ ] Subtitle support
- [ ] Screen mirroring mode
- [ ] Cloud storage integration (Google Drive, Dropbox)
- [ ] Chromecast protocol compatibility

## License
MIT License

## Contributing
Pull requests welcome! Please follow Kotlin coding conventions.
