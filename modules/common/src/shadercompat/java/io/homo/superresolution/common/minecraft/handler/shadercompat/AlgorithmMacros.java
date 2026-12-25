/*
 * Super Resolution
 * Copyright (c) 2025-2026. 187J3X1-114514
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package io.homo.superresolution.common.minecraft.handler.shadercompat;

import io.homo.superresolution.api.registry.AlgorithmDescription;
import io.homo.superresolution.common.upscale.AlgorithmDescriptions;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * The SR_ALGO_* macros of the shader-pack interface. Packs written for Super Resolution compare SR_USING_ALGO with
 * the macros of upscalers this fork does not contain, and a missing macro would be a GLSL error. Those keep an id of
 * their own that is never the running one.
 */
public final class AlgorithmMacros {
    private static final int FIRST_ID = 0x546F0;
    private static final List<String> ALGORITHMS = List.of(
            "NONE", "FSR", "XESS", "DLSS", "DLSSRR", "FSR1", "FSR2", "SGSR1", "SGSR2", "ANIME4K");
    private static final List<String> DLSS_PRESETS = List.of("F", "J", "K", "L", "M");
    private static final List<Integer> DLSS_PRESET_CODES = List.of(6, 10, 11, 12, 13);

    private AlgorithmMacros() {
    }

    public static void register(BiConsumer<String, String> macros) {
        for (int i = 0; i < ALGORITHMS.size(); i++) {
            macros.accept("SR_ALGO_" + ALGORITHMS.get(i), Integer.toString(FIRST_ID + i));
        }
        for (int i = 0; i < DLSS_PRESETS.size(); i++) {
            macros.accept("SR_ALGO_DLSS_RENDERPRESET_" + DLSS_PRESETS.get(i), Integer.toString(DLSS_PRESET_CODES.get(i)));
        }
        macros.accept("SR_ALGO_DLSS_RENDERPRESET", "0");
    }

    public static String runningId(AlgorithmDescription<?> algorithm) {
        return Integer.toString(FIRST_ID + (AlgorithmDescriptions.FSR.equals(algorithm) ? 1 : 0));
    }
}
