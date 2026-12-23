$ErrorActionPreference = 'Stop'
$workspaceRoot = Split-Path -Parent $PSScriptRoot
$logDirectory = Join-Path $workspaceRoot 'android-app\logs'
$logFile = Join-Path $logDirectory 'dvr-old-adb.log'

New-Item -ItemType Directory -Path $logDirectory -Force | Out-Null

$serials = @()
foreach ($line in (& adb devices)) {
    if ($line -match '^\s*(\S+)\s+device\s*$') {
        $serials += $Matches[1]
    }
}

if ($serials.Count -ne 1) {
    Write-Error "Expected exactly one authorized ADB device; found $($serials.Count). Check 'adb devices' and leave only the target phone connected."
    exit 1
}

$serial = $serials[0]
$started = Get-Date -Format 'yyyy-MM-dd HH:mm:ss zzz'
$utf8 = New-Object System.Text.UTF8Encoding($false)
$sessionWriter = New-Object System.IO.StreamWriter($logFile, $true, $utf8)
$sessionWriter.WriteLine()
$sessionWriter.WriteLine("===== ADB capture started: $started; device: $serial =====")
$sessionWriter.Dispose()
Write-Host "Capturing DVR-old diagnostics from $serial to $logFile"
Write-Host 'Reproduce the video failure now. Logs are written automatically; press Ctrl+C to stop capture.'

$writer = New-Object System.IO.StreamWriter($logFile, $true, $utf8)
try {
    & adb -s $serial logcat -v threadtime -T 500 -s 'DVR-old:I' 'AndroidRuntime:E' 'DEBUG:E' 'libc:F' 'crash_dump32:E' 2>&1 |
        ForEach-Object {
            $line = [string]$_
            $writer.WriteLine($line)
            $writer.Flush()
            Write-Host $line
        }
} finally {
    $writer.Dispose()
}
