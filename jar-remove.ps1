# jar-remove.ps1 -- remove the current version of esquire-parent and esquire-common from GitHub Packages, so that
# jar-publish.bat can publish it again. Called by jar-publish.bat; needs GHCR_TOKEN with the scope delete:packages.
#
#   jar-remove.ps1 -Check    changes nothing: says what is published, and fails when the token may not delete it
#   jar-remove.ps1           removes the version, and waits until GitHub no longer shows it
param([switch]$Check)

$ErrorActionPreference = 'Stop'
$owner = 'mir0n-pro'
$packages = @('pro.mir0n.esquire.esquire-parent', 'pro.mir0n.esquire.esquire-common')
$headers = @{ Authorization = "Bearer $env:GHCR_TOKEN"; Accept = 'application/vnd.github+json' }

[xml]$pom = Get-Content (Join-Path $PSScriptRoot 'pom.xml')
$version = "$($pom.project.properties.revision)".Trim()

# The versions of a package; empty when there is no such package.
function Read-Versions([string]$package) {
    $ret = @()
    try {
        $answer = Invoke-RestMethod -Headers $headers -Uri "https://api.github.com/users/$owner/packages/maven/$package/versions?per_page=100"
        $ret = @($answer | ForEach-Object { $_ })
    } catch {
        if ($null -eq $_.Exception.Response -or [int]$_.Exception.Response.StatusCode -ne 404) { throw }
    }
    return ,$ret
}

if ($version -eq '') { Write-Host 'ERROR: no <revision> in pom.xml.'; exit 1 }

$found = 0
foreach ($package in $packages) {
    $versions = Read-Versions $package
    $current = @($versions | Where-Object { $_.name -eq $version })
    if ($current.Count -eq 0) {
        Write-Host "$package $version is not published."
    } else {
        $found++
        Write-Host "$package $version is published ($($current[0].created_at))."
        if (-not $Check) {
            #xxx: GitHub refuses to delete the last version of a package: then the package itself goes
            $uri = "https://api.github.com/users/$owner/packages/maven/$package"
            if ($versions.Count -gt 1) { $uri = "$uri/versions/$($current[0].id)" }
            Invoke-RestMethod -Method Delete -Headers $headers -Uri $uri | Out-Null
            $left = 1
            for ($i = 0; $i -lt 15 -and $left -gt 0; $i++) {
                Start-Sleep -Seconds 2
                $left = @((Read-Versions $package) | Where-Object { $_.name -eq $version }).Count
            }
            if ($left -gt 0) { Write-Host "ERROR: $package $version is still there."; exit 1 }
            Write-Host "$package $version removed."
        }
    }
}

if ($Check -and $found -gt 0) {
    $answer = Invoke-WebRequest -UseBasicParsing -Headers $headers -Uri 'https://api.github.com/user'
    $scopes = "$($answer.Headers['X-OAuth-Scopes'])" -split ',\s*'
    if ($scopes -notcontains 'delete:packages') {
        Write-Host "ERROR: $version is published already, and GHCR_TOKEN has no scope delete:packages to remove it."
        exit 1
    }
}
exit 0
