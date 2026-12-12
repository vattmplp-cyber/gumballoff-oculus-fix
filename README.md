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

Requires JDK 8 and Gradle 6.8.3. The project targets Java 8 bytecode and uses Mojang Official mappings:

```bash
gradle --no-daemon clean build
```

The reobfuscated mod JAR is produced at `build/libs/gumballoff-oculus-fix-1.0.0.jar`.

GitHub Actions builds the project on pushes, pull requests, and manual dispatch, then uploads the JAR as the `gumballoff-oculus-fix` workflow artifact.

## Install

Place the built JAR in the client's `mods` directory alongside Forge 36.2.42, GumballOff, and Oculus 1.4.8.
