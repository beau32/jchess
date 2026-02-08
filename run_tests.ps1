#!/usr/bin/env pwsh
# Test runner script for Chess application (PowerShell version)
# Runs all JUnit tests and reports results

Write-Host "==================================" -ForegroundColor Cyan
Write-Host "Running Chess Application Tests" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan
Write-Host ""

# Set variables
$classPath = "target/classes;target/test-classes;$env:USERPROFILE\.m2\repository\junit\junit\4.13.2\junit-4.13.2.jar"
$testClasses = @(
    "com.bopersonal.BoardTest",
    "com.bopersonal.GameSessionTest",
    "com.bopersonal.MoveValidationTest",
    "com.bopersonal.HeadlessArchitectureTest"
)

# Compile application first
Write-Host "Compiling application..." -ForegroundColor Yellow
javac -d target/classes -cp target/classes `
      src/main/java/com/bopersonal/*.java 2>&1 | Out-Null

if ($LASTEXITCODE -ne 0) {
    Write-Host "Application compilation failed!" -ForegroundColor Red
    exit 1
}

# Compile tests
Write-Host "Compiling tests..." -ForegroundColor Yellow
javac -cp "target/classes;$env:USERPROFILE\.m2\repository\junit\junit\4.13.2\junit-4.13.2.jar" `
      -d target/test-classes `
      src/test/java/com/bopersonal/*.java 2>&1

if ($LASTEXITCODE -ne 0) {
    Write-Host "Test compilation failed!" -ForegroundColor Red
    exit 1
}

Write-Host "Compilation successful!" -ForegroundColor Green
Write-Host ""

# Run tests
$passed = 0
$failed = 0

foreach ($testClass in $testClasses) {
    Write-Host "Running $testClass..." -ForegroundColor Yellow
    java -cp $classPath org.junit.runner.JUnitCore $testClass
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✓ $testClass PASSED" -ForegroundColor Green
        $passed++
    } else {
        Write-Host "✗ $testClass FAILED" -ForegroundColor Red
        $failed++
    }
    Write-Host ""
}

Write-Host "==================================" -ForegroundColor Cyan
Write-Host "Test Summary" -ForegroundColor Cyan
Write-Host "==================================" -ForegroundColor Cyan
Write-Host "Passed: $passed" -ForegroundColor Green
Write-Host "Failed: $failed" -ForegroundColor $(if ($failed -gt 0) { "Red" } else { "Green" })
Write-Host "==================================" -ForegroundColor Cyan

if ($failed -gt 0) {
    exit 1
}

exit 0
