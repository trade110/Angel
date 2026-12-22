package ai.fereshteh;
import java.io.*;
import java.net.*;
import java.math.BigDecimal;
import java.text.*;
import java.util.Locale;
import org.json.JSONObject;

final class AvalAI {
 static final String CHAT="https://api.avalai.ir/v1/chat/completions";
 static final String CREDIT="https://api.avalai.ir/user/v1/credit";
 static String key(String input){
  String k=input.trim().replaceFirst("(?i)^Bearer +","");
  return k.matches("aa-[A-Za-z0-9._~-]{8,512}")?k:"";
 }
 static BigDecimal number(JSONObject o,String name){
  String s=o.optString(name,"");
  if(!s.matches("-?[0-9]{1,24}([.][0-9]{1,32})?([eE][+-]?[0-9]{1,2})?"))return null;
  return new BigDecimal(s);
 }
 static String format(JSONObject o)throws IOException{
  BigDecimal units=number(o,"total_unit"),irt=number(o,"remaining_irt"),rate=number(o,"exchange_rate");
  if(units==null&&irt==null)throw new IOException();
  DecimalFormat f=new DecimalFormat("#,##0.######",DecimalFormatSymbols.getInstance(Locale.US));
  String amount="";
  if(irt!=null)amount="ماندهٔ حساب • "+f.format(irt)+" تومان";
  else if(rate!=null&&rate.signum()>0)amount="معادل تقریبی • "+f.format(units.multiply(rate))+" تومان";
  if(units!=null)amount+=(amount.isEmpty()?"":"\n")+"کل اعتبار • "+f.format(units)+" واحد";
  return amount;
 }
 static String fetch(String token)throws Exception{
  try{return read((HttpURLConnection)new URL(CREDIT).openConnection(),token);}
  catch(Brain.Failure e){
   if(e.code!=404)throw e;
   return read((HttpURLConnection)new URL("https://api.avalai.ir/user/1/credit").openConnection(),token);
  }
 }
 static String read(HttpURLConnection c,String token)throws Exception{
  try{
   c.setInstanceFollowRedirects(false);c.setUseCaches(false);
   c.setConnectTimeout(6000);c.setReadTimeout(9000);c.setRequestMethod("GET");
   c.setRequestProperty("Authorization","Bearer "+token);
   c.setRequestProperty("Accept","application/json");
   int code=c.getResponseCode();if(code!=200)throw new Brain.Failure(code);
   try(java.io.Reader r=new InputStreamReader(c.getInputStream(),"UTF-8")){
    StringBuilder s=new StringBuilder();char[] buf=new char[2048];int n;
    while((n=r.read(buf))!=-1){s.append(buf,0,n);if(s.length()>262144)throw new IOException();}
    return format(new JSONObject(s.toString()));
   }
  }finally{c.disconnect();}
 }
}
