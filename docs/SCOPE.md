# What is in this repository

| Part | Where |
|---|---|
| Sharing images between Minecraft's OpenGL and FSR's Vulkan | `modules/common/src/main` |
| FSR 3.1 provider and the corrected build | `modules/native`, `common/upscale/algo/ffxfsr` |
| Super Resolution's shader pack interface for Iris | `modules/common/src/shadercompat`, `irisapi` |
| Presets and the settings screen | `common/upscale/UpscalePreset.java`, `modules/neoforge` |

These belong to other projects and are **not** included:

| Part | Why it matters |
|---|---|
| A shader pack with upscaling support | Needed. It provides colour, depth, motion and camera jitter. Without it nothing is upscaled |
| Motion vectors for moving entities and modded machines | A pack that only provides camera motion leaves trails behind moving objects |
| A Sodium settings page | Optional. The mod's own settings screen works without it |
| HDR output | Untested with this fork |

Modified copies of other people's shader packs are not distributed here.

## For companion mods

Classes that companion mods use were kept: `SuperResolutionConfig`, `AlgorithmDescriptions.FSR` and `NONE`, `FSRVersion.V3`, `SRWorkModeManager`, `InteropAlgorithm`, `FfxFSR` and the `srapi` package. This is not a stable API. The version number stays between `0.9.3-alpha.2` and `0.9.4`, so version ranges written for Super Resolution 0.9.3 match.

`SuperResolutionConfig.setUpscaleRatio` throws an exception for a ratio that is not offered. Ask `UpscalePreset.selectablePresets()` first.

Shader packs still find every `SR_ALGO_*` macro. `SR_USING_ALGO` is only ever `SR_ALGO_FSR` or `SR_ALGO_NONE`.
