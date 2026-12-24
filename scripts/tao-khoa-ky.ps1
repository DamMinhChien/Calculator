# Tạo khóa ký riêng cho Calculator, ghi .env và đặt secrets trên GitHub. Chạy MỘT lần, do chủ repo tự chạy.
# Mật khẩu do bạn gõ; hãy sao lưu file .jks và mật khẩu: mất là không cập nhật đè được app đã cài.
$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)
$jks = 'keystore/calculator-release.jks'
if (Test-Path $jks) { throw "Đã có $jks, không ghi đè." }
$keytool = (Get-Command keytool -ErrorAction SilentlyContinue).Source
if (-not $keytool) { $keytool = Get-ChildItem 'D:\.gradle\jdks', "$env:USERPROFILE\.gradle\jdks" -Recurse -Filter keytool.exe -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty FullName }
if (-not $keytool) { throw 'Không tìm thấy keytool (cần JDK).' }
$secure = Read-Host 'Mật khẩu khóa ký (ít nhất 6 ký tự)' -AsSecureString
$env:CALC_PASS = [System.Net.NetworkCredential]::new('', $secure).Password
try {
    New-Item -ItemType Directory -Force keystore | Out-Null
    & $keytool -genkeypair -keystore $jks -alias calculator -keyalg RSA -keysize 4096 -validity 10000 -dname 'CN=Calculator' -storepass:env CALC_PASS -keypass:env CALC_PASS
    if ($LASTEXITCODE -ne 0) { throw 'keytool thất bại.' }
    if (Test-Path .env) { Move-Item .env keystore/env.cu.bak -Force }
    Set-Content .env "KEYSTORE_FILE=$jks`nKEYSTORE_PASSWORD=$env:CALC_PASS`nKEY_ALIAS=calculator`nKEY_PASSWORD=$env:CALC_PASS"
    [Convert]::ToBase64String([IO.File]::ReadAllBytes((Resolve-Path $jks))) | gh secret set KEYSTORE_BASE64
    $env:CALC_PASS | gh secret set KEYSTORE_PASSWORD
    $env:CALC_PASS | gh secret set KEY_PASSWORD
    'calculator' | gh secret set KEY_ALIAS
    Write-Host "Xong. Sao lưu $jks và mật khẩu ở nơi an toàn."
} finally { Remove-Item Env:CALC_PASS }
