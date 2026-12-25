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

import com.mojang.blaze3d.pipeline.RenderTarget;
import io.homo.superresolution.core.graphics.impl.framebuffer.*;
import io.homo.superresolution.core.graphics.opengl.framebuffer.GlFrameBuffer;
import io.homo.superresolution.core.graphics.impl.texture.ITexture;
import io.homo.superresolution.core.graphics.impl.texture.TextureFormat;
import io.homo.superresolution.core.utils.ColorUtil;

import java.util.List;

import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL30;

import java.util.List;


public class MinecraftRenderTargetWrapper implements IBindableFrameBuffer {
    public RenderTarget renderTarget;
    private int clearColor = ColorUtil.color(255, 0, 0, 0);


    public MinecraftRenderTargetWrapper(RenderTarget renderTarget) {
        this.renderTarget = renderTarget;
    }

    public static MinecraftRenderTargetWrapper of(RenderTarget renderTarget) {
        if (renderTarget == null) return null;
        MinecraftRenderTargetWrapper wrapper = new MinecraftRenderTargetWrapper(renderTarget);
        wrapper.clearColor = ColorUtil.color(255, 0, 0, 0);
        return wrapper;
    }

    public void clearFrameBuffer() {
        this.renderTarget.clear(Minecraft.ON_OSX);

    }

    @Override
    public List<ColorAttachment> getColorAttachments() {
        return List.of(new ColorAttachment(0, getTexture(FrameBufferAttachmentType.Color)));
    }

    @Override
    public DepthStencilAttachment getDepthStencilAttachment() {
        return new DepthStencilAttachment(getTexture(FrameBufferAttachmentType.AnyDepth));
    }

    public void resizeFrameBuffer(int width, int height) {
        this.renderTarget.resize(width, height, Minecraft.ON_OSX);
    }

    @Override
    public int getWidth() {
        return renderTarget.width;
    }

    @Override
    public int getHeight() {
        return renderTarget.height;
    }

    @Override
    public void destroy() {
        renderTarget.destroyBuffers();
    }

    public void bind(FrameBufferBindPoint bindPoint, boolean setViewport) {
        if (bindPoint == FrameBufferBindPoint.Read) {
            renderTarget.bindRead();
        } else {
            renderTarget.bindWrite(setViewport);
        }

    }

    public void bind(FrameBufferBindPoint bindPoint) {
        bind(bindPoint, true);
    }

    public void unbind(FrameBufferBindPoint bindPoint) {
        org.lwjgl.opengl.GL30.glBindFramebuffer(GlFrameBuffer.resolveBindTarget(bindPoint), 0);
    }

    @Override
    public int getTextureId(FrameBufferAttachmentType attachmentType) {
        return switch (attachmentType) {
            case Color -> renderTarget.getColorTextureId();
            case AnyDepth, Depth, DepthStencil -> renderTarget.getDepthTextureId();
        };

    }

    @Override
    public ITexture getTexture(FrameBufferAttachmentType attachmentType) {
        return switch (attachmentType) {
            case Color -> FrameBufferTextureAdapter.ofColor(this);
            case AnyDepth, Depth, DepthStencil -> FrameBufferTextureAdapter.ofDepth(this);
        };
    }

    @Override
    public long handle() {
        return renderTarget.frameBufferId;
    }

    @Override
    public void setClearColorRGBA(float red, float green, float blue, float alpha) {
        renderTarget.setClearColor(red, green, blue, alpha);

    }

    @Override
    public TextureFormat getColorTextureFormat() {
        return TextureFormat.RGBA8;
    }

    @Override
    public TextureFormat getDepthTextureFormat() {
        return TextureFormat.DEPTH32F;
    }


    @Override
    public RenderTarget asMcRenderTarget() {
        return renderTarget;
    }
}
