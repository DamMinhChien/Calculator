# Tạo khóa ký cho Calculator, ghi .env và đặt secrets trên GitHub. Chạy MỘT lần, do chủ repo tự chạy.
#   Khóa mới:            pwsh scripts/tao-khoa-ky.ps1            (bạn tự đặt mật khẩu)
#   Dùng khóa có sẵn:    pwsh scripts/tao-khoa-ky.ps1 -TuDuAn D:\Project\Keyboard   (không phải gõ gì)
# Sao lưu file .jks và mật khẩu: mất là không cập nhật đè được app đã cài.
param([string]$TuDuAn)
$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)
$jks = 'keystore/calculator-release.jks'
if (Test-Path $jks) { throw "Đã có $jks, không ghi đè." }

function Set-SigningSecrets($storePass, $alias, $keyPass) {
    Set-SigningSecrets $env:CALC_PASS 'calculator' $env:CALC_PASS
} finally { Remove-Item Env:CALC_PASS }
