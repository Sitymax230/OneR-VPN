$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$env:JAVA_HOME="C:\Program Files\Android\openjdk\jdk-21.0.8"
$sdk="C:\Program Files (x86)\Android\android-sdk"
$env:Path="$env:JAVA_HOME\bin;$sdk\build-tools\36.0.0;$env:Path"
$jar="$sdk\platforms\android-36\android.jar"
function VerifyBuild {if($LASTEXITCODE){throw "Build error $LASTEXITCODE"}}
New-Item -ItemType Directory -Force ..\obj13\classes,..\obj13\lib\arm64-v8a | Out-Null
if(!$env:ONER_ANDROID_ONLY){New-Item -ItemType Directory -Force ..\..\outputs\Windows13 | Out-Null;Copy-Item ..\win\*\* ..\..\outputs\Windows13}
if(!$env:ONER_ANDROID_ONLY){& .\desktop.ps1}
VerifyBuild
Set-Location ..\obj13
Copy-Item ..\hev\jni\arm64-v8a\*.so lib\arm64-v8a
Copy-Item ..\sing-box-*-android-arm64\sing-box lib\arm64-v8a\libbox.so
javac -encoding UTF-8 -source 8 -target 8 -classpath "$jar;..\hev\classes.jar" -d classes ..\v13\android\Main.java ..\v13\android\Tunnel.java ..\v13\android\Quick.java ..\v13\android\ControlWidget.java
VerifyBuild
jar "-J-Djava.io.tmpdir=$PWD" cf app.jar -C classes .
d8.bat --lib $jar --min-api 29 --output . app.jar ..\hev\classes.jar
VerifyBuild
New-Item -ItemType Directory -Force assets | Out-Null
Copy-Item ..\v13\Setup.html assets\Setup.html
Copy-Item ..\v13\theme.js assets\theme.js
aapt2 compile --dir ..\v13\android\res -o res.zip
VerifyBuild
aapt2 link res.zip -A assets -I $jar --manifest ..\v13\android\AndroidManifest.xml -o base.apk
VerifyBuild
jar "-J-Djava.io.tmpdir=$PWD" uf base.apk classes.dex lib
VerifyBuild
zipalign -f 4 base.apk ready.apk
VerifyBuild
if(Test-Path ..\obj\test.jks){Copy-Item ..\obj\test.jks test.jks -Force}
if(!(Test-Path test.jks)){keytool -genkeypair -keystore test.jks -storepass android -keypass android -alias oner -keyalg RSA -keysize 3072 -validity 3650 -dname "CN=OneR Test"}
apksigner.bat sign --ks test.jks --ks-pass pass:android --out ..\..\outputs\OneR-13-arm64.apk ready.apk
VerifyBuild
apksigner.bat verify --verbose ..\..\outputs\OneR-13-arm64.apk
VerifyBuild






