# Run this in PowerShell once JDK (keytool) is installed to create your Play Store upload keystore.
# Keep the generated .jks file and passwords safe — you need them for every future Play Store update!

$keystorePath = Join-Path $PSScriptRoot "..\app\release.jks"
$alias = "mya-upload"

Write-Host "Generating Play Store upload keystore at: $keystorePath" -ForegroundColor Cyan
keytool -genkey -v `
  -keystore $keystorePath `
  -alias $alias `
  -keyalg RSA `
  -keysize 2048 `
  -validity 10000

Write-Host ""
Write-Host "Next steps:" -ForegroundColor Green
Write-Host "1. Copy keystore.properties.example to keystore.properties and fill in your passwords."
Write-Host "2. (Optional for GitHub Actions) Encode release.jks to Base64:"
Write-Host "   [Convert]::ToBase64String([IO.File]::ReadAllBytes('$keystorePath')) | Set-Clipboard"
Write-Host "3. Add GitHub repo secrets: KEYSTORE_BASE64, KEYSTORE_PASSWORD, KEY_ALIAS ($alias), KEY_PASSWORD"
