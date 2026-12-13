# Rent A Car Management System

A Java Swing desktop application for vehicle inventory, customer accounts, rentals, returns, reports, and local backups.

## Requirements

- Java Development Kit (JDK) 25 or compatible
- Windows PowerShell examples below; `javac`, `jar`, and `java` must be available

## Configure administrator login

The administrator password is intentionally not stored in source control. Set it in the environment before launching:

```powershell
$env:RENTWHEELS_ADMIN_PASSWORD = "choose-a-strong-password"
```

Administrator username: `admin`. If the environment variable is unset, administrator sign-in is disabled; customer registration and sign-in remain available.

## One-click launcher

Double-click `run.bat` from File Explorer. It compiles the current Java sources and launches the application. If `RENTWHEELS_ADMIN_PASSWORD` is not set, it securely prompts for an administrator password for that launch.

## Compile and run

Run these commands from the project root:

```powershell
$sources = Get-ChildItem .\src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d .\out $sources
java -cp .\out Main
```

To package and run an executable JAR:

```powershell
jar cfe .\Rent-A-Car.jar Main -C .\out .
java -jar .\Rent-A-Car.jar
```

## Local data

At runtime, the application reads and writes pipe-delimited files under `data\`, creates bills under `data\bills\`, and stores backups under `data\backups\`. These files are local-only and excluded from Git because they can contain personal information and plaintext customer passwords. Do not commit real customer records or credentials.

## Documentation

See [Rent_A_Car_Management_System_PRD.md](Rent_A_Car_Management_System_PRD.md) for verified features, architecture, data formats, workflows, requirements, limitations, and roadmap.
