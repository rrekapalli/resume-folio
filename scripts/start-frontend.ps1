$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
Set-Location (Join-Path $root "ui")
if (-not (Test-Path "node_modules")) {
  npm install
}
npm start
