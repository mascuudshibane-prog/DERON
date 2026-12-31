# DERON Server

Server-kan wuxuu bixiyaa API fudud oo Python ah, wuxuuna xogta ku kaydiyaa SQLite.

## Shuruudaha

- Python 3.10 ama ka cusub
- Internet looma baahna marka server-ka gudaha la isticmaalayo

## Bilaabid

```bash
cd server
python3 server.py
```

Server-ku wuxuu ku bilaabmaa port 8000. Waxaad beddeli kartaa adigoo dejinaya `DERON_HOST` iyo `DERON_PORT`.

## Furaha browser-ka

Marka server-ku shaqeeyo, browser-ka ku fur:

```
http://127.0.0.1:8000
```

Haddii aad laptop-ka iyo telefoonka ku wada jirtaan Wi-Fi isku mid ah, isticmaal IP-ga laptop-ka:

```
http://192.168.1.10:8000
```

IP-ga tusaalaha ah ku beddel IP-ga dhabta ah ee laptop-ka.

## Xusuusin amni

Ha u bandhigin server-kan internet-ka dadweynaha adigoon marka hore diyaarin HTTPS, authentication adag, iyo hab amni oo production ah. Database-ku wuxuu ku kaydsamaa galka `server/database/`.
