# Technical Architecture

## System Overview

The TV Video Player is a distributed Android application consisting of two components:
1. **Phone App (Sender)**: Controls and streams video
2. **TV App (Receiver)**: Receives and plays video

Both apps communicate over local WiFi using HTTP/NSD protocols.

## Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                         PHONE APP                                │
├─────────────────────────────────────────────────────────────────┤
│                                                                   │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐          │
│  │   MainActivity│  │SourceSelector│  │PlayerControl │          │
│  │      (UI)     │  │    (UI)      │  │    (UI)      │          │
│  └───────┬───────┘  └──────┬───────┘  └──────┬───────┘          │
│          │                 │                  │                   │
│          v                 v                  v                   │
│  ┌─────────────────────────────────────────────────┐            │
│  │           ViewModel Layer (MVVM)                │            │
│  └────────────────────┬────────────────────────────┘            │
│                       │                                           │
│          ┌────────────┼────────────┐                            │
│          v            v             v                            │
│  ┌──────────┐ ┌──────────┐ ┌──────────────┐                    │
│  │Discovery │ │ Streaming│ │Video Sources │                    │
│  │ Service  │ │  Server  │ │   Handlers   │                    │
│  └────┬─────┘ └────┬─────┘ └──────┬───────┘                    │
│       │            │               │                             │
│       │NSD         │HTTP           │Local/Web/Telegram          │
│       │            │               │                             │
└───────┼────────────┼───────────────┼─────────────────────────────┘
        │            │               │
        │            │               │
     WiFi         WiFi            WiFi/Internet
     (NSD)       (Stream)         (Source)
        │            │               │
        │            │               │
┌───────┼────────────┼───────────────┼─────────────────────────────┐
│       │            │               │                              │
│       v            v               v                              │
│  ┌─────────┐  ┌─────────┐                                       │
│  │Discovery│  │Receiver │                                        │
│  │Broadcast│  │ Service │                                        │
│  └────┬────┘  └────┬────┘                                       │
│       │            │                                              │
│       v            v                                              │
│  ┌────────────────────────────┐                                 │
│  │      MainActivity (TV)     │                                  │
│  └─────────────┬──────────────┘                                 │
│                │                                                  │
│                v                                                  │
│  ┌────────────────────────────┐                                 │
│  │    PlayerActivity (TV)     │                                  │
│  │      (ExoPlayer)           │                                  │
│  └────────────────────────────┘                                 │
│                                                                   │
│                       TV APP                                      │
└─────────────────────────────────────────────────────────────────┘
```

## Component Details

### Phone App Components

#### 1. MainActivity
- **Responsibility**: Main UI coordinator
- **Key Functions**:
  - Permission management
  - TV discovery coordination
  - Video source selection
  - Cast controls

#### 2. TVDiscoveryService
- **Responsibility**: Network discovery of TV devices
- **Technology**: Android NSD (Network Service Discovery)
- **Protocol**: DNS-SD (_videocast._tcp.)
- **Key Functions**:
  - Start/stop discovery
  - Resolve service info
  - Notify on TV found/lost

#### 3. StreamingServer (NanoHTTPD)
- **Responsibility**: HTTP server for video streaming
- **Port**: 8888 (configurable)
- **Endpoints**:
  - `/stream` - Video content stream
  - `/info` - Video metadata
- **Features**:
  - Range request support (seeking)
  - Multiple source adapters
  - Chunked transfer encoding

#### 4. StreamingService
- **Responsibility**: Foreground service managing streaming
- **Key Functions**:
  - Server lifecycle management
  - TV notification
  - Network discovery
  - Notification display

#### 5. Video Source Handlers

##### LocalFileSource
- Reads from MediaStore API
- Supports Android 10+ scoped storage
- File URI to path conversion
- MIME type detection

##### WebVideoSource
- HTTP/HTTPS URL validation
- HEAD request for metadata
- YouTube/Vimeo URL detection
- Content-Type verification

##### TelegramSource
- TDLib integration
- User authentication
- Chat/Channel browsing
- File download management

### TV App Components

#### 1. MainActivity (TV)
- **Responsibility**: TV home screen
- **Key Functions**:
  - Display device info
  - Show connection status
  - Instructions display

#### 2. PlayerActivity
- **Responsibility**: Video playback
- **Player**: ExoPlayer (Media3)
- **Features**:
  - Adaptive streaming
  - Buffer management
  - Playback controls
  - Error handling

#### 3. PhoneDiscoveryService
- **Responsibility**: Broadcast TV availability
- **Technology**: Android NSD registration
- **Key Functions**:
  - Register NSD service
  - Announce device name
  - Handle registration lifecycle

#### 4. ReceiverService
- **Responsibility**: Receive cast commands
- **Technology**: NanoHTTPD server
- **Port**: 8888
- **Endpoints**:
  - `/control/play` - Start playback
  - `/control/pause` - Pause playback
  - `/control/stop` - Stop playback
  - `/status` - Device status

### Shared Library Components

#### 1. Models
- **VideoMetadata**: Video information
- **CastMessage**: Control messages
- **TVDevice**: TV device info
- **PlaybackCommand**: Control commands

#### 2. Protocol
- **StreamProtocol**: Shared constants
  - Service types
  - Port numbers
  - Endpoints
  - Headers

## Communication Protocols

### 1. Device Discovery (NSD)

```
Phone App                       TV App
    |                              |
    |-- Start NSD Discovery ------>|
    |                              |
    |                       Register Service
    |                              |
    |<---- Service Info ----------|
    |                              |
    |-- Resolve Service ---------->|
    |                              |
    |<---- Host:Port -------------|
```

### 2. Video Streaming

```
Phone App                       TV App
    |                              |
    |-- POST /control/play ------->|
    |    (streamUrl, metadata)     |
    |                              |
    |<----- 200 OK ----------------|
    |                              |
    |                              |-- GET /stream
    |<----- Request Stream --------|
    |                              |
    |------ Video Data ----------->|
    |      (chunked)               |
    |                              |
    |                         ExoPlayer plays
```

### 3. Range Requests (Seeking)

```
Phone Server                    TV Player
    |                              |
    |<---- GET /stream ------------|
    |      Range: bytes=1000-2000  |
    |                              |
    |-- 206 Partial Content ------>|
    |   Content-Range: bytes       |
    |   1000-2000/5000             |
    |------ Data [1000:2000] ----->|
```

## Data Flow

### Video Casting Flow

1. **User selects video source** (Local/Web/Telegram)
2. **Source handler prepares video**
   - Local: Get file path from MediaStore
   - Web: Validate URL, get metadata
   - Telegram: Download or get stream URL
3. **User selects TV** from discovered devices
4. **Phone starts StreamingService**
   - Starts HTTP server on port 8888
   - Gets local IP address
5. **Phone notifies TV**
   - POST to `http://TV_IP:8888/control/play`
   - Sends stream URL and metadata
6. **TV receives notification**
   - ReceiverService handles request
   - Launches PlayerActivity
7. **TV starts playback**
   - ExoPlayer requests stream
   - GET to `http://PHONE_IP:8888/stream`
8. **Phone streams video**
   - Reads from source
   - Sends chunks to TV
9. **TV plays video**
   - ExoPlayer buffers and plays
   - Handles playback controls

## Threading Model

### Phone App

```
Main Thread (UI)
    │
    ├─> Coroutine (Discovery)
    │   └─> Network operations (NSD)
    │
    ├─> Service Thread (Streaming)
    │   ├─> HTTP Server (NanoHTTPD)
    │   └─> File I/O
    │
    └─> Coroutine (Sources)
        ├─> MediaStore queries
        ├─> Network requests
        └─> TDLib operations
```

### TV App

```
Main Thread (UI)
    │
    ├─> Service Thread (Receiver)
    │   └─> HTTP Server (NanoHTTPD)
    │
    ├─> ExoPlayer Thread
    │   ├─> Network I/O
    │   ├─> Video decoding
    │   └─> Rendering
    │
    └─> Coroutine (Discovery)
        └─> NSD operations
```

## Network Architecture

### Port Usage
- **8888**: Primary streaming and control port
- **Dynamic**: NSD discovery (multicast)

### Firewall Considerations
- Apps must be on same subnet
- Router must allow multicast (NSD)
- No AP isolation

### Bandwidth Requirements
- **480p**: ~2 Mbps
- **720p**: ~5 Mbps
- **1080p**: ~10 Mbps
- **4K**: ~25 Mbps

Recommended: **5GHz WiFi** for HD content

## Security Model

### Current Implementation
- **Local network only** (no internet exposure)
- **No authentication** (trust local network)
- **No encryption** (HTTP, not HTTPS)

### Production Recommendations
1. **Add authentication**
   - PIN/Password for TV pairing
   - Token-based session management
   
2. **Add encryption**
   - HTTPS/TLS for control channel
   - Consider encrypting stream

3. **Add authorization**
   - Whitelist paired devices
   - Require explicit approval for new devices

## Performance Optimization

### Phone App
1. **Chunked streaming**: 8KB chunks
2. **Buffer management**: 5MB buffer
3. **Connection pooling**: OkHttp client
4. **Coroutine dispatchers**: IO for network, Default for CPU

### TV App
1. **ExoPlayer buffer**: Default adaptive
2. **Hardware acceleration**: Enabled for decoding
3. **Render optimization**: Surface rendering

## Error Handling

### Network Errors
- Connection timeout: 10s
- Read timeout: 30s
- Retry logic: 3 attempts

### Playback Errors
- Codec not supported: Show error message
- Network interruption: Auto-retry
- Invalid stream: Fallback to error screen

## Scalability Considerations

### Current Limitations
- **1:1 streaming**: One phone to one TV
- **Single video**: No queue/playlist
- **No persistence**: State lost on app close

### Future Enhancements
- **Multi-room**: Cast to multiple TVs
- **Playlist**: Queue multiple videos
- **Background streaming**: Continue after app close
- **Cloud sync**: Resume across devices

## Testing Strategy

### Unit Tests
- Source handlers
- Protocol serialization
- Network utilities

### Integration Tests
- NSD discovery
- HTTP server/client
- ExoPlayer integration

### End-to-End Tests
- Full casting flow
- Network interruption handling
- Multiple device scenarios

## Build Configuration

### Debug Build
- Logging enabled
- No obfuscation
- Source maps included

### Release Build
- ProGuard/R8 enabled
- Logging disabled
- Optimized for size/speed

## Dependencies

### Key Libraries
- **ExoPlayer**: Video playback
- **NanoHTTPD**: Lightweight HTTP server
- **OkHttp**: HTTP client
- **TDLib**: Telegram integration
- **Coroutines**: Async operations

### Version Management
- Gradle version catalogs
- Dependabot for updates
- Semantic versioning
