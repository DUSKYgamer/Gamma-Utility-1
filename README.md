# Gamma Utility (Minecraft Java 1.21.11 / Fabric)

Client-side Fabric mod. The mod display name is **Gamma Utility** and its icon is included.

## Controls
- **B**: Run the hotbar sequence for the hotbar slots currently bound to **Q**, **E**, then **5**, with one right-click per slot.
- **G**: Toggle gamma to 100 and restore the gamma value that was active before enabling it.

## Timing and behavior
The combo uses 3 client ticks per step (about 0.45 seconds total at 20 TPS; lag/network conditions can make it longer). Q and E are resolved from the player's current Controls > Key Binds settings, so they must be assigned to hotbar slots. If a requested key is not assigned to a hotbar slot, the macro stops rather than selecting an unrelated slot.
This is a client-side input macro; server rules and anti-cheat policies vary. No server compatibility or ban-avoidance guarantee is made.
B only runs during normal gameplay while no GUI is open. If inventory, a chest, or another screen is open, it will not run.
Right-click uses the item in the selected hotbar slot. Fullbright appearance may depend on other client/render mods.

## Build requirements
- Minecraft Java Edition 1.21.11
- Java JDK 21
- Fabric Loader 0.18.1 or newer
- Fabric API for Minecraft 1.21.11
- Gradle 9.2.1 or newer

## Build
Open a terminal in this project folder and run:

    gradle build

The remapped mod JAR should be created in `build/libs/`. Put that JAR in the Minecraft `mods` folder together with Fabric API.
