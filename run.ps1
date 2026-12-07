$ErrorActionPreference = "Stop"

Remove-Item -Path "*.class" -Force -ErrorAction SilentlyContinue
if (-not (Test-Path "out")) {
    New-Item -ItemType Directory -Path "out" | Out-Null
}

Write-Host "Mengompilasi BukaBuku ke folder out/..." -ForegroundColor Cyan
javac -d out -encoding UTF-8 -cp ".;mysql-connector-j-8.4.0.jar" *.java
if ($LASTEXITCODE -ne 0) {
    Write-Host "Kompilasi gagal! Periksa pesan error di atas." -ForegroundColor Red
    exit $LASTEXITCODE
}

Write-Host "Menjalankan BukaBukuApp..." -ForegroundColor Green
java -cp "out;mysql-connector-j-8.4.0.jar" BukaBukuApp
