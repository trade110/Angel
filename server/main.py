"""Single-worker pilot service. Terminate TLS and rate-limit at reverse proxy."""
import os, sqlite3, secrets, time, hashlib, threading, hmac
import httpx
from fastapi import FastAPI, HTTPException, Request, Header
from pydantic import BaseModel, Field
from typing import Literal
from contextlib import closing
app=FastAPI(docs_url=None,redoc_url=None,openapi_url=None)
upstream=os.getenv("LOCAL_CHAT_URL","http://127.0.0.1:11434/v1/chat/completions")
if not upstream.startswith(("http://127.0.0.1:","https://")):raise ValueError("Only loopback or HTTPS allowed")
local_models=[m.strip() for m in os.getenv("LOCAL_MODELS","qwen2.5:3b").split(",") if m.strip()]
if not local_models:raise ValueError("Missing local models")
or_key=os.getenv("LOCAL_API_KEY","")
sms=os.environ['KAVENEGAR_KEY']
template=os.environ['KAVENEGAR_TEMPLATE']
assert sms and template
os.umask(0o077)
path=os.getenv('DB_PATH','users.sqlite3')
otp={};lock=threading.Lock();salt=secrets.token_bytes(32)
with closing(sqlite3.connect(path)) as db:
 db.executescript("""
 CREATE TABLE IF NOT EXISTS users(phone TEXT PRIMARY KEY, session TEXT UNIQUE, expires INTEGER, joined INTEGER, active INTEGER);
 CREATE TABLE IF NOT EXISTS limits(k TEXT PRIMARY KEY,n INTEGER,expires INTEGER);
 """)
def quota(k,seconds,count):
 now=int(time.time())
 with closing(sqlite3.connect(path)) as db,db:
  db.execute("DELETE FROM limits WHERE expires<=?",(now,))
  db.execute("INSERT INTO limits VALUES(?,1,?) ON CONFLICT(k) DO UPDATE SET n=n+1",(k,now+seconds))
  if db.execute("SELECT n FROM limits WHERE k=?",(k,)).fetchone()[0]>count:raise HTTPException(429)
def digest(value):return hashlib.sha256(value.encode()).hexdigest()
def sign(phone,code):return hmac.digest(salt,(phone+code).encode(),'sha256')
class Login(BaseModel):
 phone:str=Field(pattern=r'^09[0-9]{9}$')
 code:str=Field(default='',max_length=6)
def deliver(phone,code):
 try:
  r=httpx.post('https://api.kavenegar.com/v1/'+sms+'/verify/lookup.json',data=dict(receptor=phone,token=code,template=template),timeout=8)
  return r.status_code==200 and r.json()['return']['status']==200
 except Exception:return False
@app.post('/send')
def send(data:Login,request:Request):
 p=data.phone
 quota("ip"+request.client.host,3600,10);quota("cool"+p,60,1);quota("sms"+p,86400,6);quota('all-sms',86400,100)
 code='%06d'%secrets.randbelow(1000000)
 if not deliver(p,code):raise HTTPException(502)
 with lock:
  now=time.time()
  for k in list(otp):
   if otp[k][1]<now:del otp[k]
  otp[p]=[sign(p,code),now+120,5]
 return {'sent':True}
@app.post('/verify')
def verify(data:Login,request:Request):
 quota('check'+request.client.host,600,30)
 p=data.phone;now=int(time.time())
 with lock:
  it=otp.get(p)
  if not it or it[1]<=now or it[2]<=0:raise HTTPException(401)
  it[2]-=1
  if not secrets.compare_digest(it[0],sign(p,data.code)):raise HTTPException(401)
  del otp[p]
 token=secrets.token_urlsafe(32)
 with closing(sqlite3.connect(path)) as db,db:
  db.execute("INSERT INTO users VALUES(?,?,?,?,?) ON CONFLICT(phone) DO UPDATE SET session=excluded.session, expires=excluded.expires, active=excluded.active",(p,digest(token),now+86400,now,now))
 return {'token':token,'models':local_models}
class Message(BaseModel):
 role:Literal['system','user','assistant']
 content:str=Field(min_length=1,max_length=2400)
class Chat(BaseModel):
 max_tokens:int=Field(default=280,ge=1,le=1200)
 model:str
 messages:list[Message]=Field(min_length=1,max_length=8)
@app.post('/chat')
def chat(data:Chat,authorization:str=Header(default='')):
 if not authorization.startswith('Bearer '):raise HTTPException(401)
 now=int(time.time())
 with closing(sqlite3.connect(path)) as db,db:
  user=db.execute("SELECT phone FROM users WHERE session=? AND expires>?",(digest(authorization[7:]),now)).fetchone()
  if not user:raise HTTPException(401)
  db.execute('UPDATE users SET active=? WHERE phone=?',(now,user[0]))
 if data.model not in local_models or sum(len(m.content) for m in data.messages)>8000:raise HTTPException(400)
 quota('min'+user[0],60,18);quota('day'+user[0],86400,150);quota('global',86400,1500)
 try:
  r=httpx.post(upstream,headers={'Authorization':'Bearer '+or_key} if or_key else {},json={**data.model_dump(),'stream':False},timeout=30)
  if r.status_code>=400:raise HTTPException(r.status_code)
  return r.json()
 except (httpx.HTTPError,ValueError):raise HTTPException(502)
