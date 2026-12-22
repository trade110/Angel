package ai.fereshteh;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.media.*;
import android.media.projection.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import org.json.JSONObject;
import org.vosk.Model;
import org.vosk.Recognizer;
import java.util.concurrent.*;
import java.io.File;
public class Captions extends Service {
 static volatile Captions active;
 static Runnable changed;
 final Handler ui=new Handler(Looper.getMainLooper());
 final ThreadPoolExecutor translate=new ThreadPoolExecutor(1,1,0,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<Runnable>(1),new ThreadPoolExecutor.DiscardOldestPolicy());
 volatile boolean closed;
 volatile long retryAt;
 TextView raw,sub;
 final java.util.concurrent.atomic.AtomicLong latest=new java.util.concurrent.atomic.AtomicLong();
 final Runnable clearPair=()->{if(!closed&&sub!=null)sub.setText("");};
 final Runnable expire=()->{if(!closed&&raw!=null)raw.setText("…");};
 void pair(String text){
  if(closed)return;
  ui.removeCallbacks(clearPair);sub.setText(text);ui.postDelayed(clearPair,6500);
 }
 boolean english,top;
 volatile Brain model;
 Thread worker;
 MediaProjection projection;
 WindowManager wm; WindowManager.LayoutParams layout;
 LinearLayout box;
 int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
 public IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent i,int flags,int id){
  if(i==null||"stop".equals(i.getAction())||Build.VERSION.SDK_INT<29){stopSelf();return START_NOT_STICKY;}
  if(active!=null)return START_NOT_STICKY;
  try{
   NotificationManager nm=getSystemService(NotificationManager.class);
   nm.createNotificationChannel(new NotificationChannel("caption","زیرنویس زنده",NotificationManager.IMPORTANCE_LOW));
   PendingIntent stop=PendingIntent.getService(this,6,new Intent(this,Captions.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE);
   Notification n=new Notification.Builder(this,"caption").setSmallIcon(R.drawable.wing).setOngoing(true)
     .setContentTitle("فرشته • زیرنویس زنده").setContentText("پردازش صدای رسانه • برای پایان لمس کن")
     .setContentIntent(stop).addAction(new Notification.Action.Builder(null,"پایان",stop).build()).build();
   startForeground(6,n,android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
   Intent consent=i.getParcelableExtra("consent");
   projection=getSystemService(MediaProjectionManager.class).getMediaProjection(Activity.RESULT_OK,consent);
   projection.registerCallback(new MediaProjection.Callback(){public void onStop(){stopSelf();}},ui);
   english=i.getBooleanExtra("english",true);
   if(i.getBooleanExtra("translate",false)&&Brain.online())model=new Brain();
   overlay();active=this;if(changed!=null)changed.run();
   worker=new Thread(this::decode,"FereshtehAudio");worker.start();
  }catch(Exception|LinkageError e){fail("اجازهٔ دریافت صدا یا پنجرهٔ شناور را بررسی کن.");}
  return START_NOT_STICKY;
 }
 TextView label(String s,int size,int color){
  TextView t=new TextView(this);t.setTypeface(Typeface.createFromAsset(getAssets(),"vazir.ttf"));
  t.setText(s);t.setTextColor(color);t.setTextSize(size);t.setGravity(Gravity.CENTER);t.setPadding(dp(6),dp(3),dp(6),dp(3));return t;
 }
 void overlay(){
  wm=getSystemService(WindowManager.class);
  layout=new WindowManager.LayoutParams(-1,-2,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL|WindowManager.LayoutParams.FLAG_SECURE,PixelFormat.TRANSLUCENT);
  layout.gravity=Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL;layout.y=dp(38);
  box=new LinearLayout(this);box.setOrientation(1);
  GradientDrawable bg=new GradientDrawable();bg.setCornerRadius(dp(16));bg.setColor(0xf0201b24);box.setBackground(bg);
  LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER);
  TextView move=label("↕  جابه‌جایی",13,0xffadead9),stop=label("×  پایان",14,0xffffd6a2);
  move.setOnClickListener(v->{top=!top;layout.gravity=(top?Gravity.TOP:Gravity.BOTTOM)|Gravity.CENTER_HORIZONTAL;wm.updateViewLayout(box,layout);});
  stop.setOnClickListener(v->stopSelf());
  row.addView(move,new LinearLayout.LayoutParams(0,dp(38),1));row.addView(stop,new LinearLayout.LayoutParams(0,dp(38),1));box.addView(row,-1,-2);
  raw=label("آماده‌سازی زیرنویس…",18,Color.WHITE);sub=label("",17,0xff90f9ce);
  raw.setMaxLines(3);sub.setMaxLines(5);box.addView(raw,-1,-2);box.addView(sub,-1,-2);
  sub.setVisibility(model==null?View.GONE:View.VISIBLE);wm.addView(box,layout);
 }
 void fail(String message){ui.post(()->{if(!closed){Toast.makeText(this,message,1).show();stopSelf();}});}
 void display(String s){ui.post(()->{if(!closed){ui.removeCallbacks(expire);raw.setText(CaptionLogic.tail(s,105));ui.postDelayed(expire,6500);}});}
 void line(String s){
  if(s.isEmpty())return;
  display(s);
  long seq=latest.incrementAndGet();
  Brain target=model;long time=SystemClock.elapsedRealtime();
  if(target==null||closed||time<retryAt)return;
  translate.execute(()->{
   if(closed||!CaptionLogic.current(seq,latest.get(),SystemClock.elapsedRealtime()-time)||SystemClock.elapsedRealtime()<retryAt)return;
   try{
    String response=target.translate(s,english);
    ui.post(()->{if(!closed&&CaptionLogic.current(seq,latest.get(),SystemClock.elapsedRealtime()-time))pair("✓ "+CaptionLogic.tail(s,62)+"\n"+CaptionLogic.tail(response,110));});
   }catch(Exception ex){
    retryAt=SystemClock.elapsedRealtime()+30000;
    ui.post(()->{if(!closed&&seq==latest.get())pair(Brain.err(ex)+" • مکث ۳۰ ثانیه‌ای ترجمه");});
   }
  });
 }
 void decode(){
  AudioRecord audio=null;
  try{
   String name=english?"en015":"fa042";
   File path=CaptionLogic.install(getNoBackupFilesDir(),name,getAssets().open(name+".zip"));
   if(closed)return;
   try(Model speech=new Model(path.getPath());Recognizer rec=new Recognizer(speech,16000f)){
    if(closed)return;
    AudioPlaybackCaptureConfiguration cfg=new AudioPlaybackCaptureConfiguration.Builder(projection)
      .addMatchingUsage(AudioAttributes.USAGE_MEDIA).addMatchingUsage(AudioAttributes.USAGE_GAME)
      .addMatchingUsage(AudioAttributes.USAGE_UNKNOWN).excludeUid(android.os.Process.myUid()).build();
    AudioFormat fmt=new AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT)
      .setSampleRate(16000).setChannelMask(AudioFormat.CHANNEL_IN_MONO).build();
    audio=new AudioRecord.Builder().setAudioPlaybackCaptureConfig(cfg).setAudioFormat(fmt)
      .setBufferSizeInBytes(Math.max(64000,AudioRecord.getMinBufferSize(16000,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT)*4)).build();
    audio.startRecording();
    if(audio.getRecordingState()!=AudioRecord.RECORDSTATE_RECORDING)throw new IllegalStateException();
    display("فیلم یا آهنگ رو پخش کن");
    short[] pcm=new short[1600];int since=0,silence=0;String last="";
    while(!closed){
     int n=audio.read(pcm,0,pcm.length,AudioRecord.READ_BLOCKING);
     if(n<0)throw new IllegalStateException();if(n==0){Thread.sleep(20);continue;}
     since+=n;silence=CaptionLogic.audible(pcm,n)?0:silence+n;
     boolean end=rec.acceptWaveForm(pcm,n);
     if(end||since>=16000*7){
      String s=new JSONObject(end?rec.getResult():rec.getFinalResult()).optString("text").trim();
      if(!end)rec.reset();
      if(!closed)line(s);since=0;last="";
     }else if(since%3200<n){
      String s=new JSONObject(rec.getPartialResult()).optString("partial").trim();
      if(!s.isEmpty()&&!s.equals(last)){display(s);last=s;}
     }
     if(silence>=128000&&silence-n<128000){
      latest.incrementAndGet();translate.getQueue().clear();display("صدایی نرسید • پخش و اجازهٔ برنامهٔ پخش‌کننده رو بررسی کن");
      ui.post(()->{if(!closed)sub.setText("");});
     }
    }
   }
  }catch(Exception|LinkageError|OutOfMemoryError e){if(!closed)fail("زیرنویس شروع نشد. فضای خالی، مجوز و سازگاری گوشی رو بررسی کن.");}
  finally{if(audio!=null){try{audio.stop();}catch(Exception ignored){}audio.release();}}
 }
 public void onDestroy(){
  closed=true;latest.incrementAndGet();ui.removeCallbacksAndMessages(null);if(worker!=null)worker.interrupt();translate.shutdownNow();
  if(projection!=null)projection.stop();
  if(box!=null&&box.isAttachedToWindow())wm.removeViewImmediate(box);
  if(active==this)active=null;if(changed!=null)changed.run();super.onDestroy();
 }
}
