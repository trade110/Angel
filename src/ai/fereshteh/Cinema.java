package ai.fereshteh;
import android.view.View;
import android.graphics.*;
import android.content.Context;
final class Cinema extends View{
 final Paint p=new Paint(3);
 Cinema(Context c){super(c);}
 protected void onDraw(Canvas c){
  float w=getWidth(),h=getHeight();
  p.setShader(new LinearGradient(0,0,0,h,0xff9d67f5,0xffffb785,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);p.setShader(null);
  p.setColor(0xffffedaa);c.drawCircle(.72f*w,.31f*h,.18f*h,p);
  for(int i=0;i<3;i++){
   Path a=new Path();a.moveTo(0,h);
   for(int j=0;j<=6;j++)a.lineTo(w*j/6,h*(.32f+.13f*i+.24f*(1+(float)Math.sin(j*2+i*3))*.5f));
   a.lineTo(w,h);a.close();p.setColor(new int[]{0xffab5daf,0xff734b9d,0xff432e6b}[i]);c.drawPath(a,p);
  }
  p.setColor(0xffffffff);for(int i=1;i<11;i++)c.drawCircle(w*(i*.087f),h*(.06f+i%3*.07f),h*.008f,p);
  p.setColor(0xff302044);c.drawRect(0,h*.52f,w,h,p);
 }
}
