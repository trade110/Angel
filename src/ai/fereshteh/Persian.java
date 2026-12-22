package ai.fereshteh;
import android.content.Context;
import android.media.MediaPlayer;
import android.os.*;
import java.io.*;
import java.util.concurrent.*;
import com.k2fsa.sherpa.onnx.*;
final class Persian {
 static final String HELLO="سلام! من فرشته هستم. از آشنایی با شما خوشحالم. امروز چطوری؟";
 private static final ExecutorService worker=Executors.newSingleThreadExecutor();
 private static final OfflineTts[] engines=new OfflineTts[2];
 private final Handler main=new Handler(Looper.getMainLooper());
 private MediaPlayer player; boolean headset;
 private volatile int generation;
 void stop(){generation++;if(player!=null){player.release();player=null;}}
 void speak(Context app,String text,Runnable done,Runnable error){
  play(app,text,HELLO.equals(text)?"hello.wav":null,done,error);
 }
 void dynamicEnglish(Context app,String text,Runnable done,Runnable error){play(app,text,"",done,error);}
 void english(Context app,String text,Runnable done,Runnable error){
  play(app,text,"en/"+Integer.toHexString(text.hashCode())+".wav",done,error);
 }
 private void play(Context app,String text,String resource,Runnable done,Runnable error){
  stop();int ticket=generation;
  worker.execute(()->{
   if(ticket!=generation)return;
   File file=null;
   try{
    file=File.createTempFile("fa-",".wav",app.getCacheDir());
    if(resource!=null&&!resource.isEmpty()){
     try(InputStream in=app.getAssets().open(resource);OutputStream out=new FileOutputStream(file)){
      byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);
     }
    }else{
     int index=resource==null?0:1;
     if(engines[index]==null){
      String pack=index==0?"fa1":"english1";
      File dir=CaptionLogic.install(app.getNoBackupFilesDir(),pack,app.getAssets().open(pack+".zip"));
      String p=dir.getAbsolutePath()+"/";
      OfflineTtsConfig config=new OfflineTtsConfig();
      config.getModel().setNumThreads(2);
      OfflineTtsVitsModelConfig v=config.getModel().getVits();
      v.setModel(p+(index==0?"fa_IR-amir-medium.onnx":"en_US-ljspeech-medium.onnx"));v.setTokens(p+"tokens.txt");v.setDataDir(p+"espeak-ng-data");
      engines[index]=new OfflineTts(null,config);
     }
     if(ticket!=generation){file.delete();return;}
     GeneratedAudio audio=engines[index].generate(text,0,1.0f);
     if(audio.getSamples().length==0||!audio.save(file.getPath()))throw new IOException();
    }
    File path=file;
    main.post(()->{
     try{
      if(ticket!=generation)return;
      player=new MediaPlayer();if(headset)player.setAudioAttributes(new android.media.AudioAttributes.Builder().setUsage(2).setContentType(1).build());player.setDataSource(path.getPath());
      player.setOnCompletionListener(m->{if(ticket==generation){stop();done.run();}});
      player.setOnErrorListener((m,w,e)->{if(ticket==generation){stop();error.run();}return true;});
      player.setOnPreparedListener(m->{if(ticket==generation)m.start();});player.prepareAsync();
     }catch(Exception ex){stop();error.run();}finally{path.delete();}
    });
   }catch(Exception|LinkageError|OutOfMemoryError ex){
    if(file!=null)file.delete();main.post(()->{if(ticket==generation)error.run();});
   }
  });
 }
}
