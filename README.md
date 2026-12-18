# Eatything

Eat anything. Blocks, mobs, whatever is in front of you. You keep one ability from the last thing you ate.

Hold **Shift** and **left-click** on something to eat it. Steve does the whole
tongue thing, burps green particles, and you're stuck with whatever that was
until you eat something else.

## Abilities

Every item maps to something. Chicken gives you the glide (hold jump off a
cliff and you float down like one). Iron turns you into a tank — more health,
more damage resistance, more strength. Eat a sword and your hands grow one;
**Shift + right-click** throws it. Feather, elytra and wool all slow your fall.
Slime makes you bounce. Ender gives night vision in the dark. Blaze and
obsidian make you fireproof, diamond is basically iron but better, bedrock is
a shell with legs. Totem saves you from death once, then it's gone.

Everything else works the same way: redstone and machines make you mine fast,
lapis/prismarine/water let you breathe underwater, ice makes you slide around
at stupid speed, leaves turn you invisible, food heals you. If something
isn't in the list it still gives you *something* — stone-ish stuff gets
varying amounts of damage resistance.

Last meal only. Eating replaces what you had.

## Install

Needs Fabric Loader and Fabric API for your Minecraft version.

- 1.21.1 — Fabric Loader 0.16.10+, Fabric API 0.115.0+
- 1.21.11 — Fabric Loader 0.18.1+, Fabric API 0.140.2+
- 26.4 — Fabric Loader 0.20.1+, Fabric API 0.169.4+ (Java 25)

Drop the jar for your version in `mods/`. That's it.

## Build

Each Minecraft version has its own source tree under `versions/`.

```bash
./gradlew :1.21.1:build
./gradlew :1.21.11:build
./gradlew :26.4:build
```

Jars land in `versions/<version>/build/libs/`.

## Notes

- Eating is server-checked (range + cooldown), so it works on servers with
  the mod installed. Creative mode doesn't destroy the block.
- The meal is stored in a scoreboard objective (`eatything_meal`), so it
  survives relogs and restarts.
- `/eatything reset` isn't a thing yet. Eat a totem to burn your meal on a
  death save, or just eat something else.
