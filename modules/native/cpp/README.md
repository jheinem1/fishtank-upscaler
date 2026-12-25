# Native libraries

- `SRNativeMain`: JNI bindings, glslang, and the interface that upscaler libraries implement
- `SRNativeFSR`: FSR on Vulkan. The mod uses its FSR 3.1 provider only
- `patches`: changes applied to the FidelityFX SDK submodule before a build

See [Building](../../../docs/BUILDING.md) and [The FSR library fix](../../../docs/FSR-FIX.md). This directory is licensed under [LGPL-3.0](../LICENSE_NATIVE); the FidelityFX SDK has [its own licence](LICENSE-FFXSDK.txt).
