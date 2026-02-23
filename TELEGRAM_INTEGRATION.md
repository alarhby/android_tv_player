# Telegram Integration Guide

## Overview
The TV Video Player supports streaming videos from Telegram chats, groups, and channels. This guide explains how to set up and use Telegram integration.

## Prerequisites

### 1. Get Telegram API Credentials
You need to obtain API credentials from Telegram:

1. Visit https://my.telegram.org
2. Log in with your phone number
3. Go to "API development tools"
4. Create a new application
5. Note down your `api_id` and `api_hash`

### 2. Add TDLib Dependency
The app uses TDLib (Telegram Database Library) for Telegram integration. The dependency is already included in the build file.

## Configuration

### Step 1: Create Configuration File
Create a file `telegram_config.properties` in the app directory:

```properties
telegram.api_id=YOUR_API_ID
telegram.api_hash=YOUR_API_HASH
```

**Important:** This file is gitignored for security. Never commit API credentials to version control.

### Step 2: Initialize TDLib in Your App

```kotlin
val telegramSource = TelegramSource(context)
telegramSource.initialize(
    apiId = YOUR_API_ID,
    apiHash = "YOUR_API_HASH"
)
```

## Authentication Flow

### 1. Request Phone Number
```kotlin
val authState = telegramSource.authenticate(phoneNumber = "+1234567890")
```

### 2. Enter Verification Code
After requesting authentication, Telegram will send a verification code to your account:

```kotlin
val authState = telegramSource.authenticate(
    phoneNumber = "+1234567890",
    code = "12345"
)
```

### 3. Handle 2FA (if enabled)
If you have two-factor authentication enabled:

```kotlin
// Additional password verification would be needed
// This is handled automatically by TDLib
```

## Usage

### Browse Chats
```kotlin
val chats = telegramSource.getChats()
chats.forEach { chat ->
    println("${chat.title} (${chat.type})")
}
```

### Get Videos from a Chat
```kotlin
val chatId = 123456789L
val videos = telegramSource.getVideosFromChat(chatId)
videos.forEach { video ->
    println("${video.title} - ${video.size} bytes")
}
```

### Stream Video
```kotlin
// Option 1: Download first (recommended for large files)
val localPath = telegramSource.downloadVideo(fileId) { progress ->
    println("Download progress: $progress%")
}

// Option 2: Direct stream (if supported)
val streamUrl = telegramSource.getStreamUrl(fileId)
```

## Implementation Details

### TDLib Setup
The full implementation requires:

1. **Native Libraries**: TDLib requires native (.so) libraries for Android
2. **Database**: TDLib maintains a local database for caching
3. **Asynchronous API**: All operations are asynchronous

### File Structure
```
app/
├── libs/
│   ├── armeabi-v7a/libtdjni.so
│   ├── arm64-v8a/libtdjni.so
│   ├── x86/libtdjni.so
│   └── x86_64/libtdjni.so
└── src/main/java/.../sources/
    └── TelegramSource.kt
```

### Key Classes

#### TelegramSource
Main class for Telegram integration:
- `initialize()`: Set up TDLib client
- `authenticate()`: User authentication
- `getChats()`: List available chats
- `getVideosFromChat()`: Get videos from specific chat
- `downloadVideo()`: Download video file
- `getStreamUrl()`: Get stream URL (if available)

## Security Considerations

### API Credentials
- **Never** hardcode API credentials
- Store in `telegram_config.properties` (gitignored)
- Consider using Android Keystore for production

### User Data
- TDLib stores chat data locally
- Ensure proper data encryption
- Implement logout functionality to clear data

### Permissions
Required Android permissions:
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
```

## Advanced Features

### File Caching
TDLib automatically caches downloaded files:
```kotlin
// Check if file is already downloaded
val file = tdlib.getFile(fileId)
if (file.local.isDownloadingCompleted) {
    // Use local path
    val path = file.local.path
}
```

### Progress Monitoring
Monitor download progress:
```kotlin
telegramSource.downloadVideo(fileId) { progress ->
    updateUI(progress)
}
```

### Message Filtering
Filter only video messages:
```kotlin
val messages = getMessagesFromChat(chatId)
val videoMessages = messages.filter { 
    it.content is MessageVideo 
}
```

## Troubleshooting

### Common Issues

#### 1. Authentication Failed
- Verify API credentials are correct
- Check phone number format (include country code)
- Ensure internet connection is stable

#### 2. TDLib Not Found
- Verify native libraries are in correct directories
- Check gradle sync completed successfully
- Rebuild project

#### 3. Video Download Fails
- Check storage permissions
- Verify sufficient storage space
- Check network connectivity

#### 4. Stream Not Working
- Not all videos support direct streaming
- Try downloading first, then streaming from local file
- Check video file size and format

## Example Implementation

Complete example of Telegram video browsing:

```kotlin
class TelegramBrowserActivity : AppCompatActivity() {
    private val telegramSource by lazy { TelegramSource(this) }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize
        telegramSource.initialize(API_ID, API_HASH)
        
        // Authenticate
        lifecycleScope.launch {
            when (telegramSource.authenticate(phoneNumber)) {
                is AuthenticationState.WaitingForCode -> {
                    // Show code input dialog
                    showCodeInputDialog()
                }
                is AuthenticationState.Authenticated -> {
                    // Load chats
                    loadChats()
                }
                else -> {
                    // Handle error
                }
            }
        }
    }
    
    private suspend fun loadChats() {
        val chats = telegramSource.getChats()
        // Display chats in RecyclerView
    }
    
    private suspend fun loadVideos(chatId: Long) {
        val videos = telegramSource.getVideosFromChat(chatId)
        // Display videos in RecyclerView
    }
}
```

## Alternatives

If TDLib integration is too complex, consider these alternatives:

### 1. Telegram Bot API
- Simpler to use
- Limited to bot functionality
- Good for accessing public channels

### 2. MTProto Direct
- More control over API
- Requires more implementation work
- Better for advanced features

### 3. Share Intent
- Simplest approach
- Use Android's share functionality
- Limited to shared files only

## Resources

- [TDLib Documentation](https://core.telegram.org/tdlib)
- [Telegram API Documentation](https://core.telegram.org/api)
- [Android TDLib Example](https://github.com/tdlib/td/tree/master/example/android)
- [Telegram Bot API](https://core.telegram.org/bots/api)

## Support

For Telegram-specific issues:
- Check TDLib GitHub issues
- Visit Telegram Developer Forum
- Review TDLib Android examples
