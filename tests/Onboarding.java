package ai.fereshteh;
import java.io.*;
import java.util.Locale;
public class Onboarding {
 public static void main(String[] args)throws Exception{
  assert Languages.accept("۵۴۳۲۱")&&Languages.accept("54321")&&Languages.accept("٥٤٣٢١");
  for(String s:new String[]{"","12345","5432","543211"," 54321","5432-1"})assert !Languages.accept(s);
  for(String s:new String[]{"","9123456789","0912345678","091234567890","08123456789","+989123456789","09-123456789"})assert Languages.phone(s).isEmpty();
  assert Languages.phone("۰۹۱۲۳۴۵۶۷۸۹").equals("09123456789");
  assert Languages.phone("٠٩١٢٣٤٥٦٧٨٩").equals("09123456789");
  assert Languages.age("")&&Languages.age("41")&&!Languages.age("0")&&!Languages.age("99999");
  for(int n=0;n<10;n++){
   assert Languages.safe(n)==n&&!Languages.hello[n].isEmpty()&&!Languages.label[n].isEmpty()&&!Languages.name[n].isEmpty();
   assert !Locale.forLanguageTag(Languages.tag[n]).getLanguage().isEmpty();
  }
  assert Languages.safe(-1)==0&&Languages.safe(10)==0;
  for(String file:new String[]{"assets/hello.wav","assets/en/"+Integer.toHexString(Languages.hello[0].hashCode())+".wav"})assert new File(file).length()>10000;
  System.out.println("Login, optional age, ten language mappings and greetings OK");
 }
}
