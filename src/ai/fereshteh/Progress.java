package ai.fereshteh;
import org.json.*;
final class Progress {
 static final String[] skill={"words","grammar","expression"};
 static final String[] label={"واژگان","دستور زبان","بیان منظور"};
 private final JSONObject data;
 Progress(String json){
  JSONObject d;try{d=new JSONObject(json);}catch(Exception e){d=new JSONObject();}data=d;
 }
 int turns(){return data.optInt("turns");}
 int seen(int i){return data.optInt("n"+i);}
 double mean(int i){return (1+data.optDouble("s"+i,0))/(2+data.optDouble("w"+i,0));}
 // Discount old evidence. A missing rating never counts as a wrong answer.
 boolean observe(JSONObject answer){
  if(!answer.optString("action","talk").equals("talk"))return false;
  JSONObject evidence=answer.optJSONObject("practice");
  try{
   data.put("turns",turns()+1);
   for(int i=0;i<3&&evidence!=null;i++){
    int grade=evidence.optInt(skill[i],-1);
    if(grade<0||grade>2)continue;
    data.put("n"+i,seen(i)+1);
    data.put("w"+i,0.95*data.optDouble("w"+i,0)+1);
    data.put("s"+i,0.95*data.optDouble("s"+i,0)+grade/2.0);
   }
   return true;
  }catch(Exception e){return false;}
 }
 int focus(){
  int pick=-1;
  for(int i=0;i<3;i++)if(seen(i)>=3&&(pick<0||mean(i)<mean(pick)))pick=i;
  return pick;
 }
 String advice(){
  int i=focus();if(i<0)return "";
  return "When relevant, "+(mean(i)<.55?"offer a simpler guided example for ":mean(i)<.75?"practice ":"offer a slightly harder challenge in ")+skill[i]+". Never state a grade.";
 }
 public String toString(){return data.toString();}
}
