package ai.fereshteh;
import android.graphics.*;
import android.view.View;
import android.content.Context;
final class Sky extends View {
 final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 final boolean night;
 Sky(Context context,boolean dark){super(context);night=dark;}
 void oval(Canvas c,int color,float x,float y,float w,float h,float a){
  c.save();c.rotate(a,x,y);p.setColor(color);c.drawOval(x-w,y-h,x+w,y+h,p);c.restore();
 }
 void star(Canvas c,float x,float y,float r,int col){
  Path s=new Path();s.moveTo(x,y-r);s.quadTo(x,y,x+r*.78f,y);s.quadTo(x,y,x,y+r);s.quadTo(x,y,x-r*.78f,y);s.quadTo(x,y,x,y-r);p.setColor(col);c.drawPath(s,p);
 }
 protected void onDraw(Canvas c){
  float w=getWidth(),h=getHeight();
  p.setShader(new LinearGradient(0,0,w,h,night?new int[]{0xff20346a,0xff514090,0xff9a658c}:new int[]{0xff9ddffc,0xffc9ceff,0xffffd6c0},null,Shader.TileMode.CLAMP));
  c.drawRoundRect(0,0,w,h,h*.16f,h*.16f,p);p.setShader(null);
  c.save();Path clip=new Path();clip.addRoundRect(new RectF(0,0,w,h),h*.16f,h*.16f,Path.Direction.CW);c.clipPath(clip);
  int cloud=night?0x25e5efff:0x80ffffff;
  for(int i=0;i<2;i++){
   float sx=i==0?0:w,dir=i==0?1:-1;
   oval(c,cloud,sx,h*.95f,w*.2f,h*.30f,0);oval(c,cloud,sx+dir*w*.2f,h*1.04f,w*.18f,h*.22f,0);
  }
  c.translate(w/2,h/2);float scale=Math.min(w/300,h/180);c.scale(scale,scale);
  star(c,-95,-46,12,-1);star(c,87,-20,14,0xfffff6ae);star(c,119,19,7,-1);star(c,-72,40,8,0xffffefa0);
  oval(c,0x22404d98,1,69,48,5,0);
  for(int i:new int[]{-1,1}){
   c.save();c.scale(i,1);
   oval(c,0xff5495f0,53,12,35,13,-34);oval(c,0xff9ceafa,57,4,33,12,-27);oval(c,0xffffffff,60,-5,37,12,-35);
   oval(c,0xffffad44,18,54,11,6,-10);
   c.restore();
  }
  oval(c,0xffd8e8ff,0,18,45,40,0);oval(c,-1,0,9,46,44,0);
  oval(c,-1,-9,-32,17,6,32);oval(c,-1,6,-34,15,6,-33);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(5);oval(c,0xffffb323,0,-55,32,8,-5);
  p.setStyle(Paint.Style.FILL);
  for(int i:new int[]{-1,1}){
   oval(c,0xff213966,18*i,1,5,7,0);oval(c,-1,18*i+1,-2,1.8f,2,0);oval(c,0xffffa793,29*i,12,8,4,0);
  }
  oval(c,0xffff843b,0,10,7,5,0);
  p.setColor(0xff5962de);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(5);
  c.drawArc(new RectF(-47,-41,47,39),179,182,false,p);p.setStyle(Paint.Style.FILL);
  for(int i:new int[]{-1,1}){oval(c,0xff5848bf,i*46,6,10,17,0);oval(c,0xff846cff,i*49,5,7,13,0);}
  for(int i=-3;i<=3;i++){float a=new int[]{3,6,4,10,6,4,3}[i+3];oval(c,0xff2988d4,i*5,35,1.8f,a,0);}
  c.restore();
 }
}
