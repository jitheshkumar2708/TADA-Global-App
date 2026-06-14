# API Keys Setup Guide

This document explains how to configure API keys for the TadaApp ride-booking application.

## Overview

TadaApp requires two API keys:
1. **Google Maps API Key** - For displaying interactive maps
2. **AQI API Key** - For fetching Air Quality Index data

## Configuration Steps

### 1. Create local.properties file

Copy the template file to create your local configuration:

```bash
cp local.properties.template local.properties
```

### 2. Obtain Google Maps API Key

1. Visit [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select an existing one
3. Enable the **Maps SDK for Android** API
4. Create credentials → API Key
5. Restrict the API key to Android apps (recommended)
6. Add your app's package name: `com.example.tadaapp`
7. Add your app's SHA-1 fingerprint (get it with `./gradlew signingReport`)
8. Copy the API key

### 3. Obtain AQI API Key

Choose one of the following AQI data providers:

**Option A: AirVisual (IQAir)**
- Visit: https://www.iqair.com/air-pollution-data-api
- Sign up for a free account
- Get your API key from the dashboard

**Option B: OpenAQ**
- Visit: https://docs.openaq.org/
- Sign up for API access
- Get your API key

### 4. Configure local.properties

Edit `local.properties` and add your API keys:

```properties
# Google Maps API Key
MAPS_API_KEY=AIzaSyXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX

# AQI API Key
AQI_API_KEY=your_actual_aqi_api_key_here
```

### 5. Security Best Practices

✅ **DO:**
- Keep `local.properties` out of version control (already in `.gitignore`)
- Use API key restrictions (by package name and SHA-1)
- Rotate keys if they are exposed
- Use different keys for development and production

❌ **DON'T:**
- Commit API keys to Git
- Share API keys in public channels
- Hardcode API keys in source code

## Mock Data Mode

For development without API keys, the app defaults to mock data mode:

- **Debug builds**: `USE_MOCK_DATA = true` (default)
- **Release builds**: `USE_MOCK_DATA = false` (requires real API keys)

To test with real APIs in debug mode, change the `buildConfigField` in `app/build.gradle.kts`:

```kotlin
debug {
    buildConfigField("boolean", "USE_MOCK_DATA", "false")
}
```

## Troubleshooting

### Google Maps not displaying
- Verify `MAPS_API_KEY` is correctly set in `local.properties`
- Check that Maps SDK for Android is enabled in Google Cloud Console
- Run `./gradlew signingReport` to get your SHA-1 and add it to API key restrictions

### AQI data not loading
- Verify `AQI_API_KEY` is correctly set in `local.properties`
- Check API key validity and quota limits
- Review logcat for network error messages

### Build fails with "cannot find symbol: BuildConfig"
- Sync Gradle files: `./gradlew clean build`
- Verify `buildConfig = true` is set in `app/build.gradle.kts`
- Invalidate caches in Android Studio

## Verifying Configuration

Run this command to verify your configuration:

```bash
./gradlew assembleDebug
```

If successful, the app will build and you can install it on a device or emulator.

## Related Files

- `app/build.gradle.kts` - Build configuration with BuildConfig fields
- `app/src/main/AndroidManifest.xml` - Google Maps API key metadata
- `local.properties.template` - Template for API key configuration
- `.gitignore` - Ensures `local.properties` is not committed

## Support

For issues related to:
- **Google Maps**: https://developers.google.com/maps/support
- **AirVisual API**: https://support.iqair.com/
- **OpenAQ API**: https://github.com/openaq/openaq-api
