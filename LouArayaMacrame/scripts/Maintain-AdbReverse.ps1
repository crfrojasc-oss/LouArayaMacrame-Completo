$ErrorActionPreference = 'Stop'

$adbCandidates = @()
if ($env:ANDROID_SDK_ROOT) {
    $adbCandidates += Join-Path $env:ANDROID_SDK_ROOT 'platform-tools\adb.exe'
}
if ($env:ANDROID_HOME) {
    $adbCandidates += Join-Path $env:ANDROID_HOME 'platform-tools\adb.exe'
}
$adbCandidates += 'C:\Android\Sdk\platform-tools\adb.exe'
$adbPath = $adbCandidates | Where-Object { Test-Path -LiteralPath $_ } | Select-Object -First 1

$logDirectory = Join-Path $env:LOCALAPPDATA 'LouArayaMacrame'
$logPath = Join-Path $logDirectory 'adb-reverse.log'
New-Item -ItemType Directory -Path $logDirectory -Force | Out-Null

function Write-Log {
    param([string]$Message)

    Add-Content -LiteralPath $logPath -Value "$(Get-Date -Format o) $Message" -Encoding UTF8
}

if (-not $adbPath) {
    Write-Log 'ERROR: adb.exe was not found. Set ANDROID_SDK_ROOT or update the fallback path in this script.'
    exit 1
}

Write-Log "Tunnel monitor started using $adbPath."
$lastAdbFailure = $null
$lastDeviceFailures = @{}

while ($true) {
    try {
        $devices = & $adbPath devices 2>&1
        if ($LASTEXITCODE -ne 0) {
            $failure = ($devices | Out-String).Trim()
            if ($failure -ne $lastAdbFailure) {
                Write-Log "ERROR: adb devices failed: $failure"
                $lastAdbFailure = $failure
            }
            Start-Sleep -Seconds 10
            continue
        }

        $lastAdbFailure = $null
        foreach ($line in $devices) {
            if ($line -match '^(emulator-\d+)\s+device$') {
                $serial = $Matches[1]
                $mappings = & $adbPath -s $serial reverse --list 2>&1
                if ($LASTEXITCODE -ne 0) {
                    $failure = ($mappings | Out-String).Trim()
                    if ($lastDeviceFailures[$serial] -ne $failure) {
                        Write-Log "ERROR: Could not inspect ADB reverse mappings for $serial`: $failure"
                        $lastDeviceFailures[$serial] = $failure
                    }
                    continue
                }

                if ($mappings -match '(?m)\btcp:18000\s+tcp:18000\s*$') {
                    $lastDeviceFailures.Remove($serial)
                    continue
                }

                $result = & $adbPath -s $serial reverse tcp:18000 tcp:18000 2>&1
                if ($LASTEXITCODE -eq 0) {
                    Write-Log "Enabled tcp:18000 reverse tunnel for $serial."
                    $lastDeviceFailures.Remove($serial)
                }
                else {
                    $failure = ($result | Out-String).Trim()
                    if ($lastDeviceFailures[$serial] -ne $failure) {
                        Write-Log "ERROR: Could not enable the reverse tunnel for $serial`: $failure"
                        $lastDeviceFailures[$serial] = $failure
                    }
                }
            }
        }
    }
    catch {
        Write-Log "ERROR: $($_.Exception.Message)"
    }

    Start-Sleep -Seconds 10
}
