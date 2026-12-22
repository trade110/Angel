package ai.fereshteh;
import org.json.*;
import java.nio.file.*;
import java.util.*;
public class VoiceTests{
 static JSONObject word(String text,double start,double end,double conf)throws Exception{
  return new JSONObject().put("word",text).put("start",start).put("end",end).put("conf",conf);
 }
 static JSONObject result(JSONObject...words)throws Exception{return new JSONObject().put("result",new JSONArray(Arrays.asList(words)));}
 public static void main(String[] args)throws Exception{
  assert Voice.command("این کلمه را ذخیره کن در حافظه بعدا به من یادآوری کن")==Voice.Act.WORD;
  assert Voice.command("فرشته مکث")==Voice.Act.HOLD;
  assert Voice.command("فرشته تمرین جمله")==Voice.Act.SHADOW;
  assert Voice.phrase("We can try. Ask again!").equals("We can try");
  assert Voice.phrase("...").isEmpty();
  assert Voice.overlap("We can try.","we CAN try")==100;
  assert Voice.overlap("this is my book","book my is this")<50;
  assert Voice.overlap("We can try","") ==0;
  assert Voice.command("فرشته لطفاً سطحم رو مشخص کن")==Voice.Act.LEVEL;
  assert Voice.command("save word offer")==Voice.Act.WORD;
  assert Voice.command("فرشته ادامه بده")==Voice.Act.GO;
  assert Voice.command("stop the car")==Voice.Act.TALK;
  assert Voice.command("پایان جلسه")==Voice.Act.STOP;
  assert Voice.command("این جمله رو ذخیره کن")==Voice.Act.LINE;
  assert Voice.explicit("این کلمه رو ذخیره کن").isEmpty();
  assert Voice.explicit("کلمه discount رو ذخیره کن").equals("discount");
  assert Voice.explicit("save word warranty").equals("warranty");
  JSONObject fa=result(word("من",0,.4,.99),word("چیز",.4,1,.2),word("میخوام",1,1.5,.97));
  JSONObject en=result(word("of",0,.4,.2),word("discount",.4,1,.98),word("other",1,1.5,.2));
  assert Voice.mix(fa,en,false).equals("من discount میخوام");
  assert Voice.mix(new JSONObject(),new JSONObject(),true).isEmpty();
  Cards cards=new Cards("[]");assert cards.save("Warranty",0)&&cards.save("warranty",0)&&cards.size()==1;
  cards=new Cards(cards.data.toString());
  assert cards.earliest(599999).isEmpty()&&cards.earliest(600000).equals("Warranty");
  cards.rate("Warranty",true,600000);
  assert cards.earliest(600000+86399999).isEmpty();
  assert cards.earliest(600000+86400000).equals("Warranty");
  cards.rate("Warranty",false,87000000);
  assert cards.earliest(87600000).equals("Warranty");
  System.out.println("Voice controls, code switching, saved words and due times OK");
  if(args.length>0){
   List<String> g=Files.readAllLines(Paths.get("out/commands"));int i=0;
   for(String line:Files.readAllLines(Paths.get("out/pairs"))){
    JSONArray a=new JSONArray(line);
    Voice.Heard h=new Voice.Heard(a.getJSONObject(0),a.getJSONObject(1),new JSONArray(g.get(i++)).getJSONObject(0),true);
    System.out.println(i+" "+h.act+" "+h.mixed);
   }
  }
 }
}
