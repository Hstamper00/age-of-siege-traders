# Age Of Traders

Standalone Fabric mod project for new custom gameplay features in the Ages Of Siege pack.

## Target

- Minecraft `1.20.1`
- Fabric Loader `0.18.4`
- Java `17`

## Build And Install To Prism

```powershell
.\build-and-install-to-prism.bat
```

That builds the jar and copies it into your Prism instance:

- `Ages Of Siege-0.1.0`

If a local Java 17 toolchain exists at:

- `C:\Users\harry\Documents\New project\tasks-mod\.tools\jdk17`

the build script will use it automatically. Otherwise, it falls back to your existing `JAVA_HOME` or system `java`.

## Project Layout

This repository is self-contained and includes:

- the Fabric mod source under `src`
- Gradle wrapper files
- Prism install scripts under `scripts`
- build helpers for local testing
