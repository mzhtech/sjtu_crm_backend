param(
  [string]$DbHost = "127.0.0.1",
  [int]$DbPort = 3306,
  [string]$DbName = "sjtu_crm",
  [string]$DbUsername = "root",
  [Parameter(Mandatory = $true)]
  [string]$DbPassword,
  [int]$ServerPort = 8080,
  [ValidateSet("local", "dev", "prod")]
  [string]$Profile = "prod",
  [ValidateSet("none", "validate", "update", "create", "create-drop")]
  [string]$JpaDdlAuto = "update",
  [string]$CorsAllowedOrigins = "http://localhost:8088",
  [string]$UploadDir = "D:\sjtu-crm\uploads",
  [switch]$SeedDemoData,
  [switch]$SkipBuild,
  [switch]$NoRun
)

$ErrorActionPreference = "Stop"

$ProjectRoot = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
$TargetDir = Join-Path $ProjectRoot "target"

function Assert-Command($Name, $InstallHint) {
  if (-not (Get-Command $Name -ErrorAction SilentlyContinue)) {
    throw "$Name was not found. $InstallHint"
  }
}

Assert-Command "java" "Install JRE/JDK 8 or later, then reopen PowerShell."

if (-not $SkipBuild) {
  if (Test-Path (Join-Path $ProjectRoot "mvnw.cmd")) {
    $MavenCommand = Join-Path $ProjectRoot "mvnw.cmd"
  } else {
    Assert-Command "mvn" "Install Maven 3.8+ or rerun with -SkipBuild after copying a built jar into target."
    $MavenCommand = "mvn"
  }

  Push-Location $ProjectRoot
  try {
    & $MavenCommand -DskipTests package
    if ($LASTEXITCODE -ne 0) {
      throw "Maven package failed with exit code $LASTEXITCODE"
    }
  } finally {
    Pop-Location
  }
}

$Jar = Get-ChildItem -Path $TargetDir -Filter "*.jar" -ErrorAction SilentlyContinue |
  Where-Object { $_.Name -notmatch "(sources|javadoc|original)\.jar$" } |
  Sort-Object LastWriteTime -Descending |
  Select-Object -First 1

if (-not $Jar) {
  throw "No runnable jar found in $TargetDir. Build the project first or remove -SkipBuild."
}

New-Item -ItemType Directory -Force -Path $UploadDir | Out-Null

$env:SPRING_PROFILES_ACTIVE = $Profile
$env:SERVER_PORT = [string]$ServerPort
$env:DB_URL = "jdbc:mysql://${DbHost}:$DbPort/$DbName?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true"
$env:DB_USERNAME = $DbUsername
$env:DB_PASSWORD = $DbPassword
$env:JPA_DDL_AUTO = $JpaDdlAuto
$env:CORS_ALLOWED_ORIGINS = $CorsAllowedOrigins
$env:UPLOAD_STORAGE_DIR = $UploadDir
$env:SEED_DEMO_DATA = $SeedDemoData.IsPresent.ToString().ToLowerInvariant()

Write-Host "Backend jar: $($Jar.FullName)"
Write-Host "Profile: $Profile"
Write-Host "HTTP port: $ServerPort"
Write-Host "Database: ${DbHost}:$DbPort/$DbName"
Write-Host "Upload dir: $UploadDir"
Write-Host "CORS allowed origins: $CorsAllowedOrigins"

if ($NoRun) {
  Write-Host "NoRun was specified. Start manually with:"
  Write-Host "java -jar `"$($Jar.FullName)`""
  exit 0
}

Write-Host "Starting backend. Press Ctrl+C to stop."
& java -jar $Jar.FullName
