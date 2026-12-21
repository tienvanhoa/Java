param([switch]$SkipBuild)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (!$env:JWT_SECRET -or !$env:GEMINI_API_KEY) {
    throw 'Set JWT_SECRET and GEMINI_API_KEY before starting.'
}
if (!$env:INTERNAL_SERVICE_KEY) {
    $env:INTERNAL_SERVICE_KEY = [guid]::NewGuid().ToString('N')
}
if (!$SkipBuild) {
    mvn package -DskipTests
    if ($LASTEXITCODE) { throw 'Build failed' }
}
$processes = @()
try {
    foreach ($module in 'services/pdf-service','services/ai-service','services/recruitment-service','infrastructure/api-gateway') {
        $name = Split-Path $module -Leaf
        $jar = "$module/target/$name-1.0.0.jar"
        if (!(Test-Path $jar)) { throw "Missing $jar" }
        $info = New-Object System.Diagnostics.ProcessStartInfo
        $info.FileName = 'java'
        $info.Arguments = "-jar $jar"
        $info.UseShellExecute = $false
        if ($name -ne 'ai-service') { $info.EnvironmentVariables.Remove('GEMINI_API_KEY') }
        if ($name -ne 'recruitment-service') { $info.EnvironmentVariables.Remove('JWT_SECRET') }
        if ($name -eq 'api-gateway') { $info.EnvironmentVariables.Remove('INTERNAL_SERVICE_KEY') }
        $processes += [System.Diagnostics.Process]::Start($info)
    }
    Write-Host 'Check http://localhost:8081/api/v1/health after startup. Ctrl+C stops all four services.'
    while ($true) {
        Start-Sleep -Seconds 2
        foreach ($proc in $processes) {
            if ($proc.HasExited) { throw "Java process $($proc.Id) exited. Check the log above." }
        }
    }
} finally {
    foreach ($proc in $processes) {
        if (!$proc.HasExited) { $proc.Kill() }
    }
}
