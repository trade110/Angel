package ai.fereshteh;
import android.media.*;
import android.os.Build;
final class Headset {
 final AudioManager audio;boolean selected,legacy;
 Headset(AudioManager a){audio=a;}
 void connect(){
  if(selected||legacy||audio.getMode()!=AudioManager.MODE_NORMAL)return;
  try{
   if(Build.VERSION.SDK_INT>=31){
    for(AudioDeviceInfo d:audio.getAvailableCommunicationDevices()){
     if(d.getType()==AudioDeviceInfo.TYPE_BLUETOOTH_SCO||d.getType()==AudioDeviceInfo.TYPE_BLE_HEADSET){
      selected=audio.setCommunicationDevice(d);if(selected){audio.setMode(AudioManager.MODE_IN_COMMUNICATION);break;}
     }
    }
   }else if(audio.isBluetoothScoAvailableOffCall()){
    for(AudioDeviceInfo d:audio.getDevices(AudioManager.GET_DEVICES_INPUTS))if(d.getType()==AudioDeviceInfo.TYPE_BLUETOOTH_SCO){
     audio.startBluetoothSco();legacy=true;audio.setBluetoothScoOn(true);break;
    }
   }
  }catch(RuntimeException ignored){release();}
 }
 void release(){
  try{
   if(selected&&Build.VERSION.SDK_INT>=31){audio.clearCommunicationDevice();audio.setMode(AudioManager.MODE_NORMAL);}
   if(legacy){audio.setBluetoothScoOn(false);audio.stopBluetoothSco();}
  }catch(RuntimeException ignored){}
  selected=legacy=false;
 }
}
