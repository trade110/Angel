package ai.fereshteh;
import android.content.*;
import android.os.*;
import android.media.*;
import android.media.audiofx.AcousticEchoCanceler;
import java.io.*;
import org.vosk.Model;
import org.vosk.Recognizer;
import org.json.JSONObject;
final class OpenEar {
 private final Handler main=new Handler(Looper.getMainLooper());
 private final Talk owner;
 private volatile boolean stopped;
 volatile int turn;
 volatile boolean preferFa=true;
 volatile long speechAt;
 OpenEar(Talk service){owner=service;}
 void start(){new Thread(this::run,"Angel-dual").start();}
 void close(){stopped=true;}
 Model model(String id)throws Exception{
  File d=CaptionLogic.install(owner.getNoBackupFilesDir(),id,owner.getAssets().open(id+".zip"));
  return new Model(d.getPath());
 }
 void run(){
  AudioRecord mic=null;AcousticEchoCanceler echo=null;
  try(BufferedReader reader=new BufferedReader(new InputStreamReader(owner.getAssets().open("voice-commands.json"),"UTF-8"));
      Model fa=model("fa042");Model en=model("en015");
      Recognizer f=new Recognizer(fa,16000f);Recognizer e=new Recognizer(en,16000f);
      Recognizer g=new Recognizer(fa,16000f,reader.readLine())){
   if(stopped)return;
   f.setWords(true);e.setWords(true);g.setWords(true);
   int cap=AudioRecord.getMinBufferSize(16000,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT);
   mic=new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION,16000,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(cap*4,96000));
   try{if(AcousticEchoCanceler.isAvailable()){echo=AcousticEchoCanceler.create(mic.getAudioSessionId());if(echo!=null)echo.setEnabled(true);}}catch(Exception ignored){}
   if(stopped)return;
   mic.startRecording();if(mic.getRecordingState()!=AudioRecord.RECORDSTATE_RECORDING)throw new IOException();
   main.post(()->{if(!stopped)owner.earReady();});
   int id=turn,samples=0;
   java.nio.ByteBuffer clip=java.nio.ByteBuffer.allocate(640000).order(java.nio.ByteOrder.LITTLE_ENDIAN);
   short[] block=new short[1600];double floor=100;
   while(!stopped){
    int n=mic.read(block,0,block.length);if(n<=0)throw new IOException();
    if(id!=turn){id=turn;f.reset();e.reset();g.reset();samples=0;clip.clear();}
    long energy=0;for(int i=0;i<n;i++)energy+=(long)block[i]*block[i];
    double rms=Math.sqrt((double)energy/n);
    if(rms>Math.max(180,floor*2.4))speechAt=SystemClock.elapsedRealtime();
    floor=.96*floor+.04*Math.min(rms,3*floor+20);
    if(owner.sendAudio&&owner.hearing&&!owner.hold&&clip.remaining()>=2*n)for(int k=0;k<n;k++)clip.putShort(block[k]);
    samples+=n;
    boolean endFa=f.acceptWaveForm(block,n),endEn=e.acceptWaveForm(block,n);
    g.acceptWaveForm(block,n);
    if(!endFa&&!endEn&&samples<320000)continue;
    boolean voiced=SystemClock.elapsedRealtime()-speechAt<2500;
    samples=0;
    final byte[] audio=voiced&&clip.position()>6400?java.util.Arrays.copyOf(clip.array(),clip.position()):null;
    clip.clear();
    JSONObject fj=new JSONObject(f.getResult()),ej=new JSONObject(e.getResult()),gj=new JSONObject(g.getResult());
    if(audio==null&&fj.optString("text").isEmpty()&&ej.optString("text").isEmpty()&&gj.optString("text").isEmpty())continue;
    Voice.Heard words=new Voice.Heard(fj,ej,gj,preferFa);
    final int event=id;
    main.post(()->{if(!stopped&&event==turn)owner.heard(words,audio);});
   }
  }catch(Exception|LinkageError|OutOfMemoryError ex){
   main.post(()->{if(!stopped)owner.micFailure();});
  }finally{if(echo!=null)echo.release();if(mic!=null)mic.release();}
 }
}
