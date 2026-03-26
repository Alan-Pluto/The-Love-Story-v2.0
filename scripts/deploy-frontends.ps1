# The Love Story v2.0 frontend one-click deploy script
# Purpose: build frontend-site and frontend-admin, then publish to Nginx html folders.

[CmdletBinding()]
param(
    [string]$ProjectRoot,
    [string]$SiteDir,
    [string]$AdminDir,
    [string]$NginxRoot,
    [switch]$SkipNpmInstall,
    [switch]$SkipBuild
)

$ErrorActionPreference = "Stop"
Set-StrictMode -Version Latest

function Resolve-PathSafe {
    param(
        [Parameter(Mandatory = $true)]
        [string]$PathValue,
        [Parameter(Mandatory = $true)]
        [string]$PathLabel
    )

    if (-not (Test-Path -LiteralPath $PathValue)) {
        throw "$PathLabel does not exist: $PathValue"
    }

    return (Resolve-Path -LiteralPath $PathValue).Path
}

function Invoke-ExternalCommand {
    param(
        [Parameter(Mandatory = $true)]
        [string]$WorkingDirectory,
        [Parameter(Mandatory = $true)]
        [string]$FileName,
        [Parameter(Mandatory = $true)]
        [string[]]$Arguments,
        [Parameter(Mandatory = $true)]
        [string]$StepName
    )

    Write-Host "`n==> $StepName"
    Push-Location $WorkingDirectory
    try {
        & $FileName @Arguments
        if ($LASTEXITCODE -ne 0) {
            throw "$StepName failed, exit code: $LASTEXITCODE"
        }
    }
    finally {
        Pop-Location
    }
}

if ([string]::IsNullOrWhiteSpace($ProjectRoot)) {
    $ProjectRoot = Join-Path $PSScriptRoot ".."
}

$ProjectRoot = Resolve-PathSafe -PathValue $ProjectRoot -PathLabel "ProjectRoot"

if ([string]::IsNullOrWhiteSpace($SiteDir)) {
    $SiteDir = Join-Path $ProjectRoot "frontend-site"
}
if ([string]::IsNullOrWhiteSpace($AdminDir)) {
    $AdminDir = Join-Path $ProjectRoot "frontend-admin"
}
if ([string]::IsNullOrWhiteSpace($NginxRoot)) {
    $NginxRoot = Join-Path $ProjectRoot "nginx-1.22.0-web"
}

$SiteDir = Resolve-PathSafe -PathValue $SiteDir -PathLabel "SiteDir"
$AdminDir = Resolve-PathSafe -PathValue $AdminDir -PathLabel "AdminDir"
$NginxRoot = Resolve-PathSafe -PathValue $NginxRoot -PathLabel "NginxRoot"

$NginxHtmlDir = Join-Path $NginxRoot "html"
$NginxAdminDir = Join-Path $NginxHtmlDir "admin"

if (-not (Test-Path -LiteralPath $NginxHtmlDir)) {
    throw "Nginx html directory does not exist: $NginxHtmlDir"
}

if (-not (Get-Command npm -ErrorAction SilentlyContinue)) {
    throw "npm was not found. Please install Node.js and make sure npm is in PATH."
}

if (-not $SkipNpmInstall) {
    Invoke-ExternalCommand -WorkingDirectory $SiteDir -FileName "npm" -Arguments @("install") -StepName "Install dependencies for frontend-site"
    Invoke-ExternalCommand -WorkingDirectory $AdminDir -FileName "npm" -Arguments @("install") -StepName "Install dependencies for frontend-admin"
}

if (-not $SkipBuild) {
    Invoke-ExternalCommand -WorkingDirectory $SiteDir -FileName "npm" -Arguments @("run", "build") -StepName "Build frontend-site"
    Invoke-ExternalCommand -WorkingDirectory $AdminDir -FileName "npm" -Arguments @("run", "build") -StepName "Build frontend-admin"
}

$SiteDistDir = Join-Path $SiteDir "dist"
$AdminDistDir = Join-Path $AdminDir "dist"

if (-not (Test-Path -LiteralPath $SiteDistDir)) {
    throw "Build output for frontend-site was not found: $SiteDistDir"
}
if (-not (Test-Path -LiteralPath $AdminDistDir)) {
    throw "Build output for frontend-admin was not found: $AdminDistDir"
}

Write-Host "`n==> Clean and publish frontend-site to: $NginxHtmlDir"
Get-ChildItem -LiteralPath $NginxHtmlDir -Force |
    Where-Object { $_.Name -ne "admin" } |
    Remove-Item -Recurse -Force
Copy-Item -Path (Join-Path $SiteDistDir "*") -Destination $NginxHtmlDir -Recurse -Force

if (-not (Test-Path -LiteralPath $NginxAdminDir)) {
    New-Item -Path $NginxAdminDir -ItemType Directory -Force | Out-Null
}

Write-Host "`n==> Clean and publish frontend-admin to: $NginxAdminDir"
Get-ChildItem -LiteralPath $NginxAdminDir -Force | Remove-Item -Recurse -Force
Copy-Item -Path (Join-Path $AdminDistDir "*") -Destination $NginxAdminDir -Recurse -Force

Write-Host "`nPublish completed."
Write-Host "- frontend-site: $NginxHtmlDir"
Write-Host "- frontend-admin: $NginxAdminDir"
Write-Host "Tip: run nginx reload to load new assets."
