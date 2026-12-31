#!/usr/bin/env python3
"""DERON SERVER: standard-library JSON API, SQLite storage and browser admin."""
import os, json, sqlite3, secrets, hashlib, hmac, base64, time, uuid, re
from http.server import ThreadingHTTPServer, BaseHTTPRequestHandler
from urllib.parse import urlparse

ROOT = os.path.dirname(os.path.abspath(__file__))
DB_PATH = os.path.join(ROOT, "database", "deron.db")
HOST = os.environ.get("DERON_HOST", "127.0.0.1")
PORT = int(os.environ.get("DERON_PORT", "8000"))
ROUNDS = 240000
MAX_BODY = 1_000_000

def now(): return int(time.time())
def uid(): return str(uuid.uuid4())
def db():
    os.makedirs(os.path.dirname(DB_PATH), exist_ok=True)
    c = sqlite3.connect(DB_PATH, timeout=20)
    c.row_factory = sqlite3.Row
    c.execute("PRAGMA foreign_keys=ON")
    c.execute("PRAGMA journal_mode=WAL")
    return c

def password_hash(password):
    salt = secrets.token_bytes(16)
    digest = hashlib.pbkdf2_hmac("sha256", password.encode(), salt, ROUNDS)
    return base64.b64encode(salt).decode() + "$" + base64.b64encode(digest).decode()

def verify_password(password, saved):
    try:
        s, d = saved.split("$", 1)
        actual = hashlib.pbkdf2_hmac("sha256", password.encode(), base64.b64decode(s), ROUNDS)
        return hmac.compare_digest(actual, base64.b64decode(d))
    except Exception: return False

def init_db():
    with db() as c:
        c.executescript("""
        CREATE TABLE IF NOT EXISTS users(id TEXT PRIMARY KEY, username TEXT UNIQUE NOT NULL, email TEXT UNIQUE NOT NULL, password_hash TEXT NOT NULL, role TEXT NOT NULL DEFAULT 'user', title TEXT NOT NULL DEFAULT '', status TEXT NOT NULL DEFAULT 'active', coins INTEGER NOT NULL DEFAULT 0, dplus_until INTEGER NOT NULL DEFAULT 0, created_at INTEGER NOT NULL);
        CREATE TABLE IF NOT EXISTS sessions(token_hash TEXT PRIMARY KEY, user_id TEXT NOT NULL REFERENCES users(id) ON DELETE CASCADE, expires_at INTEGER NOT NULL);
        CREATE TABLE IF NOT EXISTS communities(id TEXT PRIMARY KEY, name TEXT NOT NULL, description TEXT NOT NULL DEFAULT '', owner_id TEXT REFERENCES users(id), pinned INTEGER NOT NULL DEFAULT 0, created_at INTEGER NOT NULL);
        CREATE TABLE IF NOT EXISTS community_members(community_id TEXT REFERENCES communities(id) ON DELETE CASCADE, user_id TEXT REFERENCES users(id) ON DELETE CASCADE, member_role TEXT DEFAULT 'member', created_at INTEGER NOT NULL, PRIMARY KEY(community_id,user_id));
        CREATE TABLE IF NOT EXISTS posts(id TEXT PRIMARY KEY, user_id TEXT NOT NULL REFERENCES users(id), community_id TEXT REFERENCES communities(id) ON DELETE SET NULL, body TEXT NOT NULL, created_at INTEGER NOT NULL);
        CREATE TABLE IF NOT EXISTS messages(id TEXT PRIMARY KEY, sender_id TEXT NOT NULL REFERENCES users(id), receiver_id TEXT NOT NULL REFERENCES users(id), body TEXT NOT NULL, created_at INTEGER NOT NULL, read_at INTEGER NOT NULL DEFAULT 0);
        CREATE TABLE IF NOT EXISTS friend_requests(id TEXT PRIMARY KEY, from_id TEXT REFERENCES users(id), to_id TEXT REFERENCES users(id), status TEXT DEFAULT 'pending', created_at INTEGER NOT NULL, UNIQUE(from_id,to_id));
        CREATE TABLE IF NOT EXISTS settings(key TEXT PRIMARY KEY,value TEXT NOT NULL);
        CREATE TABLE IF NOT EXISTS admin_logs(id TEXT PRIMARY KEY,admin_id TEXT,action TEXT NOT NULL,target TEXT DEFAULT '',details TEXT DEFAULT '',created_at INTEGER NOT NULL);
        """)
        c.execute("INSERT OR IGNORE INTO settings VALUES('setup_complete','0')")
        c.execute("INSERT OR IGNORE INTO settings VALUES('home_banner','')")

def user_public(row):
    if not row: return None
    d = dict(row); d.pop("password_hash", None)
    d["dplus_active"] = d.get("dplus_until", 0) > now()
    return d

def token_user(token):
    if not token: return None
    digest = hashlib.sha256(token.encode()).hexdigest()
    with db() as c:
        return c.execute("SELECT u.* FROM users u JOIN sessions s ON s.user_id=u.id WHERE s.token_hash=? AND s.expires_at>?", (digest, now())).fetchone()

def log(admin, action, target="", details=""):
    with db() as c:
        c.execute("INSERT INTO admin_logs VALUES(?,?,?,?,?,?)", (uid(), admin["id"] if admin else None, action, str(target), str(details)[:1000], now()))

class Handler(BaseHTTPRequestHandler):
    server_version = "DERON/1.0"
    def reply(self, status, data):
        raw = json.dumps(data, ensure_ascii=False).encode()
        self.send_response(status); self.send_header("Content-Type","application/json; charset=utf-8")
        self.send_header("Content-Length",str(len(raw))); self.send_header("Cache-Control","no-store")
        self.send_header("Access-Control-Allow-Origin","*"); self.send_header("Access-Control-Allow-Headers","Content-Type, Authorization")
        self.send_header("Access-Control-Allow-Methods","GET, POST, OPTIONS"); self.end_headers()
        self.wfile.write(raw)
    def html(self):
        try:
            with open(os.path.join(ROOT,"static","admin.html"),"rb") as f: raw=f.read()
            self.send_response(200); self.send_header("Content-Type","text/html; charset=utf-8"); self.send_header("Content-Length",str(len(raw))); self.end_headers(); self.wfile.write(raw)
        except OSError: self.reply(500,{"error":"Admin panel missing"})
    def read_body(self):
        try:
            n=int(self.headers.get("Content-Length","0"))
            if n<0 or n>MAX_BODY: return {}
            return json.loads(self.rfile.read(n) or b"{}")
        except Exception: return {}
    def current(self):
        a=self.headers.get("Authorization","")
        return token_user(a[7:] if a.startswith("Bearer ") else "")
    def auth(self, admin=False):
        u=self.current()
        if not u: self.reply(401,{"error":"Login required"}); return None
        if u["status"]=="banned": self.reply(403,{"error":"Account banned"}); return None
        if admin and u["role"] not in ("owner","admin"): self.reply(403,{"error":"Admin permission required"}); return None
        return u
    def do_OPTIONS(self): self.reply(204,{})
    def do_GET(self):
        p=urlparse(self.path).path
        if p=="/": return self.html()
        if p=="/api/health": return self.reply(200,{"ok":True,"service":"DERON SERVER","version":"1.0"})
        if p=="/api/communities":
            with db() as c: rows=c.execute("SELECT c.*,COUNT(m.user_id) AS members FROM communities c LEFT JOIN community_members m ON m.community_id=c.id GROUP BY c.id ORDER BY c.pinned DESC,c.created_at DESC").fetchall()
            return self.reply(200,{"communities":[dict(x) for x in rows]})
        if p=="/api/posts":
            with db() as c: rows=c.execute("SELECT p.*,u.username FROM posts p JOIN users u ON u.id=p.user_id ORDER BY p.created_at DESC LIMIT 100").fetchall()
            return self.reply(200,{"posts":[dict(x) for x in rows]})
        if p=="/api/me":
            u=self.auth()
            if u: return self.reply(200,{"user":user_public(u)})
            return
        if p=="/api/messages":
            u=self.auth()
            if not u:return
            with db() as c: rows=c.execute("SELECT * FROM messages WHERE sender_id=? OR receiver_id=? ORDER BY created_at DESC LIMIT 100",(u["id"],u["id"])).fetchall()
            return self.reply(200,{"messages":[dict(x) for x in rows]})
        if p=="/api/friends":
            u=self.auth()
            if not u:return
            with db() as c: rows=c.execute("SELECT fr.*,a.username AS from_username,b.username AS to_username FROM friend_requests fr JOIN users a ON a.id=fr.from_id JOIN users b ON b.id=fr.to_id WHERE fr.to_id=? OR fr.from_id=? ORDER BY fr.created_at DESC",(u["id"],u["id"])).fetchall()
            return self.reply(200,{"requests":[dict(x) for x in rows]})
        if p=="/api/admin/overview":
            a=self.auth(True)
            if not a:return
            with db() as c:
                stats={"users":c.execute("SELECT COUNT(*) FROM users").fetchone()[0],"communities":c.execute("SELECT COUNT(*) FROM communities").fetchone()[0],"posts":c.execute("SELECT COUNT(*) FROM posts").fetchone()[0],"banned":c.execute("SELECT COUNT(*) FROM users WHERE status='banned'").fetchone()[0]}
                users=c.execute("SELECT id,username,email,role,title,status,coins,dplus_until,created_at FROM users ORDER BY created_at DESC LIMIT 200").fetchall()
                banner=c.execute("SELECT value FROM settings WHERE key='home_banner'").fetchone()[0]
            return self.reply(200,{"stats":stats,"users":[dict(x) for x in users],"banner":banner})
        if p=="/api/admin/communities":
            if not self.auth(True):return
            with db() as c: rows=c.execute("SELECT * FROM communities ORDER BY created_at DESC").fetchall()
            return self.reply(200,{"communities":[dict(x) for x in rows]})
        if p=="/api/admin/logs":
            if not self.auth(True):return
            with db() as c: rows=c.execute("SELECT * FROM admin_logs ORDER BY created_at DESC LIMIT 100").fetchall()
            return self.reply(200,{"logs":[dict(x) for x in rows]})
        return self.reply(404,{"error":"Not found"})
    def do_POST(self):
        p=urlparse(self.path).path; d=self.read_body()
        if p=="/api/setup-admin":
            email=str(d.get("email","")).strip().lower(); username=str(d.get("username","DERON_OWNER")).strip(); password=str(d.get("password",""))
            with db() as c:
                if c.execute("SELECT value FROM settings WHERE key='setup_complete'").fetchone()[0]=="1": return self.reply(403,{"error":"Initial setup already completed"})
                if len(username)<3 or "@" not in email or len(password)<12: return self.reply(400,{"error":"Valid email, username 3+ and password 12+ required"})
                try:
                    c.execute("INSERT INTO users(id,username,email,password_hash,role,title,created_at) VALUES(?,?,?,?,?,?,?)",(uid(),username,email,password_hash(password),"owner","Founder",now()))
                    c.execute("UPDATE settings SET value='1' WHERE key='setup_complete'")
                except sqlite3.IntegrityError: return self.reply(409,{"error":"Email or username already exists"})
            log(None,"initial_owner_created",email)
            return self.reply(201,{"ok":True,"message":"Owner created. Sign in."})
        if p=="/api/register":
            username=str(d.get("username","")).strip(); email=str(d.get("email","")).strip().lower(); password=str(d.get("password",""))
            if len(username)<3 or not re.fullmatch(r"[^@\s]+@[^@\s]+\.[^@\s]+",email) or len(password)<10: return self.reply(400,{"error":"Username 3+, valid email and password 10+ required"})
            try:
                with db() as c: c.execute("INSERT INTO users(id,username,email,password_hash,created_at) VALUES(?,?,?,?,?)",(uid(),username,email,password_hash(password),now()))
            except sqlite3.IntegrityError: return self.reply(409,{"error":"Username or email already exists"})
            return self.reply(201,{"ok":True})
        if p=="/api/login":
            email=str(d.get("email","")).strip().lower(); password=str(d.get("password",""))
            with db() as c: u=c.execute("SELECT * FROM users WHERE email=?",(email,)).fetchone()
            if not u or not verify_password(password,u["password_hash"]): return self.reply(401,{"error":"Email or password is incorrect"})
            if u["status"]=="banned": return self.reply(403,{"error":"Account banned"})
            token=secrets.token_urlsafe(40); digest=hashlib.sha256(token.encode()).hexdigest()
            with db() as c: c.execute("INSERT INTO sessions VALUES(?,?,?)",(digest,u["id"],now()+14*86400))
            return self.reply(200,{"token":token,"user":user_public(u)})
        if p=="/api/posts":
            u=self.auth()
            if not u:return
            body=str(d.get("body","")).strip(); cid=d.get("community_id") or None
            if not body or len(body)>5000:return self.reply(400,{"error":"Post must contain 1 to 5000 characters"})
            with db() as c:
                if cid and not c.execute("SELECT id FROM communities WHERE id=?",(cid,)).fetchone(): return self.reply(404,{"error":"Community not found"})
                c.execute("INSERT INTO posts VALUES(?,?,?,?,?)",(uid(),u["id"],cid,body,now()))
            return self.reply(201,{"ok":True})
        if p=="/api/chat/send":
            u=self.auth()
            if not u:return
            receiver=str(d.get("receiver_id","")); body=str(d.get("body","")).strip()
            if not body or len(body)>4000:return self.reply(400,{"error":"Message must contain 1 to 4000 characters"})
            with db() as c:
                if not c.execute("SELECT id FROM users WHERE id=?",(receiver,)).fetchone():return self.reply(404,{"error":"Recipient not found"})
                c.execute("INSERT INTO messages(id,sender_id,receiver_id,body,created_at) VALUES(?,?,?,?,?)",(uid(),u["id"],receiver,body,now()))
            return self.reply(201,{"ok":True})
        if p=="/api/friends/request":
            u=self.auth()
            if not u:return
            target=str(d.get("user_id",""))
            if target==u["id"]:return self.reply(400,{"error":"Cannot add yourself"})
            try:
                with db() as c:
                    if not c.execute("SELECT id FROM users WHERE id=?",(target,)).fetchone():return self.reply(404,{"error":"User not found"})
                    c.execute("INSERT INTO friend_requests VALUES(?,?,?,?,?)",(uid(),u["id"],target,"pending",now()))
            except sqlite3.IntegrityError:return self.reply(409,{"error":"Request already exists"})
            return self.reply(201,{"ok":True})
        if p=="/api/admin/communities":
            a=self.auth(True)
            if not a:return
            name=str(d.get("name","")).strip(); desc=str(d.get("description","")).strip()
            if not name or len(name)>80:return self.reply(400,{"error":"Community name is required and must be under 80 characters"})
            cid=uid()
            with db() as c:
                c.execute("INSERT INTO communities VALUES(?,?,?,?,?,?)",(cid,name,desc,a["id"],1 if d.get("pinned") else 0,now()))
                c.execute("INSERT INTO community_members VALUES(?,?,?,?,?)",(cid,a["id"],"owner",now())) if False else None
                c.execute("INSERT INTO community_members(community_id,user_id,member_role,created_at) VALUES(?,?,?,?)",(cid,a["id"],"owner",now()))
            log(a,"community_created",cid,name)
            return self.reply(201,{"ok":True,"id":cid})
        if p=="/api/admin/users/update":
            a=self.auth(True)
            if not a:return
            target=str(d.get("user_id","")); status=str(d.get("status","active")); role=str(d.get("role","user"))
            if status not in ("active","banned") or role not in ("user","admin","owner"):return self.reply(400,{"error":"Invalid user settings"})
            with db() as c:c.execute("UPDATE users SET status=?,role=? WHERE id=? AND role!='owner'",(status,role,target))
            log(a,"user_updated",target,status+"/"+role)
            return self.reply(200,{"ok":True})
        if p=="/api/admin/banner":
            a=self.auth(True)
            if not a:return
            value=str(d.get("banner",""))[:500]
            with db() as c:c.execute("UPDATE settings SET value=? WHERE key='home_banner'",(value,))
            log(a,"banner_updated",details=value)
            return self.reply(200,{"ok":True})
        return self.reply(404,{"error":"Not found"})
    def log_message(self, fmt, *args):
        print("%s - %s" % (self.address_string(), fmt % args), flush=True)

if __name__=="__main__":
    init_db()
    print("DERON SERVER running at http://%s:%s" % (HOST,PORT), flush=True)
    ThreadingHTTPServer((HOST,PORT),Handler).serve_forever()
