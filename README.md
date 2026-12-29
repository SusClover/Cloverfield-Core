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
- The server independently raycasts and validates the target from the server player's view. Permission binding is temporarily disabled so all players can test the ability.
- A warning period precedes the impact.
- The strike damages living entities in its radius. Self-damage is enabled by default.
- Cooldown, range, charge time, warning time, damage, radius, block damage, self-damage, and developer options are in the server config.
- Heaven's Wrath cooldown expiration times are stored in server-wide saved data, so they survive player logout, dimension changes, and server restarts. Cooldown time uses the Overworld game-time clock and therefore pauses while the server is offline.
- A right-side HUD panel shows the synchronized cooldown countdown and ready state. Charge progress is shown while aiming.
- The supplied `heavens_wrath_marker.png` texture is reused for a pulsing ground target marker.
- Developer keybind: **F8** resets the cooldown without interrupting a charge. Enable `developerCooldownReset = true` in `cloverfield_core-server.toml` first.
- Optional developer diagnostics are controlled by `developerDebugVisuals = true`.

The server config is generated as `cloverfield_core-server.toml` when the mod is loaded by a world/server.

## Project boundaries

- **The Cloverfield Universe** defines powers and gameplay data.
- **Cloverfield Core** owns the standalone Heaven's Wrath control and execution system.
- Palladium permission binding is reserved for a later update; current testing builds allow all players.
- Argon is not used by Cloverfield Core for activation, targeting, or strike execution.

## Build on Windows

Install a Java 25 JDK, open this repository in VS Code, then run:

```powershell
.\gradlew.bat build
```

The mod JAR will be generated in `build/libs/`.
