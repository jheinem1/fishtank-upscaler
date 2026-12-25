# The FSR library fix

When FSR 2 or FSR 3.1 starts, the FidelityFX SDK fills a lookup table for its Lanczos filter. The SDK's `lanczos2` function calls `abs(value)` on a `float`. Built with Clang and libstdc++ on Linux, that chose the integer `abs`, which turns every value between -1 and 1 into 0. The filter weight then became 1 for that whole range, and the picture was filtered wrongly.

[0001-fidelityfx-lanczos-lut-fabsf.patch](../modules/native/cpp/patches/0001-fidelityfx-lanczos-lut-fabsf.patch) uses `fabsf` in the two places instead. It is the only change to the SDK. `init.py` applies it to the submodule before a build; the submodule itself still points to the unmodified commit.

Two native libraries were built from the same source, with and without the patch. Their compile commands and all generated shaders were identical.

The same fault is described in AMD's [issue 205](https://github.com/GPUOpen-LibrariesAndSDKs/FidelityFX-SDK/issues/205), and [pull request 212](https://github.com/GPUOpen-LibrariesAndSDKs/FidelityFX-SDK/pull/212) proposes a fix. The pull request was open when last checked, on 24 December 2026. This repository does not contain code from it.

| Input | Commit |
|---|---|
| Super Resolution | `41f87d0f59a40848cfbe64841958024f2d930865` |
| [FidelityFX SDK, upscaling only](https://github.com/187J3X1-114514/FidelityFX-SDK-UpscaleOnly) | `102d79b0ef7f8b39dfab497686b8bf7530e400c3` |
| glslang | `a8d28bd082bff18ffbe80996e922b012f915cf07` |
