$zipUrl = "https://archive.apache.org/dist/maven/maven-3/3.9.9/binaries/apache-maven-3.9.9-bin.zip"
$destDir = "c:\Users\SANTHIYA S\Desktop\SmartSpace\maven"
if (-not (Test-Path $destDir)) {
    Write-Host "Downloading Apache Maven 3.9.9..."
    New-Item -ItemType Directory -Path $destDir -Force | Out-Null
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    Invoke-WebRequest -Uri $zipUrl -OutFile "maven.zip" -UseBasicParsing
    Write-Host "Extracting Maven..."
    Expand-Archive -Path "maven.zip" -DestinationPath $destDir -Force
    Remove-Item "maven.zip"
    Write-Host "✅ Maven setup complete in $destDir"
} else {
    Write-Host "Maven already exists."
}
