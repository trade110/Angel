package ai.fereshteh;
import android.app.*;
import android.os.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.content.*;
import android.widget.*;
import android.net.Uri;
import java.io.*;
import org.json.*;
import android.view.*;
import android.text.*;
import java.util.*;
public class Main extends Activity {
 LinearLayout col; Typeface font; SharedPreferences db; int topic,review=-1; boolean sent;
 int ink=0xff292437,teal=0xff1262c8,mint=0xffddecff,white=-1;
 int dp(int x){return (int)(getResources().getDisplayMetrics().density*x);}
 GradientDrawable bg(int color){GradientDrawable g=new GradientDrawable();g.setCornerRadius(dp(19));g.setColor(color);return g;}
 void put(View v,int margin){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(margin);col.addView(v,p);}
 TextView txt(String s,int size,int c){
 TextView v=new TextView(this);v.setText(s);v.setTypeface(font);v.setTextSize(size+extra);v.setTextColor(c);v.setGravity(Gravity.CENTER);v.setLineSpacing(dp(3),1);put(v,10);return v;}
 Drawable glyph(int id,int color){
  Drawable d=getDrawable(id).mutate();d.setTint(color);return d;
 }
 TextView control(String s,int icon,boolean main,Runnable click){
  TextView t=label(s,16+extra,main?-1:ink);t.setMinHeight(dp(54));t.setPadding(dp(14),dp(11),dp(14),dp(11));
  GradientDrawable fill=bg(white);
  if(main){fill.setColors(new int[]{0xff1667dc,0xff6341d4});fill.setOrientation(GradientDrawable.Orientation.LEFT_RIGHT);t.setTypeface(font,1);}
  if(icon!=0){
   Drawable l=glyph(icon,main?-1:teal),r=glyph(icon,0);r.setAlpha(0);
   t.setCompoundDrawablesWithIntrinsicBounds(r,null,l,null);
  }
  t.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x334b92ec),fill,null));
  t.setFocusable(true);t.setOnClickListener(v->click.run());return t;
 }
 void button(String s,int icon,boolean main,Runnable click){put(control(s,icon,main,click),12);}
 void btn(String s,boolean primary,Runnable r){
  int icon=s.contains("عکس")?R.drawable.camera:s.contains("تصویر")?R.drawable.picture:s.contains("ترجمه")?R.drawable.translate:s.contains("برگشت")||s.contains("بازگشت")?R.drawable.back:s.contains("میکروفون")?R.drawable.mic:s.contains("صدا")?R.drawable.headphones:s.contains("پایان")?R.drawable.stop:s.contains("شروع")?R.drawable.play:0;
  button(s,icon,primary,r);
 }
 void menu(View v){
  Dialog dialog=new Dialog(this);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setLayoutDirection(1);panel.setPadding(dp(16),dp(14),dp(16),dp(24));panel.setBackground(bg(white));
  panel.addView(label("تنظیمات",20,ink),-1,dp(52));
  if(PERSONAL)menuLine(dialog,panel,"زبان‌آموزها",R.drawable.person,this::family);
  menuLine(dialog,panel,"ظاهر و مشخصات",R.drawable.palette,this::appearance);
  menuLine(dialog,panel,"زبان آموزش",R.drawable.world,this::chooseLang);
  menuLine(dialog,panel,"صدا و میکروفون",R.drawable.headphones,this::audio);
  if(PERSONAL)menuLine(dialog,panel,"اشتراک و اعتبار",R.drawable.wallet,this::login);
  menuLine(dialog,panel,"معلم و حافظه",R.drawable.heart,this::memory);
  menuLine(dialog,panel,"خروج از حساب",R.drawable.logout,()->{
   unlocked=false;KeyStoreBox.erase(owner);Brain.clear();sent=false;source=result=notice="";owner.edit().putBoolean("registered",false).putString("active",owner.getString("root","")).apply();bind(owner.getString("root",""));welcome();
  });
  ScrollView scroll=new ScrollView(this);scroll.addView(panel);dialog.setContentView(scroll);
  Window window=dialog.getWindow();window.setGravity(Gravity.BOTTOM);window.setBackgroundDrawable(new ColorDrawable(0));dialog.show();window.setLayout(-1,-2);
 }
 void menuLine(Dialog d,LinearLayout panel,String s,int icon,Runnable run){
  panel.addView(control(s,icon,false,()->{d.dismiss();run.run();}),-1,-2);
 }
 void emblem(Runnable action){
  Sky sky=new Sky(this,dark);sky.setContentDescription(action==null?"فرشته":"شروع گفتگو");if(action!=null)sky.setOnClickListener(v->action.run());put(sky,8);
  sky.getLayoutParams().height=dp(action==null?132:(getResources().getConfiguration().screenHeightDp<710?152:191));
 }
 void teacherSetup(){
  route=6;page("فعال‌سازی معلم");
  txt("کد دسترسی معلم",20,ink);
  EditText token=field("کلید دسترسی",false);token.setInputType(129);token.setSaveEnabled(false);token.setImportantForAutofill(8);token.setTextDirection(3);
  txt("کلید روی این گوشی رمزگذاری می‌شه. با خروج از حساب پاک می‌شه. برای تست اتصال یک پیام کوتاه با هزینهٔ حساب فرستاده می‌شه.",14,ink);
  TextView report=txt("",15,teal);
  final int pageJob=++job;
  button("آزمایش و فعال‌سازی",R.drawable.play,true,()->{
   if(busy)return;
   String k=AvalAI.key(token.getText().toString());
   if(k.isEmpty()){token.setError("کلید دسترسی معتبر وارد کن");return;}
   busy=true;report.setText("در حال بررسی پاسخ معلم…");
   new Thread(()->{
    try{
     Brain.probe(k);
     runOnUiThread(()->{
      busy=false;if(isDestroyed()||route!=6||pageJob!=job||!registered())return;
      KeyStoreBox.erase(owner);
      Brain.connect(k);
      try{KeyStoreBox.save(owner,k);}catch(Exception error){sayToast("ذخیرهٔ امن ممکن نشد. اتصال فقط برای این بار فعاله.");}
      token.setText("");home();
     });
    }catch(Exception e){runOnUiThread(()->{busy=false;report.setText(Brain.err(e));});}
   }).start();
  });
  btn("بازگشت",false,this::home);
 }
 void subscription(){
  if(!Brain.gemini()){teacherSetup();return;}
  route=12;page("اشتراک و اعتبار");
  balanceView=txt("",17,ink);showCredit();refreshCredit();
  button("به‌روزرسانی اعتبار",R.drawable.wallet,true,this::refreshCredit);
  button("تغییر کلید دسترسی",R.drawable.dots,false,this::teacherSetup);
  button("حذف کلید از گوشی",R.drawable.logout,false,()->new AlertDialog.Builder(this).setMessage("اتصال معلم از این گوشی حذف بشه؟").setPositiveButton("حذف",(d,i)->{KeyStoreBox.erase(owner);Brain.clear();home();}).setNegativeButton("برگشت",null).show());
 }
 Spinner choices(String[] names,int current){
  Spinner sp=new Spinner(this,Spinner.MODE_DROPDOWN);
  ArrayAdapter<String> a=new ArrayAdapter<String>(this,android.R.layout.simple_spinner_item,names){
   TextView row(int pos,boolean arrow){
    TextView t=label(names[pos],16+extra,ink);t.setPadding(dp(14),dp(10),dp(14),dp(10));t.setMinHeight(dp(52));t.setBackgroundColor(white);
    if(arrow){Drawable blank=glyph(R.drawable.down,0);blank.setAlpha(0);t.setCompoundDrawablesWithIntrinsicBounds(glyph(R.drawable.down,teal),null,blank,null);}
    return t;
   }
   public View getView(int i,View v,ViewGroup p){return row(i,true);}
   public View getDropDownView(int i,View v,ViewGroup p){return row(i,false);}
  };
  sp.setAdapter(a);sp.setSelection(Math.max(0,Math.min(names.length-1,current)));sp.setBackground(bg(white));sp.setClipToOutline(true);sp.setPopupBackgroundDrawable(bg(white));sp.setMinimumHeight(dp(54));put(sp,6);return sp;
 }
 EditText field(String hint,boolean digits){EditText v=new EditText(this);v.setHint(hint);v.setTextColor(ink);v.setTextSize(16+extra);v.setHintTextColor(dark?0xffbdc6dc:0xff52627a);v.setTypeface(font);v.setGravity(17);v.setSingleLine();if(digits)v.setInputType(InputType.TYPE_CLASS_NUMBER);v.setPadding(12,dp(14),12,dp(14));v.setBackground(bg(white));put(v,14);return v;}
 LocalMic testMic; SharedPreferences person;final Persian demo=new Persian();
 final String mic="android.permission.RECORD_AUDIO",cam="android.permission.CAMERA",post="android.permission.POST_NOTIFICATIONS";
 boolean registered(){return (PERSONAL||unlocked)&&owner.getBoolean("registered",false);}
 int lang(){return Languages.safe(db.getInt("language",0));}
 TextView label(String s,int size,int color){TextView v=new TextView(this);v.setText(s);v.setTypeface(font);v.setTextSize(size);v.setGravity(17);v.setTextColor(color);return v;}
 void page(String title){if(testMic!=null){testMic.close();testMic=null;}
  demo.stop();if(voice!=null)voice.stop();
  LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setLayoutDirection(1);root.setBackgroundColor(dark?0xff19181b:0xfffff8f2);
  boolean nav=registered()&&(PERSONAL||Brain.online())&&route!=7&&route!=8&&!person.getBoolean("intro",false)&&Talk.live==null&&Captions.active==null;
  LinearLayout top=new LinearLayout(this);top.setGravity(17);top.setPadding(dp(12),0,dp(12),0);
  if(nav){ImageButton menu=new ImageButton(this);menu.setImageDrawable(glyph(R.drawable.dots,ink));menu.setBackgroundColor(0);menu.setContentDescription("منوی تنظیمات");menu.setOnClickListener(this::menu);top.addView(menu,dp(48),dp(52));}
  TextView heading=label(title,19,ink);heading.setTypeface(font,1);top.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
  if(nav){View a=avatar(44);a.setOnClickListener(v->profile());top.addView(a,dp(48),dp(48));}
  root.addView(top,-1,dp(64));
  ScrollView sc=new ScrollView(this);sc.setFillViewport(true);
  col=new LinearLayout(this);col.setOrientation(1);col.setPadding(dp(21),dp(6),dp(21),dp(30));sc.addView(col);
  root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
  if(nav){
   LinearLayout bar=new LinearLayout(this);bar.setBackgroundColor(white);bar.setElevation(dp(6));bar.setGravity(17);
   String[] titles={"مکالمه","تمرین","مترجم","زیرنویس","پروفایل"};
   int[] ids={0,9,3,5,10},icons={R.drawable.mic,R.drawable.book,R.drawable.translate,R.drawable.caption,R.drawable.person};
   Runnable[] actions={this::home,this::practice,this::translatePage,this::capMenu,this::profile};
   for(int i=0;i<5;i++){
    boolean selected=ids[i]==route;final int pos=i;
    TextView tab=label(titles[i],12,selected?teal:(dark?0xffccd9ef:0xff52617e));
    Drawable icon=glyph(icons[i],dark?tab.getCurrentTextColor():new int[]{0xff135ecb,0xff078368,0xffbe4a16,0xff7241bd,0xffba346a}[i]);
    tab.setCompoundDrawablesWithIntrinsicBounds(null,icon,null,null);tab.setCompoundDrawablePadding(dp(3));
    tab.setSelected(selected);tab.setFocusable(true);if(selected)tab.setBackground(bg(mint));
    tab.setOnClickListener(v->{if(Talk.live==null&&Captions.active==null){job++;actions[pos].run();}});
    bar.addView(tab,new LinearLayout.LayoutParams(0,dp(58),1));
   }
   root.addView(bar,-1,dp(74));
  }
  setContentView(root);
 }
 static boolean unlocked;
 boolean dark;int extra;
 String[] genders={"جنسیت • اختیاری","زن","مرد","سایر","ترجیح می‌دم نگم"};
 void palette(){
  int mode=person.getInt("theme",1);
  dark=mode==2||mode==0&&(getResources().getConfiguration().uiMode&48)==32;
  extra=person.getInt("size",0)*2;
  ink=dark?0xfffffbf8:0xff292437;teal=dark?0xff8cedd2:0xff1262c8;
  mint=dark?0xff493747:0xffddecff;white=dark?0xff2b292e:-1;
  getWindow().setStatusBarColor(dark?0xff19181b:0xfffff8f2);
  getWindow().setNavigationBarColor(white);
  getWindow().getDecorView().setSystemUiVisibility(dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
 }
 EditText digits(String hint,boolean secret){
  EditText v=field(hint,false);v.setRawInputType(InputType.TYPE_CLASS_NUMBER|(secret?InputType.TYPE_NUMBER_VARIATION_PASSWORD:0));
  v.setKeyListener(android.text.method.DigitsKeyListener.getInstance("0123456789۰۱۲۳۴۵۶۷۸۹٠١٢٣٤٥٦٧٨٩"));
  if(secret){v.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());v.setSaveEnabled(false);v.setImportantForAutofill(8);}
  return v;
 }
 void welcome(){
  route=7;page("فرشته   /   Angel");emblem(null);
  boolean known=owner.getBoolean("registered",false);
  txt(known?"خوش برگشتی":"سلام، من فرشته‌ام",23,ink);
  txt(known?"Welcome back!":"Hi! Nice to meet you.",16,teal);
  EditText name=field("نام",false),mobile=digits("موبایل  •  ۰۹ و ۹ رقم بعدی",false),pin=digits("کد ورود ۵ رقمی",true);
  if(!PERSONAL)pin.setVisibility(View.GONE);
  if(known){name.setText(person.getString("name",""));mobile.setText(person.getString("mobile",""));}
  btn("ورود",true,()->{
   String n=limit(name,40).trim(),tel=Languages.phone(mobile.getText().toString());
   if(n.isEmpty()){name.setError("نام رو وارد کن");return;}
   if(tel.isEmpty()){mobile.setError("شماره باید با ۰۹ شروع بشه و ۱۱ رقم باشه");return;}
   if(PERSONAL&&!Languages.accept(pin.getText().toString())){pin.setError("کد ورود درست نیست");return;}
   pin.setText("");unlocked=true;
   boolean change=!tel.equals(person.getString("mobile",""));
   if(change&&PERSONAL&&!phone.isEmpty()){
    owner.edit().putString("directory_"+phone,owner.getString("group","")).putString("root_"+phone,owner.getString("root","")).putString("oldOwner",owner.getString("oldOwner",phone)).apply();
    String root=owner.getString("root_"+tel,tel.equals(owner.getString("oldOwner",""))?"":UUID.randomUUID().toString());
    owner.edit().putString("root",root).putString("group",owner.getString("directory_"+tel,root)).putString("mobile",tel).putBoolean("registered",true).putString("active",root).apply();
    bind(root);change=!person.contains("name");
   }
   if(change){person.edit().putBoolean("styled",false).apply();photo().delete();person.edit().remove("avatar").remove("age").remove("gender").apply();}
   boolean first=change||!person.getBoolean("styled",false);
   owner.edit().putBoolean("registered",true).putString("mobile",tel).apply();
   person.edit().putString("name",n).putString("mobile",tel).putBoolean("registered",true).putBoolean("intro",first||person.getBoolean("intro",false)).apply();
   phone=tel;draw();
  });
  txt(PERSONAL?"ورود آزمایشی • کد ثابت است و پیامک ارسال نمی‌شود.":"شماره در مرحلهٔ بعد با پیامک تأیید می‌شود.",13,ink);
  if(!known)demo.speak(getApplicationContext(),Persian.HELLO,()->demo.english(getApplicationContext(),Languages.hello[0],()->{},()->{}),()->sayToast("پخش خوشامدگویی ممکن نشد"));
 }
 void appearance(){
  route=14;page("ظاهر و مشخصات");
  txt("ظاهر برنامه",16,ink);
  Spinner mode=choices(new String[]{"هماهنگ با گوشی","روشن","تیره"},person.getInt("theme",1));
  txt("اندازهٔ متن",16,ink);
  Spinner size=choices(new String[]{"معمولی","درشت","خیلی درشت"},person.getInt("size",0));
  txt("اطلاعات اختیاری • فقط روی این گوشی",14,teal);
  EditText age=digits("سن • اختیاری",false);age.setText(person.getString("age",""));
  Spinner gender=choices(genders,person.getInt("gender",0));
  btn(person.getBoolean("intro",false)?"ادامه به تنظیم صدا":"ذخیره و بازگشت",true,()->{
   String years=ascii(age.getText().toString());
   if(!Languages.age(years)){age.setError("سن رو بررسی کن یا خالی بذار");return;}
   person.edit().putBoolean("styled",true).putInt("theme",mode.getSelectedItemPosition()).putInt("size",size.getSelectedItemPosition()).putString("age",years).putInt("gender",gender.getSelectedItemPosition()).apply();
   palette();draw();
  });
 }
 boolean granted(String p){return checkSelfPermission(p)==0;}
 void permissions(){
  ArrayList<String> need=new ArrayList<>();
  for(String p:new String[]{mic,cam,post})if((!p.equals(post)||Build.VERSION.SDK_INT>=33)&&!granted(p))need.add(p);
  if(need.isEmpty())appSettings();else requestPermissions(need.toArray(new String[0]),72);
 }
 void appSettings(){pick(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName())),73);}
 void audio(){
  boolean intro=person.getBoolean("intro",false);route=intro?8:11;page("صدا و دسترسی‌ها");
  boolean notices=getSystemService(NotificationManager.class).areNotificationsEnabled();
  if(!granted(mic)||!granted(cam)||!notices){
   if(!granted(mic))txt("برای گفتگو، میکروفون رو روشن کن.",15,ink);
   if(!granted(cam))txt("برای ترجمهٔ عکس کتاب، اجازهٔ دوربین لازمه.",15,ink);
   if(!notices)txt("برای کنترل جلسه با صفحهٔ خاموش، اعلان‌ها رو فعال کن.",15,ink);
   btn("درخواست دسترسی‌ها",true,this::permissions);btn("تنظیمات گوشی",false,this::appSettings);
  }
  Switch engine=toggle("اولویت صدای آفلاین برای انگلیسی",db.getBoolean("preferSpeech",true));
  engine.setOnCheckedChangeListener((v,on)->db.edit().putBoolean("preferSpeech",on).apply());
  if(Brain.gemini()){
   Switch send=toggle("ارسال صدای هر نوبت به معلم",person.getBoolean("directVoice",false));
   send.setOnCheckedChangeListener((v,on)->person.edit().putBoolean("audioAsked",true).putBoolean("directVoice",on).apply());
  }
  btn(intro?"ورود به فرشته":"بازگشت",true,()->{person.edit().putBoolean("intro",false).apply();draw();});
  btn("آزمایش صدای فارسی",false,()->demo.speak(getApplicationContext(),"صدای من رو می‌شنوی؟ با هم یک جمله تمرین کنیم.",()->{},()->sayToast("پخش فارسی ناموفق بود")));
  btn("آزمایش صدای "+Languages.label[lang()],false,()->{
   demo.stop();if(voice!=null)voice.shutdown();int i=lang();
   if(i==0){demo.english(getApplicationContext(),Languages.hello[0],()->{},()->sayToast("پخش نشد"));return;}
   voice=new android.speech.tts.TextToSpeech(this,c->{if(voice!=null&&(c!=0||voice.setLanguage(Locale.forLanguageTag(Languages.tag[i]))<0||voice.speak(Languages.hello[i],0,null,"test")<0))sayToast("صدای این زبان را در گوشی نصب کن");});
  });
  TextView feedback=txt("",15,teal);feedback.setVisibility(View.GONE);
  btn("آزمایش میکروفون فارسی",false,()->{
   if(!granted(mic)){permissions();return;}demo.stop();if(voice!=null)voice.stop();
   feedback.setVisibility(View.VISIBLE);feedback.setText("در حال آماده‌سازی…");
   if(testMic!=null)testMic.close();testMic=new LocalMic();
   testMic.listen(getApplicationContext(),true,()->feedback.setText("چند کلمه به فارسی بگو"),s->feedback.setText(s.isEmpty()?"صدا واضح نبود":"شنیدم • "+s),()->feedback.setText("میکروفون در دسترس نیست"));
  });
 }
 SharedPreferences owner;
 String learner="",memoryName="preview";
 String[] methods={"همراه صبور","داستان و بازی","مربی مکالمه","مربی کسب‌وکار"};
 String[] methodPrompt={"Offer hints and wait for the learner.","Use tiny stories and playful language games.","Use natural role play and ask follow-up questions.","Practice workplace and negotiation situations."};
 String method(){return methodPrompt[db.getInt("method",0)];}
 void bind(String id){
  learner=id;person=id.isEmpty()?owner:getSharedPreferences("profile_"+id,0);
  memoryName=id.isEmpty()?"preview":"lessons_"+id;
  db=getSharedPreferences(memoryName,0);topic=db.getInt("topic",0);palette();
 }
 void activate(String id){
  if(busy||Talk.live!=null||Captions.active!=null){sayToast("اول جلسه رو تموم کن");return;}
  ++job;source=result=notice="";captionTranslate=false;captionEnglish=true;en=true;review=-1;ai=false;placement=false;
  if(voice!=null){voice.shutdown();voice=null;}
  Brain.profile="";owner.edit().putString("active",id).apply();bind(id);draw();
 }
 String createLearner(String name){
  String id=UUID.randomUUID().toString();
  SharedPreferences member=getSharedPreferences("profile_"+id,0);
  member.edit().putString("name",name).putInt("portrait",new Random().nextInt(40)).putInt("theme",1).apply();
  owner.edit().putString("group",owner.getString("group","")+" "+id).apply();
  return id;
 }
 void family(){
  route=15;page("زبان‌آموزها");
  txt("امروز نوبت کیه؟",21,ink);
  String ids=owner.getString("group","");
  for(String id:ids.split(" ",-1)){
   SharedPreferences who=id.isEmpty()?owner:getSharedPreferences("profile_"+id,0);
   LinearLayout row=new LinearLayout(this);row.setGravity(17);row.setBackground(bg(id.equals(learner)?mint:white));row.setPadding(dp(12),dp(8),dp(12),dp(8));
   row.addView(portrait(54,who,id),dp(54),dp(54));row.addView(label(who.getString("name","")+(id.equals(learner)?"   ✓":""),17+extra,ink),new LinearLayout.LayoutParams(0,-2,1));
   row.setFocusable(true);row.setOnClickListener(v->activate(id));put(row,9);
  }
  button("افزودن زبان‌آموز",R.drawable.plus,true,()->{
   EditText n=new EditText(this);n.setSingleLine();n.setHint("نام یا لقب");n.setGravity(17);n.setTypeface(font);
   AlertDialog dialog=new AlertDialog.Builder(this).setTitle("زبان‌آموز جدید").setView(n).setPositiveButton("افزودن",null).setNegativeButton("لغو",null).show();
   dialog.getButton(-1).setOnClickListener(v->{String name=limit(n,36).trim();if(name.isEmpty()){n.setError("یک نام بنویس");return;}
    dialog.dismiss();activate(createLearner(name));appearance();});
  });
  txt("هر نفر معلم و حافظهٔ خودش رو داره. اعتبار مشترکه و تغییر پروفایل رمز نمی‌خواد.",14,ink);
 }
 File photo(String id){return new File(getFilesDir(),id.isEmpty()?"avatar.jpg":"avatar_"+id+".jpg");}
 File photo(){return photo(learner);}
 View avatar(int size){return portrait(size,person,learner);}
 View portrait(int size,SharedPreferences who,String id){
  File image=photo(id);
  if(image.isFile()){
   Bitmap bmp=BitmapFactory.decodeFile(image.getPath());
   if(bmp!=null){ImageView v=new ImageView(this);v.setImageBitmap(bmp);v.setScaleType(ImageView.ScaleType.CENTER_CROP);v.setBackground(circle());v.setClipToOutline(true);v.setContentDescription("عکس پروفایل");return v;}
  }
  return new Portrait(this,who.getInt("portrait",0));
 }
 GradientDrawable circle(){GradientDrawable g=bg(mint);g.setShape(GradientDrawable.OVAL);return g;}
 void savePhoto(Uri uri){final File target=photo();
  new Thread(()->{
   try{
    BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;o.inSampleSize=1;
    try(InputStream in=getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,o);}
    while(Math.max(o.outHeight,o.outWidth)>768L*o.inSampleSize)o.inSampleSize*=2;
    o.inJustDecodeBounds=false;Bitmap b;
    try(InputStream in=getContentResolver().openInputStream(uri)){b=BitmapFactory.decodeStream(in,null,o);}
    if(b==null)throw new IOException();
    try(OutputStream out=new FileOutputStream(target)){b.compress(Bitmap.CompressFormat.JPEG,88,out);}
    runOnUiThread(()->{if(route==10&&!isDestroyed())profile();});
   }catch(Exception|OutOfMemoryError e){runOnUiThread(()->sayToast("عکس خوانده نشد"));}
  }).start();
 }
 void chooseAvatar(){
  GridLayout grid=new GridLayout(this);grid.setColumnCount(4);grid.setPadding(dp(8),dp(8),dp(8),dp(8));
  ScrollView sc=new ScrollView(this);sc.addView(grid);
  AlertDialog dialog=new AlertDialog.Builder(this).setTitle("تصویر من").setView(sc).setNegativeButton("برگشت",null).setNeutralButton("عکس شخصی",(d,i)->pick(new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE),74)).create();
  for(int i=0;i<40;i++){
   final int index=i;View v=new Portrait(this,i);v.setOnClickListener(w->{dialog.dismiss();photo().delete();person.edit().putInt("portrait",index).apply();profile();});
   GridLayout.LayoutParams lp=new GridLayout.LayoutParams();lp.columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);lp.width=0;lp.height=dp(60);lp.setMargins(dp(3),dp(4),dp(3),dp(4));grid.addView(v,lp);
  }
  dialog.show();
 }
 void profile(){
  route=10;page("پروفایل");
  FrameLayout frame=new FrameLayout(this);
  View a=avatar(100);a.setOnClickListener(v->chooseAvatar());a.setContentDescription("انتخاب آواتار");
  frame.addView(a,new FrameLayout.LayoutParams(dp(100),dp(100),17));
  ImageButton add=new ImageButton(this);add.setBackground(bg(0xff1864dc));add.setImageDrawable(glyph(R.drawable.plus,-1));add.setContentDescription("افزودن عکس شخصی");
  add.setContentDescription("انتخاب آواتار یا عکس");add.setOnClickListener(v->chooseAvatar());
  frame.addView(add,new FrameLayout.LayoutParams(dp(48),dp(48),Gravity.BOTTOM|Gravity.RIGHT));
  LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(dp(128),dp(122));fp.gravity=17;col.addView(frame,fp);
  if(PERSONAL)button("تغییر یا افزودن زبان‌آموز",R.drawable.person,false,this::family);
  EditText name=field("نام",false);name.setText(person.getString("name",""));
  btn("ذخیرهٔ نام",true,()->{String n=limit(name,40).trim();if(n.isEmpty()){name.setError("نام");return;}person.edit().putString("name",n).apply();profile();});
  button("ظاهر و مشخصات",R.drawable.palette,false,this::appearance);
  button("معلم و حافظه",R.drawable.heart,false,this::memory);
  button(Coach.title(db.getString(levelKey(),"")),R.drawable.level,false,()->begin(true));
 }
 void chooseLang(){
  new AlertDialog.Builder(this).setTitle("زبان مکالمه با معلم").setSingleChoiceItems(Languages.label,lang(),(d,i)->{
   db.edit().putInt("language",i).apply();d.dismiss();home();
  }).show();
 }
 public void onCreate(Bundle b){super.onCreate(b);getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);font=Typeface.createFromAsset(getAssets(),"vazir.ttf");owner=getSharedPreferences("account",0);phone=owner.getString("mobile","");bind(PERSONAL?owner.getString("active",""):"");
 if(PERSONAL&&registered()&&!Brain.online()){
  try{String saved=KeyStoreBox.load(owner);if(!saved.isEmpty())Brain.connect(saved);}catch(Exception e){sayToast("کلید دسترسی را دوباره وارد کن");}
 }}
 public void onStart(){super.onStart();Captions.changed=this::capChanged;Talk.ui=this::draw;if(route==0||route==13||Captions.active!=null||(route==5&&showingActive&&Captions.active==null))draw();}
 public void onStop(){demo.stop();if(testMic!=null)testMic.cancel();Captions.changed=null;Talk.ui=null;super.onStop();}
 void draw(){if(!registered()){welcome();return;}if(person.getBoolean("intro",false)){if(person.getBoolean("styled",false))audio();else appearance();return;}if(Captions.active!=null){capMenu();return;}if(!PERSONAL&&Brain.online())db=getSharedPreferences("user"+Brain.account,0);if(Talk.live!=null)chat();else if(!PERSONAL&&!Brain.online())login();else home();}
 static final boolean PERSONAL=true;
 boolean ai,busy;
 String phone="",host="";
 void login(){route=12;source=result=notice="";
 if(PERSONAL){subscription();return;}
 page("ورود با پیامک");
 txt("ورود مشترکان با شمارهٔ ایران و کد پیامکی. فقط نشانی رسمی سرویس خودتان را وارد کنید.",14,ink);
 EditText address=field("https://…",false);address.setText(host);address.setEnabled(!sent);
 EditText number=field("09123456789",true);number.setText(phone);number.setEnabled(!sent);
 EditText pin=field("کد پیامک",true);pin.setVisibility(sent?0:8);
 btn(sent?"تأیید کد":"ارسال کد",true,()->{
 if(busy)return;
 host=address.getText().toString().trim();phone=ascii(number.getText().toString());String code=ascii(pin.getText().toString());
 if(!host.matches("https://[A-Za-z0-9.-]+(:[0-9]+)?")){address.setError("نشانی HTTPS بدون اسلش پایانی");return;}
 if(!phone.matches("09[0-9]{9}")){number.setError("شمارهٔ یازده رقمی");return;}
 if(sent&&!code.matches("[0-9]{6}")){pin.setError("کد شش رقمی");return;}
 busy=true;boolean verify=sent;
 new Thread(()->{try{
 org.json.JSONObject resp=Brain.post(host+(verify?"/verify":"/send"),"",new org.json.JSONObject().put("phone",phone).put("code",code));
 JSONArray ids=verify?resp.getJSONArray("models"):new JSONArray();
 String mainId=verify?ids.getString(0):"",altId=ids.optString(1,mainId);
 String session=verify?resp.getString("token"):"";
 runOnUiThread(()->{busy=false;if(isDestroyed())return;if(!verify){sent=true;login();}else{Brain.clear();Brain.base=host;Brain.model=mainId;Brain.second=altId;Brain.mode=altId.equals(mainId)?0:1;Brain.account=phone;Brain.secret=session;db=getSharedPreferences("user"+phone,0);topic=db.getInt("topic",0);home();}});
 }catch(Exception e){runOnUiThread(()->{busy=false;Toast.makeText(this,Brain.err(e),1).show();});}}).start();});
 if(sent)btn("اصلاح شماره",false,()->{if(!busy){sent=false;login();}});
 }
 String ascii(String input){StringBuilder s=new StringBuilder();for(char c:input.toCharArray())if(Character.isDigit(c))s.append(Character.digit(c,10));return s.toString();}
 boolean local;
 String key(int t,int i){return t+"_"+i;}
 boolean placement;
 String levelKey(){return "level"+lang();}
 void home(){
  if(!registered()){welcome();return;}route=0;job++;placement=false;
  Brain.profile=skills[db.getInt("skill",0)]+" "+db.getString("bio","")+" "+db.getString("notes","");
  page("فرشته");
  TextView hello=txt("سلام "+person.getString("name","")+"!",23,ink);hello.setTypeface(font,1);
  txt("امروز دربارهٔ چی حرف بزنیم؟",15,teal);
  emblem(()->begin(false));
  button("شروع مکالمه",R.drawable.mic,true,()->begin(false));
  LinearLayout row=new LinearLayout(this);put(row,14);
  option(row,Languages.label[lang()],R.drawable.world,0xff087866,0xffcff5e8,this::chooseLang);
  row.addView(new Space(this),dp(12),1);
  option(row,Lesson.themes[topic],R.drawable.chat,0xff984512,0xffffe4ca,this::chooseTopic);
  String band=db.getString(levelKey(),"");
  button(band.isEmpty()?"تعیین سطح مکالمه":"سطح تقریبی "+band+"  •  ارزیابی دوباره",R.drawable.level,false,()->begin(true));
  if(PERSONAL&&owner.getString("group","").contains(" "))button("تغییر زبان‌آموز",R.drawable.person,false,this::family);
  if(!granted(mic))btn("فعال‌سازی میکروفون",false,this::audio);
 }
 void begin(boolean level){
  if(!Brain.online()){login();return;}
  ai=true;placement=level;review=-1;
  if(Brain.gemini()&&lang()==0&&!person.getBoolean("audioAsked",false)){
   new AlertDialog.Builder(this).setTitle("معلم چطور گوش بده؟").setMessage("برای درک بهتر جمله‌های فارسی و انگلیسی، می‌تونی اجازه بدی صدای هر نوبت برای پردازش آنلاین ارسال بشه. صدای اطراف هم ممکنه شنیده بشه. این انتخاب در بخش صدا قابل تغییره.")
   .setPositiveButton("صدا و متن",(d,i)->{person.edit().putBoolean("directVoice",true).putBoolean("audioAsked",true).apply();start();})
   .setNegativeButton("فقط متن",(d,i)->{person.edit().putBoolean("directVoice",false).putBoolean("audioAsked",true).apply();start();}).show();return;
  }
  start();
 }
 void option(LinearLayout row,String value,int icon,int fg,int bgColor,Runnable run){
  LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setGravity(17);card.setBackground(bg(bgColor));card.setPadding(dp(4),dp(11),dp(4),dp(11));
  TextView t=label(value,14+extra,fg);t.setCompoundDrawablesWithIntrinsicBounds(null,glyph(icon,fg),null,null);t.setCompoundDrawablePadding(dp(5));card.addView(t);
  card.setFocusable(true);card.setOnClickListener(v->run.run());row.addView(card,new LinearLayout.LayoutParams(0,-2,1));
 }
 void topicPicker(){btn("موضوع   •   "+Lesson.themes[topic],false,this::chooseTopic);}
 void chooseTopic(){new AlertDialog.Builder(this).setTitle("موضوع گفتگو").setSingleChoiceItems(Lesson.themes,topic,(d,i)->{
 topic=i;db.edit().putInt("topic",i).apply();d.dismiss();if(route==9)practice();else home();
 }).show();}
 void practice(){placement=false;route=9;page("تمرین و مرور");
 button(Coach.title(db.getString(levelKey(),"")),R.drawable.level,false,()->begin(true));txt("تمرین‌های فارسی و انگلیسی",19,ink);topicPicker();
 btn("شروع تمرین ساختاریافته",true,()->{placement=false;ai=false;review=-1;start();});
 txt("در مکالمه بگو «تمرین جمله» تا جملهٔ معلم رو بدون مصرف اعتبار تمرین کنی.",14,ink);
 if(getPackageManager().getLaunchIntentForPackage("com.google.android.apps.translate")!=null)
  button("تمرین در مترجم گوگل",R.drawable.world,false,()->new AlertDialog.Builder(this).setTitle("تمرین بیرون از فرشته").setMessage("اگر گزینهٔ Practice رو در مترجم گوگل داری، از اونجا تمرین کن. فعلاً فارسی به انگلیسی پشتیبانی نمی‌شه و نتیجه به فرشته برنمی‌گرده.").setPositiveButton("باز کردن",(d,i)->{try{startActivity(getPackageManager().getLaunchIntentForPackage("com.google.android.apps.translate"));}catch(Exception e){sayToast("باز کردن مترجم ممکن نشد");}}).setNegativeButton("برگشت",null).show());
 int count=0,due=0,first=-1;
 for(int i=0;i<3;i++){long at=db.getLong("due"+key(topic,i),0);if(at>0){count++;if(at<=System.currentTimeMillis()){due++;if(first<0)first=i;}}}
 final int next=first;
 txt("مرور این موضوع   •   "+count+" عبارت   /   "+due+" آماده",14,ink);
 if(next>=0)btn("مرور یک عبارت",false,()->{placement=false;ai=false;review=next;start();});
 Cards deck=new Cards(db.getString(Cards.KEY,"[]"));
 txt("حافظهٔ صوتی   •   "+deck.size()+" عبارت",18,ink);
 txt("در جلسه بگو «این کلمه رو ذخیره کن» یا «این جمله رو ذخیره کن». برای تمرین بگو «مرور کن».",14,teal);
 for(int j=deck.size()-1;j>=Math.max(0,deck.size()-10);j--){
  JSONObject card=deck.data.optJSONObject(j);
  txt(card.optString("text"),16,ink);
  txt("مرور بعدی   •   "+java.text.DateFormat.getDateTimeInstance(3,3).format(new Date(card.optLong("due"))),13,teal);
 }
 if(deck.size()>0)btn("پاک کردن حافظهٔ صوتی",false,()->new AlertDialog.Builder(this).setMessage("همهٔ واژه‌ها و جمله‌های صوتی ذخیره‌شده حذف بشن؟").setPositiveButton("حذف",(d,i)->{db.edit().remove(Cards.KEY).apply();practice();}).setNegativeButton("برگشت",null).show());
 }
 void start(){
  if((!ai||lang()==0)&&!person.getBoolean("handsFreeNotice",false)){
   new AlertDialog.Builder(this).setTitle("جلسهٔ صوتی بدون لمس").setMessage("تا پایان جلسه میکروفون با صفحهٔ خاموش هم فعاله. فارسی و انگلیسی روی گوشی تحلیل می‌شن. در مکالمه، متن و با اجازهٔ شما صدای هر نوبت برای معلم ارسال می‌شه. صدای اطراف هم ممکنه اشتباه شنیده بشه. برای قطع میکروفون بگو «پایان جلسه» یا از اعلان استفاده کن. اول در محیط امن و ساکن امتحان کن.")
    .setPositiveButton("شروع جلسه",(d,i)->{person.edit().putBoolean("handsFreeNotice",true).apply();start();})
    .setNegativeButton("فعلاً نه",null).show();return;
  }
  if(checkSelfPermission("android.permission.RECORD_AUDIO")!=0)requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},1);else launch();}
 public void onRequestPermissionsResult(int r,String[] p,int[] g){if(r==72){audio();return;}if(r==76){if(granted(cam))camera();else audio();return;}if(r==91){if(g.length>0&&g[0]==0)captureAsk();else sayToast("دریافت صدای رسانه به اجازهٔ صدا نیاز داره");return;}if(r==80)return;if(g.length>0&&g[0]==0)launch();else audio();}
 void launch(){if(ai&&!Brain.online()){login();return;}demo.stop();if(voice!=null)voice.stop();try{db.edit().putBoolean("pending",true).apply();startForegroundService(new Intent(this,Talk.class).putExtra("offline",!ai||db.getBoolean("offline",false)).putExtra("prefs",PERSONAL?memoryName:"user"+Brain.account).putExtra("style",method()).putExtra("placement",ai&&placement).putExtra("junior",person.getString("age","").matches("[1-9]|1[0-7]")).putExtra("voice",person.getBoolean("directVoice",false)).putExtra("ai",ai).putExtra("topic",topic).putExtra("lang",lang()).putExtra("review",review));}catch(Exception e){db.edit().remove("pending").apply();sayToast("شروع جلسه ممکن نشد");audio();}}
 void chat(){route=13;Talk a=Talk.live;Lesson l=a.l;page(a.status);
 txt(Lesson.themes[l.topic]+"   •   "+(a.brain!=null?"گپ آزاد • "+a.brain.turns:l.stage<2?"آشنایی":"تمرین "+(l.i+1)+" از ۳"),14,teal);
 if(a.brain!=null&&a.brain.coach.exam)txt("تعیین سطح  •  "+Math.min(5,1+a.brain.coach.step())+" از ۵",16,teal);
 if(!l.p.isEmpty())txt(l.p,18,ink);TextView en=txt(l.e,21,teal);en.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG_LTR);en.setBackground(bg(white));en.setPadding(20,35,20,35);if(l.e.isEmpty())en.setVisibility(View.GONE);
 if(!a.note.isEmpty())txt(a.note,15,teal);
 if(!l.heard.isEmpty())txt("شنیدم   «"+l.heard+"»",14,ink);
 if(a.brain!=null&&!a.waiting){if(a.paused&&!l.heard.isEmpty())btn("ارسال دوبارهٔ پاسخ",false,()->a.request(l.heard));}
 if(l.done){
 txt("تشخیص گوینده فعلاً فعال نیست. فقط اگر خودت جواب دادی، مرورها رو ذخیره کن.",15,ink);
 btn("خودم بودم، ذخیره کن",true,()->{SharedPreferences.Editor edit=db.edit();for(int i=0;i<3;i++)if(l.scores[i]>=0){String k=key(l.topic,i);int box=l.scores[i]==2?Math.min(5,db.getInt("box"+k,-1)+1):0;edit.putInt("box"+k,box).putLong("due"+k,System.currentTimeMillis()+Lesson.interval(box));}edit.apply();a.stopSelf();});}
 else{
 button(a.paused?"ادامهٔ گپ":"قطع موقت میکروفون",a.paused?R.drawable.play:R.drawable.pause,true,()->{if(a.paused){a.hold=false;a.play();}else a.pause("میکروفون خاموش");});
 if(a.paused){EditText v=field("پاسخ خودت رو بنویس",false);btn("ثبت پاسخ متنی",false,()->a.answer(v.getText().toString()));}
 if(a.lang==0)txt("تمرین جمله • فرشته مکث • فرشته ادامه بده • تکرار کن • پایان جلسه",14,teal);else btn(l.fa?"پاسخ به "+Languages.label[a.lang]:"پاسخ به فارسی",false,()->{l.fa=a.preferFa=!l.fa;a.play();});}
 button("پایان جلسه",R.drawable.stop,false,a::stopSelf);}
 String source="",result="",notice="";boolean en=true;int route=0;volatile int job;
 final String[] skills={"گپ دوستانه","مذاکرهٔ خرید HVAC","سفر و هتل","گفت‌وگوی کاری","مرور جمله‌های کتاب"};
 void sayToast(String s){Toast.makeText(this,s,1).show();}
 TextView balanceView;
 void backFromKey(){login();}
 void showCredit(){
  if(balanceView==null)return;
  String status=Brain.checking?"در حال استعلام موجودی…":Brain.creditError;
  balanceView.setText(status+(status.isEmpty()||Brain.credit.isEmpty()?"":"\n")+Brain.credit);
 }
 void refreshCredit(){
  if(!PERSONAL||Brain.checking||!AvalAI.CHAT.equals(Brain.direct))return;
  final long session=Brain.session;final String key=Brain.secret;
  Brain.checking=true;Brain.creditError="";showCredit();
  new Thread(()->{
   String result="",error="";
   try{result=AvalAI.fetch(key)+"\nآخرین استعلام موفق • "+java.text.DateFormat.getDateTimeInstance(3,2).format(new java.util.Date());}
   catch(Exception e){error=e instanceof Brain.Failure?Brain.err(e):"استعلام انجام نشد. اتصال را بررسی کن و دوباره تلاش کن.";}
   final String value=result,reason=error;
   runOnUiThread(()->{
    if(session!=Brain.session)return;
    Brain.checking=false;Brain.creditError=reason;
    if(!value.isEmpty())Brain.credit=value;
    if(!isDestroyed()&&route==12)showCredit();
   });
  }).start();
 }
 int power(){
  ActivityManager.MemoryInfo info=new ActivityManager.MemoryInfo();getSystemService(ActivityManager.class).getMemoryInfo(info);
  int heat=Build.VERSION.SDK_INT>=29?getSystemService(PowerManager.class).getCurrentThermalStatus():0;
  int bat=getSystemService(BatteryManager.class).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
  return Local.workers(Runtime.getRuntime().availableProcessors(),info.availMem/1048576,bat,heat);}
 Switch toggle(String text,boolean checked){
  Switch s=new Switch(this);s.setText(text);s.setTextColor(ink);s.setTextSize(15+extra);s.setTypeface(font);s.setGravity(Gravity.CENTER_VERTICAL);
  s.setSwitchPadding(dp(8));s.setPadding(dp(14),dp(10),dp(14),dp(10));s.setMinHeight(dp(58));s.setBackground(bg(white));
  s.setThumbTintList(new android.content.res.ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{dark?0xff68f5cb:0xff00705d,dark?0xffeeeeee:0xff635f68}));
  s.setTrackTintList(android.content.res.ColorStateList.valueOf(dark?0xff78747e:0xffc9c4d0));s.setChecked(checked);put(s,10);return s;
 }
 void stats(){
  Progress progress=new Progress(db.getString("progress"+lang(),"{}"));
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setBackground(bg(0xffd1f5eb));panel.setPadding(dp(12),dp(12),dp(12),dp(14));
  TextView title=label(Languages.label[lang()]+"   •   "+progress.turns()+" نوبت گفتگو",16+extra,0xff084e43);title.setTypeface(font,1);panel.addView(title);
  LinearLayout row=new LinearLayout(this);panel.addView(row,-1,-2);
  for(int i=0;i<3;i++){
   LinearLayout cell=new LinearLayout(this);cell.setOrientation(1);cell.setGravity(17);cell.setPadding(dp(2),dp(8),dp(2),0);
   TextView t=label(progress.seen(i)<3?"—":Math.round(100*progress.mean(i))+"٪",17+extra,0xff16463a);
   t.setCompoundDrawablesWithIntrinsicBounds(null,glyph(new int[]{R.drawable.book,R.drawable.textsize,R.drawable.chat}[i],new int[]{0xff076855,0xff81430d,0xff69429d}[i]),null,null);
   cell.addView(t);cell.addView(label(Progress.label[i],13+extra,0xff16463a));row.addView(cell,new LinearLayout.LayoutParams(0,-2,1));
  }
  put(panel,8);
  txt(progress.focus()<0?"برای هر مهارت، سه پاسخ قابل ارزیابی لازمه.":"تخمین تمرینی   •   تمرکز بعدی روی "+Progress.label[progress.focus()],14,ink);
 }
 void memory(){
  route=2;page("معلم و حافظه");stats();
  txt("سبک معلم",15,ink);
  Spinner tutor=choices(methods,db.getInt("method",0));
  txt("هدف تمرین",15,ink);
  Spinner sk=choices(skills,db.getInt("skill",0));
  EditText bio=field("شغل و علاقه‌ها",false);bio.setText(db.getString("bio",""));
  EditText notes=field("برای گپ بعدی چه چیزی یادم باشه؟",false);notes.setSingleLine(false);notes.setMinLines(2);notes.setText(db.getString("notes",""));
  Switch off=toggle("گفتار فقط روی گوشی",db.getBoolean("offline",false));
  txt("این گزینه برای سرویس گفتار گوشیه. معلم آنلاین، علایق و یادداشت‌ها رو دریافت می‌کنه.",13,ink);
  button("ذخیره",R.drawable.heart,true,()->{db.edit().putString("bio",limit(bio,160)).putString("notes",limit(notes,400)).putInt("method",tutor.getSelectedItemPosition()).putInt("skill",sk.getSelectedItemPosition()).putBoolean("offline",off.isChecked()).apply();home();});
  button("پشتیبان و بازیابی",R.drawable.dots,false,()->{
   new AlertDialog.Builder(this).setTitle("حافظهٔ همین زبان‌آموز").setMessage("فایل بدون رمز شامل علایق، یادداشت و مرورهای ذخیره‌شده است. کلید، صدا، کارت‌های صوتی و ارزیابی‌ها در فایل نیستند. اول تغییرات رو ذخیره کن.")
   .setPositiveButton("خروجی",(d,i)->pick(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json").putExtra(Intent.EXTRA_TITLE,"Angel-memory.json"),21))
   .setNeutralButton("بازیابی",(d,i)->pick(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),22)).setNegativeButton("برگشت",null).show();
  });
  button("شروع دوبارهٔ ارزیابی‌ها",R.drawable.level,false,()->new AlertDialog.Builder(this).setMessage("آمار و سطح "+Languages.label[lang()]+" همین زبان‌آموز پاک بشه؟").setPositiveButton("پاک کردن",(d,i)->{db.edit().remove("progress"+lang()).remove(levelKey()).apply();memory();}).setNegativeButton("لغو",null).show());
 }
 String limit(EditText v,int n){return v.getText().toString().substring(0,Math.min(v.length(),n));}
 void pick(Intent i,int code){try{startActivityForResult(i,code);}catch(Exception e){sayToast("برنامهٔ مناسب پیدا نشد");}}
 boolean safe(String k){return k.matches("bio|notes|skill|topic|dictionary|(?:box|due)[0-2]_[0-2]");}
 void backup(Uri uri,boolean save){
  SharedPreferences data=db;
  new Thread(()->{try{
   if(save){JSONObject o=new JSONObject().put("schema",1);for(Map.Entry<String,?> x:data.getAll().entrySet())if(safe(x.getKey()))o.put(x.getKey(),x.getValue());
    try(OutputStream out=getContentResolver().openOutputStream(uri,"wt")){out.write(o.toString().getBytes("UTF-8"));}
    runOnUiThread(()->sayToast("فایل به مقصد انتخابی تحویل شد"));}
   else{
    ByteArrayOutputStream bytes=new ByteArrayOutputStream();try(InputStream in=getContentResolver().openInputStream(uri)){int n;byte[] b=new byte[4096];while((n=in.read(b))>0){if(bytes.size()+n>150000)throw new IOException();bytes.write(b,0,n);}}
    JSONObject o=new JSONObject(bytes.toString("UTF-8"));if(o.getInt("schema")!=1)throw new IOException();
    SharedPreferences.Editor edit=data.edit();Iterator<String> keys=o.keys();
    while(keys.hasNext()){String k=keys.next();if(!safe(k))continue;
     if(k.startsWith("due"))edit.putLong(k,Math.max(0,o.getLong(k)));
     else if(k.matches("bio|notes|dictionary")){String v=o.getString(k);if(v.length()>(k.equals("bio")?160:k.equals("notes")?400:24000))throw new IOException();edit.putString(k,v);}
     else{int v=o.getInt(k);if(v<0||v>(k.equals("topic")?2:k.equals("skill")?4:5))throw new IOException();edit.putInt(k,v);}}
    runOnUiThread(()->{if(!isDestroyed()&&data==db)new AlertDialog.Builder(this).setMessage("اطلاعات هم‌نام در حافظه جایگزین شوند؟").setPositiveButton("بازیابی",(d,x)->{edit.apply();topic=db.getInt("topic",0);memory();}).setNegativeButton("لغو",null).show();});}
  }catch(Exception e){runOnUiThread(()->sayToast("فایل یا دسترسی به مقصد رو بررسی کن"));}}).start();}
 Uri shot(){return Uri.parse("content://"+getPackageName()+".shot/page.jpg");}
 void camera(){if(!granted(cam)){requestPermissions(new String[]{cam},76);return;}
  new File(getCacheDir(),"page.jpg").delete();
  Intent i=new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE).putExtra(android.provider.MediaStore.EXTRA_OUTPUT,shot());
  i.setClipData(ClipData.newRawUri("page",shot()));i.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_READ_URI_PERMISSION);pick(i,12);}
 void ocr(Uri u,boolean temp){
  int id=++job;notice="در حال خواندن متن روی گوشی…";translatePage();boolean dir=en;
  new Thread(()->{String value="";
   try{value=Reader.read(this,u,dir,power()>1?3200:1900);}catch(Exception|LinkageError|OutOfMemoryError ex){}
   finally{if(temp)new File(getCacheDir(),"page.jpg").delete();}
   String r=value;runOnUiThread(()->{if(id!=job||isDestroyed())return;if(!r.isEmpty()){source=r;result="";}notice=r.isEmpty()?"متنی پیدا نشد. عکس روشن‌تر و صاف‌تر بگیر.":"پیش از ترجمه متن رو بررسی کن.";translatePage();});
  }).start();}
 protected void onActivityResult(int req,int code,Intent data){
  super.onActivityResult(req,code,data);
  if(req==93){capMenu();return;}
  if(req==73){audio();return;}
  if(req==74&&code==RESULT_OK&&data!=null&&data.getData()!=null){savePhoto(data.getData());return;}
  if(req==75&&code==RESULT_OK&&data!=null){ArrayList<String> words=data.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS);if(words!=null&&!words.isEmpty())sayToast("شنیدم • "+words.get(0));return;}
  if(req==92){
   if(code!=RESULT_OK){sayToast("زیرنویس شروع نشد. اجازهٔ اشتراک لغو شد.");return;}
   if(code==RESULT_OK&&data!=null&&Build.VERSION.SDK_INT>=29&&(PERSONAL||Brain.online())&&Talk.live==null&&Captions.active==null){
    try{startForegroundService(new Intent(this,Captions.class).putExtra("consent",data).putExtra("english",captionEnglish).putExtra("translate",captionTranslate));}
    catch(Exception e){sayToast("شروع سرویس رسانه ممکن نشد");}
   }return;
  }
  if(code!=RESULT_OK){if(req==12)new File(getCacheDir(),"page.jpg").delete();return;}
  if(!PERSONAL&&!Brain.online())return;if(!PERSONAL)db=getSharedPreferences("user"+Brain.account,0);
  if(req==12){ocr(shot(),true);return;}
  if(data==null)return;
  if(req==13){ArrayList<String> list=data.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS);if(list!=null&&!list.isEmpty()){source=list.get(0);result="";translatePage();}return;}
  if(data.getData()==null)return;
  if(req==11)ocr(data.getData(),false);else if(req==21||req==22)backup(data.getData(),req==21);}
 android.speech.tts.TextToSpeech voice;
 void speakResult(){if(en&&result.length()<350){demo.speak(getApplicationContext(),result,()->{},()->sayToast("پخش نشد"));return;}
  if(voice!=null)voice.shutdown();boolean targetFa=en;String line=result;
  voice=new android.speech.tts.TextToSpeech(this,code->{
   if(voice==null)return;
   if(code!=0||voice.setLanguage(targetFa?new Locale("fa","IR"):Locale.US)<0||db.getBoolean("offline",false)&&(voice.getVoice()==null||voice.getVoice().isNetworkConnectionRequired())){sayToast("صدای مناسب روی گوشی در دسترس نیست");return;}
   for(String s:Local.split(line))voice.speak(s,1,null,"read");
  });}
 void translatePage(){
  route=3;page("مترجم دوطرفه");
  btn(en?"انگلیسی به فارسی   ⇄":"فارسی به انگلیسی   ⇄",false,()->{job++;en=!en;if(!result.isEmpty()){String x=source;source=result;result=x;}notice="";translatePage();});
  txt("عکس روی گوشی خوانده می‌شه. ترجمهٔ متنِ بیرون از واژه‌نامه با معلم انجام می‌شه.",14,ink);
  EditText v=field("متن رو بنویس یا عکس بگیر",false);v.setSingleLine(false);v.setMinLines(3);v.setMaxLines(8);v.setGravity(Gravity.START|Gravity.TOP);v.setTextDirection(en?View.TEXT_DIRECTION_LTR:View.TEXT_DIRECTION_RTL);v.setText(source);
  v.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence x,int a,int b,int c){}public void onTextChanged(CharSequence s,int a,int b,int c){source=s.toString();job++;result="";}public void afterTextChanged(Editable e){}});
  btn("عکس از صفحهٔ کتاب",false,this::camera);
  btn("انتخاب تصویر",false,()->pick(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),11));
  if(!db.getBoolean("offline",false))btn("گفتار با سرویس گوشی",false,()->pick(new Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH).putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE,en?"en-US":"fa-IR").putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL,"free_form"),13));
  TextView progress=txt(notice,14,teal);
  btn(Brain.online()?"ترجمه":"جستجو در واژه‌نامه",true,()->translate(progress));
  button("باز کردن متن در مترجم گوگل",R.drawable.world,false,()->{
   String line=source.trim();if(line.isEmpty()){v.setError("ابتدا متن یا عکس وارد کن");return;}
   if(line.length()>12000){sayToast("متن رو به بخش‌های کوتاه‌تر تقسیم کن");return;}
   try{startActivity(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,line).setPackage("com.google.android.apps.translate"));}
   catch(Exception e){sayToast("مترجم گوگل نصب نیست یا دریافت متن رو پشتیبانی نمی‌کنه");}
  });
  if(!result.isEmpty()){
   TextView out=txt(result,17,ink);out.setTextIsSelectable(true);out.setGravity(Gravity.START);out.setTextDirection(en?View.TEXT_DIRECTION_RTL:View.TEXT_DIRECTION_LTR);
   btn("شنیدن ترجمه",false,this::speakResult);
   btn("ذخیرهٔ جفت عبارت در واژه‌نامهٔ محلی",false,()->{
    if(result.isEmpty()||source.length()>200||result.length()>200||source.isEmpty()||(source+result).matches("(?s).*[=\\n].*")){sayToast("یک جفت عبارت کوتاه و یک‌خطی انتخاب کن");return;}
    String entry=(en?source+"="+result:result+"="+source)+"\n"+db.getString("dictionary","");
    if(entry.length()>24000){sayToast("ظرفیت واژه‌نامه پر شده");return;}
    db.edit().putString("dictionary",entry).apply();sayToast("ذخیره شد");});
  }
  btn("پاک کردن",false,()->{job++;source=result=notice="";translatePage();});
  btn("برگشت",false,this::home);
 }
 void translate(TextView progress){
  String input=source.trim();boolean dir=en;if(input.isEmpty())return;
  int id=++job; Brain model=new Brain();boolean available=Brain.online();String words=db.getString("dictionary","");
  progress.setText("در حال ترجمه…");
  new Thread(()->{
   StringBuilder wordsPlaceholder=new StringBuilder(),buffer=new StringBuilder();String message="ترجمه آماده است";
   try{
    try(BufferedReader br=new BufferedReader(new InputStreamReader(getAssets().open("phrases.txt"),"UTF-8"))){String x;while((x=br.readLine())!=null)wordsPlaceholder.append(x).append('\n');}
    String hit=Local.lookup(input,dir,words+"\n"+wordsPlaceholder);
    if(!hit.isEmpty()){buffer.append(hit);message="از واژه‌نامهٔ گوشی";}
    else if(!available){message="عبارت در واژه‌نامه نیست. برای ترجمهٔ آزاد معلم رو فعال کن.";}
    else{
     java.util.List<String> parts=Local.split(input);
     for(int i=0;i<parts.size();i++){
      if(id!=job)return;String label="بخش "+(i+1)+" از "+parts.size();runOnUiThread(()->{if(id==job)progress.setText(label);});
      String part=model.translate(parts.get(i),dir);if(buffer.length()>0)buffer.append("\n");buffer.append(part);}
    }
   }catch(Exception ex){message="ترجمه کامل نشد • "+Brain.err(ex);}
   String m=message;runOnUiThread(()->{if(id!=job||isDestroyed())return;notice=m;result=buffer.toString();translatePage();});
  }).start();
 }
 public void onBackPressed(){if(route==8){appearance();return;}if(route==7||person.getBoolean("intro",false)||Talk.live!=null){moveTaskToBack(true);return;}if(!PERSONAL&&!Brain.online()){super.onBackPressed();return;}if(Captions.active!=null){moveTaskToBack(true);return;}if(route==6)home();else if(route==1)login();else if(route>1)home();else super.onBackPressed();}
 protected void onDestroy(){demo.stop();job++;if(voice!=null){voice.shutdown();voice=null;}super.onDestroy();}
 boolean captionEnglish=true,captionTranslate=false,showingActive;
 static final java.util.concurrent.atomic.AtomicBoolean probing=new java.util.concurrent.atomic.AtomicBoolean();
 void probe(TextView output){
  if(!probing.compareAndSet(false,true)){sayToast("آزمون در حال اجراست");return;}
  output.setText("بررسی نمونهٔ انگلیسی…");
  new Thread(()->{
   String message;
   try{
    File folder=CaptionLogic.install(getNoBackupFilesDir(),"en015",getAssets().open("en015.zip"));
    StringBuilder transcript=new StringBuilder();
    try(org.vosk.Model speech=new org.vosk.Model(folder.getPath());org.vosk.Recognizer rec=new org.vosk.Recognizer(speech,16000f);InputStream sample=getAssets().open("check.pcm")){
     byte[] b=new byte[3200];int n;
     while((n=sample.read(b))>0)if(rec.acceptWaveForm(b,n))transcript.append(new JSONObject(rec.getResult()).optString("text")).append(" ");
     transcript.append(new JSONObject(rec.getFinalResult()).optString("text"));
    }
    message=(transcript.toString().contains("one zero")?"نمونه با موفقیت خوانده شد":"نتیجهٔ نمونه نیاز به بررسی دارد")+"\n"+transcript;
   }catch(Exception|LinkageError|OutOfMemoryError e){message="آزمون ناموفق • "+e.getClass().getSimpleName();}
   probing.set(false);String report=message;
   runOnUiThread(()->{if(!isDestroyed())output.setText(report);});
  },"CaptionTest").start();
 }
 void capChanged(){if(route==5||route==0)draw();}
 void capMenu(){
  showingActive=Captions.active!=null;route=5;page("زیرنویس زنده");
  if(Captions.active!=null){
   txt("زیرنویس فعاله. به پخش‌کننده برگرد. با دکمهٔ جابه‌جایی می‌تونی پنجره رو بالا یا پایین ببری.",16,ink);
   btn("پایان زیرنویس",true,()->stopService(new Intent(this,Captions.class)));return;}
  if(Build.VERSION.SDK_INT<29){txt("دریافت صدای رسانه به اندروید ۱۰ یا بالاتر نیاز داره.",16,ink);btn("برگشت",false,this::home);return;}
  FrameLayout box=new FrameLayout(this);box.setBackground(bg(white));box.setClipToOutline(true);box.addView(new Cinema(this),-1,-1);
  LinearLayout sample=new LinearLayout(this);sample.setOrientation(1);sample.setGravity(17);
  TextView original=label("",17+extra,-1),translated=label("",15+extra,0xff90f9ce);
  sample.addView(original);sample.addView(translated);
  box.addView(sample,new FrameLayout.LayoutParams(-1,dp(84+extra*4),Gravity.BOTTOM));
  LinearLayout.LayoutParams dims=new LinearLayout.LayoutParams(-1,dp(178+extra*8));dims.topMargin=dp(6);col.addView(box,dims);
  txt("پیش‌نمایش   •   زبان صدای فیلم",14,ink);
  Spinner language=choices(new String[]{"انگلیسی","فارسی"},captionEnglish?0:1);
  Switch dual=toggle("ترجمه زیر متن اصلی",captionTranslate&&Brain.online());
  Runnable preview=()->{
   captionEnglish=language.getSelectedItemPosition()==0;captionTranslate=dual.isChecked()&&Brain.online();
   original.setText(captionEnglish?"Look at the sky!":"آسمون رو نگاه کن!");
   translated.setText(captionEnglish?"آسمون رو نگاه کن!":"Look at the sky!");
   translated.setVisibility(captionTranslate?View.VISIBLE:View.GONE);
  };
  language.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
   public void onItemSelected(AdapterView<?> p,View v,int i,long id){preview.run();}
   public void onNothingSelected(AdapterView<?> p){}
  });
  dual.setOnCheckedChangeListener((v,on)->{if(on&&!Brain.online()){dual.setChecked(false);login();return;}preview.run();});preview.run();
  txt(Brain.online()?"ترجمه از اعتبار مشترک استفاده می‌کنه.":"متن اصلی آفلاینه. برای ترجمه، معلم رو فعال کن.",13,ink);
  if(!android.provider.Settings.canDrawOverlays(this))button("اجازهٔ پنجرهٔ شناور",R.drawable.caption,false,()->{try{pick(new Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())),93);}catch(Exception e){sayToast("اجازهٔ نمایش روی برنامه‌ها رو بده");}});
  btn("شروع زیرنویس زنده",true,()->{
   if(probing.get()){sayToast("صبر کن تا تست تمام بشه");return;}captionEnglish=language.getSelectedItemPosition()==0;
   captionTranslate=dual.isChecked()&&Brain.online();
   if(!android.provider.Settings.canDrawOverlays(this)){sayToast("اول اجازهٔ نمایش روی برنامه‌ها رو بده");return;}
   if(checkSelfPermission("android.permission.RECORD_AUDIO")!=0)requestPermissions(new String[]{"android.permission.RECORD_AUDIO"},91);
   else captureAsk();});
  button("راهنمای پخش",R.drawable.play,false,()->new AlertDialog.Builder(this).setTitle("همراه فیلم").setMessage("پنجرهٔ شناور رو فعال کن، شروع رو بزن و در پنجرهٔ اندروید پخش‌کننده رو انتخاب کن. بعد فیلم رو پخش کن. بعضی برنامه‌ها اجازهٔ دریافت صدا نمی‌دن.").setPositiveButton("باشه",null).show());
  TextView report=label("",14,ink);
  button("آزمایش با صدای نمونه",R.drawable.headphones,false,()->probe(report));put(report,8);
 }
 void captureAsk(){
  pick(getSystemService(android.media.projection.MediaProjectionManager.class).createScreenCaptureIntent(),92);
 }
}
