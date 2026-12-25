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

package io.homo.superresolution.common.config;

import com.mojang.blaze3d.systems.RenderSystem;
import io.homo.superresolution.api.AbstractAlgorithm;
import io.homo.superresolution.api.config.ModConfigSpec;
import io.homo.superresolution.api.config.ModConfigSpecBuilder;
import io.homo.superresolution.api.config.values.single.BooleanValue;
import io.homo.superresolution.api.config.values.single.EnumValue;
import io.homo.superresolution.api.config.values.single.FloatValue;
import io.homo.superresolution.api.config.values.single.StringValue;
import io.homo.superresolution.api.platform.OperatingSystem;
import io.homo.superresolution.api.platform.OperatingSystemType;
import io.homo.superresolution.api.platform.Platform;
import io.homo.superresolution.api.registry.AlgorithmDescription;
import io.homo.superresolution.api.registry.AlgorithmRegistry;
import io.homo.superresolution.common.SuperResolution;
import io.homo.superresolution.common.config.enums.InternalTextureFormat;
import io.homo.superresolution.common.config.special.SpecialConfigs;
import io.homo.superresolution.common.minecraft.handler.RenderHandlerManager;
import io.homo.superresolution.common.upscale.AlgorithmDescriptions;
import io.homo.superresolution.common.upscale.UpscalePreset;
import io.homo.superresolution.common.workmode.SRWorkModeManager;
import io.homo.superresolution.common.workmode.SRWorkModeState;
import io.homo.superresolution.core.SuperResolutionConstants;
import io.homo.superresolution.core.graphics.GpuVendor;
import io.homo.superresolution.core.graphics.GraphicsCapabilities;
import io.homo.superresolution.core.graphics.impl.texture.TextureFormat;
import io.homo.superresolution.core.graphics.opengl.GlDebug;
import io.homo.superresolution.core.graphics.vulkan.VulkanDebug;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL;

import java.nio.file.Path;
import java.util.function.Supplier;

public class SuperResolutionConfig {
    public static final ModConfigSpec SPEC;
    public static final SpecialConfigs SPECIAL;
    public static final BooleanValue ENABLE_UPSCALE;
    public static final FloatValue UPSCALE_RATIO;
    public static final StringValue UPSCALE_ALGO;
    public static final FloatValue SHARPNESS;
    public static final BooleanValue DEBUG_DUMP_SHADER;
    public static final BooleanValue SKIP_INIT_VULKAN;
    public static final BooleanValue ENABLE_COMPAT_SHADER_COMPILER;
    public static final BooleanValue ENABLE_DEBUG;
    public static final EnumValue<InternalTextureFormat> INTERNAL_TEXTURE_FORMAT;
    public static final BooleanValue FLIP_VK_GL_INTEROP_RESOURCES_Y;

    public static final OperatingSystemType CURRENT_OS_TYPE = new OperatingSystem().type;
    public static final Runnable resolutionChangeCallback;

    static {
        ModConfigSpecBuilder builder = new ModConfigSpecBuilder();

        Supplier<String> defaultAlgoSupplier = () -> getDefaultAlgorithm().codeName;

        ENABLE_UPSCALE = builder.defineBoolean(
                "enable_upscale",
                () -> true,
                "Enable super-resolution upscaling"
        );
        UPSCALE_RATIO = builder.defineFloat(
                "upscale_ratio",
                UpscalePreset.DEFAULT::ratio,
                "Upscale ratio. Only the ratios of the supported presets are accepted: 1.0 (Native AA) or 1.5 (Quality)",
                UpscalePreset::isSelectableRatio
        );
        UPSCALE_ALGO = builder.defineString(
                "upscale_algo",
                defaultAlgoSupplier,
                "Algorithm used for upscaling",
                value -> {
                    if (value == null) {
                        return false;
                    }
                    AlgorithmDescription<?> algo = AlgorithmRegistry.getDescriptionByID(value);
                    return algo != null;
                }
        );
        SHARPNESS = builder.defineFloat(
                "sharpness",
                () -> 0.55f,
                "Sharpness adjustment factor",
                value -> value >= 0.0f && value <= 1.0f
        );

        FLIP_VK_GL_INTEROP_RESOURCES_Y = builder.defineBoolean(
                "flip_vk_gl_interop_resources_y",
                () -> false,
                "Flip Vulkan-OpenGL interop upscaling resources on the Y axis"
        );

        DEBUG_DUMP_SHADER = builder.defineBoolean(
                "debug/debug_dump_shader",
                () -> false,
                "Dump shaders for debugging purposes"
        );

        SKIP_INIT_VULKAN = builder.defineBoolean(
                "debug/skip_init_vulkan",
                () -> false,
                "Skip Vulkan initialization. FSR 3.1 needs Vulkan, so this turns upscaling off. Requires a game restart."
        );

        ENABLE_DEBUG = builder.defineBoolean(
                "debug/enable_debug",
                () -> false,
                "Enable debug mode"
        );

        ENABLE_COMPAT_SHADER_COMPILER = builder.defineBoolean(
                "compat_shader_compiler",
                () -> {
                    try {
                        if (GL.getCapabilities() == null) {
                            return false;
                        }
                    } catch (Exception e) {
                        return false;
                    }
                    return RenderSystem.isOnRenderThread() ? (
                            GraphicsCapabilities.detectGpuVendor() == GpuVendor.Intel ||
                            !GraphicsCapabilities.hasGLExtension("GL_ARB_gl_spirv") ||
                            (GraphicsCapabilities.getGLVersion()[0] >= 4 && GraphicsCapabilities.getGLVersion()[1] < 2)
                    ) : false;
                },
                "This option enables the use of a compatibility shader compiler for compiling shaders when set to true."
        );

        INTERNAL_TEXTURE_FORMAT = builder.defineEnum(
                "internal_texture_format",
                InternalTextureFormat.class,
                () -> InternalTextureFormat.AUTO,
                "The precision of the internal texture format affects video memory consumption: higher precision results in greater consumption, while lower precision leads to smaller consumption. Note: Excessively low precision may cause noticeable color banding in the image."
        );
        INTERNAL_TEXTURE_FORMAT.onChange(
                (oldValue, newValue) ->
                        SuperResolution.recreateAlgorithm()
        );

        SPECIAL = new SpecialConfigs(builder);
        Path configPath = SuperResolutionConstants.CONFIG_FILE;
        builder.configPath(configPath);
        SPEC = builder.build();
        resolutionChangeCallback = () -> {
            RenderHandlerManager.resize();
            Minecraft.getInstance().gameRenderer.resize(
                    RenderHandlerManager.getScreenWidth(),
                    RenderHandlerManager.getScreenHeight()
            );
            SuperResolution.getInstance().forceResize(
                    RenderHandlerManager.getScreenWidth(),
                    RenderHandlerManager.getScreenHeight()
            );

        };
    }

    public static AlgorithmDescription<?> getDefaultAlgorithm() {
        // Without a current OpenGL context the requirements cannot be checked yet.
        if (!SuperResolution.isRenderingInitialized || AlgorithmDescriptions.FSR.checkRequirements().support()) {
            return AlgorithmDescriptions.FSR;
        }
        return AlgorithmDescriptions.NONE;
    }

    public static float getRenderScaleFactor() {
        return 1 / getUpscaleRatio();
    }

    public static AlgorithmDescription<?> getUpscaleAlgorithm() {
        String algoName = UPSCALE_ALGO.get();
        AlgorithmDescription<?> algo = AlgorithmRegistry.getDescriptionByID(algoName);

        if (algo == null) {
            algo = getDefaultAlgorithm();
            UPSCALE_ALGO.set(algo.codeName);
        }

        if (!SuperResolution.isRenderingInitialized) {
            return algo;
        }

        var requirements = algo.checkRequirements();
        if (!requirements.graphicsPathSupported()
                || (!requirements.support() && !Platform.currentPlatform.isDevelopmentEnvironment())) {
            SuperResolution.LOGGER.warn("Algorithm {} is unsupported here; upscaling stays off", algo.displayName);
            return AlgorithmDescriptions.NONE;
        }

        if (SRWorkModeManager.getCurrentState().disabledAlgorithms().contains(algo.codeName)) {
            SuperResolution.LOGGER.warn("Algorithm {} is disabled by the current shader pack; upscaling stays off", algo.displayName);
            return AlgorithmDescriptions.NONE;
        }
        return algo;
    }

    public static synchronized boolean setUpscaleAlgorithm(AlgorithmDescription<?> newAlgo) {
        if (newAlgo == null) {
            newAlgo = getDefaultAlgorithm();
        }
        var requirements = newAlgo.checkRequirements();
        if (!requirements.graphicsPathSupported()
                || (!requirements.support() && !Platform.currentPlatform.isDevelopmentEnvironment())) {
            SuperResolution.LOGGER.warn("Algorithm {} is unsupported for the current graphics path", newAlgo.displayName);
            return false;
        }

        String algoName = UPSCALE_ALGO.get();
        AlgorithmDescription<?> currentAlgo = AlgorithmRegistry.getDescriptionByID(algoName);

        if (currentAlgo == newAlgo) {
            return true;
        }

        AbstractAlgorithm oldAlgorithmInstance = SuperResolution.currentAlgorithm;
        AlgorithmDescription<?> oldDescription = SuperResolution.algorithmDescription;

        try {
            UPSCALE_ALGO.set(newAlgo.codeName);
            SuperResolution.algorithmDescription = newAlgo;

            if (!SuperResolution.createAlgorithm()) {
                throw new RuntimeException("Failed to create algorithm");
            }
        } catch (Throwable failure) {
            SuperResolution.LOGGER.error(
                    "Failed to switch to algorithm {}; attempting rollback",
                    newAlgo.displayName,
                    failure);

            UPSCALE_ALGO.set(oldDescription != null ? oldDescription.codeName : AlgorithmDescriptions.NONE.codeName);
            SuperResolution.algorithmDescription = oldDescription;

            if (SuperResolution.currentAlgorithm == null && oldDescription != null) {
                boolean rollbackSucceeded = false;
                try {
                    rollbackSucceeded = SuperResolution.createAlgorithm();
                } catch (Throwable rollbackFailure) {
                    if (failure != rollbackFailure) {
                        failure.addSuppressed(rollbackFailure);
                    }
                }
                if (!rollbackSucceeded) {
                    try {
                        fallbackToNone();
                    } catch (Throwable fallbackFailure) {
                        if (failure != fallbackFailure) {
                            failure.addSuppressed(fallbackFailure);
                        }
                    }
                }
            }
            SuperResolution.rethrowAlgorithmError(failure);
            return false;
        }

        AbstractAlgorithm newAlgorithmInstance = SuperResolution.currentAlgorithm;
        if (oldAlgorithmInstance != null
                && newAlgorithmInstance != null
                && newAlgorithmInstance != oldAlgorithmInstance) {
            try {
                oldAlgorithmInstance.destroy();
            } catch (Throwable failure) {
                SuperResolution.retainAlgorithmForDestroyRetry(
                        oldAlgorithmInstance,
                        failure);
                SuperResolution.rethrowAlgorithmError(failure);
            }
        }
        return true;
    }

    private static void fallbackToNone() {
        SuperResolution.LOGGER.error("All rollback attempts failed; using the NONE algorithm");
        UPSCALE_ALGO.set(AlgorithmDescriptions.NONE.codeName);
        SuperResolution.algorithmDescription = AlgorithmDescriptions.NONE;
        SuperResolution.createAlgorithm();
    }

    public static boolean isEnableUpscaleOriginal() {
        return ENABLE_UPSCALE.get();
    }

    /** The player wants upscaling and FSR can run here. Without FSR the pack has to render at full size. */
    public static boolean isUpscalingRequested() {
        return isEnableUpscaleOriginal() && AlgorithmDescriptions.FSR.equals(getUpscaleAlgorithm());
    }

    public static boolean isEnableUpscale() {
        return isUpscalingRequested() && SRWorkModeManager.hasAvailableWorkMode();
    }

    public static boolean setEnableUpscale(boolean value) {
        if (value && !SRWorkModeManager.hasAvailableWorkMode()) {
            return false;
        }
        boolean previousValue = isEnableUpscale();
        ENABLE_UPSCALE.set(value);
        if (previousValue != isEnableUpscale()) {
            resolutionChangeCallback.run();
            if (SRWorkModeManager.isCurrentMode(SRWorkModeManager.SHADER_COMPAT)) {
                SRWorkModeManager.reloadShaderPack();
            }
        }
        return true;
    }

    public static float getSharpness() {
        return SHARPNESS.get();
    }

    public static void setSharpness(float value) {
        SHARPNESS.set(value);
    }

    public static float getUpscaleRatio() {
        return UPSCALE_RATIO.get();
    }

    /** @throws IllegalArgumentException if the ratio does not belong to a selectable preset */
    public static void setUpscaleRatio(float value) {
        boolean resolutionChanged = getUpscaleRatio() != value;
        UPSCALE_RATIO.set(value);
        if (resolutionChanged) {
            resolutionChangeCallback.run();
        }
    }

    public static boolean isDebugDumpShader() {
        return DEBUG_DUMP_SHADER.get();
    }

    public static boolean isSkipInitVulkan() {
        return SKIP_INIT_VULKAN.get();
    }

    public static void setSkipInitVulkan(boolean value) {
        SKIP_INIT_VULKAN.set(value);
    }

    public static boolean isEnableCompatShaderCompiler() {
        return ENABLE_COMPAT_SHADER_COMPILER.get() || ENABLE_COMPAT_SHADER_COMPILER.getDefault();
    }

    public static boolean isEnableDebug() {
        return ENABLE_DEBUG.get();
    }

    public static void setEnableDebug(boolean value) {
        ENABLE_DEBUG.set(value);
        GlDebug.setEnabled(value);
        VulkanDebug.setEnabled(value);
    }

    public static TextureFormat getInternalTextureFormat() {
        //user settings > shaderPack > default
        if (INTERNAL_TEXTURE_FORMAT.get() == InternalTextureFormat.AUTO) {
            SRWorkModeState state = SRWorkModeManager.getCurrentState();
            TextureFormat format = state.internalTextureFormat();
            return format == null ? TextureFormat.RGBA16F : format;
        }
        return INTERNAL_TEXTURE_FORMAT.get().format();
    }

    public static boolean isFlipVkGlInteropResourcesY() {
        return FLIP_VK_GL_INTEROP_RESOURCES_Y.get();
    }

}
