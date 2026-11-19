# 실험콩 출시용 서명 키 만들기 (한 번만). 비밀번호는 직접 입력하고, 이 키 파일과 비밀번호는 절대 잃어버리면 안 된다.
# 실행: PowerShell에서  powershell -ExecutionPolicy Bypass -File D:\Data\Bot\Gwahak2\gwahakbot\tools\release\make_release_key.ps1
$kt = "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe"
$dir = "D:\Data\Bot\Gwahak2\keys"
New-Item -ItemType Directory -Force $dir | Out-Null
$jks = Join-Path $dir "labbean-release.jks"
if (Test-Path $jks) { Write-Host "이미 키가 있습니다: $jks  (덮어쓰지 않습니다)"; exit 1 }
$pw = Read-Host "키 비밀번호(6자 이상)를 입력하세요" -AsSecureString
$pw2 = Read-Host "한 번 더 입력하세요" -AsSecureString
$p1 = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($pw))
$p2 = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($pw2))
if ($p1 -ne $p2 -or $p1.Length -lt 6) { Write-Host "비밀번호가 다르거나 너무 짧습니다."; exit 1 }
& $kt -genkeypair -keystore $jks -alias labbean -keyalg RSA -keysize 2048 -validity 10000 `
    -storepass $p1 -keypass $p1 -dname "CN=Lab Bean, O=hunterkmyp, C=KR"
@"
storeFile=D:/Data/Bot/Gwahak2/keys/labbean-release.jks
storePassword=$p1
keyAlias=labbean
keyPassword=$p1
"@ | Set-Content -Encoding ASCII (Join-Path $dir "keystore.properties")
Write-Host "완료: $jks"
Write-Host "keys 폴더 전체를 USB나 다른 안전한 곳에 꼭 따로 백업하세요. (깃허브에는 올리지 마세요)"
