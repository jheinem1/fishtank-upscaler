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

package io.homo.superresolution.neoforge;

import io.homo.superresolution.common.SuperResolution;
import io.homo.superresolution.common.config.SuperResolutionConfig;
import io.homo.superresolution.common.upscale.AlgorithmDescriptions;
import io.homo.superresolution.common.upscale.UpscalePreset;
import io.homo.superresolution.common.upscale.algo.ffxfsr.FfxFSR;
import io.homo.superresolution.common.workmode.SRWorkModeManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Off or one of the supported presets. There is nothing else to set. */
public final class UpscalerScreen extends Screen {
    private final Screen parent;
    private Component status = CommonComponents.EMPTY;

    public UpscalerScreen(Screen parent) {
        super(Component.translatable("superresolution.screen.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        List<Optional<UpscalePreset>> choices = new ArrayList<>();
        choices.add(Optional.empty());
        UpscalePreset.selectablePresets().forEach(preset -> choices.add(Optional.of(preset)));
        addRenderableWidget(CycleButton.<Optional<UpscalePreset>>builder(UpscalerScreen::label)
                .withValues(choices)
                .withInitialValue(current())
                .create(width / 2 - 110, height / 2 - 24, 220, 20,
                        Component.translatable("superresolution.screen.preset"), (button, value) -> choose(button, value)));
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(width / 2 - 110, height / 2 + 28, 220, 20).build());
        status = describe();
    }

    private void choose(CycleButton<Optional<UpscalePreset>> button, Optional<UpscalePreset> value) {
        try {
            apply(value);
            status = describe();
        } catch (RuntimeException failure) {
            SuperResolution.LOGGER.error("Could not change the upscaling preset", failure);
            button.setValue(current());
            status = Component.translatable("superresolution.screen.status.failed");
        }
    }

    private static Component label(Optional<UpscalePreset> preset) {
        return Component.translatable(preset.map(UpscalePreset::translationKey).orElse("superresolution.preset.off"));
    }

    private static Optional<UpscalePreset> current() {
        return SuperResolutionConfig.isEnableUpscaleOriginal()
                ? UpscalePreset.fromRatio(SuperResolutionConfig.getUpscaleRatio()) : Optional.empty();
    }

    private static void apply(Optional<UpscalePreset> preset) {
        boolean wasOn = SuperResolutionConfig.isEnableUpscaleOriginal();
        boolean resized = preset.isPresent() && preset.get().ratio() != SuperResolutionConfig.getUpscaleRatio();
        if (resized) {
            SuperResolutionConfig.setUpscaleRatio(preset.get().ratio());
        }
        if (wasOn != preset.isPresent()) {
            // Reloads the shader pack by itself when upscaling is running.
            if (!SuperResolutionConfig.setEnableUpscale(preset.isPresent())) {
                throw new IllegalStateException("No shader pack with upscaling support is loaded");
            }
        } else if (resized) {
            // The pack is compiled for one render scale.
            SRWorkModeManager.reloadShaderPack();
        }
    }

    private static Component describe() {
        String key;
        if (!SuperResolutionConfig.isEnableUpscaleOriginal()) {
            key = "off";
        } else if (!AlgorithmDescriptions.FSR.equals(SuperResolutionConfig.getUpscaleAlgorithm())) {
            key = "no_fsr";
        } else if (!SRWorkModeManager.hasAvailableWorkMode()) {
            key = "no_pack";
        } else if (!(SuperResolution.currentAlgorithm instanceof FfxFSR)) {
            key = "failed";
        } else {
            key = "on";
        }
        return Component.translatable("superresolution.screen.status." + key);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 48, 0xFFFFFF);
        graphics.drawCenteredString(font, status, width / 2, height / 2 + 6, 0xA0A0A0);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
