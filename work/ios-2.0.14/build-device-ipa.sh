#!/usr/bin/env bash
set -euo pipefail
export LC_ALL=C
root="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$root"
[[ "$(uname -s)" == Darwin ]] || { echo "macOS with Xcode is required" >&2; exit 1; }
for tool in xcodegen xcodebuild xcrun ditto zip unzip; do command -v "$tool" >/dev/null; done
sdk="$(xcrun --sdk iphoneos --show-sdk-path)"
[[ -d "$sdk" ]]
out="${1:-$root/dist}"
mkdir -p "$out"; out="$(cd "$out" && pwd)"
scratch="$(mktemp -d)"
trap 'rm -rf "$scratch"' EXIT
cp -R "$root/App" "$scratch/App"
cp "$root/project.yml" "$scratch/project.yml"
cd "$scratch"
mkdir -p App/Assets.xcassets/AppIcon.appiconset
printf '%s\n' '{"images":[{"filename":"AppIcon.png","idiom":"universal","platform":"ios","size":"1024x1024"}],"info":{"author":"xcode","version":1}}' > App/Assets.xcassets/AppIcon.appiconset/Contents.json
sips -z 1024 1024 App/Assets.xcassets/OneRBrand.imageset/OneRBrand.png --out App/Assets.xcassets/AppIcon.appiconset/AppIcon.png
xcodegen generate
xcodebuild -project OneR.xcodeproj -scheme OneR -configuration Release -sdk iphoneos \
  -destination 'generic/platform=iOS' -derivedDataPath "$scratch/derived" \
  CODE_SIGNING_ALLOWED=NO CODE_SIGNING_REQUIRED=NO build
app="$scratch/derived/Build/Products/Release-iphoneos/OneR.app"
plist="$app/Info.plist"
pb=/usr/libexec/PlistBuddy
[[ "$("$pb" -c 'Print :CFBundleIdentifier' "$plist")" == ru.onermain.companion ]]
version="$("$pb" -c 'Print :CFBundleShortVersionString' "$plist")"
[[ "$version" == 2.0.14 ]]
[[ "$("$pb" -c 'Print :CFBundleSupportedPlatforms:0' "$plist")" == iPhoneOS ]]
exe="$("$pb" -c 'Print :CFBundleExecutable' "$plist")"
[[ "$exe" == OneR ]]
xcrun lipo "$app/$exe" -verify_arch arm64
mkdir Payload
ditto "$app" Payload/OneR.app
tempipa="$scratch/OneR-iOS-$version-unsigned.ipa"
zip -qry "$tempipa" Payload
unzip -tq "$tempipa"
mv "$tempipa" "$out/"
cd "$out"
shasum -a 256 "OneR-iOS-$version-unsigned.ipa" > "OneR-iOS-$version-unsigned.ipa.sha256"
printf '%s\n' "Unsigned device IPA created. It is not installable until signed and provisioned."