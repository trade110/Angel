package ai.fereshteh;
import java.io.*;
import java.nio.file.*;
import java.util.zip.*;
public class CaptionTests {
 public static void main(String[] args)throws Exception{
  assert !CaptionLogic.audible(new short[1600],1600);
  assert CaptionLogic.audible(new short[]{0,-120,110},3);
  assert !CaptionLogic.audible(new short[]{0,1,100},2);
  assert CaptionLogic.tail("ترجمه",10).equals("ترجمه");
  assert CaptionLogic.tail("the quick brown fox",11).endsWith("brown fox");
  assert CaptionLogic.current(3,3,9999);
  assert !CaptionLogic.current(3,4,500);
  assert !CaptionLogic.current(3,3,10000);
  File root=Files.createTempDirectory("model-check").toFile();
  File voice=CaptionLogic.install(root,"fa1",new FileInputStream("assets/fa1.zip"));assert CaptionLogic.complete(voice);
  assert CaptionLogic.complete(CaptionLogic.install(root,"english1",new FileInputStream("assets/english1.zip")));
  for(String name:new String[]{"en015","fa042"}){
   File dir=CaptionLogic.install(root,name,new FileInputStream("assets/"+name+".zip"));
   assert new File(dir,"complete").isFile();
   assert new File(dir,"graph/Gr.fst").length()>0;
   assert CaptionLogic.install(root,name,new ByteArrayInputStream(new byte[0])).equals(dir);
   Files.delete(new File(dir,"graph/Gr.fst").toPath());
   assert !CaptionLogic.complete(dir);
   assert CaptionLogic.complete(CaptionLogic.install(root,name,new FileInputStream("assets/"+name+".zip")));
  }
  ByteArrayOutputStream buf=new ByteArrayOutputStream();
  try(ZipOutputStream z=new ZipOutputStream(buf)){z.putNextEntry(new ZipEntry("bad/../badfile"));z.write(1);}
  try{CaptionLogic.install(root,"wrong",new ByteArrayInputStream(buf.toByteArray()));throw new Error();}catch(IOException expected){}
  assert !new File(root,"badfile").exists();
  try(java.util.stream.Stream<Path> paths=Files.walk(root.toPath())){paths.sorted(java.util.Comparator.reverseOrder()).forEach(p->p.toFile().delete());}
  System.out.println("Caption logic and both model archives OK");
 }
}
