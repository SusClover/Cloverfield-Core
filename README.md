# Cloverfield Core

A NeoForge companion mod for **The Cloverfield Universe**.

## Target environment

- Minecraft 26.1.2
- NeoForge 26.1.2.130
- Java 25
- Mod ID: `cloverfield_core`
- Package: `com.cloverfield.core`

## Heaven's Wrath

Cloverfield Core owns the Heaven's Wrath input, server validation, charge, warning, and impact flow. It does not invoke Argon's lightning-strike ability implementation.

- Hold the configurable key (default: **G**) to aim and charge.
- The target marker follows the block under the crosshair.
- Movement is slowed while charging. Damage does not cancel the charge.
- Release the key to request the strike.
- The server independently checks the Palladium power/ability permission and raycasts the target from the server player's view.
- A warning period precedes the impact.
- The strike damages living entities in its radius. Self-damage is enabled by default.
- Cooldown, range, charge time, warning time, damage, radius, block damage, self-damage, and required Palladium identifiers are in the server config.

The server config is generated as `cloverfield_core-server.toml` when the mod is loaded by a world/server.

## Project boundaries

- **The Cloverfield Universe** defines powers and gameplay data.
- **Cloverfield Core** owns the standalone Heaven's Wrath control and execution system.
- Palladium remains the permission source.
- Argon is not used by Cloverfield Core for activation, targeting, or strike execution.

## Build on Windows

Install a Java 25 JDK, open this repository in VS Code, then run:

```powershell
.\gradlew.bat build
```

The mod JAR will be generated in `build/libs/`.
