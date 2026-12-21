$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$tokenFile = Join-Path $root "webApp/github-token.local"
$source = Join-Path $root "webApp/build/dist/wasmJs/productionExecutable"
$target = Join-Path $root "docs"

if (-not (Test-Path $tokenFile)) {
    throw "Token file not found: $tokenFile . Create it and paste your GitHub token."
}

$token = (Get-Content $tokenFile -Raw).Trim()
if (-not $token) {
    throw "Token file is empty: $tokenFile"
}

if (-not (Test-Path $source)) {
    throw "Build output not found: $source . Run: ./gradlew.bat :webApp:wasmJsBrowserDistribution --no-daemon"
}

if (-not (Test-Path $target)) {
    New-Item -ItemType Directory -Force -Path $target | Out-Null
}

Copy-Item -Path (Join-Path $source "*") -Destination $target -Recurse -Force

$indexPath = Join-Path $target "index.html"
# Read/write as UTF-8 explicitly. Get-Content -Raw / Set-Content -Encoding UTF8
# on Windows PowerShell 5.1 mangles non-ASCII text (BOM + ANSI decode), which
# corrupts Chinese string literals in the JS and breaks the page.
$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
$html = [System.IO.File]::ReadAllText($indexPath, [System.Text.Encoding]::UTF8)
if (-not $html.Contains("__GITHUB_TOKEN__")) {
    throw "Placeholder __GITHUB_TOKEN__ not found in $indexPath . It may already be replaced."
}
$html = $html.Replace("__GITHUB_TOKEN__", $token)
[System.IO.File]::WriteAllText($indexPath, $html, $utf8NoBom)

Write-Output "Local site prepared at: $target"
Write-Output "Token is written only to local files and is not tracked by Git."
