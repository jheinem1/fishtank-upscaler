# Building

Build on 64-bit Linux. Two steps are needed: the native libraries, then the mod. A jar without the native libraries cannot upscale, so the build refuses to make one.

Neither complete build has been run on this reduced source yet. The native recipe below was run successfully on the original source with the same FSR patch.

## 1. Native libraries

You need Clang, LLD, a C++20 standard library, CMake, Ninja, Python 3, Git and the Vulkan SDK. The tested library was built on Ubuntu 24.04 with Vulkan SDK 1.4.321.1. FSR's shaders are compiled from source, which takes a while and uses all cores.

```sh
git submodule update --init --depth 1 \
  modules/native/cpp/SRNativeFSR/SDK \
  modules/native/cpp/SRNativeMain/third_party/glslang
export VULKAN_SDK=/path/to/vulkan-sdk/x86_64
export PATH="$VULKAN_SDK/bin:$PATH" LD_LIBRARY_PATH="$VULKAN_SDK/lib"
SRLIB_VERSION=my-build modules/native/cpp/build_linux.sh
```

The script first runs `init.py`. That downloads prebuilt glslang archives from [Super Resolution's glslang builds](https://github.com/187J3X1-114514/glslang-prebuilt) and applies `patches/` to the SDK. The archives are not checked against a hash.

The results are in `modules/native/cpp/output/lib`:

- `libSuperResolution+linux64+release.so`
- `libSuperResolutionFSR+linux64+release.so`

`SRLIB_VERSION` is written into the libraries. Set it to a fixed value to compare two builds.

## 2. Mod

You need JDK 21. Gradle downloads Minecraft, NeoForge, Iris and Sodium the first time.

```sh
./gradlew test
./gradlew build
```

The jar is written to `build/libs`. Iris and Sodium are used only for compiling and are not included.

`./gradlew runClient` starts a development client without Iris. Upscaling needs Iris and a supporting shader pack, so test it in a normal game instance.
