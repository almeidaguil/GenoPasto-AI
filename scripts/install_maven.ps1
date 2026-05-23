$zip = Join-Path $env:TEMP 'apache-maven-3.9.16-bin.zip'
$dest = Join-Path $env:USERPROFILE 'tools'
$mavenDir = Join-Path $dest 'apache-maven-3.9.16'
$jdkDir = Join-Path $env:USERPROFILE 'tools\jdk-17.0.19+10'
if (-Not (Test-Path $dest)) { New-Item -ItemType Directory -Path $dest | Out-Null }
if (-Not (Test-Path $mavenDir)) {
  Write-Host "Downloading Maven..."
  $url = 'https://dlcdn.apache.org/maven/maven-3/3.9.16/binaries/apache-maven-3.9.16-bin.zip'
  Invoke-WebRequest -Uri $url -OutFile $zip -UseBasicParsing
  Expand-Archive -Path $zip -DestinationPath $dest -Force
}
if (Test-Path $jdkDir) {
  Write-Host "Using local JDK at $jdkDir"
  $env:JAVA_HOME = $jdkDir
  $env:PATH = "$jdkDir\bin;" + $env:PATH
}
Write-Host "Maven installed at $mavenDir"
$mvnExe = Join-Path $mavenDir 'bin\mvn.cmd'
if (-Not (Test-Path $mvnExe)) { Write-Error "Maven executable not found at $mvnExe"; exit 1 }
& $mvnExe -v
if (Get-Command java -ErrorAction SilentlyContinue) {
  Write-Host "Java version:"
  & java -version 2>&1
} else {
  Write-Host "Java is not on PATH. Set JAVA_HOME and add '$jdkDir\bin' to PATH to use Maven."
}
