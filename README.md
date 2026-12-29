# Cloverfield Core

A NeoForge companion mod for **The Cloverfield Universe**.

## Target environment

- Minecraft 26.1.2
- NeoForge 26.1.2.130
- Java 25
- Mod ID: `cloverfield_core`
- Package: `com.cloverfield.core`

## Purpose

Cloverfield Core supplies code-side features that a Palladium addon pack cannot implement with data files alone. The first planned feature is client-side world rendering for the Heaven's Wrath targeting marker.

The projects remain separate:
- **The Cloverfield Universe** defines powers and gameplay data.
- **Cloverfield Core** provides supporting code and rendering.

## Build on Windows

Install a Java 25 JDK, open this repository in VS Code, then run:

```powershell
.\gradlew.bat build
```

The mod JAR will be generated in `build/libs/`.

The build setup is based on the official NeoForge 26.1.2 ModDevGradle MDK.