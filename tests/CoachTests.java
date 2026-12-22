package ai.fereshteh;
import org.json.*;
import java.util.*;
class CoachTests{
 public static void main(String[] args)throws Exception{
  Progress progress=new Progress("{}");
  JSONObject rating=new JSONObject().put("practice",new JSONObject().put("grammar",0).put("words",2).put("expression",-1));
  for(int i=0;i<3;i++)assert progress.observe(rating);
  assert progress.focus()==1&&progress.seen(2)==0&&progress.turns()==3;
  assert !progress.observe(new JSONObject().put("action","stop"));
  assert new Progress(progress.toString()).advice().contains("grammar");
  double before=progress.mean(1);rating.getJSONObject("practice").put("grammar",2);progress.observe(rating);assert progress.mean(1)>before;
  Coach c=new Coach();c.exam=true;c.opening=true;
  JSONObject r=new JSONObject().put("score",4);
  assert c.assess(r).isEmpty()&&c.step()==0;
  c.opening=false;c.assess(r.put("score",-1));assert c.step()==0;
  for(int n:new int[]{1,2,2,3})assert c.assess(r.put("score",n)).isEmpty();
  assert c.assess(r.put("score",2)).equals("B1")&&!c.exam;
  c.junior=true;assert c.instructions("English","","",true).contains("child-friendly");
  JSONObject response=Coach.parse("```json\n{\"en\":\"Try this\",\"action\":\"save_word\",\"term\":\"offer\"}\n```");
  assert response.getString("term").equals("offer")&&response.getString("fa").isEmpty();
  try{Coach.parse("{}");throw new AssertionError();}catch(java.io.IOException ok){}
  JSONArray list=new JSONArray().put(Brain.msg("system","teach")).put(Brain.msg("user","test"));
  JSONObject request=Coach.nativeRequest("teach",list,new byte[32000]);
  JSONObject data=request.getJSONArray("contents").getJSONObject(0).getJSONArray("parts").getJSONObject(1).getJSONObject("inlineData");
  byte[] wav=Base64.getDecoder().decode(data.getString("data"));
  assert wav.length==32044&&new String(wav,0,4,"ASCII").equals("RIFF");
  assert !Coach.nativeRequest("teach",list,null).toString().contains("inlineData");
  System.out.println("Coach OK: assessment, child prompt, structured output, optional audio envelope");
 }
}
