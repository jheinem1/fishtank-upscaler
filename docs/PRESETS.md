# Presets

The ratio is output size divided by render size on each axis. These are the ratios AMD defines for FSR 3.1. There is no Ultra Quality preset and no custom ratio.

| Preset | Ratio | 2560×1440 output is rendered at | Run in the game | Picture measured | Offered |
|---|---|---|---|---|---|
| Native AA | 1.0 | 2560×1440 | Yes | Yes, with misses | Yes |
| Quality | 1.5 | 1706×960 | Yes | Yes, with misses | Yes |
| Balanced | 1.7 | about 1505×847 | Size and dispatch only | No | No |
| Performance | 2.0 | 1280×720 | Size and dispatch only | No | No |
| Ultra Performance | 3.0 | about 853×480 | No | No | No |

These runs used the original Super Resolution 0.9.3-alpha.2 Java code with the corrected FSR library, one AMD RDNA 4 card, Mesa RADV, a modified test build of a shader pack, and SDR output. The picture tests ran at 960×540. The reduced code in this repository still has to repeat them.

## Known misses

The limits were set before the tests.

- **Native AA** was steadier than the shader pack's own temporal anti-aliasing in the same scene, but still missed limits for edge movement while the camera turns and for detail kept without sharpening. One trail measurement was also slightly over its limit. It renders every pixel, so it does not make the game faster.
- **Quality** passed the trail limits in front of a plain wall and failed them in front of a high-contrast checker pattern. A visible trail follows objects there. It is also softer than Native AA.

"Offered" therefore means tested with known defects, not flawless.

## How a preset becomes available

1. Start the game with `-Dfishtank.upscaler.allowPendingPresets=true`. This is for testing only. It offers every preset in the table.
2. Check that FSR runs at the expected render and output size, survives switching between Off and the other presets, and logs no error.
3. Measure still, turning and moving scenes against a reference, including objects passing in front of detailed and plain backgrounds.
4. Change its status in [UpscalePreset.java](../modules/common/src/main/java/io/homo/superresolution/common/upscale/UpscalePreset.java) from `PENDING` to `TESTED`, and update the tests, this page and the README, defects included.

A saved ratio that is not offered is replaced with Quality when the settings load.
