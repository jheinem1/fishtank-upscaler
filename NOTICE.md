# Notices

Fishtank Upscaler is a modified version of **Super Resolution**, Copyright (c) 2025-2026 187J3X1-114514 and contributors.

- Original: https://github.com/IReallyWantToSleep/superresolution
- Based on commit `41f87d0f59a40848cfbe64841958024f2d930865` (0.9.3-alpha.2). The full original history is kept in this repository.
- Modified since 25 December 2026. The Git history shows each change.

## Changes

- Limited to Minecraft 1.21.1, NeoForge and 64-bit Linux. Code for other versions and loaders was removed, and version conditionals were resolved.
- Only FSR 3.1 is left. FSR 1, 2 and 4, SGSR, DLSS, DLSS Ray Reconstruction, XeSS, NIS, Anime4K, frame generation, low-latency modes and Vulkan presentation were removed. The FSR 2 provider is still compiled into the native FSR library, which is unchanged from the tested build, but the mod cannot select it.
- Free upscale ratios were replaced by fixed presets, and the original interface by a small settings screen.
- If FSR is not available, the shader pack renders at full size and the saved choice is kept.
- One unreadable setting no longer resets the whole settings file.
- The FSR library is built with `patches/0001-fidelityfx-lanczos-lut-fabsf.patch`; see [docs/FSR-FIX.md](docs/FSR-FIX.md).
- User-facing text is in English. Some comments from the original are still in Chinese.

The mod id, package names, settings file and shader pack macros are still those of Super Resolution, for compatibility only.

## Licences

| Part | Licence | Text |
|---|---|---|
| Mod (`modules/common`, `modules/neoforge`) | GPL-3.0-or-later | [LICENSE](LICENSE) |
| Native code (`modules/native`) | LGPL-3.0 | [LICENSE_NATIVE](modules/native/LICENSE_NATIVE) |
| AMD FidelityFX SDK (submodule, patched when built) | MIT, Copyright (c) 2024 Advanced Micro Devices, Inc. | [LICENSE-FFXSDK.txt](modules/native/cpp/LICENSE-FFXSDK.txt) |
| FSR helper code, glslang, jcpp | See the texts | [licenses](modules/common/src/main/resources/licenses) |
| Vulkan, glad, Khronos and JNI headers (`modules/native/cpp/third_party`) | See the file headers | – |

A jar built from this source also contains LWJGL's Vulkan and VMA bindings under LWJGL's BSD licence.

AMD, FidelityFX and FSR are trademarks of Advanced Micro Devices, Inc. Minecraft is a trademark of Microsoft. Names are used only to say what the software works with.
