/*
 * Super Resolution
 * Copyright (c) 2026. 187J3X1-114514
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

package io.homo.superresolution.common.minecraft;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public class MinecraftUtils {
    public static void resize(){
        Minecraft.getInstance().resizeDisplay();
    }

    public static void setScreen(Screen screen){
        Minecraft.getInstance().setScreen(screen);
    }

    public static Screen getScreen(){
        return Minecraft.getInstance().screen;
    }

    public static Camera getCamera(){
        return Minecraft.getInstance().gameRenderer.getMainCamera();
    }

    public static Object getFrameBufferCache(){
        return Minecraft.getInstance().getMainRenderTarget();
    }

    public static RenderTarget getMainRenderTarget(){
        return Minecraft.getInstance().getMainRenderTarget();
    }

    public static float getCameraFar(){
        return Minecraft.getInstance().gameRenderer.getDepthFar();
    }

    public static float getCameraNear(){
        return 0.05F;
    }

    public static boolean isInWorld() {
        return Minecraft.getInstance().level != null;
    }

    private static int _getFramerateLimit() {
        return Minecraft.getInstance().level == null && (Minecraft.getInstance().screen != null || Minecraft.getInstance().getOverlay() != null) ? 60 : Minecraft.getInstance().getWindow().getFramerateLimit();
    }

    public static int getFramerateLimit() {
        int framerateLimit = _getFramerateLimit();
        if (framerateLimit >= 260) {
            framerateLimit = 0;
        }
        return framerateLimit;
    }
}
