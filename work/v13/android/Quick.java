package ru.onermain.vpn;
import android.service.quicksettings.*;
import android.content.*;
import android.app.*;
import android.os.*;
import android.net.VpnService;
public class Quick extends TileService {
 public void onStartListening(){super.onStartListening();update();}
 void update(){Tile t=getQsTile();if(t!=null){t.setLabel("OneR VPN");t.setState(Tunnel.active?Tile.STATE_ACTIVE:Tile.STATE_INACTIVE);t.updateTile();}}
 public void onClick(){
 super.onClick();
 if(isLocked()){unlockAndRun(()->toggle());return;}toggle();
 }
 void toggle(){
 if(Tunnel.active)stopService(new Intent(this,Tunnel.class));
 else if(VpnService.prepare(this)==null&&getSharedPreferences("vpn",0).contains("last"))startForegroundService(new Intent(this,Tunnel.class));
 else{
 Intent i=new Intent(this,Main.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
 if(Build.VERSION.SDK_INT>=34)startActivityAndCollapse(PendingIntent.getActivity(this,5,i,PendingIntent.FLAG_IMMUTABLE));else startActivityAndCollapse(i);
 }
 new Handler(Looper.getMainLooper()).postDelayed(this::update,900);
 }
}
