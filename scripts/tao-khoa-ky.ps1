# Tạo khóa ký cho Calculator, ghi .env và đặt secrets trên GitHub. Chạy MỘT lần, do chủ repo tự chạy.
#   Khóa mới:          pwsh scripts/tao-khoa-ky.ps1                              (bạn tự đặt mật khẩu)
#   Dùng khóa có sẵn:  pwsh scripts/tao-khoa-ky.ps1 -TuDuAn D:\Project\Keyboard  (không phải gõ gì)
# Sao lưu file .jks và mật khẩu: mất là không cập nhật đè được app đã cài.
param([string]$TuDuAn)
$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true
Set-Location (Split-Path $PSScriptRoot -Parent)
$jks = 'keystore/calculator-release.jks'
if (Test-Path $jks) { throw "Đã có $jks, không ghi đè. Muốn làm lại thì xóa file đó trước." }

function Set-SigningSecret($storePass, $alias, $keyPass) {
    if (Test-Path .env) { Move-Item .env keystore/env.cu.bak -Force }
    Set-Content .env "KEYSTORE_FILE=$jks`nKEYSTORE_PASSWORD=$storePass`nKEY_ALIAS=$alias`nKEY_PASSWORD=$keyPass"
    [Convert]::ToBase64String([IO.File]::ReadAllBytes((Resolve-Path $jks))) | gh secret set KEYSTORE_BASE64
    $storePass | gh secret set KEYSTORE_PASSWORD
    $keyPass | gh secret set KEY_PASSWORD
    $alias | gh secret set KEY_ALIAS
    Write-Host "Xong. Sao lưu $jks và mật khẩu ở nơi an toàn."
}

if ($TuDuAn) {
    $values = @{}
    Get-Content (Join-Path $TuDuAn '.env') | Where-Object { $_ -match '^\s*[^#=]+=' } | ForEach-Object {
        $key, $value = $_.Trim() -split '=', 2
        $values[$key] = $value
    }
    foreach ($key in 'KEYSTORE_FILE', 'KEYSTORE_PASSWORD', 'KEY_ALIAS', 'KEY_PASSWORD') {
        if (-not $values[$key]) { throw "Thiếu $key trong .env của $TuDuAn." }
    }
    New-Item -ItemType Directory -Force keystore | Out-Null
    Copy-Item (Join-Path $TuDuAn $values.KEYSTORE_FILE) $jks
    Set-SigningSecret $values.KEYSTORE_PASSWORD $values.KEY_ALIAS $values.KEY_PASSWORD
    return
}

$keytool = (Get-Command keytool -ErrorAction SilentlyContinue).Source
if (-not $keytool) {
    $keytool = Get-ChildItem 'D:\.gradle\jdks', "$env:USERPROFILE\.gradle\jdks" -Recurse -Filter keytool.exe -ErrorAction SilentlyContinue |
        Select-Object -First 1 -ExpandProperty FullName
}
if (-not $keytool) { throw 'Không tìm thấy keytool (cần JDK).' }
$secure = Read-Host 'Mật khẩu khóa ký (ít nhất 6 ký tự)' -AsSecureString
$env:CALC_PASS = [System.Net.NetworkCredential]::new('', $secure).Password
try {
    New-Item -ItemType Directory -Force keystore | Out-Null
    & $keytool -genkeypair -keystore $jks -alias calculator -keyalg RSA -keysize 4096 -validity 10000 -dname 'CN=Calculator' -storepass:env CALC_PASS -keypass:env CALC_PASS
    Set-SigningSecret $env:CALC_PASS 'calculator' $env:CALC_PASS
} finally {
    Remove-Item Env:CALC_PASS
}
