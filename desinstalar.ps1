# Quita el launcher y vuelve al inicio anterior.  Uso: .\desinstalar.ps1 -Ip 192.168.1.50
param([string]$Ip,[string]$Adb='adb')
$p = 'com.android.launcher.hy300'
$d = @(); if ($Ip) { & $Adb connect "${Ip}:5555"; $d = @('-s',"${Ip}:5555") }
if ((& $Adb @d get-state 2>$null) -ne 'device') { Write-Host 'El proyector no responde por ADB.'; exit 1 }
$f = Join-Path $PSScriptRoot 'inicio-anterior.txt'
if (Test-Path -LiteralPath $f) { & $Adb @d shell cmd package set-home-activity (Get-Content -LiteralPath $f -TotalCount 1) }
& $Adb @d uninstall $p
& $Adb @d shell input keyevent 3
Write-Host 'Listo. Si activaste Bloquear anuncios, el DNS privado sigue puesto: adb shell settings put global private_dns_mode opportunistic'
