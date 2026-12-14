$ErrorActionPreference='Stop'
Push-Location $PSScriptRoot
try {
$dir='..\..\outputs\Windows14'
New-Item -ItemType Directory -Force $dir | Out-Null
if(!(Test-Path ..\view\lib\net462\Microsoft.Web.WebView2.Core.dll)){
curl.exe -fsSL https://api.nuget.org/v3-flatcontainer/microsoft.web.webview2/1.0.2903.40/microsoft.web.webview2.1.0.2903.40.nupkg -o ..\view.zip
if((Get-FileHash ..\view.zip).Hash -ne 'EF128016DD1E51C59178C827ED5B8AA3322C57AFA8675D930F8109505542AD74'){throw 'WebView2 hash'}
Expand-Archive ..\view.zip ..\view
}
Copy-Item ..\view\lib\net462\Microsoft.Web.WebView2.Core.dll,..\view\lib\net462\Microsoft.Web.WebView2.WinForms.dll,..\view\build\native\x64\WebView2Loader.dll,..\view\LICENSE.txt,..\view\NOTICE.txt $dir
$csc="$env:WINDIR\Microsoft.NET\Framework64\v4.0.30319\csc.exe"
$opt=@('/nologo','/r:System.IO.Compression.dll','/r:System.IO.Compression.FileSystem.dll','/win32icon:OneR.ico','/platform:x64','/target:winexe','/codepage:65001','/r:System.Net.Http.dll','/r:System.Web.Extensions.dll','/r:..\view\lib\net462\Microsoft.Web.WebView2.Core.dll','/r:..\view\lib\net462\Microsoft.Web.WebView2.WinForms.dll')
& $csc @opt /resource:Setup.html,Setup.html /resource:theme.js,theme.js /win32manifest:app.manifest "/out:$dir\OneR.exe" OneR.cs
if($LASTEXITCODE){throw 'Windows'}
Copy-Item OneR.exe.config $dir
}finally{Pop-Location}






