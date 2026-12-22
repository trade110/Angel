package ai.fereshteh;
import java.io.*;
import java.net.*;
import org.json.JSONObject;
public class CreditTests {
 static class Fake extends HttpURLConnection{
  boolean closed;
  Fake(int code)throws Exception{super(new URL(AvalAI.CREDIT));responseCode=code;}
  public int getResponseCode(){return responseCode;}
  public void connect(){}
  public boolean usingProxy(){return false;}
  public void disconnect(){closed=true;}
  public InputStream getInputStream()throws IOException{return new ByteArrayInputStream("{\"total_unit\":6.44,\"remaining_irt\":742927.85,\"remaining_unit\":0}".getBytes("UTF-8"));}
 }
 public static void main(String[] args)throws Exception{
  String token="aa-"+"example_only";
  assert AvalAI.key(" Bearer "+token+" ").equals(token);
  assert AvalAI.key("other").isEmpty()&&AvalAI.key(token+"\nx").isEmpty();
  Fake c=new Fake(200);String s=AvalAI.read(c,token);
  assert s.contains("742,927.85")&&s.contains("6.44");
  assert c.closed&&!c.getInstanceFollowRedirects()&&!c.getUseCaches();
  assert c.getRequestMethod().equals("GET")&&c.getRequestProperty("Authorization").equals("Bearer "+token);
  for(int code:new int[]{302,401,403,429,500}){
   Fake bad=new Fake(code);
   try{AvalAI.read(bad,token);throw new AssertionError();}catch(Brain.Failure e){assert e.code==code&&bad.closed;}
  }
  assert AvalAI.format(new JSONObject().put("total_unit","2.5").put("exchange_rate",80000)).contains("200,000");
  assert !AvalAI.format(new JSONObject().put("total_unit",0)).contains("تومان");
  assert AvalAI.format(new JSONObject().put("remaining_irt",0)).contains("0");
  try{AvalAI.format(new JSONObject());throw new AssertionError();}catch(IOException expected){}
  long id=Brain.session;Brain.secret=token;Brain.credit=s;Brain.clear();
  assert Brain.session!=id&&Brain.credit.isEmpty()&&Brain.secret.isEmpty();
  System.out.println("AvalAI mock credit checks passed");
 }
}
