# Instala o actualiza el launcher por ADB.  Uso: .\instalar.ps1 -Ip 192.168.1.50   (sin -Ip usa el dispositivo por USB)
param([string]$Ip,[string]$Apk=(Join-Path $PSScriptRoot 'inicio.apk'),[string]$Adb='adb')
$p = 'com.android.launcher.hy300'
if (-not (Get-Command $Adb -ErrorAction SilentlyContinue)) { Write-Host 'No encuentro adb. Descarga Platform-Tools de Google y usa -Adb C:\ruta\adb.exe'; exit 1 }
if (-not (Test-Path -LiteralPath $Apk)) { Write-Host 'Falta inicio.apk junto a este archivo (descargalo de Releases).'; exit 1 }
$d = @(); if ($Ip) { & $Adb connect "${Ip}:5555"; $d = @('-s',"${Ip}:5555") }
if ((& $Adb @d get-state 2>$null) -ne 'device') { Write-Host 'El proyector no responde por ADB.'; exit 1 }
$antes = (& $Adb @d shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME | Select-Object -Last 1).Trim()
if ($antes -like '*/*' -and $antes -notlike "$p/*") { Set-Content -LiteralPath (Join-Path $PSScriptRoot 'inicio-anterior.txt') -Value $antes; Write-Host "Inicio anterior guardado: $antes" }
# Con el launcher delante, actualizar puede hacer que Android vuelva al de fabrica: abrir antes los ajustes
& $Adb @d shell am start -a android.settings.SETTINGS | Out-Null; Start-Sleep 3
$r = & $Adb @d install -r $Apk 2>&1; $r | Write-Host
if (-not ($r -match 'Success')) { exit 1 }
& $Adb @d shell pm grant $p android.permission.WRITE_SECURE_SETTINGS
& $Adb @d shell pm grant $p android.permission.READ_EXTERNAL_STORAGE
& $Adb @d shell cmd package set-home-activity "$p/.Inicio"
& $Adb @d shell input keyevent 3
Write-Host 'Listo. Espera unos 20 segundos en el inicio y pulsa el boton de menu.'
