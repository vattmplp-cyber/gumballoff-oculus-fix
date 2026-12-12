# GumballOff Oculus Fix

A minimal Forge client-side compatibility mod for **Minecraft 1.16.5**, **Forge 36.2.42**, and **Oculus 1.4.8**.

## What it fixes

GumballOff replaces `GameRenderer.itemInHandRenderer` with its own first-person renderer hook, but leaves Minecraft's separate `itemInHandRenderer` reference pointing at the original renderer. Oculus 1.4.8 obtains the renderer through `Minecraft.getInstance().getItemInHandRenderer()`, so it can keep seeing the stale instance.

This mod listens for the client tick's `END` phase. Whenever the two references differ, it updates Minecraft's private field to the renderer currently held by `GameRenderer`. The reflective write happens only when the references differ.

No GumballOff or Oculus classes are linked at compile time. No Mixin, coremod, JVM flags, or modification of either original JAR is used.

## Mapping verification (1.16.5)

| Class / member | 1.16.5 SRG name | Visibility |
|---|---|---|
| `GameRenderer.itemInHandRenderer` | `field_78516_c` | public final |
| `Minecraft.itemInHandRenderer` | `field_175620_Y` | private final |
| `Minecraft.getItemInHandRenderer()` | `func_175597_ag` | public getter |

The `GameRenderer` field is **not private** in the 1.16.5 mappings; it is public final. The Minecraft field is private final, so Java source cannot assign to it directly. Forge's `ObfuscationReflectionHelper` accepts SRG names and resolves them for the active mapping environment.

## Build

Requires JDK 8. The main project uses Gradle 6.8.3, ForgeGradle 4.1, and Mojang Official mappings:

```bash
gradle --no-daemon clean build
```

**Fresh Gradle cache note:** ForgeGradle 4 on Minecraft 1.16.5 has a known mapping-generation issue where it can fail creating an intermediate `.tsrg` file. The CI workflow works around this by first running the tiny `forge-1.16.5-priming` project with ForgeGradle 3 on Gradle 5.6.4; both runs share the same Gradle cache. For a first local build, run this once before the command above:

```bash
cd forge-1.16.5-priming
gradle --no-daemon dependencies --configuration compileClasspath
cd ..
gradle --no-daemon clean build
```

The reobfuscated mod JAR is produced at `build/libs/gumballoff-oculus-fix-1.0.0.jar`.

GitHub Actions performs the mapping-cache priming, builds the mod, then uploads the JAR as the `gumballoff-oculus-fix` workflow artifact.

## Resource-pack metadata

The JAR includes a root-level `pack.mcmeta` with `pack_format: 6`, as required by Minecraft 1.16.5. The CI workflow inspects the final JAR to verify this file, its JSON format, and the Forge/Minecraft dependency ranges in `META-INF/mods.toml`.

## Install

Place the built JAR in the client's `mods` directory alongside Forge 36.2.42, GumballOff, and Oculus 1.4.8.
