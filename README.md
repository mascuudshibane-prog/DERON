# DERON

DERON is a Kotlin Android client paired with a small Python server.

## Project layout

- `app/`: Android application built with Kotlin and Jetpack Compose.
- `server/`: Python standard-library API and SQLite storage.
- `docs/`: API configuration notes.
- `.github/workflows/build-apk.yml`: GitHub Actions Android build.

## Requirements

- JDK 17
- Android SDK
- Python 3.10 or newer for the server

## Build the Android app

Open this repository in Android Studio, or run:

```bash
gradle assembleDebug
```

The debug APK is generated at:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Run the server

From the repository root:

```bash
cd server
python3 server.py
```

The server listens on port 8000 by default. Set `DERON_HOST` and `DERON_PORT` to change the bind address and port.

## Configure the Android API

Set the server base URL in the app's API settings. For a phone and laptop on the same Wi-Fi, use the laptop's LAN IP address, such as `http://192.168.1.10:8000`.

Do not expose the development server directly to the public internet. Use HTTPS and a production deployment setup before public use.

## Current scope

This repository is a starter foundation. Review authentication, deployment, moderation, backups, and security before production use. API credentials are not included.
