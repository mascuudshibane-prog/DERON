# API setup

The Android app uses a configurable base URL to reach the DERON Python server.

## Local network

1. Start the server on your laptop with `python3 server.py`.
2. Find the laptop's local network IP address.
3. Set the app API base URL to `http://LAPTOP_IP:8000`.
4. Keep both devices on the same Wi-Fi network.

## Production

Before public deployment, configure HTTPS, a reverse proxy, firewall rules, secure secrets, database backups, and production-grade authentication. Do not put private API keys in the Android APK. APK contents can be inspected by users.
