package ai.fereshteh;
import android.content.Context;
import android.media.*;
import android.os.*;
import java.io.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import org.vosk.*;
import org.json.JSONObject;

// All recorder and model ownership stays on one thread. Only the current turn may update UI.
final class LocalMic {
 private final ExecutorService worker=Executors.newSingleThreadExecutor();
 private final Handler main=new Handler(Looper.getMainLooper());
 private volatile int generation;
 private Model model;
 private String loaded="";
 void cancel(){generation++;}
 void close(){cancel();worker.execute(()->{if(model!=null)model.close();});worker.shutdown();}
 void listen(Context context,boolean fa,Runnable ready,Consumer<String> result,Runnable failed){
  final int id=++generation;
  worker.execute(()->{
   AudioRecord recorder=null;
   try{
    String name=fa?"fa042":"en015";
    if(!name.equals(loaded)){
     if(model!=null){model.close();model=null;loaded="";}
     File dir=CaptionLogic.install(context.getNoBackupFilesDir(),name,context.getAssets().open(name+".zip"));
     model=new Model(dir.getPath());loaded=name;
    }
    if(generation!=id)return;
    try(Recognizer recognizer=new Recognizer(model,16000f)){
     int buffer=AudioRecord.getMinBufferSize(16000,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT);
     recorder=new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION,16000,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(32000,buffer*2));
     if(id!=generation)return;
     recorder.startRecording();
     if(recorder.getRecordingState()!=AudioRecord.RECORDSTATE_RECORDING)throw new IOException();
     main.post(()->{if(generation==id)ready.run();});
     short[] data=new short[1600];long end=SystemClock.elapsedRealtime()+14000;
     String text="";
     while(id==generation&&SystemClock.elapsedRealtime()<end){
      int n=recorder.read(data,0,data.length);if(n<=0)throw new IOException();
      if(recognizer.acceptWaveForm(data,n)){
       text=new JSONObject(recognizer.getResult()).optString("text").trim();if(!text.isEmpty())break;
      }
     }
     if(id!=generation)return;
     String answer=text.isEmpty()?new JSONObject(recognizer.getFinalResult()).optString("text").trim():text;
     main.post(()->{if(generation==id)result.accept(answer);});
    }
   }catch(Exception|LinkageError|OutOfMemoryError e){main.post(()->{if(generation==id)failed.run();});}
   finally{if(recorder!=null)recorder.release();}
  });
 }
}
