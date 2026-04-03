# Ages Of Siege Traders

Trader gameplay mod for the Ages Of Siege pack. This repository is separate from the control mod and the pack repo, but it is designed to run alongside them.

## Target

- Minecraft `1.20.1`
- Fabric Loader `0.18.4`
- Java `17`
- Requires the `ages_of_siege` control mod at runtime

## Build And Install To Prism

```powershell
.\build-and-install-to-prism.bat
```

That builds the jar and copies it into your Prism instance:

- `Ages Of Siege-0.1.0`

If a local Java 17 toolchain exists at:

- `C:\Users\harry\Documents\New project\tasks-mod\.tools\jdk17`

the build script will use it automatically. Otherwise, it falls back to your existing `JAVA_HOME` or system `java`.

## Collaboration Setup

- `ages-of-siege-traders`: trader gameplay, quests, treasury, camp, caravan
- `ages-of-siege-control-mod`: shared age logic and shared cross-mod treasury state
- `ages-of-siege-pack`: packwiz/modpack distribution only

For local pack testing, build both custom mods and drop both jars into the same Prism instance.

## Project Layout

This repository is self-contained and includes:

- the Fabric mod source under `src`
- Gradle wrapper files
- Prism install scripts under `scripts`
- build helpers for local testing
