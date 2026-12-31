# DERON Server on Termux

## 1. Install Python

Open Termux and run:

```sh
pkg update -y
pkg install python git -y
```

## 2. Download DERON

```sh
git clone https://github.com/mascuudshibane-prog/DERON.git
cd DERON/server
```

If you already cloned it, update it from the repository root:

```sh
git pull
cd server
```

## 3. Start the server

```sh
python server.py
```

The default address is `http://127.0.0.1:8000`. Keep Termux open while the server is running.

## 4. Open the admin panel

On the same phone, open this address in your browser:

```
http://127.0.0.1:8000
```

On first use, create the DERON owner account. Use a password with at least 12 characters. Keep the password private.

## 5. Connect the Android app

Install the APK from the GitHub Actions artifact. If the app and server run on the same phone, keep the API URL as:

```
http://127.0.0.1:8000
```

If the server runs on a laptop and the app runs on a phone, start the server on the laptop with:

```sh
DERON_HOST=0.0.0.0 python server.py
```

Then set the app's Server URL to the laptop's LAN address, for example `http://192.168.1.10:8000`. Both devices must use the same trusted Wi-Fi network.

## Important

- The SQLite database is stored in `server/database/deron.db`.
- Back up that database file regularly.
- The built-in server is for local testing and trusted networks. Do not expose it directly to the public internet.
- Public hosting needs HTTPS, secure deployment configuration, backups, rate limiting, and stronger production hardening.
