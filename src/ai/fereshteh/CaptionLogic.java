package ai.fereshteh;
import java.io.*;
import java.util.zip.*;
final class CaptionLogic {
 static boolean current(long request,long latest,long age){
  return request==latest && age>=0 && age<10000;
 }
 static boolean complete(File dir){
  if(dir.getName().equals("english1"))return new File(dir,"en_US-ljspeech-medium.onnx").length()>50000000L&&new File(dir,"tokens.txt").isFile()&&new File(dir,"espeak-ng-data/en_dict").isFile();
  if(dir.getName().equals("fa1"))return new File(dir,"fa_IR-amir-medium.onnx").length()>50000000L&&new File(dir,"tokens.txt").isFile()&&new File(dir,"espeak-ng-data/fa_dict").isFile();
  for(String name:new String[]{"am/final.mdl","conf/model.conf","graph/Gr.fst","graph/HCLr.fst"})
   if(new File(dir,name).length()==0)return false;
  return true;
 }
 static boolean audible(short[] pcm,int n){
  long sum=0;for(int i=0;i<n;i++)sum+=(long)pcm[i]*pcm[i];return n>0&&sum>n*16L;
 }
 static String tail(String s,int count){
  if(s.length()<=count)return s;
  int i=s.indexOf(' ',s.length()-count);
  return "… "+s.substring(i<0?s.length()-count:i+1);
 }
 static synchronized File install(File parent,String name,InputStream stream)throws IOException{
  File dir=new File(parent,name),marker=new File(dir,"complete");
  try(ZipInputStream z=new ZipInputStream(stream)){
   if(marker.isFile()&&complete(dir))return dir;
   if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException();
   if(marker.exists()&&!marker.delete())throw new IOException();
   String prefix=dir.getCanonicalPath()+File.separator;
   byte[] buf=new byte[65536];
   for(ZipEntry e;(e=z.getNextEntry())!=null;){
    if(e.isDirectory())continue;
    String path=e.getName();int slash=path.indexOf('/');
    if(slash<1)throw new IOException();
    File f=new File(dir,path.substring(slash+1));
    if(!f.getCanonicalPath().startsWith(prefix)||f.equals(marker))throw new IOException();
    f.getParentFile().mkdirs();
    try(OutputStream out=new FileOutputStream(f)){int n;while((n=z.read(buf))!=-1){if(Thread.currentThread().isInterrupted())throw new InterruptedIOException();out.write(buf,0,n);}}
   }
   if(!complete(dir))throw new IOException();
   marker.createNewFile();return dir;
  }
 }
}
