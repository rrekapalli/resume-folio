$ErrorActionPreference = "Stop"
$root = "D:\Code\Personal\resume-folio"

function Rebrand-File([string]$path) {
  $text = [IO.File]::ReadAllText($path)
  $orig = $text
  $pairs = @(
    @("com.ideate", "com.careerfolio"),
    @("IdeateJwtService", "CareerFolioJwtService"),
    @("IdeateProperties", "CareerFolioProperties"),
    @("IdeateApplication", "CareerFolioApplication"),
    @("provideIdeateUi", "provideCareerFolioUi"),
    @("provideIdeateApiClient", "provideCareerFolioApiClient"),
    @("@ideate/ui", "@careerfolio/ui"),
    @("@ideate/api-client", "@careerfolio/api-client"),
    @("ideate-root", "careerfolio-root"),
    @("ideate-app-", "careerfolio-app-"),
    @("ideate-login", "careerfolio-login"),
    @("selector: 'ideate-", "selector: 'careerfolio-"),
    @("ideate_access", "careerfolio_access"),
    @("ideate_refresh", "careerfolio_refresh"),
    @("ideate_code", "careerfolio_code"),
    @("IDEATE_OAUTH2_RID", "CAREERFOLIO_OAUTH2_RID"),
    @("IDEATE_OAUTH2_CO", "CAREERFOLIO_OAUTH2_CO"),
    @("ideate.accountId", "careerfolio.accountId"),
    @("ideate.auth", "careerfolio.auth"),
    @("IDEATE_", "CAREERFOLIO_"),
    @("ideate-api", "careerfolio-api"),
    @("ideate-app", "careerfolio-app"),
    @("ideate-web", "careerfolio-web"),
    @("ideate.tailce422e.ts.net", "careerfolio.tailce422e.ts.net"),
    @("/opt/ideate", "/opt/careerfolio"),
    @("Ideate", "CareerFolio"),
    @("ideate", "careerfolio")
  )
  foreach ($pair in $pairs) {
    $text = $text.Replace($pair[0], $pair[1])
  }
  if ($text -ne $orig) {
    [IO.File]::WriteAllText($path, $text)
  }
}

$targets = @(
  "$root\backend\src\main\java",
  "$root\ui\apps\careerfolio",
  "$root\ui\libs\careerfolio-ui",
  "$root\deployment",
  "$root\scripts"
)
foreach ($dir in $targets) {
  if (-not (Test-Path $dir)) { continue }
  Get-ChildItem $dir -Recurse -File | Where-Object {
    $_.Name -ne "rebrand-copied.ps1" -and (
      $_.Extension -match '\.(java|ts|html|scss|json|md|sh|conf|service|template|xml|webmanifest)$' -or
      $_.Name -in @("deploy.sh", "nginx.template")
    )
  } | ForEach-Object { Rebrand-File $_.FullName }
}

$jwt = "$root\backend\src\main\java\com\careerfolio\auth\IdeateJwtService.java"
if (Test-Path $jwt) { Rename-Item $jwt "CareerFolioJwtService.java" }
$svc = "$root\deployment\proxmox\systemd\ideate-api.service"
if (Test-Path $svc) { Rename-Item $svc "careerfolio-api.service" }

Write-Host "REBRAND_DONE"
