$ErrorActionPreference = 'Stop'

$taskName = 'LouArayaMacrame ADB Reverse'
$monitorPath = Join-Path $PSScriptRoot 'Maintain-AdbReverse.ps1'
$powerShellPath = Join-Path $PSHOME 'powershell.exe'
$currentUser = [System.Security.Principal.WindowsIdentity]::GetCurrent().Name

if (-not (Test-Path -LiteralPath $monitorPath)) {
    throw "ADB tunnel monitor script was not found: $monitorPath"
}

$actionArguments = "-NoLogo -NoProfile -NonInteractive -ExecutionPolicy Bypass -WindowStyle Hidden -File `"$monitorPath`""
$action = New-ScheduledTaskAction -Execute $powerShellPath -Argument $actionArguments
$trigger = New-ScheduledTaskTrigger -AtLogOn -User $currentUser
$principal = New-ScheduledTaskPrincipal -UserId $currentUser -LogonType Interactive -RunLevel Limited
$settings = New-ScheduledTaskSettingsSet `
    -StartWhenAvailable `
    -AllowStartIfOnBatteries `
    -DontStopIfGoingOnBatteries `
    -MultipleInstances IgnoreNew `
    -ExecutionTimeLimit ([TimeSpan]::Zero)

Register-ScheduledTask `
    -TaskName $taskName `
    -Action $action `
    -Trigger $trigger `
    -Principal $principal `
    -Settings $settings `
    -Description 'Keeps the Android emulator ADB reverse tunnel for the LouArayaMacrame API available.' `
    -Force | Out-Null

Start-ScheduledTask -TaskName $taskName
Start-Sleep -Seconds 2
$task = Get-ScheduledTask -TaskName $taskName

Write-Output "Installed and started scheduled task '$taskName' for $currentUser."
Write-Output "Task state: $($task.State). It will wait for Android emulators and restore tcp:18000 after ADB/emulator restarts."
Write-Output "Log: $env:LOCALAPPDATA\LouArayaMacrame\adb-reverse.log"
