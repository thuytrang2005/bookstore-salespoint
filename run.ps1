$env:JAVA_HOME = "C:\Program Files\Java\jdk-25.0.4.1"
$mvn = Get-Command mvn -ErrorAction SilentlyContinue | Select-Object -ExpandProperty Source
if (-not $mvn) {
    $mvn = Get-ChildItem "$env:USERPROFILE\.m2\wrapper\dists" -Recurse -Filter "mvn.cmd" -ErrorAction SilentlyContinue |
        Select-Object -First 1 -ExpandProperty FullName
}
if (-not $mvn) {
    Write-Error "Không tìm thấy Maven. Hãy mở project bằng IntelliJ IDEA hoặc cài Maven."
    exit 1
}

$port = 8080
if (Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue) {
    $port = 8081
}

Write-Host "Đang khởi chạy BookStore MVP tại http://localhost:$port ..."
& $mvn -o spring-boot:run "-Dspring-boot.run.arguments=--server.port=$port"
