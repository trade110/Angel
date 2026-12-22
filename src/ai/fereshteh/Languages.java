package ai.fereshteh;
final class Languages {
 static final String[] label={"انگلیسی","آلمانی","فرانسوی","اسپانیایی","عربی","ترکی استانبولی","ایتالیایی","روسی","چینی","ژاپنی"};
 static final String[] tag={"en-US","de-DE","fr-FR","es-ES","ar-SA","tr-TR","it-IT","ru-RU","zh-CN","ja-JP"};
 static final String[] name={"English","German","French","Spanish","Arabic","Turkish","Italian","Russian","Mandarin Chinese","Japanese"};
 static final String[] hello={"Hi! How are you today?","Hallo! Wie geht es dir heute?","Bonjour ! Comment ça va aujourd’hui ?","¡Hola! ¿Cómo estás hoy?","مرحبًا، كيف حالك اليوم؟","Merhaba! Bugün nasılsın?","Ciao! Come stai oggi?","Привет! Как дела?","你好！你今天好吗？","こんにちは！今日はお元気ですか？"};
 static int safe(int i){return i>=0&&i<tag.length?i:0;}
 static String normalize(String raw){
  StringBuilder b=new StringBuilder();
  for(char c:raw.toCharArray()){int d=Character.digit(c,10);if(d<0)return "!";b.append(d);}
  return b.toString();
 }
 static String phone(String raw){String s=normalize(raw);return s.matches("09[0-9]{9}")?s:"";}
 static boolean accept(String raw){return "54321".equals(normalize(raw));}
 static boolean age(String s){return s.isEmpty()||s.matches("[1-9][0-9]{0,2}")&&Integer.parseInt(s)<=125;}
}
