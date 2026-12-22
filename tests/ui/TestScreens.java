package ai.fereshteh;
import org.junit.*;import org.junit.runner.RunWith;
import org.robolectric.*;import org.robolectric.annotation.*;
import android.app.*;import android.view.*;import android.graphics.*;import android.content.*;import java.io.*;
@RunWith(RobolectricTestRunner.class)
@Config(sdk=35,qualifiers="fa-rIR-w390dp-h844dp-normal-long-notround-port-mdpi",packageName="ai.fereshteh.beta.personal")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class TestScreens {
 void snap(Main a,String name)throws Exception{
  View v=a.findViewById(android.R.id.content);
  v.measure(View.MeasureSpec.makeMeasureSpec(390,1073741824),View.MeasureSpec.makeMeasureSpec(800,1073741824));
  v.layout(0,0,390,800);Bitmap b=Bitmap.createBitmap(390,800,Bitmap.Config.ARGB_8888);v.draw(new Canvas(b));
  try(FileOutputStream out=new FileOutputStream("out/"+name+".png")){b.compress(Bitmap.CompressFormat.PNG,100,out);}
 }
 android.widget.TextView search(View v,String value){
  if(v instanceof android.widget.TextView && ((android.widget.TextView)v).getText().toString().equals(value))return (android.widget.TextView)v;
  if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){android.widget.TextView r=search(g.getChildAt(i),value);if(r!=null)return r;}}
  return null;
 }
 @Test public void check()throws Exception{
  RuntimeEnvironment.getApplication().getSharedPreferences("account",0).edit().putBoolean("registered",true).putString("name","سارا").putString("mobile","09120000000").putBoolean("styled",true).apply();
  Main a=Robolectric.buildActivity(Main.class).setup().get();Assert.assertEquals(0,a.route);Assert.assertTrue(a.registered());
  Shadows.shadowOf(RuntimeEnvironment.getApplication()).grantPermissions("android.permission.RECORD_AUDIO","android.permission.CAMERA","android.permission.POST_NOTIFICATIONS");snap(a,"home");a.profile();snap(a,"profile");a.appearance();snap(a,"appearance");a.audio();snap(a,"audio"); Assert.assertNull(search(a.col,"درخواست دسترسی‌ها"));
  a.home();snap(a,"ready");
  Assert.assertNull(search(a.col,"فعال‌سازی میکروفون"));
  Assert.assertTrue(search(a.col,Languages.label[0]).getHeight()>20);
  search(a.col,"شروع مکالمه").performClick();Assert.assertEquals(6,a.route);
  a.profile();a.chooseAvatar();org.robolectric.shadows.ShadowDialog.getLatestDialog().dismiss();
  Main.unlocked=false;
  Main again=Robolectric.buildActivity(Main.class).setup().get();Assert.assertEquals(0,again.route);
  a.practice();snap(a,"practice");a.teacherSetup();snap(a,"teacher");a.translatePage();snap(a,"translate");
  a.db.edit().putString("notes","private").putString("level0","B2").putInt("method",3).apply();
  String child=a.createLearner("آریا");a.activate(child);
  Assert.assertFalse(a.db.contains("notes"));Assert.assertFalse(a.db.contains("level0"));Assert.assertEquals(0,a.db.getInt("method",0));
  a.person.edit().putInt("portrait",4).apply();a.db.edit().putInt("method",1).apply();a.family();snap(a,"family");
  a.activate("");Assert.assertEquals("private",a.db.getString("notes",""));Assert.assertEquals(3,a.db.getInt("method",0));
  a.profile();snap(a,"profile");a.memory();snap(a,"memory");a.capMenu();snap(a,"subtitles");
  a.person.edit().putInt("theme",2).apply();a.palette();a.home();snap(a,"night");a.memory();snap(a,"darkMemory");Assert.assertEquals(a.ink,search(a.col,"گفتار فقط روی گوشی").getCurrentTextColor());
  a.capMenu();snap(a,"darkSubtitles");Assert.assertEquals(a.ink,search(a.col,"ترجمه زیر متن اصلی").getCurrentTextColor());
 }
}
