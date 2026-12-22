param([string]$OutApk)
$ErrorActionPreference='Stop'
Set-Location -LiteralPath $PSScriptRoot
if(!$env:ANDROID_HOME){throw 'Set ANDROID_HOME'}
$t=Join-Path $env:ANDROID_HOME 'build-tools\35.0.0'
$a=Join-Path $env:ANDROID_HOME 'platforms\android-35\android.jar'
$root=Join-Path $env:TEMP ('alarmtile-'+[guid]::NewGuid().ToString('N'))
$classes=Join-Path $root 'classes';$dex=Join-Path $root 'dex';$gen=Join-Path $root 'gen'
New-Item -ItemType Directory -Path $classes,$dex,$gen|Out-Null
function Require([string]$stage){if($LASTEXITCODE -ne 0){throw "$stage failed"}}
& "$t\aapt2.exe" compile --dir res -o "$root\resources.zip";Require 'Compile resources'
& "$t\aapt2.exe" link -I $a --manifest AndroidManifest.xml --java $gen -o "$root\unsigned.apk" "$root\resources.zip";Require 'Link resources'
$src=@(Get-ChildItem -Path (Join-Path $PSScriptRoot 'src'),$gen -File -Recurse -Filter '*.java'|ForEach-Object FullName)
javac --release 8 -encoding UTF-8 -cp $a -d $classes @src;Require 'Compile Java'
jar --create --file "$root\classes.jar" -C $classes .;Require 'Archive classes'
& "$t\d8.bat" --release --min-api 24 --lib $a --output $dex "$root\classes.jar";Require 'Dex'
py -c "import sys,zipfile; z=zipfile.ZipFile(sys.argv[1],'a',zipfile.ZIP_DEFLATED); z.write(sys.argv[2],'classes.dex'); z.close()" "$root\unsigned.apk" "$dex\classes.dex";Require 'Package dex'
& "$t\zipalign.exe" -f 4 "$root\unsigned.apk" "$root\aligned.apk";Require 'Align'
$keys=Join-Path $env:LOCALAPPDATA 'AlarmTile-Signing'
$key=Join-Path $keys 'release.p12';$secret=Join-Path $keys 'password.dpapi'
New-Item -ItemType Directory -Path $keys -Force|Out-Null
if((Test-Path $key) -ne (Test-Path $secret)){throw 'Incomplete existing signer; do not regenerate'}
try {
 if(!(Test-Path $key)){
   $raw=[byte[]]::new(24);[Security.Cryptography.RandomNumberGenerator]::Fill($raw)
   $env:ALARMTILE_KS_PASS=[Convert]::ToBase64String($raw)
   keytool -genkeypair -alias alarmtile -keyalg RSA -keysize 2048 -validity 10000 -dname 'CN=Alarm Tile' -storetype PKCS12 -keystore $key -storepass:env ALARMTILE_KS_PASS -noprompt;Require 'Create signer'
   $bytes=[Text.Encoding]::UTF8.GetBytes($env:ALARMTILE_KS_PASS)
   [IO.File]::WriteAllBytes($secret,[Security.Cryptography.ProtectedData]::Protect($bytes,$null,[Security.Cryptography.DataProtectionScope]::CurrentUser))
 }else{
   $bytes=[Security.Cryptography.ProtectedData]::Unprotect([IO.File]::ReadAllBytes($secret),$null,[Security.Cryptography.DataProtectionScope]::CurrentUser)
   $env:ALARMTILE_KS_PASS=[Text.Encoding]::UTF8.GetString($bytes)
 }
 if(!$OutApk){$OutApk=Join-Path $PSScriptRoot 'build\AlarmTile-0.1.3.apk'}
 New-Item -ItemType Directory -Path (Split-Path $OutApk) -Force|Out-Null
 $signed=Join-Path $root 'signed.apk'
 & "$t\apksigner.bat" sign --ks $key --ks-pass env:ALARMTILE_KS_PASS --out $signed "$root\aligned.apk";Require 'Sign'
 & "$t\apksigner.bat" verify --verbose $signed;Require 'Verify'
 & "$t\aapt.exe" dump badging $signed | Select-String '^(package:|launchable-activity:|uses-permission:)';Require 'Inspect APK'
 Copy-Item -LiteralPath $signed -Destination $OutApk -Force
}finally{
 Remove-Item Env:ALARMTILE_KS_PASS -ErrorAction SilentlyContinue
 if($bytes){[Array]::Clear($bytes,0,$bytes.Length)}
 if($raw){[Array]::Clear($raw,0,$raw.Length)}
}
