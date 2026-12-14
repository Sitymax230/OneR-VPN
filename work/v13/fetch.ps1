$ErrorActionPreference='Stop'
function FetchAsset($repo,$pattern,$file){
$a=(Invoke-RestMethod "https://api.github.com/repos/$repo/releases/tags/$version").assets | Where-Object name -Like $pattern
curl.exe -fsSL --retry 3 $a.browser_download_url -o $file
if ("sha256:"+ (Get-FileHash $file).Hash -ne $a.digest){throw "hash $file"}
"$file OK"
}
$version="2.21.0"
FetchAsset heiher/hev-socks5-tunnel '*.aar' hev.zip
Expand-Archive hev.zip hev
$version="v1.14.9"
FetchAsset SagerNet/sing-box 'sing-box-*-windows-amd64.zip' win.zip
Expand-Archive win.zip win
FetchAsset SagerNet/sing-box 'sing-box-*-android-arm64.tar.gz' arm.tar.gz
tar -xzf arm.tar.gz

