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

package io.homo.superresolution.common.upscale;

import io.homo.superresolution.api.registry.AlgorithmDescription;
import io.homo.superresolution.api.registry.AlgorithmRegistry;
import io.homo.superresolution.common.upscale.algo.ffxfsr.FfxFSR;
import io.homo.superresolution.common.upscale.algo.none.None;
import io.homo.superresolution.api.utils.Requirement;
import io.homo.superresolution.api.platform.OperatingSystem;
import io.homo.superresolution.api.platform.OperatingSystemType;
import io.homo.superresolution.api.platform.SystemArchitecture;

import static io.homo.superresolution.srapi.SRRenderApiType.OPENGL;
import static io.homo.superresolution.srapi.SRRenderApiType.VULKAN;

public class AlgorithmDescriptions {
    public static final AlgorithmDescription<None> NONE = AlgorithmDescription.builder(None.class)
            .briefName("None")
            .codeName("none")
            .displayName("None")
            .graphicsPath(OPENGL, OPENGL)
            .requirement(Requirement.nothing())
            .build();
    /** Minecraft's OpenGL frame goes in and out; FSR itself runs on Vulkan. Only Linux x86-64 has been verified. */
    public static final AlgorithmDescription<FfxFSR> FSR = AlgorithmDescription.builder(FfxFSR.class)
            .briefName("AMD FSR")
            .codeName("fsr")
            .displayName("AMD FidelityFX Super Resolution")
            .graphicsPath(OPENGL, VULKAN)
            .requirement(
                    Requirement.nothing()
                            .addSupportedOS(new OperatingSystem(SystemArchitecture.X86_64, OperatingSystemType.LINUX))
                            .requiredGlExtension("GL_EXT_memory_object")
                            .requiredGlExtension("GL_EXT_semaphore")
                            .glMajorVersion(4)
                            .glMinorVersion(6)
                            .requireVulkan(true)
            )
            .supportJitter(true)
            .build();

    private AlgorithmDescriptions() {
    }

    public static void registryAlgorithms() {
        AlgorithmRegistry.registry(NONE);
        AlgorithmRegistry.registry(FSR);
    }
}
