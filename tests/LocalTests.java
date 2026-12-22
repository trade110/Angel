package ai.fereshteh;
public class LocalTests{
 public static void main(String[] args){
 assert Local.valid("http://127.0.0.1:8080/v1/chat/completions");
 assert Local.valid("https://example.org/api/v1/chat/completions");
 assert !Local.valid("http://test.org/v1/chat/completions");
 assert !Local.valid("https://evil.com@trusted.com/chat/completions");
 assert Local.workers(8,5000,50,0)==4;
 assert Local.workers(8,1000,80,0)==1;
 assert Local.workers(8,5000,30,3)==1;
 assert Local.workers(8,5000,12,0)==1;
 assert Local.lookup("Hi!",true,"hi=سلام").equals("سلام");
 assert Local.lookup("سلام",false,"hi=سلام").equals("hi");
 String text=new String(new char[2702]).replace('\0','a');
 assert String.join("",Local.split(text)).equals(text);
 assert Local.split(text).size()==4;
 System.out.println("12 local checks passed");
 }}
