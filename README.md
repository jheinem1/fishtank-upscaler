# Fishtank Upscaler

FSR 3.1 upscaling and anti-aliasing for Iris shader packs, on Minecraft 1.21.1 with NeoForge and 64-bit Linux.

This is an unofficial, much smaller fork of [Super Resolution](https://github.com/IReallyWantToSleep/superresolution) by 187J3X1. It supports one upscaler and a short list of fixed presets, and it corrects a rounding mistake in the FSR library that Super Resolution ships. If you want other upscalers, frame generation, Windows, Fabric or another Minecraft version, use Super Resolution.

It is not affiliated with or endorsed by the Super Resolution authors, AMD, Mojang or NeoForge.

## Status

**Source preview. There is no download yet, and this reduced version has not been started in the game yet.**

| What | State |
|---|---|
| Corrected FSR library with the original Super Resolution 0.9.3-alpha.2 mod | Run in the game on one AMD RDNA 4 card with Mesa's RADV driver |
| This reduced mod | Compiles against Minecraft 1.21.1, NeoForge and Iris. Unit tests pass. All its mixins apply to the real game and Iris classes in an offline check. It loads the original core library and the corrected FSR library and finds FSR 3.1.4 in them |
| This reduced mod in a running game | Not tested yet |
| A complete Gradle build and a rebuild of the reduced native libraries | Not done yet |

## Presets

| Preset | Render scale | State |
|---|---|---|
| Off | – | Available |
| Native AA | 1x (anti-aliasing only) | Available |
| Quality | 1.5x | Available, with known trails behind moving objects |
| Balanced | 1.7x | Not offered until tested |
| Performance | 2x | Not offered until tested |
| Ultra Performance | 3x | Not offered until tested |

There are no custom ratios. [docs/PRESETS.md](docs/PRESETS.md) says what was tested, what is wrong with each preset, and how a preset becomes available.

## Requirements

- Minecraft 1.21.1 with NeoForge 21.1
- 64-bit x86 Linux
- A graphics driver with OpenGL 4.6, `GL_EXT_memory_object`, `GL_EXT_semaphore`, and Vulkan 1.2 or newer
- Iris 1.8 for NeoForge, and a shader pack that supports Super Resolution

Without a supporting shader pack the mod does nothing. Vanilla rendering is not upscaled. Shader pack authors can use Super Resolution's [shader pack interface](https://sr.187j3x1-114514.org/docs/Shaderpack-Interface-documentation/), which this fork keeps.

## Use

Open **Mods → Fishtank Upscaler → Config** and choose Off or a preset. The shader pack reloads after a change.

The mod keeps Super Resolution's mod id (`super_resolution`) and its settings file, so shader packs and other mods still find it. Do not install both. If an old settings file asks for something this fork does not have, that one setting changes to Quality or FSR 3.1 and the rest stays.

NeoForge's early loading window is turned off on first start because it creates an OpenGL context that is too old. The game then asks to be started again.

## Known limits

- Fast objects can leave trails, more so at Quality. How much depends on the motion data the shader pack provides.
- FSR softens the picture. Sharpening is set by the settings file or a companion mod, not on the settings screen.
- HDR output, Distant Horizons, NVIDIA and Intel cards, and other shader packs' upscaling support are untested here.
- No speed figures are published, because none were measured at normal screen sizes.

## Documentation

- [Presets and test status](docs/PRESETS.md)
- [Building](docs/BUILDING.md)
- [What is in this repository and what is not](docs/SCOPE.md)
- [The FSR library fix](docs/FSR-FIX.md)
- [Notices and changes from Super Resolution](NOTICE.md)

## Licence

The mod is [GPL-3.0-or-later](LICENSE). The native code in `modules/native` is [LGPL-3.0](modules/native/LICENSE_NATIVE). The AMD FidelityFX SDK is used under [its own MIT licence](modules/native/cpp/LICENSE-FFXSDK.txt). Report problems with this fork [here](https://github.com/jheinem1/fishtank-upscaler/issues), not to Super Resolution.
