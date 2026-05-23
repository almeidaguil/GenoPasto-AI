$zip = Join-Path $env:TEMP 'OpenJDK17U-jdk_x64_windows_hotspot_17.0.19_10.zip'
$dest = Join-Path $env:USERPROFILE 'tools'
$javaDir = Join-Path $dest 'jdk-17.0.19+10'
if (-Not (Test-Path $dest)) { New-Item -ItemType Directory -Path $dest | Out-Null }
if (-Not (Test-Path $javaDir)) {
  Write-Host "Downloading Temurin JDK 17..."
  $url = 'https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.19+10/OpenJDK17U-jdk_x64_windows_hotspot_17.0.19_10.zip'
  Invoke-WebRequest -Uri $url -OutFile $zip -UseBasicParsing
  Expand-Archive -Path $zip -DestinationPath $dest -Force
}
Write-Host "JDK installed at $javaDir"
$javaExe = Join-Path $javaDir 'bin\java.exe'
if (-Not (Test-Path $javaExe)) { Write-Error "Java executable not found at $javaExe"; exit 1 }
& $javaExe -version
Write-Host "To use JDK in this session, run:`n  $env:JAVA_HOME='$javaDir'`n  $env:PATH='$javaDir\bin;' + $env:PATH"
