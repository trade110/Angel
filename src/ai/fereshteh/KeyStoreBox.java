package ai.fereshteh;
import android.content.SharedPreferences;
import android.security.keystore.*;
import java.security.KeyStore;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import java.util.Base64;
final class KeyStoreBox {
 static final String ALIAS="angel.tutor.personal.v1",FIELD="keyBox";
 static SecretKey key(boolean create)throws Exception{
  KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);
  if(ks.containsAlias(ALIAS))return (SecretKey)ks.getKey(ALIAS,null);
  if(!create)throw new java.security.KeyStoreException();
  KeyGenerator gen=KeyGenerator.getInstance("AES","AndroidKeyStore");
  gen.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
  return gen.generateKey();
 }
 static void save(SharedPreferences p,String s)throws Exception{
  Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key(true));
  String packed=Base64.getEncoder().encodeToString(c.getIV())+"."+Base64.getEncoder().encodeToString(c.doFinal(s.getBytes("UTF-8")));
  p.edit().putString(FIELD,packed).apply();
 }
 static String load(SharedPreferences p)throws Exception{
  String packed=p.getString(FIELD,"");if(packed.isEmpty())return "";
  String[] pair=packed.split("[.]");Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
  c.init(Cipher.DECRYPT_MODE,key(false),new GCMParameterSpec(128,Base64.getDecoder().decode(pair[0])));
  return AvalAI.key(new String(c.doFinal(Base64.getDecoder().decode(pair[1])),"UTF-8"));
 }
 static void erase(SharedPreferences p){
  p.edit().remove(FIELD).remove("directVoice").remove("audioAsked").apply();
  try{KeyStore ks=KeyStore.getInstance("AndroidKeyStore");ks.load(null);ks.deleteEntry(ALIAS);}catch(Exception ignored){}
 }
}
