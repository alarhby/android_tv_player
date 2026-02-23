# Building APKs on GitHub

## Overview

This project includes a GitHub Actions workflow that automatically builds APKs whenever you push code to GitHub. No need for Android Studio!

## How It Works

### Automatic Builds

The workflow runs automatically when you:
- Push to `main`, `master`, or `develop` branch
- Create a pull request
- Manually trigger it from GitHub UI

### What Gets Built

Every workflow run builds:
1. **Phone App** (`phone-app-debug.apk`) - For Android phones
2. **TV App** (`tv-app-debug.apk`) - For Android TV

## Usage

### 1. Push Your Code to GitHub

First time setup:
```bash
# Initialize git repository (if not already done)
git init

# Add all files
git add .

# Commit
git commit -m "Initial commit - TV Video Player"

# Add your GitHub repository as remote
git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO.git

# Push to GitHub
git push -u origin main
```

### 2. Watch the Build

1. Go to your GitHub repository
2. Click the **Actions** tab
3. You'll see the workflow running
4. Wait 3-8 minutes for the build to complete

### 3. Download the APKs

Once the build is successful:

1. Click on the completed workflow run
2. Scroll down to the **Artifacts** section
3. Download:
   - `phone-app-debug` - Contains the phone APK
   - `tv-app-debug` - Contains the TV APK
4. Unzip the downloaded files to get the APK files

## Manual Trigger

You can also trigger a build manually:

1. Go to **Actions** tab
2. Click **Android CI - Build APKs** workflow
3. Click **Run workflow** button
4. Select the branch
5. Click **Run workflow**

## Build Configuration

The workflow uses:
- **Ubuntu** latest runner (free on GitHub)
- **JDK 17** (same as your local environment)
- **Gradle caching** (faster subsequent builds)
- **30-day artifact retention** (APKs stored for 30 days)

## First Build

The very first build might take **8-10 minutes** because:
- Gradle wrapper needs to be downloaded
- All dependencies need to be downloaded
- No cache exists yet

Subsequent builds are much faster: **3-5 minutes**

## Build Status Badge (Optional)

Add this to your README.md to show build status:

```markdown
![Android CI](https://github.com/YOUR_USERNAME/YOUR_REPO/workflows/Android%20CI%20-%20Build%20APKs/badge.svg)
```

Replace `YOUR_USERNAME` and `YOUR_REPO` with your actual GitHub username and repository name.

## Troubleshooting

### Build Failed

1. Click on the failed workflow run
2. Expand the failed step to see error details
3. Common issues:
   - **Dependency not found**: Check build.gradle.kts files
   - **Syntax error**: Check Kotlin code
   - **Gradle version**: Ensure gradle-wrapper.properties is correct

### Can't Find APKs

- APKs are only available if build succeeds
- Check the workflow run completed successfully (green checkmark)
- Artifacts expire after 30 days

### Slow Builds

- First build is always slower (no cache)
- Subsequent builds use cached dependencies
- Typical build time: 3-5 minutes after first build

## Release Builds (Production APKs)

For signed release APKs, you'll need to:

1. Generate a signing key
2. Add key to GitHub Secrets
3. Modify workflow to build release variant
4. Sign APK with your key

See GitHub documentation on [encrypted secrets](https://docs.github.com/en/actions/security-guides/encrypted-secrets).

## Cost

GitHub Actions is **FREE** for public repositories with unlimited minutes!

For private repositories:
- **2,000 free minutes/month** on free tier
- Each build uses ~3-5 minutes
- You can run hundreds of builds per month for free

## Alternative: Build APK Locally Without Android Studio

If you prefer building locally without GitHub:

```bash
# Windows
gradlew.bat :phone-app:assembleDebug
gradlew.bat :tv-app:assembleDebug

# Linux/Mac
./gradlew :phone-app:assembleDebug
./gradlew :tv-app:assembleDebug
```

APKs will be in:
- `phone-app/build/outputs/apk/debug/phone-app-debug.apk`
- `tv-app/build/outputs/apk/debug/tv-app-debug.apk`

Note: This requires the Gradle wrapper to be initialized first (either by Android Studio or by having the wrapper JAR file).
