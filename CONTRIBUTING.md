# Contributing to TV Video Player

Thank you for your interest in contributing! This document provides guidelines for contributing to the project.

## Getting Started

### Fork and Clone
```bash
# Fork the repository on GitHub
# Clone your fork
git clone https://github.com/YOUR_USERNAME/tv-video-player.git
cd tv-video-player

# Add upstream remote
git remote add upstream https://github.com/ORIGINAL_OWNER/tv-video-player.git
```

### Development Setup
1. Install Android Studio
2. Open project in Android Studio
3. Sync Gradle dependencies
4. Run tests to verify setup

## Development Workflow

### 1. Create a Branch
```bash
git checkout -b feature/your-feature-name
# or
git checkout -b fix/bug-description
```

### 2. Make Changes
- Write clean, readable code
- Follow Kotlin coding conventions
- Add comments for complex logic
- Update documentation as needed

### 3. Test Your Changes
```bash
# Run unit tests
./gradlew test

# Run on device/emulator
./gradlew :phone-app:installDebug
./gradlew :tv-app:installDebug
```

### 4. Commit Changes
```bash
git add .
git commit -m "feat: Add feature description"
# or
git commit -m "fix: Fix bug description"
```

Follow conventional commits:
- `feat:` New feature
- `fix:` Bug fix
- `docs:` Documentation changes
- `style:` Code style changes (formatting)
- `refactor:` Code refactoring
- `test:` Adding/updating tests
- `chore:` Build/tool changes

### 5. Push and Create PR
```bash
git push origin feature/your-feature-name
```

Then create a Pull Request on GitHub.

## Code Style

### Kotlin Guidelines
Follow [Official Kotlin Style Guide](https://kotlinlang.org/docs/coding-conventions.html)

```kotlin
// Good
class VideoPlayer(
    private val context: Context,
    private val videoUrl: String
) {
    fun play() {
        // Implementation
    }
}

// Use meaningful names
fun getVideoMetadata(): VideoMetadata { }

// Prefer expressions
fun isVideoFile(path: String) = path.endsWith(".mp4")
```

### Android Best Practices
- Use ViewModel for UI logic
- LiveData/StateFlow for reactive UI
- Coroutines for async operations
- Repository pattern for data sources

### Code Organization
```
package/
├── ui/          # Activities, Fragments, Adapters
├── viewmodel/   # ViewModels
├── repository/  # Data repositories
├── network/     # Network related
├── utils/       # Utility classes
└── models/      # Data models
```

## Testing

### Unit Tests
```kotlin
class VideoMetadataTest {
    @Test
    fun `test video metadata creation`() {
        val metadata = VideoMetadata(
            id = "123",
            title = "Test Video",
            sourceType = VideoSourceType.LOCAL_FILE
        )
        
        assertEquals("123", metadata.id)
        assertEquals("Test Video", metadata.title)
    }
}
```

### Integration Tests
```kotlin
@Test
fun testStreamingServer() {
    val server = StreamingServer(context, videoUrl, metadata)
    server.start()
    
    // Make HTTP request
    // Verify response
    
    server.stop()
}
```

## Documentation

### Code Comments
```kotlin
/**
 * Discovers Android TV devices on the local network using NSD.
 * 
 * @param context Application context
 * @return List of discovered TV devices
 */
fun discoverTVs(context: Context): List<TVDevice> {
    // Implementation
}
```

### README Updates
- Update README.md for new features
- Add screenshots if UI changed
- Update setup instructions if needed

### Documentation Files
- Update relevant .md files (FAQ, BUILD_GUIDE, etc.)
- Add new documentation if introducing complex features

## Pull Request Guidelines

### Before Submitting
- [ ] Code compiles without errors
- [ ] All tests pass
- [ ] New tests added for new features
- [ ] Documentation updated
- [ ] No lint warnings
- [ ] Code formatted properly

### PR Description
Include:
1. **What**: Description of changes
2. **Why**: Reason for changes
3. **How**: Implementation approach
4. **Testing**: How you tested the changes
5. **Screenshots**: If UI changes

Example:
```markdown
## What
Added playlist support for queuing multiple videos

## Why
Users requested ability to queue videos (#123)

## How
- Added PlaylistManager class
- Updated UI to show queue
- Modified streaming to auto-play next

## Testing
- Tested with 10+ video queue
- Verified playback transitions
- Tested on Android 7-14

## Screenshots
[Screenshot of new playlist UI]
```

### Review Process
1. Maintainers will review your PR
2. Address any feedback/comments
3. Once approved, PR will be merged
4. Your contribution will be in next release!

## Issue Reporting

### Bug Reports
Include:
- **Device**: Phone/TV model
- **Android Version**: OS version
- **App Version**: Version number
- **Steps to Reproduce**: Detailed steps
- **Expected Behavior**: What should happen
- **Actual Behavior**: What actually happens
- **Logs**: Logcat output if available

### Feature Requests
Include:
- **Problem**: What problem does it solve?
- **Solution**: Proposed solution
- **Alternatives**: Other approaches considered
- **Use Case**: When would you use this?

## Areas for Contribution

### High Priority
- Bug fixes
- Performance improvements
- Documentation improvements
- Accessibility enhancements

### Medium Priority
- New video sources
- UI/UX improvements
- Localization/translations
- Example implementations

### Low Priority
- Code refactoring
- Additional tests
- Build optimizations

## Community

### Communication
- **GitHub Issues**: Bug reports, feature requests
- **Pull Requests**: Code contributions
- **Discussions**: General questions, ideas

### Code of Conduct
- Be respectful and constructive
- Welcome newcomers
- Focus on what's best for the project
- Accept constructive criticism gracefully

## Recognition

Contributors will be:
- Listed in CONTRIBUTORS.md
- Mentioned in release notes
- Credited in About screen (planned)

## Questions?

- Check existing documentation
- Search closed issues
- Open a discussion on GitHub
- Contact maintainers

Thank you for contributing! 🎉
