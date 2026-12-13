[CmdletBinding()]
param(
    [switch]$BuildOnly
)

$ErrorActionPreference = "Stop"
$root = $PSScriptRoot
$outputDirectory = Join-Path $root "out"
$compilerDirectory = $null
$passwordWasPrompted = $false
$exitCode = 0

try {
    if ($env:JAVA_HOME) {
        $candidate = Join-Path $env:JAVA_HOME "bin\javac.exe"
        if (Test-Path $candidate) {
            $compilerDirectory = Split-Path -Parent $candidate
        }
    }

    if (-not $compilerDirectory) {
        $compiler = Get-Command "javac.exe" -ErrorAction SilentlyContinue
        if ($compiler) {
            $compilerDirectory = Split-Path -Parent $compiler.Source
        }
    }

    if (-not $compilerDirectory -and $env:USERPROFILE) {
        $vscodeCompiler = Get-ChildItem -Path (Join-Path $env:USERPROFILE `
                ".vscode\extensions\redhat.java-*\jre\*\bin\javac.exe") `
                -ErrorAction SilentlyContinue |
            Sort-Object LastWriteTime -Descending |
            Select-Object -First 1
        if ($vscodeCompiler) {
            $compilerDirectory = Split-Path -Parent $vscodeCompiler.FullName
        }
    }

    if (-not $compilerDirectory) {
        throw "A JDK was not found. Install a JDK and set JAVA_HOME or add javac.exe to PATH."
    }

    $javac = Join-Path $compilerDirectory "javac.exe"
    $java = Join-Path $compilerDirectory "java.exe"
    if (-not (Test-Path $java)) {
        throw "java.exe was not found beside javac.exe at $compilerDirectory."
    }

    $sources = @(Get-ChildItem -Path (Join-Path $root "src") `
            -Filter "*.java" -Recurse |
        ForEach-Object { $_.FullName })
    if ($sources.Count -eq 0) {
        throw "No Java source files were found under src."
    }

    if (-not (Test-Path $outputDirectory)) {
        New-Item -ItemType Directory -Path $outputDirectory | Out-Null
    }

    Write-Host "Compiling Rent a Car..."
    & $javac "-encoding" "UTF-8" "-d" $outputDirectory $sources
    if ($LASTEXITCODE -ne 0) {
        $exitCode = $LASTEXITCODE
        throw "Compilation failed with exit code $exitCode."
    }

    if ($BuildOnly) {
        Write-Host "Build successful. Compiled classes are in out\."
    } else {
        if ([string]::IsNullOrWhiteSpace($env:RENTWHEELS_ADMIN_PASSWORD)) {
            $securePassword = Read-Host `
                "Choose an administrator password for this run" -AsSecureString
            if ($securePassword.Length -eq 0) {
                throw "An administrator password is required to launch Rent a Car."
            }

            $passwordPointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR(
                $securePassword)
            try {
                $env:RENTWHEELS_ADMIN_PASSWORD =
                    [Runtime.InteropServices.Marshal]::PtrToStringBSTR($passwordPointer)
                $passwordWasPrompted = $true
            } finally {
                [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($passwordPointer)
                $securePassword.Dispose()
            }
        }

        Write-Host "Starting Rent a Car..."
        & $java "-cp" $outputDirectory "Main"
        $exitCode = $LASTEXITCODE
    }
} catch {
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
    if ($exitCode -eq 0) {
        $exitCode = 1
    }
} finally {
    if ($passwordWasPrompted) {
        Remove-Item Env:RENTWHEELS_ADMIN_PASSWORD -ErrorAction SilentlyContinue
    }
}

exit $exitCode
