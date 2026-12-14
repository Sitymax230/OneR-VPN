using System;
using System.IO;
using System.Text;
using System.Net;
using System.Net.Http;
using System.Windows.Forms;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Diagnostics;
using System.Security.Cryptography;
using System.Collections.Generic;
using System.Web.Script.Serialization;
using System.Text.RegularExpressions;
using Map=System.Collections.Generic.Dictionary<string,object>;
using Microsoft.Web.WebView2.WinForms;
using Microsoft.Web.WebView2.Core;
class OneR:Form{
 static HttpClient http=new HttpClient(new HttpClientHandler{AllowAutoRedirect=false}){Timeout=TimeSpan.FromSeconds(18),MaxResponseContentBufferSize=2097152};
 static string file=Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),"OneR.profile");
 JavaScriptSerializer json=new JavaScriptSerializer();
 static bool Valid(string s){return Regex.IsMatch(s,@"\Ahttps://sub\.onermain\.ru/sub/[a-zA-Z0-9_-]{10,256}\z");}
 readonly WebView2 web=new WebView2();
 readonly WebView2 remote=new WebView2();
 Panel panel=new Panel();
 int sessionEpoch;bool pending;
 string url="";
 List<string> names=new List<string>();
 string summary="";
 int choice;
 Process proc;
 Map profile;

 static string bridge(){
 string f=file+".bridge";
 if(!File.Exists(f))f=Path.Combine(Application.StartupPath,"OneR.bridge");
 return File.Exists(f)?Encoding.UTF8.GetString(ProtectedData.Unprotect(File.ReadAllBytes(f),null,DataProtectionScope.CurrentUser))+"/":"https://sub.onermain.ru/oner/";
 }
 static string prefFile=file+".json";
 Map options;
 int retries;
 int generation;
 string networkGroup="",lastPool="";
 bool onCell;
 static bool Cellular(){
 try{
 bool cell=false;
 foreach(var card in System.Net.NetworkInformation.NetworkInterface.GetAllNetworkInterfaces()){
 if(card.OperationalStatus!=System.Net.NetworkInformation.OperationalStatus.Up)continue;
 var kind=(int)card.NetworkInterfaceType;
 if(kind==243||kind==244)cell=true;
 if((kind==71||kind==6)&&card.GetIPProperties().GatewayAddresses.Count>0)return false;
 }
 return cell;
 }catch{return false;}
 }
 string Pool(bool mobile){return (string)options[mobile?"mobile":"wifi"];}
 void Stability(Map cfg){
 networkGroup="";lastPool="";
 if(!options.ContainsKey("stable")||!(bool)options["stable"]||choice!=0)return;
 var list=new List<Map>();Map auto=null,group=null;
 foreach(Map ob in (System.Collections.IEnumerable)cfg["outbounds"]){
 list.Add(ob);
 if((string)ob["type"]=="selector"&&(string)ob["tag"]==(string)((Map)cfg["route"])["final"])group=ob;
 if((string)ob["type"]=="urltest"&&(string)ob["tag"]=="auto")auto=ob;
 }
 if(group==null||auto==null)return;
 var allowed=new List<string>();foreach(string item in (System.Collections.IEnumerable)auto["outbounds"])if(names.IndexOf(item)>0)allowed.Add(item);
 if(allowed.Count==0)return;
 var stars=new List<string>();foreach(string item in (System.Collections.IEnumerable)options["stars"])if(allowed.Contains(item))stars.Add(item);
 int seconds=Convert.ToInt32(options["frequency"]);if(seconds!=30&&seconds!=60&&seconds!=120)seconds=60;
 var tags=new List<string>();foreach(string tag in (System.Collections.IEnumerable)group["outbounds"])tags.Add(tag);
 foreach(string pool in new[]{"all","star"}){
 if(Pool(true)!=pool&&Pool(false)!=pool)continue;
 var test=new Map(auto);test["tag"]="oner-"+pool;test["outbounds"]=pool=="star"&&stars.Count>=2?stars:allowed;
 test["interval"]=seconds+"s";test["tolerance"]=60;test["interrupt_exist_connections"]=true;
 list.Add(test);tags.Add("oner-"+pool);
 }
 onCell=Cellular();lastPool=Pool(onCell);networkGroup=(string)group["tag"];
 group["outbounds"]=tags;group["default"]="oner-"+lastPool;group["interrupt_exist_connections"]=true;
 cfg["outbounds"]=list;
 }
 async System.Threading.Tasks.Task UpdatePool(Process snap){
 bool next=Cellular();string target=Pool(next);
 if(target!=lastPool){
 var req=new HttpRequestMessage(HttpMethod.Put,endpoint+"proxies/"+Uri.EscapeDataString(networkGroup));
 req.Headers.Authorization=new System.Net.Http.Headers.AuthenticationHeaderValue("Bearer",apiSecret);
 req.Content=new StringContent(json.Serialize(new {name="oner-"+target}),Encoding.UTF8,"application/json");
 using(var res=await local.SendAsync(req)){res.EnsureSuccessStatusCode();}
 }
 if(proc==snap){lastPool=target;onCell=next;}
 }


 string endpoint,apiSecret;
 bool reading;
 Timer monitor=new Timer{Interval=3000};
 static HttpClient local=new HttpClient(new HttpClientHandler{UseProxy=false,AllowAutoRedirect=false}){Timeout=TimeSpan.FromSeconds(4),MaxResponseContentBufferSize=4194304};
 async System.Threading.Tasks.Task<Map> ReadCore(string path){
 var req=new HttpRequestMessage(HttpMethod.Get,endpoint+path);
 req.Headers.Authorization=new System.Net.Http.Headers.AuthenticationHeaderValue("Bearer",apiSecret);
 var r=await local.SendAsync(req);r.EnsureSuccessStatusCode();return json.Deserialize<Map>(await r.Content.ReadAsStringAsync());
 }
 async void Metrics(bool ping){
 if(reading||proc==null)return;reading=true;
 try{
 var snap=proc;if(networkGroup!=""){await UpdatePool(snap);if(proc!=snap)return;ping=true;}var m=await ReadCore("connections");var delays=new Map();
 if(ping){
 var proxies=(Map)(await ReadCore("proxies"))["proxies"];
 if(proc==snap&&networkGroup!=""&&proxies.ContainsKey("oner-"+lastPool)){var a=(Map)proxies["oner-"+lastPool];JS("networkState("+json.Serialize(onCell)+","+json.Serialize(a.ContainsKey("now")?a["now"]:"")+","+json.Serialize(lastPool)+")");}
 for(int i=1;i<names.Count;i++){
 if(!proxies.ContainsKey(names[i]))continue;
 var ob=(Map)proxies[names[i]];
 if(ob.ContainsKey("history")&&ob["history"]!=null)foreach(Map item in (System.Collections.IEnumerable)ob["history"])delays[i.ToString()]=item["delay"];
 }}
 if(snap==proc)JS("metrics("+json.Serialize(m["downloadTotal"])+","+json.Serialize(m["uploadTotal"])+","+(ping?json.Serialize(delays):"null")+")");
 }catch{if(ping)Error("Нет данных URLTest. Повторите после запуска.");}finally{reading=false;}
 }
 Dictionary<string,object> savedProxy;
 [System.Runtime.InteropServices.DllImport("wininet.dll")]
 static extern bool InternetSetOption(IntPtr handle,int option,IntPtr buffer,int size);
 const string InternetPrefs=@"Software\Microsoft\Windows\CurrentVersion\Internet Settings";
 void SaveProxy(){
 using(var k=Microsoft.Win32.Registry.CurrentUser.OpenSubKey(InternetPrefs)){
 savedProxy=new Dictionary<string,object>();
 foreach(string name in new[]{"ProxyEnable","ProxyServer","ProxyOverride"})savedProxy[name]=k.GetValue(name);
 }
 }
 void RestoreProxy(){
 var old=savedProxy;savedProxy=null;if(old==null)return;
 try{
 using(var k=Microsoft.Win32.Registry.CurrentUser.OpenSubKey(InternetPrefs,true)){
 string current=k.GetValue("ProxyServer") as string;
 if(current!="127.0.0.1:20808"&&current!="http://127.0.0.1:20808")return;
 foreach(var kv in old){if(kv.Value==null)k.DeleteValue(kv.Key,false);else k.SetValue(kv.Key,kv.Value);}
 }
 InternetSetOption(IntPtr.Zero,39,IntPtr.Zero,0);InternetSetOption(IntPtr.Zero,37,IntPtr.Zero,0);
 }catch{MessageBox.Show("Проверьте системные настройки прокси Windows.");}
 }
 void ApplyOptions(Map cfg){
 var p=options;var route=(Map)cfg["route"];var dns=(Map)cfg["dns"];string group=(string)route["final"];
 int mtu=Convert.ToInt32(p["mtu"]);if(mtu<1280||mtu>1500)throw new ArgumentException();
 string mode=(string)p["mode"];
 if(mode=="system")SaveProxy();if(mode=="tun")cfg["inbounds"]=new[]{new {type="tun",address=new[]{"172.19.0.1/30","fdfe:1234::1/126"},auto_route=true,strict_route=(bool)p["strict"],stack="system",mtu=mtu}};
 else cfg["inbounds"]=new[]{new {type="mixed",listen="127.0.0.1",listen_port=20808,set_system_proxy=mode=="system"}};
 if((string)p["ip"]!="auto")dns["strategy"]=p["ip"];
 if((string)p["dns"]!="profile"){
 var list=new List<object>();foreach(Map s in (System.Collections.IEnumerable)dns["servers"])list.Add(s);
 list.Add(new {type="https",tag="oner-doh",server=p["dns"],detour=group});dns["servers"]=list;dns["final"]="oner-doh";
 }
 string policy=(string)p["route"];
 if(policy!="profile"){
 var rules=new List<object>{new {action="sniff"},new {protocol="dns",action="hijack-dns"}};
 if(policy!="global"){
 string target=policy=="include"?group:"direct";
 foreach(var item in new[]{new[]{"domains","domain_suffix"},new[]{"ips","ip_cidr"},new[]{"apps","process_name"}}){
 var values=(System.Collections.IList)p[item[0]];
 if(values.Count>0)rules.Add(new Map{{item[1],values},{"outbound",target}});
 }
 route["final"]=policy=="include"?"direct":group;
 }
 route["rules"]=rules;
 }
 var socket=new System.Net.Sockets.TcpListener(IPAddress.Loopback,0);socket.Start();var port=((IPEndPoint)socket.LocalEndpoint).Port;socket.Stop();
 string addr="127.0.0.1:"+port;endpoint="http://"+addr+"/";apiSecret=Guid.NewGuid().ToString("N");
 cfg["experimental"]=new {clash_api=new {external_controller=addr,secret=apiSecret}};
 }
 async void Lost(Process p){
 if(proc!=p)return;
 proc=null;RestoreProxy();monitor.Stop();int g=generation;
 if((bool)options["retry"]&&retries<3){
 retries++;Status("Перезапуск ядра · "+retries+"/3");
 await System.Threading.Tasks.Task.Delay(1500*retries);
 if(g==generation&&!IsDisposed&&profile!=null&&proc==null)Toggle();
 }else Status("Ядро остановлено. Проверьте профиль и настройки.");
 }


 OneR(){Icon=System.Drawing.Icon.ExtractAssociatedIcon(Application.ExecutablePath);
 monitor.Tick+=delegate{Metrics(false);};
 Text="OneR VPN";StartPosition=FormStartPosition.CenterScreen;
 ClientSize=new Size(530,Math.Min(830,Screen.PrimaryScreen.WorkingArea.Height-80));MinimumSize=new Size(355,450);
 BackColor=Color.AliceBlue;
 foreach(var w in new[]{web,remote}){
 w.DefaultBackgroundColor=BackColor;w.Dock=DockStyle.Fill;
 w.CreationProperties=new CoreWebView2CreationProperties{UserDataFolder=Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),"OneR","Web"),IsInPrivateModeEnabled=true};
 }
 Controls.Add(web);panel.Dock=DockStyle.Fill;Controls.Add(panel);panel.Visible=false;panel.BringToFront();
 var back=new Button{Text="‹    Назад в OneR",Dock=DockStyle.Top,Height=46,BackColor=Color.Lavender,FlatStyle=FlatStyle.Flat};
 back.FlatAppearance.BorderSize=0;back.Click+=async delegate{panel.Hide();remote.CoreWebView2.Navigate("about:blank");if(proc==null&&!pending)await HandleCommand("refresh","0","");};
 panel.Controls.Add(remote);panel.Controls.Add(back);
 FormClosing+=delegate{Stop();};Shown+=Start;
 }
 async void Start(object s,EventArgs e){
 try{
 await web.EnsureCoreWebView2Async(null);
 var c=web.CoreWebView2;c.Settings.AreHostObjectsAllowed=false;c.Settings.AreDevToolsEnabled=false;c.Settings.AreDefaultContextMenusEnabled=false;
 c.NewWindowRequested+=(a,b)=>b.Handled=true;
 c.NavigationStarting+=(a,b)=>{if(b.Uri!="about:blank"&&!b.Uri.StartsWith("data:text/html"))b.Cancel=true;};
 c.WebMessageReceived+=async(a,b)=>{
 try{var m=json.Deserialize<Dictionary<string,string>>(b.TryGetWebMessageAsString());await HandleCommand(m["action"],m["id"],m["code"]);}catch{Error("Ошибка запроса.");}};
 using(var r=new StreamReader(typeof(OneR).Assembly.GetManifestResourceStream("Setup.html"))){
 string html=r.ReadToEnd();var pic=Regex.Match(html,@"data:image/png;base64,[A-Za-z0-9+/=]+").Value;
 c.NavigationCompleted+=async(src,nav)=>{if(nav.IsSuccess)await c.ExecuteScriptAsync("document.documentElement.style.setProperty('--logo','url("+pic+")')");};
 c.NavigateToString(html.Replace("url("+pic+")","var(--logo)"));}
 }catch{MessageBox.Show("Не удалось загрузить OneR. Проверьте установку WebView2.");}
 }
 async System.Threading.Tasks.Task Account(){
 if(remote.CoreWebView2==null){
 await remote.EnsureCoreWebView2Async(null);var c=remote.CoreWebView2;
 c.Settings.IsWebMessageEnabled=false;c.Settings.AreHostObjectsAllowed=false;c.Settings.AreDevToolsEnabled=false;
 c.NewWindowRequested+=(s,e)=>{e.Handled=true;if(Safe(e.Uri))c.Navigate(e.Uri);};
 c.NavigationStarting+=(s,e)=>{if(e.Uri!="about:blank"&&!Safe(e.Uri))e.Cancel=true;};c.DownloadStarting+=(s,e)=>e.Cancel=true;
 using(var r=new StreamReader(typeof(OneR).Assembly.GetManifestResourceStream("theme.js")))await c.AddScriptToExecuteOnDocumentCreatedAsync(r.ReadToEnd());
 }
 panel.Show();remote.CoreWebView2.Navigate(url);
 }
 static bool Safe(string value){Uri u;return Uri.TryCreate(value,UriKind.Absolute,out u)&&u.Scheme=="https"&&u.Host=="sub.onermain.ru"&&u.IsDefaultPort&&u.UserInfo.Length==0;}
 async void JS(string script){try{if(!IsDisposed)await web.CoreWebView2.ExecuteScriptAsync(script);}catch{}}
 void Error(string s){JS("report("+json.Serialize(s)+")");}
 void Status(string s){JS("statusChanged("+(proc!=null?"true":"false")+","+json.Serialize(s)+")");}
 async System.Threading.Tasks.Task HandleCommand(string action,string user,string pin){
 if(action=="autoUpdates"||action=="checkUpdates"||action=="installUpdate"){UpdateClient(action);return;}
 if(action=="disconnect"){Stop();return;}
 if(action=="logout"){Stop();sessionEpoch++;File.Delete(file);File.Delete(prefFile);url="";profile=null;names.Clear();JS("reset()");return;}
 if(pending&&action!="toggle")return;int session=sessionEpoch;pending=true;
 try{
 if(action=="settings"){if(pin.Length<65536)File.WriteAllText(prefFile,pin);return;}
 if(action=="restore"&&File.Exists(prefFile))JS("loadPrefs("+json.Serialize(json.DeserializeObject(File.ReadAllText(prefFile)))+")");
 if(action=="metrics"){Metrics(true);return;}
 

 if(action=="update"){Process.Start("https://github.com/Sitymax230/OneR-VPN/releases/latest");return;}
 if(action=="export"){using(var dlg=new SaveFileDialog{FileName="OneR.txt",Filter="Text|*.txt"})if(dlg.ShowDialog()==DialogResult.OK)File.WriteAllText(dlg.FileName,pin+"\r\nWindows · "+(proc==null?"off":"on"),Encoding.UTF8);return;}
 if(action=="diagnostics"){Clipboard.SetText(pin);JS("fail('Журнал скопирован')");return;}
 if(action=="panel"&&Valid(url)){
 string responseBody="";
 try{
 var request=new {subscription=url,operation=user,value=json.DeserializeObject(pin)};
 using(var response=await http.PostAsync(bridge()+"account",new StringContent(json.Serialize(request),Encoding.UTF8,"application/json"))){
 if(response.IsSuccessStatusCode)responseBody=await response.Content.ReadAsStringAsync();
 }
 }catch{}
 JS("panelResult("+json.Serialize(responseBody)+")");return;
 }
 if(action=="account"&&Valid(url)){await Account();return;}
 if(action=="toggle"&&profile!=null){generation++;retries=0;if(proc==null)options=json.Deserialize<Map>(pin);choice=int.Parse(user);if(choice>=0&&choice<names.Count)Toggle();return;}
 if(proc!=null)return;

 string key=user;
 bool restore=action=="restore"||action=="refresh";
 if(action=="restore"){
 if(!File.Exists(file)){JS("reset()");return;}
 key=Encoding.UTF8.GetString(ProtectedData.Unprotect(File.ReadAllBytes(file),null,DataProtectionScope.CurrentUser));JS("lock(true);fail('Обновление подписки…')");
 }else if(action=="refresh")key=url;
 else if(action=="start"||action=="verify"){
 var response=await http.PostAsync(bridge()+action,new StringContent(json.Serialize(new {id=user,code=pin}),Encoding.UTF8,"application/json"));
 if(!response.IsSuccessStatusCode){Error("Вход OneR · HTTP "+(int)response.StatusCode+" · "+((int)response.StatusCode==405?"Проверьте маршрут Bridge или войдите по ссылке подписки.":"Проверьте код и идентификатор."));return;}if(action=="start"){JS("reply('code')");return;}
 key=(await response.Content.ReadAsStringAsync()).Trim();
 }else if(action!="link")return;
 if(!Valid(key))throw new Exception();

 var req=new HttpRequestMessage(HttpMethod.Get,key+"?format=singbox");req.Headers.UserAgent.ParseAdd("OneR/1.4 (Windows; sing-box 1.14.9)");
 string deviceFile=file+".device";
 if(!File.Exists(deviceFile))File.WriteAllText(deviceFile,Guid.NewGuid().ToString());
 req.Headers.Add("x-hwid",File.ReadAllText(deviceFile).Trim());req.Headers.Add("x-device-os","Windows");req.Headers.Add("x-ver-os",Environment.OSVersion.Version.ToString());req.Headers.Add("x-device-model","Windows x64");req.Headers.Add("Accept","application/json");
 var r=await http.SendAsync(req);if(!r.IsSuccessStatusCode){Error("Подписка · HTTP "+(int)r.StatusCode+" · Проверьте ссылку и лимит устройств.");return;}
 string raw=(await r.Content.ReadAsStringAsync()).TrimStart((char)0xfeff).Trim();
 if(!raw.StartsWith("{")){Error("Ожидался JSON sing-box. Проверьте формат подписки.");return;}
 var m=json.Deserialize<Map>(raw);
 var list=new List<string>{"Автовыбор"};
 foreach(Map o in (System.Collections.IEnumerable)m["outbounds"])if(o.ContainsKey("server")&&o.ContainsKey("tag"))list.Add((string)o["tag"]);
 if(list.Count<2||!m.ContainsKey("route")||!m.ContainsKey("dns"))throw new Exception();
 IEnumerable<string> values;
 summary="Кабинет   •   "+(list.Count-1)+" серверов";
 if(r.Headers.TryGetValues("Subscription-Userinfo",out values)){
 string h=String.Join(";",values);
 Func<string,long> n=k=>{long v;long.TryParse(Regex.Match(h,k+@"=(\d+)").Groups[1].Value,out v);return v;};
 summary=String.Format("Трафик   {0:F2} ГБ  /  {1}\n{2}",(n("upload")+n("download"))/1073741824d,n("total")==0?"∞":(n("total")/1073741824d).ToString("F1")+" ГБ",n("expire")>0?"До "+new DateTime(1970,1,1).AddSeconds(n("expire")).ToShortDateString():"Без срока");
 }
 if(session!=sessionEpoch)return;File.WriteAllBytes(file,ProtectedData.Protect(Encoding.UTF8.GetBytes(key),null,DataProtectionScope.CurrentUser));
 url=key;names=list;profile=m;JS("profile("+json.Serialize(names)+","+json.Serialize(summary)+","+(restore?"true":"false")+")");
 }catch{Error(action=="start"||action=="verify"?"Не удалось войти. Проверьте код и доступность сервера.":"Не удалось обновить подписку. Проверьте ссылку и сеть.");}finally{pending=false;}}

 bool checking;
 string staged,expected;
 async void UpdateClient(string action){
 if(checking)return;
 bool manual=action=="checkUpdates";
 try{
 checking=true;
 if(action=="installUpdate"){
 if(proc!=null){JS("updateNotice('Сначала отключите VPN')");return;}
 if(staged==null)return;
 using(var sha=SHA256.Create())using(var stream=File.OpenRead(staged)){
 if(BitConverter.ToString(sha.ComputeHash(stream)).Replace("-","").ToLowerInvariant()!=expected)throw new IOException();
 string dir=Path.Combine(Path.GetDirectoryName(staged),Guid.NewGuid().ToString("N"));
 Directory.CreateDirectory(dir);
 using(var zip=new System.IO.Compression.ZipArchive(streamAfterReset(stream),System.IO.Compression.ZipArchiveMode.Read,true)){
 long total=0;
 foreach(var entry in zip.Entries){
 if(entry.Name.Length==0)continue;
 if(!Regex.IsMatch(entry.Name,@"\A[a-zA-Z0-9_.-]+\z")||entry.Name=="."||entry.Name==".."||(total+=entry.Length)>536870912)throw new IOException();
 using(var output=new FileStream(Path.Combine(dir,entry.Name),FileMode.CreateNew))using(var input=entry.Open())input.CopyTo(output);
 }}
 var exe=Path.Combine(dir,"OneR.exe");
 if(!File.Exists(exe)||!File.Exists(Path.Combine(dir,"sing-box.exe")))throw new IOException();
 Process.Start(new ProcessStartInfo(exe){WorkingDirectory=dir});Close();return;
 }}
 string stamp=file+".checked";
 if(!manual&&File.Exists(stamp)&&DateTime.UtcNow-File.GetLastWriteTimeUtc(stamp)<TimeSpan.FromHours(6))return;
 using(var client=new HttpClient{Timeout=TimeSpan.FromMinutes(3),MaxResponseContentBufferSize=134217728}){
 client.DefaultRequestHeaders.UserAgent.ParseAdd("OneR/1.4");
 var release=json.Deserialize<Map>(await client.GetStringAsync("https://api.github.com/repos/Sitymax230/OneR-VPN/releases/latest"));
 string tag=(string)release["tag_name"];
 if(!Regex.IsMatch(tag,@"\Av\d+\.\d+\.\d+\z"))throw new IOException();
 if(new Version(tag.Substring(1))<=new Version(1,4,0)){File.WriteAllText(stamp,tag);if(manual)JS("updateNotice('Установлена актуальная версия')");return;}
 foreach(Map asset in (System.Collections.IEnumerable)release["assets"]){
 if((string)asset["name"]!="OneR-Windows.zip")continue;
 string hash=(string)asset["digest"];
 if(!Regex.IsMatch(hash,@"\Asha256:[a-f0-9]{64}\z"))throw new IOException();
 var bytes=await client.GetByteArrayAsync("https://github.com/Sitymax230/OneR-VPN/releases/download/"+tag+"/OneR-Windows.zip");
 using(var sha=SHA256.Create())if("sha256:"+BitConverter.ToString(sha.ComputeHash(bytes)).Replace("-","").ToLowerInvariant()!=hash)throw new IOException();
 string folder=Path.Combine(Path.GetDirectoryName(file),"OneR","Updates");Directory.CreateDirectory(folder);
 string dest=Path.Combine(folder,tag+".zip");File.WriteAllBytes(dest,bytes);expected=hash.Substring(7);staged=dest;File.WriteAllText(stamp,tag);
 JS("available("+json.Serialize(tag)+")");return;
 }throw new IOException();
 }
 }catch{if(manual||action=="installUpdate")JS("updateNotice('Не удалось загрузить или проверить обновление GitHub')");}finally{checking=false;}
 }
 static Stream streamAfterReset(Stream s){s.Position=0;return s;}
 void Stop(){
 generation++;monitor.Stop();var p=proc;proc=null;if(p!=null)try{if(!p.HasExited){p.Kill();p.WaitForExit(1500);}}catch{} RestoreProxy();
 Status("Отключено");}
 void Toggle(){if(proc!=null){Stop();return;}
 try{
 var cfg=new Map();var source=json.Deserialize<Map>(json.Serialize(profile));
 foreach(string k in new[]{"dns","route","outbounds"})cfg[k]=source[k];
 foreach(Map o in (System.Collections.IEnumerable)cfg["outbounds"])if((string)o["type"]=="selector"&&(string)o["tag"]==(string)((Map)cfg["route"])["final"])foreach(string tag in (System.Collections.IEnumerable)o["outbounds"])if(tag==(choice>0?names[choice]:"auto"))o["default"]=tag;
 Stability(cfg);ApplyOptions(cfg);
 var start=new ProcessStartInfo(Path.Combine(Application.StartupPath,"sing-box.exe"),"run -c stdin"){UseShellExecute=false,CreateNoWindow=true,RedirectStandardInput=true};
 var p=Process.Start(start);proc=p;
 p.Exited+=delegate{if(!IsDisposed)BeginInvoke((Action)delegate{Lost(p);});};p.EnableRaisingEvents=true;
 var data=Encoding.UTF8.GetBytes(json.Serialize(cfg));p.StandardInput.BaseStream.Write(data,0,data.Length);p.StandardInput.Close();
 monitor.Start();Status((string)options["mode"]=="tun"?"Туннель запущен · доступ не проверен":"Прокси 127.0.0.1:20808");
 }catch{Stop();Status("Не удалось запустить sing-box");}
 }
 [STAThread]static void Main(){ServicePointManager.SecurityProtocol=SecurityProtocolType.Tls12;Application.EnableVisualStyles();Application.Run(new OneR());}
}








