package ai.fereshteh;
import java.util.*;
import org.json.*;
final class Voice {
 enum Act { TALK, STOP, HOLD, GO, REPEAT, WORD, LINE, REVIEW, GOOD, AGAIN, CANCEL, HELP, FINISH, RETRY, LEVEL, SHADOW, NEXT }
 static String clean(String v){
  return v.toLowerCase(Locale.ROOT).replace('ي','ی').replace('ك','ک').replace('‌',' ').replaceAll("[ًَُِّٰ]","").replaceAll("[.!?؟،,؛:]+"," ").trim().replaceAll(" +"," ");
 }
 static Act command(String raw){
  String s=clean(raw).replaceFirst("^((فرشته|angel|لطفا|please) +)+","").replaceFirst(" (لطفا|please)$","");
  if(s.matches("تمرین تکرار|تمرین کن با من|تمرین جمله|با هم تکرار کنیم|تمرین تلفظ|shadowing|practice this sentence"))return Act.SHADOW;
  if(s.matches("تعیین سطح( کن|م کن| بگیر)?|سطحم (رو |را )?(بسنج|مشخص کن)|از من تعیین سطح بگیر|آزمون سطح|placement test|test my level"))return Act.LEVEL;
  if(s.matches("پایان( جلسه| مکالمه)?|تموم کن|تمام کن|قطع کن|خدا ?حافظ|تمام|stop|finish|end session"))return Act.STOP;
  if(s.matches("صبر کن|وایسا|یک لحظه|مکث( کن)?|pause|hold on"))return Act.HOLD;
  if(s.matches("ادامه( بده| بدیم)?|resume|continue|go on"))return Act.GO;
  if(s.matches("تکرار( کن)?|دوباره بگو|یه بار دیگه بگو|باز بگو|repeat( please)?|say it again"))return Act.REPEAT;
  if(s.matches("دوباره بفرست|retry"))return Act.RETRY;
  if(s.matches("خودم بودم|ثبت تمرین|save lesson"))return Act.FINISH;
  if(s.matches("راهنما|چه دستوراتی|voice commands|commands"))return Act.HELP;
  if(s.matches("مرور( کن| لغات| کلمات)?|یادآوری|review( words)?"))return Act.REVIEW;
  if(s.matches("یادم بود|بلدم|i remember|got it"))return Act.GOOD;
  if(s.matches("یادم نبود|بلد نیستم|again|forgot"))return Act.AGAIN;
  if(s.matches("لغو( کن)?|بی خیال|cancel|never mind"))return Act.CANCEL;
  if(s.matches("بعدی|next"))return Act.NEXT;
  if(s.matches(".*(جمله|عبارت).*ذخیره کن.*|save (this |the )?(sentence|phrase)"))return Act.LINE;
  if(s.matches(".*(ذخیره کن(د)?|یادداشت کن|به حافظه بسپار|نگه دار)( .*)?|.*یاد ?آوری کن|.*یادم بنداز|save( this| the)?( word( [a-z]+)?)?|remind me later"))return Act.WORD;
  return Act.TALK;
 }
 static String phrase(String line){
  String first=line.trim().split("[.!?؟؛\\n]",2)[0].trim();
  if(!first.matches(".*[a-zA-Z].*"))return "";
  String[] parts=first.split(" +");
  return String.join(" ",Arrays.copyOf(parts,Math.min(10,parts.length)));
 }
 static String[] tokens(String s){
  String norm=s.toLowerCase(Locale.ROOT).replace("’","").replace("'","").replaceAll("[^a-z ]"," ").trim();
  return norm.isEmpty()?new String[0]:norm.split(" +");
 }
 static int overlap(String sample,String response){
  String[] a=tokens(sample),b=tokens(response);if(a.length==0||b.length==0)return 0;
  int[] table=new int[b.length+1];
  for(String word:a){
   int diagonal=0;
   for(int j=1;j<=b.length;j++){
    int before=table[j];table[j]=word.equals(b[j-1])?1+diagonal:Math.max(before,table[j-1]);diagonal=before;
   }
  }
  return 200*table[b.length]/(a.length+b.length);
 }
 static class Word {
  String text;double start,end,confidence;boolean fa;
  double score;Word before;
  Word(JSONObject o,boolean f){
   text=o.optString("word");start=o.optDouble("start",0);end=o.optDouble("end",0);fa=f;confidence=o.optDouble("conf",0);
  }
 }
 static double add(List<Word> all,JSONObject o,boolean fa){
  JSONArray a=o.optJSONArray("result");double sum=0,n=0;
  if(a!=null)for(int i=0;i<a.length()&&i<100;i++){
   Word w=new Word(a.optJSONObject(i),fa);double d=w.end-w.start;
   if(d>0){sum+=d*w.confidence;n+=d;all.add(w);}
  }
  return n==0?0:sum/n;
 }
 // Select non-overlapping word spans. Changing languages needs evidence.
 static String mix(JSONObject fa,JSONObject en,boolean expectFa){
  List<Word> all=new ArrayList<>();add(all,fa,true);add(all,en,false);
  // Monolingual decoders are often overconfident on the other language.
  // Give connected pronoun + verb spans and sentence-final verbs contextual weight.
  String persian=clean(fa.optString("text"));
  boolean frame=persian.matches("^(من|ما|تو|شما|اون|اونا) (می|نمی|باید|دوست|میتون|میخوام).*");
  double faStart=all.isEmpty()?0:all.get(0).start;
  all.sort(Comparator.comparingDouble(w->w.end));Word best=null;
  for(Word w:all){
   double gain=(w.end-w.start)*(w.confidence-.30+(w.fa==expectFa?.045:0))-.014;
   if(w.fa&&w.confidence>.63&&w.text.matches("من|منم|میخوام|میخواهم|لطفا|معنی|چطور|یعنی|میشه|سلام|کلمه|بگو"))gain+=.105;
   if(frame&&w.fa&&w.start-faStart<.65&&w.confidence>.30)gain+=.24;
   if(frame&&w.fa&&w.confidence>.48&&persian.endsWith(w.text)&&w.text.matches("(ب|می|نمی).{2,}(م|ی|د|یم|ید|ند)"))gain+=.39;
   w.score=gain;
   for(Word prev:all){
    if(prev==w)break;
    if(prev.end>w.start+.035)continue;
    double score=prev.score+gain-(prev.fa==w.fa?0:.105);
    if(score>w.score){w.score=score;w.before=prev;}
   }
   if(best==null||w.score>best.score)best=w;
  }
  LinkedList<String> words=new LinkedList<>();
  for(Word w=best;w!=null&&w.score>0;w=w.before)words.addFirst(w.text);
  return String.join(" ",words);
 }
 static final class Heard{
  final String fa,en,mixed,control;final Act act;
  Heard(JSONObject f,JSONObject e,JSONObject g,boolean prefer){
   fa=clean(f.optString("text"));en=clean(e.optString("text"));mixed=mix(f,e,prefer);
   String candidate=clean(g.optString("text"));
   String c=command(fa)!=Act.TALK?fa:command(en)!=Act.TALK?en:"";

   if(c.isEmpty()&&(candidate.startsWith("فرشته ")||candidate.equals("تکرار کن")||candidate.equals("صبر کن")||candidate.equals("مرور کن")||candidate.equals("پایان جلسه"))&&
     add(new ArrayList<>(),g,true)>.87&&(!en.matches("[a-z]+")||add(new ArrayList<>(),e,false)<.75))c=candidate;
   control=c;act=command(c);
  }
 }
 static String word(String phrase){
  String s=clean(phrase);
  return s.matches("[a-z]+(['-][a-z]+)*")?s:"";
 }
 static String explicit(String phrase){
  String s=clean(phrase).replaceFirst("^(فرشته |angel )?((این )?کلمه |save (the )?word )?","")
    .replaceFirst(" (رو |را )?ذخیره کن.*$","");
  return s.matches("this|it|word|save|work|that")?"":word(s);
 }
}
