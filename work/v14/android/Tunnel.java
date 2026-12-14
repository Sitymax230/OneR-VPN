package ru.onermain.vpn;
import android.app.*;
import android.content.*;
import android.net.VpnService;
import android.os.*;
import java.io.*;
import java.net.*;
import org.json.*;
import hev.htproxy.TProxyService;
public class Tunnel extends VpnService {
 static volatile String config, state="Отключено";
 static volatile boolean active;
 static volatile String api,secret;
 JSONObject prefs;
 static volatile String pool="";
 static volatile boolean mobile;
 String group="";
 boolean cellular(){
 android.net.ConnectivityManager cm=getSystemService(android.net.ConnectivityManager.class);
 android.net.NetworkCapabilities cap=cm.getNetworkCapabilities(cm.getActiveNetwork());
 return cap!=null&&cap.hasTransport(android.net.NetworkCapabilities.TRANSPORT_CELLULAR);
 }
 void stability(JSONObject cfg)throws Exception{
 group="";pool="";
 if(!prefs.optBoolean("stable"))return;
 JSONArray obs=cfg.getJSONArray("outbounds");JSONObject selector=null,auto=null;
 for(int i=0;i<obs.length();i++){
 JSONObject o=obs.getJSONObject(i);
 if("selector".equals(o.optString("type"))&&o.getString("tag").equals(prefs.optString("group")))selector=o;
 if("urltest".equals(o.optString("type"))&&"auto".equals(o.optString("tag")))auto=o;
 }
 if(selector==null||auto==null)return;
 JSONArray all=auto.getJSONArray("outbounds"),stars=new JSONArray(),fav=prefs.getJSONArray("stars");
 for(int n=0;n<all.length();n++)for(int k=0;k<fav.length();k++)if(all.getString(n).equals(fav.getString(k))){stars.put(all.getString(n));break;}
 int seconds=prefs.optInt("frequency",60);if(seconds!=30&&seconds!=60&&seconds!=120)seconds=60;
 for(String mode:new String[]{"all","star"}){
 if(!mode.equals(prefs.optString("mobile"))&&!mode.equals(prefs.optString("wifi")))continue;
 JSONObject t=new JSONObject(auto.toString()).put("tag","oner-"+mode).put("interval",seconds+"s").put("tolerance",60).put("interrupt_exist_connections",true);
 if(mode.equals("star")&&stars.length()>=2)t.put("outbounds",stars);
 obs.put(t);selector.getJSONArray("outbounds").put("oner-"+mode);
 }
 mobile=cellular();pool=prefs.getString(mobile?"mobile":"wifi");group=selector.getString("tag");
 selector.put("default","oner-"+pool).put("interrupt_exist_connections",true);
 }
 void updatePool(){
 if(group.isEmpty()||done)return;
 HttpURLConnection h=null;
 try{
 boolean cell=cellular();String next=prefs.getString(cell?"mobile":"wifi");
 if(next.equals(pool)){mobile=cell;return;}
 h=(HttpURLConnection)new URL(api+"proxies/"+android.net.Uri.encode(group)).openConnection(java.net.Proxy.NO_PROXY);
 h.setConnectTimeout(1500);h.setReadTimeout(2000);h.setInstanceFollowRedirects(false);h.setRequestMethod("PUT");h.setDoOutput(true);
 h.setRequestProperty("Authorization","Bearer "+secret);h.setRequestProperty("Content-Type","application/json");
 try(OutputStream o=h.getOutputStream()){o.write(new JSONObject().put("name","oner-"+next).toString().getBytes("UTF-8"));}
 if(h.getResponseCode()/100==2&&!done){mobile=cell;pool=next;}
 }catch(Exception ignored){}finally{if(h!=null)h.disconnect();}
 }



 static volatile String health="—";
 volatile String phase="запуск sing-box",failure="";
 static String reason(InputStream stream)throws IOException{
 String result="sing-box";
 try(BufferedReader r=new BufferedReader(new InputStreamReader(stream))){
 String line;while((line=r.readLine())!=null){
 if(line.contains("not found")){String info="";for(String term:new String[]{"outbound","default","selector","auto","direct","DNS","dns","route","inbound","interface","rule","file","cache","server","certificate","asset","geoip","network","process","service","user","package","clash","tag","detour","bootstrap","resolver","library","cronet","naive","initialize","start","create","load"})if(line.contains(term))info+=term+" ";return "not found / "+info;}for(String k:new String[]{"unknown field","missing","invalid","deprecated","not found","permission denied","address already in use","unsupported","unknown outbound","unknown transport","no such file","operation not permitted","failed to initialize","failed to start"}){
 if(line.toLowerCase(java.util.Locale.ROOT).contains(k)){result=k;break;}
 }
 }}return result;
 }
 int mtu,localPort;
 volatile boolean done;
 ParcelFileDescriptor tun;
 java.lang.Process core;
 File yaml;
 public int onStartCommand(Intent i,int flags,int id){
 if(active)return START_NOT_STICKY;
 if(config==null)config=getSharedPreferences("vpn",0).getString("last",null);
 active=true;state="Запуск…";
 NotificationManager nm=getSystemService(NotificationManager.class);
 nm.createNotificationChannel(new NotificationChannel("vpn","OneR",NotificationManager.IMPORTANCE_LOW));
 startForeground(1,new Notification.Builder(this,"vpn").setSmallIcon(android.R.drawable.ic_lock_lock).setContentTitle("OneR VPN").setContentIntent(PendingIntent.getActivity(this,0,new Intent(this,Main.class),PendingIntent.FLAG_IMMUTABLE)).build());
 new Thread(()->{
 try{
 for(int attempt=0;attempt<4&&!done;attempt++){
 phase="запуск sing-box";failure="";startCore();
 for(int n=0;n<200&&!done&&core.isAlive();n++){try(Socket s=new Socket("127.0.0.1",localPort)){break;}catch(IOException wait){if(n==199)throw wait;Thread.sleep(30);}}
 if(done)return;
 if(core.isAlive()){
 phase="системный VPN";establishVpn();
 int ticks=0;while(!done&&core.isAlive()&&TProxyService.TProxyIsRunning()){if(core.waitFor(pool.isEmpty()?15:6,java.util.concurrent.TimeUnit.SECONDS))break;if(!pool.isEmpty())updatePool();}
 }
 if(done)return;
 if(!prefs.optBoolean("retry")||attempt==3)throw new IOException();
 state="Перезапуск ядра · "+(attempt+1)+"/3";
 synchronized(this){if(done)return;TProxyService.TProxyStopService();if(tun!=null)tun.close();tun=null;core.destroyForcibly();}
 Thread.sleep(1500*(attempt+1));
 }
 }catch(Throwable ex){if(!done){state="Не удалось запустить туннель · "+(failure.isEmpty()?phase+" / "+ex.getClass().getSimpleName():failure);android.util.Log.i("OneRHealth",state);stopSelf();}}
 }).start();return START_STICKY;
 }
 synchronized void startCore()throws Exception{
 if(done)return;
 JSONObject cfg=new JSONObject(config);
 prefs=(JSONObject)cfg.remove("_oner");stability(cfg);mtu=prefs.getInt("mtu");if(mtu<1280||mtu>1500)throw new IOException();
 try(ServerSocket monitor=new ServerSocket(0,1,InetAddress.getByName("127.0.0.1"))){
 String address="127.0.0.1:"+monitor.getLocalPort();secret=java.util.UUID.randomUUID().toString();api="http://"+address+"/";
 cfg.put("experimental",new JSONObject().put("clash_api",new JSONObject().put("external_controller",address).put("secret",secret)));
 }
 String pass=java.util.UUID.randomUUID().toString();
 int port;
 try(ServerSocket s=new ServerSocket(0,1,InetAddress.getByName("127.0.0.1"))){port=s.getLocalPort();}
 cfg.getJSONObject("route").remove("auto_detect_interface");
 JSONObject local=new JSONObject().put("type","socks").put("listen","127.0.0.1").put("listen_port",port).put("users",new JSONArray().put(new JSONObject().put("username","oner").put("password",pass)));
 cfg.put("inbounds",new JSONArray().put(local));
 localPort=port;core=new ProcessBuilder(getApplicationInfo().nativeLibraryDir+"/libbox.so","run","-c","stdin").directory(getFilesDir()).redirectErrorStream(true).start();
 final java.lang.Process child=core;
 new Thread(()->{try{String s=reason(child.getInputStream());if(core==child&&!done)failure=s;}catch(IOException ignored){}}).start();
 try(OutputStream out=core.getOutputStream()){out.write(cfg.toString().getBytes("UTF-8"));}
 yaml=new File(getFilesDir(),"tun.yml");
 try(FileWriter f=new FileWriter(yaml)){f.write("tunnel:\n  mtu: "+mtu+"\nsocks5:\n  port: "+port+"\n  address: 127.0.0.1\n  username: oner\n  password: '"+pass+"'\n  udp: 'udp'\n");}
 }
 synchronized void establishVpn()throws Exception{
 if(done)return;
 Builder b=new Builder().setSession("OneR VPN").setMtu(mtu).addAddress("172.19.0.1",30).addAddress("fdfe:1234::1",126).addRoute("0.0.0.0",0).addRoute("::",0).addDnsServer("1.1.1.1");
 JSONArray apps=prefs.getJSONArray("apps");
 if(apps.length()>0&&prefs.getString("route").equals("include")){
 for(int n=0;n<apps.length();n++){String pkg=apps.getString(n);if(pkg.equals(getPackageName()))throw new IOException();b.addAllowedApplication(pkg);}
 }else{
 b.addDisallowedApplication(getPackageName());for(int n=0;n<apps.length();n++)b.addDisallowedApplication(apps.getString(n));
 }
 tun=b.establish();
 if(tun==null)throw new IOException();phase="HEV";if(!TProxyService.TProxyStartService(yaml.getPath(),tun.getFd()))throw new IOException();
 state="Туннель запущен";
 }
 public synchronized void onDestroy(){
 done=true;pool="";api=null;
 if(core!=null)core.destroyForcibly();
 try{if(tun!=null)tun.close();}catch(Exception ignored){}
 try{TProxyService.TProxyStopService();}catch(Throwable ignored){}
 if(yaml!=null)yaml.delete();
 if(!state.startsWith("Не удалось"))state="Отключено";active=false;super.onDestroy();
 }
}

