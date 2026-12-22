package ai.fereshteh;
import android.content.*;
import android.net.Uri;
import android.graphics.*;
import android.media.ExifInterface;
import java.io.*;
import com.googlecode.tesseract.android.TessBaseAPI;
class Reader{
 static synchronized String read(Context c,Uri uri,boolean en,int max)throws Exception{
  File folder=new File(c.getFilesDir(),"tessdata");folder.mkdirs();
  for(String tag:new String[]{"eng","fas"}){
   String name=tag+".traineddata"; File f=new File(folder,name);
   if(!f.exists()){
    File tmp=new File(folder,name+".tmp");
    try(InputStream in=c.getAssets().open(name);FileOutputStream out=new FileOutputStream(tmp)){
     byte[] b=new byte[32768];int n;while((n=in.read(b))>0)out.write(b,0,n);}
    if(!tmp.renameTo(f))throw new IOException();
   }
  }
  ContentResolver r=c.getContentResolver();int rotate=0;
  try(InputStream in=r.openInputStream(uri)){int x=new ExifInterface(in).getAttributeInt(ExifInterface.TAG_ORIENTATION,1);rotate=x==6?90:x==3?180:x==8?270:0;}catch(IOException ignored){}
  BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
  try(InputStream in=r.openInputStream(uri)){BitmapFactory.decodeStream(in,null,o);}
  o.inJustDecodeBounds=false;o.inSampleSize=1;o.inPreferredConfig=Bitmap.Config.ARGB_8888;
  while(Math.max(o.outWidth,o.outHeight)/o.inSampleSize>max)o.inSampleSize*=2;
  Bitmap pic;try(InputStream in=r.openInputStream(uri)){pic=BitmapFactory.decodeStream(in,null,o);}
  if(pic==null)throw new IOException();
  if(rotate!=0){Matrix m=new Matrix();m.postRotate(rotate);Bitmap fixed=Bitmap.createBitmap(pic,0,0,pic.getWidth(),pic.getHeight(),m,true);pic.recycle();pic=fixed;}
  TessBaseAPI api=new TessBaseAPI();
  try{if(!api.init(c.getFilesDir().getAbsolutePath(),en?"eng+fas":"fas+eng"))throw new IOException();
   api.setImage(pic);return api.getUTF8Text().trim();
  }finally{api.recycle();pic.recycle();}
 }
}
