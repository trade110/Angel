package ai.fereshteh;
import android.app.*;
import android.content.*;
import android.os.*;
import android.speech.*;
import android.speech.tts.*;
import android.media.*;
import java.util.*;
public class Talk extends Service implements RecognitionListener {
 final LocalMic localMic=new LocalMic(); boolean usingLocal; int lang; boolean preferFa; final Persian persian=new Persian(); Brain brain;boolean offline;String prefs;
 OpenEar ear;Headset headset;PowerManager.WakeLock wake;
 Cards cards;SharedPreferences store;volatile boolean hold;boolean initialized,askWord,closed;
 String alternatives="";
 String reviewWord="",cueFa="",cueEn="",lastRetry="";
 int retries;
 final Handler timer=new Handler(Looper.getMainLooper());
 void arm(){
  if(ear!=null||closed)return;
  headset.connect();persian.headset=headset.selected||headset.legacy;
  if(t!=null&&ready)t.setAudioAttributes(new AudioAttributes.Builder().setUsage(persian.headset?2:1).setContentType(1).build());
  if(!wake.isHeld())wake.acquire();
  ear=new OpenEar(this);ear.start();
 }
 void disarm(){
  if(ear!=null){ear.close();ear=null;}
  initialized=false;timer.removeCallbacksAndMessages(null);
  if(headset!=null)headset.release();
  if(wake!=null&&wake.isHeld())wake.release();
 }
 void micFailure(){
  pause("میکروفون قطع شد");
  if(++retries<=2&&checkSelfPermission("android.permission.RECORD_AUDIO")==0)
   timer.postDelayed(()->{if(!closed&&paused)play();},2000);
  else show("صدا در دسترس نیست. مجوز میکروفون و اتصال هندزفری را بررسی کن.");
 }
 void earReady(){
  if(closed)return;initialized=true;
  timer.removeCallbacksAndMessages(null);timer.postDelayed(this::tick,4000);
  if(!store.getBoolean("handsIntro",false)&&sound.requestAudioFocus(focus)==AudioManager.AUDIOFOCUS_REQUEST_GRANTED){
   store.edit().putBoolean("handsIntro",true).apply();
   show("راهنمای صوتی");
   persian.speak(getApplicationContext(),"فارسی و انگلیسی رو با هم بگو. برای شنیدن دستورها بگو راهنما.",this::play,this::play);
  }else play();
 }
 void tick(){
  if(ear==null||closed)return;
  if(hearing&&!hold&&!askWord&&!l.done&&reviewWord.isEmpty()&&SystemClock.elapsedRealtime()-ear.speechAt>2400){
   String due=cards.earliest(System.currentTimeMillis());
   if(!due.isEmpty())review(due);
  }
  timer.postDelayed(this::tick,4000);
 }
 void ears(){
  if(ear==null||paused||closed)return;
  hearing=true;ear.preferFa=l.fa&&!askWord;ear.turn++;
  show(hold?"مکث • فقط فرمان ادامه یا پایان":askWord?"واژه را بگو":l.done?"ثبت تمرین یا پایان":"گوش می‌دم • فارسی و English");
 }
 void cue(String fa,String en){
  cancel();paused=false;cueFa=fa;cueEn=en;note=fa+(en.isEmpty()?"":" • "+en);show("فرشته");
  say(true);
 }
 void review(String word){
  reviewWord=word;
  cue("وقت مروره. معنی این عبارت رو به یاد بیار. بعد بگو یادم بود یا یادم نبود.",word);
 }
 void remember(String text){
  askWord=false;
  if(!cards.save(text,System.currentTimeMillis())){cue("ذخیره نشد. یک عبارت کوتاه‌تر انتخاب کن.","");return;}
  persist();cue("ذخیره شد. ده دقیقه دیگه، یا در جلسه بعد، مرورش می‌کنیم.",text);
 }
 void persist(){store.edit().putString(Cards.KEY,cards.data.toString()).apply();}
 void storeLesson(){
  SharedPreferences.Editor edit=store.edit();
  for(int i=0;i<3;i++)if(l.scores[i]>=0){
   String k=l.topic+"_"+i;
   int box=l.scores[i]==2?Math.min(5,store.getInt("box"+k,-1)+1):0;
   edit.putInt("box"+k,box).putLong("due"+k,System.currentTimeMillis()+Lesson.interval(box));
  }
  edit.apply();stopSelf();
 }
 String shadow="";
 void heard(Voice.Heard words,byte[] clip){
  if(paused||closed)return;
  Voice.Act act=words.act;
  if(!hearing){
   // During playback and model requests, only a named interrupt may take over.
   if(!words.control.startsWith("فرشته ")&&!words.control.startsWith("angel "))return;
   if(act!=Voice.Act.STOP&&act!=Voice.Act.HOLD&&act!=Voice.Act.REPEAT&&act!=Voice.Act.WORD&&act!=Voice.Act.LINE)return;
  }
  if(hold&&act!=Voice.Act.GO&&act!=Voice.Act.STOP)return;
  if(!shadow.isEmpty()&&!hold&&hearing){
   if(act==Voice.Act.STOP||act==Voice.Act.HOLD){handle(act,words.control);return;}
   if(act==Voice.Act.GO||act==Voice.Act.CANCEL||act==Voice.Act.NEXT){shadow="";play();return;}
   if(act==Voice.Act.REPEAT||act==Voice.Act.SHADOW){cue("گوش بده و تکرار کن.",shadow);return;}
   int overlap=Voice.overlap(shadow,words.en);
   if(overlap>=85){shadow="";cue("واژه‌ها خوب منتقل شدن. برگردیم به گفتگو.","");}
   else cue("همهٔ واژه‌ها رو نشنیدم. دوباره بگو یا بگو ادامه بده.",shadow);
   return;
  }
  if(act!=Voice.Act.TALK){handle(act,words.control);return;}
  if(askWord){
   if(!words.en.isEmpty()&&words.en.split(" ").length<=5)remember(words.en);else cue("یک بار دیگه فقط واژه انگلیسی رو بگو.","");
   return;
  }
  if(!reviewWord.isEmpty()||l.done||(words.mixed.isEmpty()&&clip==null))return;

  if(hold)return;
  retries=0;
  String text=words.mixed;
  if(brain==null&&!l.fa&&!words.en.isEmpty()&&!text.matches(".*[a-z].*"))text=words.en;
  if(brain!=null&&!words.en.isEmpty()&&!words.fa.isEmpty()&&(!words.fa.equals(text)&&!words.en.equals(text)||words.fa.matches("^(من|ما|تو|شما|اون) .+")&&!words.fa.equals(text))){
   alternatives="\nASR alternatives for this same utterance (may be incorrect): "+words.fa+" | "+words.en;
  }
  if(brain!=null&&clip!=null&&sendAudio){request(text.isEmpty()?"[unclear]":text,clip);return;}
  answer(text);
 }
 void handle(Voice.Act act,String raw){
  switch(act){
   case STOP: closed=true;disarm();cancel();stopSelf();return;
   case HOLD: hold=true;cue("مکث کردم.","");return;
   case GO:
    if(hold){hold=false;if(!shadow.isEmpty()){cue("همین رو تکرار کن.",shadow);return;}if(!reviewWord.isEmpty()){review(reviewWord);return;}if(askWord){cue("واژه انگلیسی رو بگو.","");return;}}
    askWord=false;reviewWord="";play();return;
   case CANCEL:hold=false;askWord=false;reviewWord="";play();return;
   case REPEAT:if(askWord){cue("واژه انگلیسی رو بگو.","");return;}if(!reviewWord.isEmpty())review(reviewWord);else play();return;
   case RETRY:if(brain!=null&&!lastRetry.isEmpty())request(lastRetry);else play();return;
   case FINISH:if(l.done)storeLesson();else cue("تمرین هنوز تموم نشده.","");return;
   case LINE:reviewWord="";remember(l.e);return;
   case WORD:
    String term=Voice.explicit(raw);
    if(term.isEmpty())term=Voice.word(l.e);
    if(term.isEmpty())term=Voice.word(l.heard);
    reviewWord="";
    if(!term.isEmpty())remember(term);
    else{askWord=true;cue("کدوم واژه؟ فقط خود کلمه رو به انگلیسی بگو.","");}
    return;
   case REVIEW:
    askWord=false;String word=cards.earliest(Long.MAX_VALUE);
    if(word.isEmpty())cue("هنوز واژه‌ای ذخیره نکردی.","");else review(word);
    return;
   case GOOD:case AGAIN:
    if(reviewWord.isEmpty()){cue("برای شروع مرور، بگو مرور کن.","");return;}
    boolean good=act==Voice.Act.GOOD;
    cards.rate(reviewWord,good,System.currentTimeMillis());persist();reviewWord="";
    cue(good?"آفرین. نوبت بعدی مرور رو عقب بردم.":"دوباره ده دقیقه دیگه یادآوری می‌کنم.","");return;
   case SHADOW:
    shadow=Voice.phrase(l.e);
    if(shadow.isEmpty()){cue("هنوز جملهٔ انگلیسی نداریم.","");return;}
    askWord=false;reviewWord="";cue("گوش بده و تکرار کن. برای برگشت بگو ادامه بده.",shadow);return;
   case LEVEL:beginPlacement();return;
   case NEXT:if(brain!=null){request("لطفاً موضوع بعدی رو شروع کن");return;}if(l.stage>=2&&!l.done)l.advance();play();return;
   default:cue("برای ذخیره بگو این کلمه رو ذخیره کن. برای مرور بگو مرور کن. برای توقف کوتاه بگو فرشته مکث. برای برگشت بگو فرشته ادامه بده.","");
  }
 }
 static Talk live;
 static Runnable ui;
 Lesson l; String status="آماده‌سازی صدا",note="";
 Handler h=new Handler(Looper.getMainLooper());
 TextToSpeech t; SpeechRecognizer rec; AudioManager sound; AudioFocusRequest focus;
 volatile boolean hearing,sendAudio;boolean paused,ready,waiting; int gen,miss;
 public IBinder onBind(Intent x){return null;}
 void show(String s){status=s;if(ui!=null)ui.run();}
 public int onStartCommand(Intent x,int f,int id){
 if(x==null||"end".equals(x.getAction())){stopSelf();return START_NOT_STICKY;}
 if(l!=null)return START_NOT_STICKY;
 prefs=x.getStringExtra("prefs");offline=x.getBooleanExtra("offline",false);if(x.getBooleanExtra("ai",false)&&Brain.online())brain=new Brain();live=this;l=new Lesson(x.getIntExtra("topic",0));int n=x.getIntExtra("review",-1);if(n>=0)l.startReview(n);
 if(brain!=null){lang=Languages.safe(x.getIntExtra("lang",0));brain.language=lang;l.e=Languages.hello[lang];}
 if(n<0)l.p=Persian.HELLO;
 if(brain!=null){
  brain.coach.opening=true;brain.coach.exam=x.getBooleanExtra("placement",false);
  brain.coach.junior=x.getBooleanExtra("junior",false);
  brain.coach.prior=getSharedPreferences(prefs,0).getString("level"+lang,"");
  brain.coach.progress=new Progress(getSharedPreferences(prefs,0).getString("progress"+lang,"{}"));
  brain.coach.style=x.getStringExtra("style");
  sendAudio=lang==0&&brain.google&&x.getBooleanExtra("voice",false);
  l.p="";l.e="";
 }
 NotificationManager nm=getSystemService(NotificationManager.class);
 nm.createNotificationChannel(new NotificationChannel("talk","گپ با فرشته",NotificationManager.IMPORTANCE_LOW));
 PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,Talk.class).setAction("end"),PendingIntent.FLAG_IMMUTABLE);
 startForeground(5,new Notification.Builder(this,"talk").setSmallIcon(R.drawable.wing).setContentTitle("فرشته • جلسهٔ صوتی").setOngoing(true).setContentText(lang==0?"فارسی و انگلیسی • برای توقف بگو پایان جلسه":"تمرین زبان").setContentIntent(PendingIntent.getActivity(this,0,new Intent(this,Main.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_IMMUTABLE)).addAction(new Notification.Action.Builder(null,"پایان",stop).build()).build());
 sound=getSystemService(AudioManager.class);
 store=getSharedPreferences(prefs,0);cards=new Cards(store.getString(Cards.KEY,"[]"));
 headset=new Headset(sound);
 wake=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"Angel:session");
 wake.setReferenceCounted(false);
 focus=new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT).setOnAudioFocusChangeListener(v->{if(v<0){boolean resume=v!=AudioManager.AUDIOFOCUS_LOSS;pause("صدا متوقف شد");if(resume&&!closed)timer.postDelayed(this::recover,2500);}}).build();
 show(status);
 TextToSpeech.OnInitListener init=code->{if(live!=this)return;
 ready=code==TextToSpeech.SUCCESS;
 if(!ready){if(!paused&&gen==0)play();return;}
 if(persian.headset)t.setAudioAttributes(new AudioAttributes.Builder().setUsage(2).setContentType(1).build());t.setSpeechRate(.91f);
 t.setOnUtteranceProgressListener(new UtteranceProgressListener(){
 public void onStart(String s){}
 public void onDone(String s){h.post(()->next(s));}
 public void onError(String s){h.post(()->{if(s!=null&&s.startsWith(gen+"-"))voiceFailed(s);});}
 });
 if(!paused&&gen==0)play();};
 String engine=null;
 if(store.getBoolean("preferSpeech",true)){
  try{getPackageManager().getApplicationInfo("com.google.android.tts",0);engine="com.google.android.tts";}catch(Exception ignored){}
 }
 t=new TextToSpeech(this,init,engine);
 if(!paused&&gen==0)play();
 return START_NOT_STICKY;}
 void recover(){
  if(closed||!paused||live!=this)return;
  if(sound.getMode()!=AudioManager.MODE_NORMAL){timer.postDelayed(this::recover,3000);return;}
  play();
 }
 void cancel(){cueFa=cueEn="";localMic.cancel();persian.stop();gen++;waiting=false;hearing=false;h.removeCallbacksAndMessages(null);if(rec!=null){rec.cancel();rec.destroy();rec=null;}if(t!=null)t.stop();}
 void pause(String s){disarm();paused=true;cancel();sound.abandonAudioFocusRequest(focus);show(s);}
 void play(){
 if(closed)return;cancel();paused=false;if(lang==0&&!initialized){show("آماده‌سازی شنیدن فارسی و انگلیسی…");arm();return;}if(sound.requestAudioFocus(focus)!=AudioManager.AUDIOFOCUS_REQUEST_GRANTED){pause("صدا در دسترس نیست");return;}
 if(brain!=null&&brain.coach.opening){request("شروع گفتگو");return;}
 show("فرشته می‌گه");
 say(true);}
 void say(boolean fa){
 String key=gen+(fa?"-fa":"-en");
 if(cueFa.isEmpty()&&(fa?l.p:l.e).isEmpty()){h.post(()->next(key));return;}
 if(fa){persian.speak(getApplicationContext(),cueFa.isEmpty()?l.p:cueFa,()->next(key),()->systemVoice(true,key));return;}
 if(lang==0&&cueFa.isEmpty()&&(brain==null||brain.turns==0)){
  persian.english(getApplicationContext(),l.e,()->next(key),()->systemVoice(false,key));return;
 }
 systemVoice(false,key);}
 boolean selectVoice(Locale locale){
  if(!ready||t.setLanguage(locale)<0)return false;
  if(!offline&&lang!=0)return true;
  android.speech.tts.Voice current=t.getVoice();
  if(current!=null&&!current.isNetworkConnectionRequired())return true;
  Set<android.speech.tts.Voice> voices=t.getVoices();
  if(voices!=null)for(android.speech.tts.Voice voice:voices){
   if(!voice.isNetworkConnectionRequired()&&locale.getLanguage().equals(voice.getLocale().getLanguage())&&t.setVoice(voice)==TextToSpeech.SUCCESS)return true;
  }
  return false;
 }
 void systemVoice(boolean fa,String key){
 if(!selectVoice(fa?new Locale("fa","IR"):Locale.forLanguageTag(Languages.tag[lang]))||t.speak(fa?(cueFa.isEmpty()?l.p:cueFa):(cueFa.isEmpty()?l.e:cueEn),TextToSpeech.QUEUE_FLUSH,null,key)<0){
 voiceFailed(key);}}
 void voiceFailed(String key){
  if(lang==0&&key.endsWith("-en")){
   persian.dynamicEnglish(getApplicationContext(),cueFa.isEmpty()?l.e:cueEn,()->next(key),()->{note="پخش انگلیسی در دسترس نیست";next(key);});
  }else{note="پخش صدا در دسترس نیست";h.post(()->next(key));}
 }
 void next(String key){if(paused||!key.startsWith(gen+"-"))return;
 if(!cueFa.isEmpty()){
  if(key.endsWith("fa")&&!cueEn.isEmpty()){say(false);return;}
  cueFa=cueEn="";h.postDelayed(this::ears,220);return;
 }
 if(key.endsWith("fa")){say(false);return;}
 if(l.done&&lang==0){cue("اگر خودت جواب دادی، برای ثبت تمرین بگو خودم بودم. یا بگو پایان جلسه.","");return;}
 if(l.done){pause("گپ امروز تموم شد");return;}
 if(l.stage==4){h.postDelayed(()->{l.advance();play();},600);return;}
 if(lang==0)h.postDelayed(this::ears,230);else h.postDelayed(this::listen,420);}
 void listenLocally(){
  if(rec!=null){rec.cancel();rec.destroy();rec=null;}
  usingLocal=true;hearing=false;show("آماده‌سازی میکروفون…");
  localMic.listen(getApplicationContext(),l.fa,()->{hearing=true;show("گوش می‌دم • "+(l.fa?"فارسی":"انگلیسی"));},text->{
   if(text.isEmpty()){onError(7);return;}hearing=false;answer(text);
  },()->pause("شنیدن صدا ممکن نیست"));
 }
 void listen(){
 usingLocal=false;
 if(!paused&&(offline||!SpeechRecognizer.isRecognitionAvailable(this))&&(l.fa||lang==0)){listenLocally();return;}
 if(paused)return;
 if(!SpeechRecognizer.isRecognitionAvailable(this)){pause("تشخیص گفتار موجود نیست. می‌تونی تایپ کنی.");return;}
 try{
 if(offline){
 if(Build.VERSION.SDK_INT<31||!SpeechRecognizer.isOnDeviceRecognitionAvailable(this)){pause("تشخیص محلی نصب نیست. از پاسخ متنی استفاده کن.");return;}
 rec=SpeechRecognizer.createOnDeviceSpeechRecognizer(this);
 }else rec=SpeechRecognizer.createSpeechRecognizer(this);rec.setRecognitionListener(this);
 Intent in=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM).putExtra(RecognizerIntent.EXTRA_LANGUAGE,l.fa?"fa-IR":Languages.tag[lang]).putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,1);
 hearing=true;show(l.fa?"گوش می‌دم • فارسی":"گوش می‌دم • "+Languages.label[lang]);rec.startListening(in);
 }catch(Exception e){if(l.fa||lang==0)listenLocally();else pause("میکروفون آماده نیست");}}
 void answer(String raw){
 String s=raw.trim().toLowerCase(Locale.ROOT).replaceAll("[.!؟?]","");
 if(lang==0&&ear!=null&&Voice.command(s)!=Voice.Act.TALK){handle(Voice.command(s),s);return;}
 if(l.done)return;if(s.isEmpty()){pause("پاسخ واضح نبود");return;}miss=0;
 if(s.equals("stop")||s.equals("پایان")||s.equals("خداحافظ")){stopSelf();return;}
 if(s.equals("pause")||s.equals("صبر کن")){pause("مکث");return;}
 if(s.equals("repeat")||s.equals("تکرار")){play();return;}
 if(s.equals("فارسی")||s.equals("persian")||s.equals("english")||s.equals("انگلیسی")){l.fa=preferFa=s.equals("فارسی")||s.equals("persian");play();return;}
 if(brain!=null){

 if(s.equals("finish")||s.equals("تمام")){stopSelf();return;}
 request(raw);return;}
 if(l.stage==4)l.advance();else l.reply(s);play();}
 void beginPlacement(){
  if(brain==null){cue("برای تعیین سطح، از صفحهٔ مکالمه شروع کن.","");return;}
  brain.coach.scores.clear();brain.coach.exam=true;brain.coach.opening=true;askWord=false;reviewWord="";
  request("شروع تعیین سطح");
 }
 boolean intent(org.json.JSONObject out){
  String action=out.optString("action");
  if(lang!=0||ear==null||action.equals("talk")||action.isEmpty())return false;
  switch(action){
   case "hold": handle(Voice.Act.HOLD,"");break;
   case "stop": handle(Voice.Act.STOP,"");break;
   case "go": handle(Voice.Act.GO,"");break;
   case "review": handle(Voice.Act.REVIEW,"");break;
   case "repeat": handle(Voice.Act.REPEAT,"");break;
   case "level": beginPlacement();break;
   case "save_word":
    String term=out.optString("term","").trim();
    if(!term.isEmpty()&&term.length()<90)remember(term);else handle(Voice.Act.WORD,"");
    break;
   case "save_sentence":handle(Voice.Act.LINE,"");break;
   default:return false;
  }
  return true;
 }
 void request(String raw){request(raw,null);}
 void request(String raw,byte[] audio){if(!lastRetry.isEmpty()&&!lastRetry.equals(raw)&&!raw.equals("شروع تعیین سطح"))brain.coach.opening=false;lastRetry=raw;
 cancel();final int id=gen;waiting=true;paused=false;l.heard=brain.coach.opening?"":raw;note="";
 show("در حال دریافت پاسخ…");
 final String input=raw+alternatives;alternatives="";
 new Thread(()->{try{
 org.json.JSONObject out=brain.say(input,Lesson.themes[l.topic],audio);
 h.post(()->{if(id!=gen||live!=this)return;
 lastRetry="";
 if(!brain.coach.opening){
  if(!out.optString("heard").trim().isEmpty())l.heard=out.optString("heard");
  if(intent(out))return;
  if(brain.coach.progress.observe(out))store.edit().putString("progress"+lang,brain.coach.progress.toString()).apply();
 }
 String band=brain.coach.assess(out);brain.coach.opening=false;
 l.p=out.optString("fa");l.e=out.optString("en");l.fa=preferFa;l.stage=2;
 if(!band.isEmpty()){
  store.edit().putString("level"+lang,band).apply();
  l.p="سطح تقریبی تو "+band+" هست. "+l.p;note=Coach.title(band);
 }else note=out.optBoolean("textFallback")?"این نوبت از متن استفاده شد":"";
 play();});
 }catch(Exception e){h.post(()->{if(id==gen&&live==this){if(lang==0&&ear!=null)cue(Brain.err(e)+"، می‌تونی بگی دوباره بفرست.","");else{note=Brain.err(e);pause("مکث • پاسخ دریافت نشد");}}});}
 }).start();}
 public void onResults(Bundle b){if(!hearing)return;ArrayList<String>a=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);if(a==null||a.isEmpty()||a.get(0).trim().isEmpty()){onError(7);return;}answer(a.get(0));}
 public void onError(int err){if(!hearing)return;hearing=false;
 if(!usingLocal&&(l.fa||lang==0)&&err!=6&&err!=7&&err!=9){listenLocally();return;}
 if((err==6||err==7)&&++miss<2){show("یه بار دیگه گوش می‌دم");h.postDelayed(this::play,750);}else pause(err==9?"مجوز میکروفون را در تنظیمات گوشی فعال کن":err==12||err==13?"زبان گفتار گوشی در دسترس نیست":err==1||err==2?"ارتباط با سرویس گفتار قطع شد":err==3||err==8?"میکروفون در دسترس نیست":"صدا واضح نرسید • "+err);}
 public void onReadyForSpeech(Bundle b){} public void onBeginningOfSpeech(){} public void onRmsChanged(float r){} public void onBufferReceived(byte[] b){} public void onEndOfSpeech(){} public void onPartialResults(Bundle b){} public void onEvent(int e,Bundle b){}
 public void onDestroy(){closed=true;disarm();if(prefs!=null)getSharedPreferences(prefs,0).edit().remove("pending").apply();cancel();localMic.close();if(t!=null)t.shutdown();if(focus!=null)sound.abandonAudioFocusRequest(focus);live=null;if(ui!=null)ui.run();super.onDestroy();}
}
