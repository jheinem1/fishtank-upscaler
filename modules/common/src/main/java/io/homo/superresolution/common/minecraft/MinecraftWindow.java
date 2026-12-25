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

package io.homo.superresolution.common.minecraft;

import io.homo.superresolution.common.mixin.core.accessor.WindowAccessor;
import net.minecraft.client.Minecraft;
import org.joml.Vector2f;
import org.lwjgl.glfw.GLFW;

public class MinecraftWindow {
    public static boolean hasWindow() {
        return Minecraft.getInstance().getWindow() != null;
    }

    public static long getWindowHandle() {
        return hasWindow() ? Minecraft.getInstance().getWindow().getWindow() : -1;
    }

    public static Vector2f getWindowSize() {
        if (hasWindow()) {
            WindowAccessor window = (WindowAccessor) (Object) Minecraft.getInstance().getWindow();
            return new Vector2f(
                    Math.max(window.super_resolution$getFramebufferWidth(), 1),
                    Math.max(window.super_resolution$getFramebufferHeight(), 1)
            );
        }
        return new Vector2f(1, 1);
    }

    public static int getWindowWidth() {
        return (int) getWindowSize().x;
    }

    public static int getWindowHeight() {
        return (int) getWindowSize().y;
    }

    public static int[] getWindowSourceSize() {
        int[] sizeX = new int[]{1};
        int[] sizeY = new int[]{1};
        if (hasWindow()) {
            GLFW.glfwGetFramebufferSize(getWindowHandle(), sizeX, sizeY);
        }
        return new int[]{
                sizeX[0],
                sizeY[0]
        };
    }

    public static int getWindowSourceWidth() {
        return (int) getWindowSize().x;
    }

    public static int getWindowSourceHeight() {
        return (int) getWindowSize().y;
    }
}
