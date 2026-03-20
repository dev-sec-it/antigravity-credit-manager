# Build and Run Script for Antigravity Credit Manager
# Standalone Fat JAR Creator with Service Merging

$CP = ".;lib\flatlaf.jar;lib\sqlite-jdbc.jar;lib\ikonli-swing.jar;lib\ikonli-core.jar;lib\ikonli-feather.jar"
$SOURCES = Get-ChildItem -Path "src\com\antigravity\creditmanager\*.java" | Select-Object -ExpandProperty FullName

if (!(Test-Path bin)) { New-Item -ItemType Directory -Path bin }
Write-Host "Compiling..."
javac -cp $CP -d bin $SOURCES

if ($LASTEXITCODE -eq 0) {
    Write-Host "Compile Successful. Creating standalone Fat JAR..."
    
    if (Test-Path "temp_build") { Remove-Item "temp_build" -Recurse -Force }
    New-Item -ItemType Directory -Path "temp_build" | Out-Null
    
    # Extract dependencies
    Get-ChildItem "lib/*.jar" | ForEach-Object {
        Write-Host "Extracting and merging $($_.Name)..."
        $jarPath = $_.FullName
        Push-Location "temp_build"
        jar -xf "$jarPath"
        Pop-Location
    }
    
    # Copy our classes (last, to ensure they overwrite anything else)
    Write-Host "Adding application classes..."
    Copy-Item "bin/*" "temp_build/" -Recurse -Force
    
    # CRITICAL: We MUST keep META-INF/services for Ikonli to work!
    # But we should remove the library manifests to avoid conflicts
    Get-ChildItem -Path "temp_build/META-INF" -Filter "*.MF" -Recurse | Remove-Item -Force
    # Also remove some signature files that might cause security errors
    Get-ChildItem -Path "temp_build/META-INF" -Filter "*.SF" -Recurse | Remove-Item -Force
    Get-ChildItem -Path "temp_build/META-INF" -Filter "*.DSA" -Recurse | Remove-Item -Force
    Get-ChildItem -Path "temp_build/META-INF" -Filter "*.RSA" -Recurse | Remove-Item -Force

    "Main-Class: com.antigravity.creditmanager.App`n" | Out-File -FilePath Manifest.mf -Encoding ascii
    
    Write-Host "Packaging everything into CreditManager.jar..."
    jar cmf Manifest.mf CreditManager.jar -C temp_build .
    
    Remove-Item "temp_build" -Recurse -Force
    Write-Host "Done! standalone CreditManager.jar created."
    Write-Host "Running for verification..."
    java -jar CreditManager.jar
} else {
    Write-Host "Compile Failed."
}
