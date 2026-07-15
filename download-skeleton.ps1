$dep = "web,data-mongodb,security,validation,lombok,devtools"
$url = "https://start.spring.io/starter.zip"
$url += "?type=maven-project"
$url += "&language=java"
$url += "&bootVersion=3.4.0"
$url += "&groupId=com.smartspace"
$url += "&artifactId=smartspace-ai"
$url += "&name=SmartSpaceAI"
$url += "&description=SmartSpaceAI"
$url += "&packageName=com.smartspace"
$url += "&packaging=jar"
$url += "&javaVersion=21"
$url += "&dependencies=$dep"

Write-Host "Downloading Spring Boot 3.4.0 project skeleton..."

try {
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    $webClient = New-Object System.Net.WebClient
    $webClient.DownloadFile($url, "smartspace-backend.zip")
    Write-Host "Download complete. Extracting..."
    Expand-Archive -Path "smartspace-backend.zip" -DestinationPath "backend" -Force
    Remove-Item "smartspace-backend.zip"
    Write-Host "SUCCESS: Spring Boot skeleton created in .\backend\"
    Get-ChildItem "backend" -Name
} catch {
    Write-Host "ERROR: $($_.Exception.Message)"
    Write-Host "Trying alternative approach..."
}
