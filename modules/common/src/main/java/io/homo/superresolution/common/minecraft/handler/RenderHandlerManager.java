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

package io.homo.superresolution.common.minecraft.handler;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import io.homo.superresolution.api.SuperResolutionAPI;
import io.homo.superresolution.api.event.LevelRenderEndEvent;
import io.homo.superresolution.api.event.LevelRenderStartEvent;
import io.homo.superresolution.common.SuperResolution;
import io.homo.superresolution.common.config.SuperResolutionConfig;
import io.homo.superresolution.common.minecraft.CallType;
import io.homo.superresolution.common.minecraft.GameFrameIndex;
import io.homo.superresolution.common.minecraft.MinecraftRenderTargetWrapper;
import io.homo.superresolution.common.minecraft.MinecraftUtils;
import io.homo.superresolution.common.minecraft.MinecraftWindow;
import io.homo.superresolution.common.mixin.core.accessor.MinecraftAccessor;
import io.homo.superresolution.common.workmode.SRWorkModeManager;
import io.homo.superresolution.common.workmode.SRWorkModeProvider;
import io.homo.superresolution.core.graphics.impl.framebuffer.IBindableFrameBuffer;
import io.homo.superresolution.core.graphics.impl.texture.ITexture;
import io.homo.superresolution.core.graphics.opengl.GlDebug;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2i;

public class RenderHandlerManager {
    private static boolean isRenderingWorld;
    private static boolean shouldApplyScale;
    private static Minecraft minecraft;
    private static IMinecraftRenderHandler handler;
    private static String handlerProviderId;
    private static IBindableFrameBuffer originRenderTarget;

    private static boolean needResize;
    public static void initialize() {
        RenderSystem.assertOnRenderThread();
        minecraft = Minecraft.getInstance();
        originRenderTarget = MinecraftRenderTargetWrapper.of(MinecraftUtils.getMainRenderTarget());
        updateHandler();
    }

    public static void resize() {
        updateHandler();
        if (handler != null) {
            handler.resize();
        }
    }

    private static boolean needUpdateHandler(SRWorkModeProvider provider) {
        if (provider == null) {
            return handler != null;
        }
        return handler == null || !provider.id().equals(handlerProviderId);
    }

    public static void updateHandler() {
        SRWorkModeProvider provider = SRWorkModeManager.getCurrentProvider();
        if (!needUpdateHandler(provider)) {
            return;
        }
        if (handler != null) {
            handler.destroy();
        }
        handler = null;
        handlerProviderId = null;
        shouldApplyScale = false;
        if (provider == null) {
            return;
        }
        handler = provider.createRenderHandler();
        handlerProviderId = provider.id();
        handler.initialize();
        needResize = true;
    }

    public static void onFrameBegin() {
        if (needResize) {
            MinecraftUtils.resize();
            SuperResolution.getCurrentAlgorithm().resize(
                    RenderHandlerManager.getScreenWidth(),
                    RenderHandlerManager.getScreenHeight()
            );
            SuperResolution.cachedWidth = RenderHandlerManager.getScreenWidth();
            SuperResolution.cachedHeight = RenderHandlerManager.getScreenHeight();
            needResize = false;
        }
    }

    public static void onFrameEnd() {
    }

    public static void onRenderWorldBegin(CallType type) {
        updateHandler();
        if (handler == null) {
            return;
        }
        if (type == CallType.LEVEL_RENDERER) {
            isRenderingWorld = true;
            return;
        }

        GlDebug.pushGroup(74108435, "MinecraftLevelRender");
        shouldApplyScale = true;
        SuperResolutionAPI.EVENT_BUS.post(new LevelRenderStartEvent());
        handler.onRenderWorldBegin(type);
    }

    public static void onRenderWorldEnd(CallType type) {
        if (type == CallType.LEVEL_RENDERER) {
            isRenderingWorld = false;
        }
        if (handler == null) {
            GlDebug.popGroup();
            return;
        }
        if (type == CallType.GAME_RENDERER) {
            handler.onRenderWorldEnd(type);
            SuperResolutionAPI.EVENT_BUS.post(new LevelRenderEndEvent());
            shouldApplyScale = false;
        }
        GlDebug.popGroup();
    }

    public static void onRenderHandBegin() {
    }

    public static void onRenderHandEnd() {
    }

    public static void onProcessPostChain(PostChain postChain) {
        updateHandler();
        if (handler == null) {
            return;
        }
        handler.onProcessPostChain(postChain);
    }

    public static int getFrameCount() {
        return GameFrameIndex.current();
    }

    public static void setClientRenderTarget(RenderTarget renderTarget) {
        if (renderTarget == null) {
            throw new RuntimeException();
        }
        ((MinecraftAccessor) Minecraft.getInstance()).setRenderTarget(renderTarget);
    }

    public static float getCurrentScaleFactor() {
        return shouldApplyScale && minecraft.level != null ? getScaleFactor() : 1;
    }

    public static float getScaleFactor() {
        return SuperResolutionConfig.isEnableUpscale() ? SuperResolutionConfig.getRenderScaleFactor() : 1;
    }

    public static int getRenderHeight() {
        return (int) Math.max(getScreenHeight() * getScaleFactor(), 32);
    }

    public static int getRenderWidth() {
        return (int) Math.max(getScreenWidth() * getScaleFactor(), 32);
    }

    public static int getScreenHeight() {
        return Math.max(MinecraftWindow.getWindowHeight(), 32);
    }

    public static int getScreenWidth() {
        return Math.max(MinecraftWindow.getWindowWidth(), 32);
    }

    public static Vector2i getScreenSize() {
        return new Vector2i(
                getScreenWidth(),
                getScreenHeight()
        );
    }

    public static Vector2i getRenderSize() {
        return new Vector2i(
                getRenderWidth(),
                getRenderHeight()
        );
    }

    public static IBindableFrameBuffer getOriginRenderTarget() {
        return originRenderTarget;
    }

    public static IBindableFrameBuffer getRenderTarget() {
        if (handler == null) {
            return originRenderTarget;
        }
        return handler.getScaledRenderTarget();
    }

    @Nullable
    public static ITexture getColorTexture() {
        if (handler == null) {
            return null;
        }
        return handler.getColorTexture();
    }

    @Nullable
    public static ITexture getDepthTexture() {
        if (handler == null) {
            return null;
        }
        return handler.getDepthTexture();
    }

    public static IMinecraftRenderHandler getHandler() {
        return handler;
    }
}
