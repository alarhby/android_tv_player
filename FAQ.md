# Frequently Asked Questions (FAQ)

## General Questions

### What is TV Video Player?
TV Video Player is an Android application that allows you to cast videos from your Android phone to your Android TV over your local WiFi network. It supports videos from local storage, web URLs, and Telegram.

### Is it free?
Yes, TV Video Player is open-source and completely free to use. No ads, no subscriptions.

### What devices are supported?
- **Phone**: Android 7.0 (Nougat) or later
- **TV**: Android 5.0 (Lollipop) or later with Android TV OS
- **Supported TV brands**: Any Android TV (Sony, TCL, Hisense, Xiaomi, etc.)

### Do I need internet?
You need internet only for:
- Web video URLs
- Telegram videos
Local videos work completely offline once both devices are on the same WiFi.

## Setup & Installation

### How do I install the apps?
1. Download APK files from GitHub releases
2. Install phone app on your Android phone
3. Install TV app on your Android TV
4. Grant required permissions

See [BUILD_GUIDE.md](BUILD_GUIDE.md) for detailed instructions.

### Why can't I find the app on Google Play?
The app is currently in development. It may be submitted to Play Store in the future. For now, install via APK sideloading.

### Do I need to root my device?
No, rooting is not required for either phone or TV.

### What permissions does the app need?

**Phone App:**
- Storage: To access local video files
- Network: To stream videos and discover TV
- Notifications: For casting status

**TV App:**
- Network: To receive streams and broadcast availability

## Connectivity

### My phone can't find the TV. What should I do?
1. Ensure both devices are on the **same WiFi network**
2. Check that your router doesn't have **AP isolation** enabled
3. Restart both apps
4. Restart WiFi on both devices
5. Check firewall settings on your router

### Can I use this over mobile data?
No, both devices must be on the same local WiFi network. Mobile data won't work.

### Does it work with 2.4GHz WiFi?
Yes, but 5GHz WiFi is recommended for better streaming quality, especially for HD videos.

### Can I cast over Bluetooth?
No, the app uses WiFi for streaming. Bluetooth doesn't have sufficient bandwidth for video.

### What about routers with guest networks?
Guest networks typically have AP isolation enabled, which prevents device-to-device communication. Use your main WiFi network instead.

## Video Sources

### What video formats are supported?
- MP4 (H.264, H.265)
- MKV (Matroska)
- AVI
- WebM
- MOV
- Most common video formats supported by ExoPlayer

### Can I stream videos from YouTube?
Direct YouTube URLs may work for some videos, but YouTube often blocks direct streaming. Consider using YouTube's official app for better compatibility.

### How do I add Telegram videos?
1. Set up Telegram integration (see [TELEGRAM_INTEGRATION.md](TELEGRAM_INTEGRATION.md))
2. Authenticate with your Telegram account
3. Browse chats/groups/channels
4. Select video to stream

### Can I use videos from cloud storage (Google Drive, Dropbox)?
Currently, direct cloud storage integration is not supported. You can:
1. Download video to phone first
2. Use the direct download link (if available)

### What's the maximum video size?
There's no hard limit, but consider:
- Available phone storage (for local files)
- WiFi bandwidth (for smooth streaming)
- Recommended: Under 10GB for best performance

## Streaming & Playback

### Video keeps buffering. How can I fix this?
1. Use 5GHz WiFi instead of 2.4GHz
2. Move closer to WiFi router
3. Close other apps using network
4. Reduce video quality/resolution
5. Check router bandwidth

### Can I control playback from my phone?
Yes, the phone app provides basic controls:
- Play/Pause
- Stop casting
More advanced controls coming in future updates.

### Can I seek/skip in the video?
Yes, use the TV remote to control ExoPlayer:
- D-pad for navigation
- OK/Enter to play/pause
- Fast forward/rewind buttons

### Does it support subtitles?
Subtitle support depends on the video file:
- Embedded subtitles in MKV: Supported by ExoPlayer
- External SRT files: Not currently supported
- Web video subtitles: Depends on the source

### Can I adjust video quality?
Currently, video streams at original quality. Adaptive bitrate streaming is planned for future releases.

### Can I cast to multiple TVs simultaneously?
Not in the current version. One phone can cast to one TV at a time.

## Telegram Integration

### Do I need a Telegram account?
Yes, you need an active Telegram account to access Telegram videos.

### How do I get Telegram API credentials?
See detailed instructions in [TELEGRAM_INTEGRATION.md](TELEGRAM_INTEGRATION.md#prerequisites).

### Is my Telegram data safe?
Yes:
- Credentials stored locally on your device
- TDLib uses official Telegram protocol
- No data sent to third parties

### Can I access private chats/groups?
Yes, you can access any chat/group you're a member of.

### Why is Telegram integration not working?
Common issues:
1. Missing API credentials
2. Wrong phone number format
3. 2FA not handled correctly
4. TDLib native libraries not installed

See troubleshooting section in [TELEGRAM_INTEGRATION.md](TELEGRAM_INTEGRATION.md#troubleshooting).

## Performance

### What WiFi speed do I need?
Recommended minimum:
- 480p: 2 Mbps
- 720p (HD): 5 Mbps  
- 1080p (Full HD): 10 Mbps
- 4K: 25 Mbps

### Does it drain phone battery quickly?
The app uses a foreground service for streaming, which does consume battery. Keep your phone plugged in for longer streaming sessions.

### How much phone storage is needed?
- App itself: ~10-20 MB
- Local videos: Depends on your video library
- Telegram cache: Can grow with usage

## Privacy & Security

### Is my data collected?
No analytics or tracking in the current version. The app is open-source, so you can verify the code.

### Are videos encrypted during streaming?
Currently, videos are streamed over HTTP (not HTTPS). They're only accessible on your local network, not the internet.

### Can someone else on my WiFi intercept the stream?
Technically yes, if they're on the same WiFi network. For sensitive content, consider:
1. Using a private/secured WiFi network
2. Enabling WPA3 encryption on router
Future versions may add end-to-end encryption.

### Do I need to create an account?
No account required. The app works completely locally.

## Troubleshooting

### App crashes on startup
1. Check Android version compatibility
2. Clear app cache and data
3. Reinstall the app
4. Check logcat for error messages

### "Permission denied" errors
1. Go to Settings > Apps > TV Video Player
2. Grant all requested permissions
3. Restart the app

### Video won't play on TV
1. Check video format compatibility
2. Try a different video
3. Check network connection
4. Verify stream URL is accessible
5. Check TV app logs

### Phone gets hot during streaming
This is normal for extended streaming. To minimize:
1. Keep phone in cool area
2. Remove phone case for better cooling
3. Reduce screen brightness
4. Close background apps

### Audio plays but no video
1. Video codec may not be supported by TV
2. Try different video format
3. Check ExoPlayer codec support on your TV

## Advanced Usage

### Can I modify the source code?
Yes! The project is open-source. Fork it and make your own modifications. Contributions welcome!

### Can I change the streaming port?
Yes, modify `StreamProtocol.DEFAULT_PORT` in the shared library. Rebuild both apps.

### Can I add custom video sources?
Yes, implement the video source interface and create a new handler. See `LocalFileSource.kt` as example.

### Does it support Chromecast?
No, this app doesn't use Chromecast protocol. It's a custom implementation using HTTP streaming.

### Can I use it with a VPN?
VPN may interfere with local network discovery. Recommended to disable VPN or configure split tunneling.

## Feature Requests

### Will feature X be added?
Check the GitHub issues and roadmap. Popular requested features:
- [ ] Playlist support
- [ ] Subtitle support
- [ ] Cloud storage integration
- [ ] Screen mirroring
- [ ] Multi-room casting

### How can I request a feature?
1. Check if already requested on GitHub
2. Open a new issue with detailed description
3. Consider contributing the feature yourself!

### When will the next version be released?
No fixed schedule. Follow GitHub for updates and releases.

## Development

### How can I contribute?
1. Fork the repository
2. Make your changes
3. Test thoroughly
4. Submit a pull request

See [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

### I found a bug. How do I report it?
1. Check if already reported on GitHub Issues
2. Create new issue with:
   - Device information
   - Android version
   - Steps to reproduce
   - Expected vs actual behavior
   - Logs if available

### Can I translate the app?
Yes! Translation contributions are welcome. See localization section in CONTRIBUTING.md.

## Comparison

### How is this different from Chromecast?
- **Chromecast**: Uses Google's proprietary protocol, requires internet
- **TV Video Player**: Open-source, works completely locally, no internet needed (except for web videos)

### How is this different from DLNA?
- **DLNA**: Standardized protocol, broad compatibility, limited features
- **TV Video Player**: Custom implementation, more control, modern Android UI

### Why not just use a USB drive?
TV Video Player offers:
- No physical connection needed
- Remote control from phone
- Access to web and Telegram videos
- Real-time streaming (no waiting for file transfer)

## Support

### Where can I get help?
1. Check this FAQ
2. Read documentation (README, guides)
3. Search GitHub Issues
4. Create new issue on GitHub
5. Join community Discord/Telegram (if available)

### Is there commercial support?
Currently, no commercial support is available. This is a community-driven project.

### Can I donate to the project?
If donations are set up, info will be in README.md. Otherwise, the best support is:
- Star the repository
- Report bugs
- Contribute code
- Spread the word

## Legal

### What license is the project under?
MIT License - see LICENSE file for details.

### Can I use this in a commercial product?
Yes, under MIT license terms. Attribution required.

### Are there any patents involved?
No known patent issues. Standard video streaming technologies used.

### Trademark concerns?
"TV Video Player" is a descriptive name. No trademark claims.
