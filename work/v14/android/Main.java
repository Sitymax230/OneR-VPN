package ru.onermain.vpn;
import android.app.*;
import android.content.*;
import android.net.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.io.*;
import java.net.*;
import org.json.*;
public class Main extends Activity {

 String exported;
 String bridge(){return getSharedPreferences("install",0).getString("bridge","https://sub.onermain.ru/oner")+"/";}
 void applySettings(JSONObject data)throws Exception{
 JSONObject p=settings;
 JSONObject route=data.getJSONObject("route"),dns=data.getJSONObject("dns");String group=route.getString("final");p.put("group",group);
 if(!p.getString("ip").equals("auto"))dns.put("strategy",p.getString("ip"));
 if(!p.getString("dns").equals("profile")){
 dns.getJSONArray("servers").put(new JSONObject().put("type","https").put("tag","oner-doh").put("server",p.getString("dns")).put("detour",group));
 dns.put("final","oner-doh");
 }
 String policy=p.getString("route");
 if(!policy.equals("profile")){
 JSONArray rules=new JSONArray().put(new JSONObject().put("action","sniff")).put(new JSONObject().put("protocol","dns").put("action","hijack-dns"));
 if(!policy.equals("global")&&p.getJSONArray("apps").length()==0){
 boolean include=policy.equals("include");
 String target=include?group:"direct";
 if(p.getJSONArray("domains").length()>0)rules.put(new JSONObject().put("domain_suffix",p.getJSONArray("domains")).put("outbound",target));
 if(p.getJSONArray("ips").length()>0)rules.put(new JSONObject().put("ip_cidr",p.getJSONArray("ips")).put("outbound",target));
 route.put("final",include?"direct":group);
 }
 route.put("rules",rules);
 }
 data.put("_oner",p);
 }
 void metrics(boolean ping){
 if(!Tunnel.active||Tunnel.api==null||reading)return;
 reading=true;
 new Thread(()->{
 try{
 JSONObject counts=local("connections"),delays=new JSONObject();
 if(ping){
 JSONObject proxies=local("proxies").getJSONObject("proxies");
 JSONObject pool=proxies.optJSONObject("oner-"+Tunnel.pool);if(pool!=null&&!Tunnel.pool.isEmpty()){String info="networkState("+Tunnel.mobile+","+JSONObject.quote(pool.optString("now"))+","+JSONObject.quote(Tunnel.pool)+")";runOnUiThread(()->js(info));}
 for(int n=1;n<names.length();n++){
 JSONObject proxy=proxies.optJSONObject(names.getString(n));if(proxy==null)continue;
 JSONArray history=proxy.optJSONArray("history");
 if(history!=null&&history.length()>0)delays.put(String.valueOf(n),history.getJSONObject(history.length()-1).optInt("delay"));
 }}
 String result="metrics("+counts.optLong("downloadTotal")+","+counts.optLong("uploadTotal")+","+(ping?delays.toString():"null")+")";
 runOnUiThread(()->js(result));
 }catch(Exception e){if(ping)runOnUiThread(()->report("Нет результатов URLTest."));}finally{reading=false;}
 }).start();
 }
 JSONObject local(String path)throws Exception{
 HttpURLConnection h=(HttpURLConnection)new URL(Tunnel.api+path).openConnection(java.net.Proxy.NO_PROXY);
 h.setConnectTimeout(2000);h.setReadTimeout(3000);h.setInstanceFollowRedirects(false);
 h.setRequestProperty("Authorization","Bearer "+Tunnel.secret);
 return new JSONObject(read(h));
 }
 JSONObject settings;
 volatile boolean reading;


 boolean valid(String s){return s.matches("https://sub\\.onermain\\.ru/sub/[a-zA-Z0-9_-]{10,256}");}
 android.webkit.WebView web,remote;
 LinearLayout root;
 String url="",last="";
 JSONObject cfg;
 JSONArray names;
 int choice;

 final Handler uiHandler=new Handler(Looper.getMainLooper());
 long nextStats;
 final Runnable poll=new Runnable(){public void run(){
 if(!visible||isDestroyed())return;
 String key=Tunnel.state+Tunnel.active;
 if(!last.equals(key)){last=key;js("statusChanged("+Tunnel.active+","+JSONObject.quote(Tunnel.state)+")");}
 if(Tunnel.active&&SystemClock.elapsedRealtime()>=nextStats){metrics(false);nextStats=SystemClock.elapsedRealtime()+8000;}
 uiHandler.postDelayed(this,Tunnel.active?900:3000);
 }};
 int epoch; boolean busy,visible;
 protected void onResume(){super.onResume();visible=true;uiHandler.removeCallbacks(poll);uiHandler.post(poll);if(web!=null){web.onResume();js("statusChanged("+Tunnel.active+","+JSONObject.quote(Tunnel.state)+")");}}
 protected void onPause(){visible=false;uiHandler.removeCallbacks(poll);if(web!=null)web.onPause();super.onPause();}
 void js(String s){if(!isDestroyed())web.evaluateJavascript(s,null);}
 void report(String s){js("report("+JSONObject.quote(s)+")");}
 public void onCreate(Bundle b){
 super.onCreate(b);
 root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(0xff070710);
 root.setOnApplyWindowInsetsListener((v,in)->{v.setPadding(in.getSystemWindowInsetLeft(),in.getSystemWindowInsetTop(),in.getSystemWindowInsetRight(),in.getSystemWindowInsetBottom());return in;});
 setContentView(root);web=new android.webkit.WebView(this);root.addView(web,-1,-1);
 web.getSettings().setJavaScriptEnabled(true);web.getSettings().setAllowFileAccess(false);web.getSettings().setAllowContentAccess(false);web.getSettings().setBlockNetworkLoads(false);
 web.setWebViewClient(new android.webkit.WebViewClient(){public boolean shouldOverrideUrlLoading(android.webkit.WebView w,android.webkit.WebResourceRequest r){return true;}});
 web.addJavascriptInterface(new Object(){@android.webkit.JavascriptInterface public void postMessage(String raw){runOnUiThread(()->handle(raw));}},"OneRBridge");
 web.loadUrl("file:///android_asset/Setup.html");shortcut();


 
 }
 protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);shortcut();}
 void shortcut(){
 Uri u=getIntent().getData();if(u==null||!"oner".equals(u.getScheme()))return;if(cfg==null&&!("disconnect".equals(u.getHost())&&Tunnel.active))return;
 boolean start="connect".equals(u.getHost());getIntent().setData(null);
 if(start==Tunnel.active)return;
 js("popup('"+(start?"Подключить VPN?":"Отключить VPN?")+"',(d,add)=>add('Да',()=>{if(active!=="+start+")command(active?'disconnect':'toggle')},true))");
 }

 volatile boolean checking;
 volatile Uri updateUri;
 void update(String a){
 if(a.equals("installUpdate")){
 if(updateUri!=null)startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(updateUri,"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));return;}
 if(checking)return;
 boolean manual=a.equals("checkUpdates");
 SharedPreferences prefs=getSharedPreferences("install",0);
 if(!manual&&System.currentTimeMillis()-prefs.getLong("checked",0)<21600000L)return;
 checking=true;
 new Thread(()->{
 Uri pending=null;
 try{
 JSONObject meta=new JSONObject(read(connect("https://api.github.com/repos/Sitymax230/OneR-VPN/releases/latest")));
 String tag=meta.getString("tag_name");
 if(!tag.matches("v[0-9]+[.][0-9]+[.][0-9]+"))throw new IOException();
 String[] n=tag.substring(1).split("[.]");
 int major=Integer.parseInt(n[0]),minor=Integer.parseInt(n[1]),patch=Integer.parseInt(n[2]);
 if(major<1||major==1&&(minor<4||minor==4&&patch==0)){
 prefs.edit().putLong("checked",System.currentTimeMillis()).apply();
 if(manual)runOnUiThread(()->js("updateNotice('Установлена актуальная версия')"));return;}
 JSONArray files=meta.getJSONArray("assets");JSONObject found=null;
 for(int k=0;k<files.length();k++)if("OneR-arm64.apk".equals(files.getJSONObject(k).optString("name")))found=files.getJSONObject(k);
 if(found==null)throw new IOException();
 String digest=found.getString("digest");
 if(!digest.matches("sha256:[0-9a-f]{64}"))throw new IOException();
 ContentResolver cr=getContentResolver();
 String saved=prefs.getString("download","");
 if(digest.equals(prefs.getString("digest",""))&&!saved.isEmpty()){
 try(InputStream test=cr.openInputStream(Uri.parse(saved))){if(test!=null)updateUri=Uri.parse(saved);}catch(Exception ignored){updateUri=null;}
 }else updateUri=null;
 if(updateUri==null){
 HttpURLConnection h=connect("https://github.com/Sitymax230/OneR-VPN/releases/download/"+tag+"/OneR-arm64.apk");
 h.setInstanceFollowRedirects(true);h.setReadTimeout(60000);
 if(h.getResponseCode()!=200||!"https".equals(h.getURL().getProtocol()))throw new IOException();
 ContentValues v=new ContentValues();v.put("_display_name","OneR-"+tag+".apk");v.put("mime_type","application/vnd.android.package-archive");v.put("is_pending",1);
 pending=cr.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,v);
 java.security.MessageDigest sha=java.security.MessageDigest.getInstance("SHA-256");
 try(InputStream in=h.getInputStream();OutputStream out=cr.openOutputStream(pending)){
 byte[] b=new byte[65536];int len,total=0;
 while((len=in.read(b))!=-1){total+=len;if(total>134217728)throw new IOException();sha.update(b,0,len);out.write(b,0,len);}
 }finally{h.disconnect();}
 if(!digest.equals(String.format(Locale.ROOT,"sha256:%064x",new java.math.BigInteger(1,sha.digest()))))throw new IOException();
 v.clear();v.put("is_pending",0);cr.update(pending,v,null,null);updateUri=pending;pending=null;
 prefs.edit().putString("download",updateUri.toString()).putString("digest",digest).apply();
 }
 prefs.edit().putLong("checked",System.currentTimeMillis()).apply();
 runOnUiThread(()->js("available("+JSONObject.quote(tag)+")"));
 }catch(Exception ex){if(manual)runOnUiThread(()->js("updateNotice('Не удалось проверить обновление GitHub')"));}
 finally{checking=false;if(pending!=null)getContentResolver().delete(pending,null,null);}
 }).start();
 }
 void handle(String raw){
 if(isDestroyed())return;
 try{
 JSONObject m=new JSONObject(raw);String a=m.getString("action"),user=m.getString("id");
 if(a.equals("autoUpdates")||a.equals("checkUpdates")||a.equals("installUpdate")){update(a);return;}
 if(a.equals("disconnect")||a.equals("logout")){
 stopService(new Intent(this,Tunnel.class));last="";uiHandler.removeCallbacks(poll);uiHandler.postDelayed(poll,150);
 if(a.equals("disconnect")){js("statusChanged(false,'Отключение…')");return;}
 epoch++;busy=false;url="";cfg=null;names=null;Tunnel.config=null;getSharedPreferences("vpn",0).edit().clear().apply();getPreferences(0).edit().clear().apply();js("reset()");return;}
 if(busy&&!a.equals("toggle"))return;
 if(a.equals("restore"))js("loadPrefs("+new JSONObject(getPreferences(0).getString("settings","{}"))+")");
 if(a.equals("settings")){getPreferences(0).edit().putString("settings",new JSONObject(m.getString("code")).toString()).apply();return;}
 if(a.equals("metrics")){metrics(true);return;}
 if(a.equals("vpnSettings")){startActivity(new Intent(android.provider.Settings.ACTION_VPN_SETTINGS));return;}
 
 if(a.equals("update")){startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/Sitymax230/OneR-VPN/releases/latest")));return;}

 if(a.equals("export")||a.equals("diagnostics")){
 exported=m.getString("code")+"\nAndroid · "+Tunnel.state+"\nПрофиль · "+Tunnel.health;
 if(a.equals("export"))startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("text/plain").putExtra(Intent.EXTRA_TITLE,"OneR.txt"),18);
 else startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,exported),"Диагностика"));return;}
 if(a.equals("toggle")&&Tunnel.active){last="";return;}
 if(a.equals("toggle")&&cfg!=null){settings=new JSONObject(m.getString("code"));choice=Integer.parseInt(user);if(choice>=0&&choice<names.length())toggle();return;}
 if(a.equals("panel")&&valid(url)){
 final int panelEpoch=epoch;final String key=url,op=user,encoded=m.getString("code");busy=true;
 new Thread(()->{
 String result="";
 try{
 JSONObject body=new JSONObject().put("subscription",key).put("operation",op).put("value",new JSONTokener(encoded).nextValue());
 HttpURLConnection h=connect(bridge()+"account");h.setDoOutput(true);h.setRequestProperty("Content-Type","application/json");
 try(OutputStream out=h.getOutputStream()){out.write(body.toString().getBytes("UTF-8"));}
 result=read(h);
 }catch(Exception ignored){}
 final String response=result;
 runOnUiThread(()->{if(panelEpoch!=epoch)return;busy=false;js("panelResult("+JSONObject.quote(response)+")");});
 }).start();return;
 }
 if(a.equals("account")&&valid(url)){cabinet();return;}
 if(Tunnel.active&&!a.equals("restore")){report("Сначала отключите VPN.");return;}

 if(a.equals("restore")){last="";user=getPreferences(0).getString("url","");if(!valid(user)){js("reset()");return;}js("lock(true);fail('Обновление подписки…')");}
 if(a.equals("refresh"))user=url;
 if(a.matches("restore|refresh|link|start|verify"))request(a,user,m.optString("code"));
 }catch(Exception e){report("Ошибка запроса.");}
 }
 void closeAccount(){
 if(remote==null)return;
 root.removeView(remote);remote.destroy();remote=null;root.removeViewAt(1);web.setVisibility(0);
 if(!Tunnel.active)request("refresh",url,"");
 }
 public void onBackPressed(){if(remote!=null)closeAccount();else super.onBackPressed();}
 void cabinet(){
 if(remote!=null)return;
 Button back=new Button(this);back.setText("‹    Назад в OneR");back.setAllCaps(false);back.setBackgroundColor(0xffeeeaff);back.setTextColor(0xff101458);back.setOnClickListener(v->closeAccount());
 web.setVisibility(8);root.addView(back,-1,-2);remote=new android.webkit.WebView(this);root.addView(remote,-1,-1);
 android.webkit.WebSettings opts=remote.getSettings();opts.setJavaScriptEnabled(true);opts.setDomStorageEnabled(true);opts.setAllowFileAccess(false);opts.setAllowContentAccess(false);opts.setMixedContentMode(0);opts.setCacheMode(android.webkit.WebSettings.LOAD_NO_CACHE);
 remote.setWebViewClient(new android.webkit.WebViewClient(){
 public boolean shouldOverrideUrlLoading(android.webkit.WebView w,android.webkit.WebResourceRequest r){Uri u=r.getUrl();return !"https".equals(u.getScheme())||!"sub.onermain.ru".equals(u.getHost())||(u.getPort()!=-1&&u.getPort()!=443);}
 public void onPageFinished(android.webkit.WebView w,String target){try(InputStream in=getAssets().open("theme.js")){w.evaluateJavascript(new Scanner(in,"UTF-8").useDelimiter("\\A").next(),null);}catch(Exception ignored){}}
 });
 remote.loadUrl(url);
 }
 void toggle(){
 if(Tunnel.active){stopService(new Intent(this,Tunnel.class));return;}
 try{
 JSONObject copy=new JSONObject(cfg.toString());JSONArray arr=copy.getJSONArray("outbounds");
 for(int i=0;i<arr.length();i++){JSONObject o=arr.getJSONObject(i);
 if(!o.optString("type").equals("selector")||!o.optString("tag").equals(copy.getJSONObject("route").optString("final")))continue;
 JSONArray tags=o.getJSONArray("outbounds");
 for(int k=0;k<tags.length();k++)if(tags.getString(k).equals(choice==0?"auto":names.getString(choice)))o.put("default",tags.getString(k));
 }
 JSONObject adjusted=copy;applySettings(adjusted);Tunnel.config=adjusted.toString();Intent intent=VpnService.prepare(this);if(intent==null)onActivityResult(7,RESULT_OK,null);else startActivityForResult(intent,7);
 }catch(Exception e){report("Ошибка профиля");}
 }

 protected void onActivityResult(int r,int c,Intent data){if(r==18){if(c==RESULT_OK&&data!=null&&exported!=null)try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){out.write(exported.getBytes("UTF-8"));js("fail('Файл сохранён')");}catch(Exception e){js("fail('Ошибка записи файла')");}return;}if(r==7&&c==RESULT_OK){getSharedPreferences("vpn",0).edit().putString("last",Tunnel.config).apply();startForegroundService(new Intent(this,Tunnel.class));uiHandler.removeCallbacks(poll);uiHandler.postDelayed(poll,100);}else report("Разрешение VPN не получено.");}
 static class Notice extends IOException{Notice(String s){super(s);}}
 String installId(){
 SharedPreferences p=getSharedPreferences("install",0);
 String value=p.getString("id",null);
 if(value==null){value=UUID.randomUUID().toString();p.edit().putString("id",value).apply();}
 return value;
 }
 static String explain(Exception e){
 if(e instanceof Notice)return e.getMessage();
 if(e instanceof UnknownHostException)return "DNS не смог найти sub.onermain.ru.";
 if(e instanceof javax.net.ssl.SSLException)return "Не удалось установить защищённое соединение TLS.";
 if(e instanceof SocketTimeoutException)return "Сервер не ответил вовремя. Повторите попытку.";
 if(e instanceof ConnectException)return "Не удалось подключиться к серверу OneR.";
 if(e instanceof JSONException)return "Ответ не соответствует формату sing-box.";
 return "Ошибка загрузки: "+e.getClass().getSimpleName();
 }
 static String read(HttpURLConnection h)throws Exception{
 int status=h.getResponseCode();
 if(status!=200){
 boolean sub=h.getURL().getPath().startsWith("/sub/");
 String detail=status==403?(sub?"Доступ запрещён. Проверьте лимит устройств и подписку.":"Код не принят или истёк."):status==405?"Сервер не принимает этот метод. Проверьте маршрут OneR.":status==404?"Адрес не найден.":status==429?"Слишком много запросов. Повторите позже.":status>=300&&status<400?"Сервер перенаправил запрос.":"Сервер отклонил запрос.";
 throw new Notice((sub?"Подписка":"Сервис OneR")+" · HTTP "+status+". "+detail);
 }
 try(InputStream in=h.getInputStream()){ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){o.write(buf,0,n);if(o.size()>2097152)throw new IOException();}return o.toString("UTF-8").trim();}
 }
 HttpURLConnection connect(String s)throws Exception{
 HttpURLConnection h=(HttpURLConnection)new URL(s).openConnection();h.setConnectTimeout(12000);h.setReadTimeout(15000);h.setInstanceFollowRedirects(false);h.setRequestProperty("User-Agent","OneR/1.1 sing-box/1.14.9");return h;
 }
 String stats(String s){
 if(s==null)return "Статистика недоступна";
 try{long u=0,t=0,x=0;for(String item:s.split(";")){String[] a=item.trim().split("=");long v=Long.parseLong(a[1]);if(a[0].equals("total"))t=v;if(a[0].equals("expire"))x=v;if(a[0].matches("upload|download"))u+=v;}
 return String.format("Трафик   %.2f ГБ / %s\n%s",u/1073741824d,t==0?"∞":String.format("%.1f ГБ",t/1073741824d),x==0?"Без срока":"До "+android.text.format.DateFormat.format("dd.MM.yyyy",x*1000));}catch(Exception e){return "Нет статистики";}
 }
 void request(String action,String user,String pin){ if(busy)return;busy=true;String old=user;final int requestEpoch=epoch;
 new Thread(()->{
 try{
 String value=old;
 if(action.equals("start")||action.equals("verify")){
 HttpURLConnection a=connect(bridge()+action);a.setDoOutput(true);a.setRequestProperty("Content-Type","application/json");
 try(OutputStream out=a.getOutputStream()){out.write(new JSONObject().put("id",user).put("code",pin).toString().getBytes("UTF-8"));}
 value=read(a);if(action.equals("start")){runOnUiThread(()->{if(requestEpoch!=epoch)return;busy=false;js("reply('code')");});return;}
 }
 final String key=value.trim();if(!valid(key))throw new Notice("Ожидалась персональная ссылка OneR.");
 HttpURLConnection h=connect(key+"?format=singbox");
 h.setUseCaches(false);
 h.setRequestProperty("Accept","application/json");
 h.setRequestProperty("User-Agent","OneR/1.4 (Android; sing-box 1.14.9)");
 h.setRequestProperty("x-hwid",installId());
 h.setRequestProperty("x-device-os","Android");
 h.setRequestProperty("x-ver-os",Build.VERSION.RELEASE);
 h.setRequestProperty("x-device-model",Build.MODEL.replaceAll("[^ -~]",""));
 String raw=read(h).replaceFirst("^\uFEFF","").trim();
 if(raw.isEmpty())throw new Notice("Сервер вернул пустой профиль.");
 if(raw.startsWith("<"))throw new Notice("Сервер вернул веб-страницу вместо профиля sing-box. Проверьте ссылку и правила выдачи подписки.");
 if(!raw.startsWith("{"))throw new Notice("Сервер вернул другой формат подписки. Нужен sing-box JSON.");
 JSONObject m=new JSONObject(raw);
 String summary=stats(h.getHeaderField("Subscription-Userinfo"));
 JSONArray arr=m.getJSONArray("outbounds");ArrayList<String> names=new ArrayList<>();names.add("Автовыбор");
 for(int i=0;i<arr.length();i++){JSONObject o=arr.getJSONObject(i);if(o.has("server"))names.add(o.getString("tag"));}
 if(names.size()<2)throw new Notice("В профиле нет доступных серверов sing-box. Проверьте тариф и назначенные группы.");
 if(!m.has("dns")||!m.has("route"))throw new Notice("В профиле sing-box нет настроек DNS или маршрутизации.");
 JSONObject data=new JSONObject().put("outbounds",arr).put("dns",m.getJSONObject("dns")).put("route",m.getJSONObject("route"));
 runOnUiThread(()->{if(requestEpoch!=epoch)return;busy=false;if(isDestroyed())return;if(!key.equals(getPreferences(0).getString("url","")))getSharedPreferences("vpn",0).edit().clear().apply();cfg=data;url=key;this.names=new JSONArray(names);getPreferences(0).edit().putString("url",key).apply();js("profile("+this.names+","+JSONObject.quote(summary)+","+action.matches("restore|refresh")+")");last="";shortcut();});
 }catch(Exception e){String msg=explain(e);runOnUiThread(()->{if(requestEpoch!=epoch)return;busy=false;report(msg);});}
 }).start();
 }
}




