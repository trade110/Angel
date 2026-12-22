package ai.fereshteh;
import java.util.Locale;
public class Lesson {
 public static final String[] themes={"مذاکره و خرید","سفر","گپ روزمره"};
 // Persian prompt, English prompt, example, accepted intent, transfer question
 static final String[][][] bank={
 {{"از فروشنده بخواه قیمت بهتری پیشنهاد بده.","How can I help you?","Could you offer a better price?","discount|better price|lower|cheaper|reduce|best price","What would you ask if you ordered two hundred units?"},
 {"زمان تحویل کمپرسورها رو بپرس.","Your order is ready.","When can you deliver the compressors?","when|how soon|how long|lead time|delivery date","Now ask about the delivery of a chiller."},
 {"دربارهٔ مدت گارانتی بپرس.","Any other questions?","How long is the warranty?","warranty|guarantee","Ask about the warranty on a replacement part."}},
 {{"یک اتاق رزرو کن.","Welcome to our hotel.","I'd like to book a room.","room|reservation|book|stay","Now ask for a room for two people."},
 {"هزینهٔ هر شب رو بپرس.","We have a double room.","How much is it per night?","how much|cost|price|rate","Ask for the price of a single room."},
 {"دربارهٔ صبحانه بپرس.","Your room is on the second floor.","Is breakfast included?","breakfast","Ask what time breakfast starts."}},
 {{"یه نوشیدنی سفارش بده.","What would you like?","I'd like a coffee, please.","coffee|water|tea|juice|milk|soda","Now order a drink for a friend."},
 {"هزینه‌اش رو بپرس.","Here you go.","How much is that?","how much|cost|price","Ask about the price of a sandwich."},
 {"برای فردا پیشنهاد پیاده‌روی بده.","What shall we do tomorrow?","Shall we go for a walk?","walk|hike|stroll","Invite your friend for a walk next week."}}};
 public int topic,i,stage,help,independent;
 public boolean fa=true,done,repeat,review;
 public String p="سلام، من فرشته‌ام. خوشحالم با هم آشنا می‌شیم. امروز چطوری؟ فارسی یا انگلیسی، هر جور راحتی.",e="Hi! How are you today?",heard="";
 public int[] scores={-1,-1,-1};
 String[] row(){return bank[topic][i];}
 public Lesson(int t){topic=t;}
 public void startReview(int n){i=n; review=true;stage=3;fa=false;p="بیا این بار توی یه موقعیت تازه امتحان کنیم.";e=row()[4];}
 void ask(){stage=2;fa=false;repeat=false;p=independent>=2&&!repeat?"این بار اول به انگلیسی گوش کنیم.":row()[0];e=row()[1];}
 public void reply(String raw){
 if(done)return;
 String s=raw.toLowerCase(Locale.ROOT).replaceAll("[^a-zآ-ی ]"," ").trim().replaceAll(" +"," ");
 if(s.isEmpty())return;
 heard=raw;
 if(stage==0){fa=false;stage=1;p="ممنون که گفتی. یه سؤال کوتاه دارم. اگه خواستی بگو «Help».";e="Do you prefer mornings or evenings?";return;}
 if(stage==1){
 if(s.matches(".*(morning|evening|night|both|صبح|شب|عصر).*"))independent++;
 else if(!repeat){repeat=true;p="صبح رو بیشتر دوست داری یا عصر؟";e="Mornings or evenings?";return;}
 ask();return;}
 String[] r=row();
 boolean ok=(" "+s+" ").matches(".* ("+r[3]+") .*");
 if(!ok&&!repeat){repeat=true;help++;p=r[0]+" مثلاً می‌تونی بگی";e=r[2];return;}
 String correction=s.contains("give me discount")?"قبل از discount یک a میاد. مؤدبانه‌ترش اینه":s.contains("i am agree")?"برای موافقت می‌گیم I agree. نمونهٔ این تمرین رو هم بشنو.":ok?"عبارت مرتبط رو شنیدم. یه نمونه هم با هم گوش کنیم.":"این بار مطمئن نشدم. یه نمونه رو با هم بشنویم.";
 scores[i]=ok&&!repeat&&!s.contains("give me discount")?2:ok?1:0;
 if(scores[i]==2)independent++;
 p=correction;e=r[2];stage=4;
 }
 public void advance(){
 if(review||i==2){done=true;p="ممنون از گپ امروز. هر وقت خواستی باز با هم تمرین کنیم.";e="See you next time!";return;}
 i++;ask();}
 public static long interval(int box){return new int[]{1,2,4,8,16,32}[Math.max(0,Math.min(5,box))]*86400000L;}
}
