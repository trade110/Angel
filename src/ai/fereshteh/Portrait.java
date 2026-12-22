package ai.fereshteh;
import android.view.View;
import android.graphics.*;
import android.content.Context;
final class Portrait extends View {
 static final String[] animals={"روباه","گربه","خرگوش","خرس","پاندا","کوآلا","پنگوئن","جوجه"};
 final int face,palette;
 final Paint p=new Paint(3);
 final int ink=0xff342438,cream=0xfffff6df;
 final int[] sky={0xffa4ebe3,0xffffcfde,0xffcdc1ff,0xffffe69b,0xffacdfff};
 final int[] fur={0xfffc8940,0xffab81de,0xfffefbff,0xffb9794b,0xffffffff,0xff91adc5,0xff293d59,0xffffce44};
 Portrait(Context c,int id){super(c);face=id%8;palette=id/8%5;setContentDescription(animals[face]+" "+(palette+1));}
 void oval(Canvas c,int color,float x,float y,float w,float h){p.setColor(color);c.drawOval(x-w,y-h,x+w,y+h,p);}
 void triangle(Canvas c,int color,float x,float y,float w,float h){
  Path a=new Path();a.moveTo(x,y);a.lineTo(x-w,y+h);a.lineTo(x+w,y+h);a.close();p.setColor(color);c.drawPath(a,p);
 }
 protected void onDraw(Canvas c){
  float scale=Math.min(getWidth(),getHeight())/100f;c.translate(getWidth()/2f,getHeight()/2f);c.scale(scale,scale);
  Path clip=new Path();clip.addCircle(0,0,50,Path.Direction.CW);c.clipPath(clip);c.drawColor(sky[palette]);
  int coat=fur[face];if(palette>0&&face<4)coat=new int[]{coat,0xfff89fa2,0xff65c5bd,0xff9b7edc,0xffeb9d51}[palette];
  oval(c,coat,0,52,30,25);
  for(int i:new int[]{-1,1}){
   if(face<2){triangle(c,coat,23*i,-33,10,30);triangle(c,0xffea746f,23*i,-25,6,20);}
   else if(face==2){oval(c,coat,i*14,-22,9,22);oval(c,0xfff293a5,i*14,-22,4,16);}
   else if(face<6){oval(c,face==4?ink:coat,i*24,-16,face==5?17:12,14);oval(c,face==4?ink:0xfffdb6ac,i*24,-16,8,8);}
   else if(face==7){oval(c,coat,i*5,-22,4,10);}
  }
  oval(c,coat,0,6,34,30);
  for(int i:new int[]{-1,1}){
   if(face==0||face==6)oval(c,cream,i*12,face==6?10:17,17,17);
   if(face==4)oval(c,ink,i*14,5,10,11);
   if(face==1)oval(c,0x49363055,i*7,-18,2,6);
   oval(c,ink,14*i,5,3.7f,5);oval(c,-1,14*i+1,3,1.45f,1.5f);
   oval(c,0xfffa8e89,22*i,14,4.8f,2.6f);
  }
  if(face>=6)triangle(c,0xffff833c,0,19,7,-9);
  else{
   if(face==3)oval(c,cream,0,15,12,10);
   oval(c,ink,0,11,face==5?5:3.5f,face==5?7:2.6f);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);
   if(face!=5)c.drawArc(-5,11,5,19,15,150,false,p);p.setStyle(Paint.Style.FILL);
  }
  oval(c,sky[(palette+2)%5],0,39,24,4);
  oval(c,-1,-35,-27,2,2);oval(c,-1,35,-20,3,3);
 }
}
