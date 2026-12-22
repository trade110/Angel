package ai.fereshteh;
import java.util.*;
class Local{
 static int workers(int n,long free,int battery,int heat){return free<1800||battery>=0&&battery<20||heat>=2?1:Math.max(1,Math.min(6,n/2));}
 static boolean valid(String u){return u.matches("https://[A-Za-z0-9.-]+(:[0-9]{1,5})?(/[A-Za-z0-9._-]+)*/chat/completions")||u.matches("http://127\\.0\\.0\\.1:[0-9]{1,5}/v1/chat/completions");}
 static List<String> split(String s){
  ArrayList<String> out=new ArrayList<>();s=s.trim();
  while(s.length()>900){int cut=s.lastIndexOf('\n',900);if(cut<400)cut=s.lastIndexOf(' ',900);if(cut<400)cut=Character.isLowSurrogate(s.charAt(900))?899:900;
   out.add(s.substring(0,cut));s=s.substring(cut).trim();}
  if(!s.isEmpty())out.add(s);return out;}
 static String lookup(String s,boolean en,String glossary){
  String q=norm(s);for(String row:glossary.split("\n")){String[] v=row.split("=");if(v.length==2&&q.equals(norm(v[en?0:1])))return v[en?1:0].trim();}return "";}
 static String norm(String x){return x.toLowerCase(Locale.ROOT).replace('ي','ی').replace('ك','ک').replaceAll("[.؟?!،,]","").trim();}
}
