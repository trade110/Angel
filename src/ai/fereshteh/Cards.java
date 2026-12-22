package ai.fereshteh;
import org.json.*;
final class Cards {
 static final String KEY="voiceCardsV1";
 static final long TEN=600000L;
 final JSONArray data;
 Cards(String json){JSONArray a;try{a=new JSONArray(json);}catch(Exception e){a=new JSONArray();}data=a;}
 int size(){return data.length();}
 JSONObject find(String text){
  for(int i=0;i<size();i++)if(data.optJSONObject(i).optString("text").equalsIgnoreCase(text))return data.optJSONObject(i);
  return null;
 }
 boolean save(String text,long now){
  if(text.trim().isEmpty()||text.length()>350)return false;
  try{
   JSONObject c=find(text);
   if(c==null){if(size()>=500)return false;c=new JSONObject().put("text",text).put("box",0);data.put(c);}
   c.put("due",now+TEN);return true;
  }catch(Exception e){return false;}
 }
 String earliest(long until){
  long first=Long.MAX_VALUE;String s="";
  for(int i=0;i<size();i++){
   JSONObject c=data.optJSONObject(i);long d=c.optLong("due",0);
   if(d<=until&&d<first){first=d;s=c.optString("text");}
  }
  return s;
 }
 void rate(String text,boolean known,long now){
  JSONObject c=find(text);if(c==null)return;
  int box=known?Math.min(6,c.optInt("box",0)+1):0;
  try{c.put("box",box).put("due",now+(known?86400000L*(1L<<(box-1)):TEN));}catch(Exception ignored){}
 }
}
