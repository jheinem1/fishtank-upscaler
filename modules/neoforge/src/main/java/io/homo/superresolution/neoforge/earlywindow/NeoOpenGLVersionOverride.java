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

package io.homo.superresolution.neoforge.earlywindow;

import io.homo.superresolution.core.utils.MessageBox;
import net.neoforged.fml.loading.FMLConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NeoOpenGLVersionOverride {
    public static final Logger LOGGER = LoggerFactory.getLogger("SuperResolution");

    public static void override() {
        if (FMLConfig.getBoolConfigValue(FMLConfig.ConfigValue.EARLY_WINDOW_CONTROL)) {
            String info = """
                    Fishtank Upscaler needs a newer OpenGL context than NeoForge's early loading window creates.
                    The early window has been turned off (earlyWindowControl = false in config/fml.toml).
                    Please start the game again. Setting it back to true brings this message back.""";

            FMLConfig.updateConfig(FMLConfig.ConfigValue.EARLY_WINDOW_CONTROL, false);
            LOGGER.info(info);
            MessageBox.createInfo(info, "Fishtank Upscaler");
            System.exit(1);
        }
    }
}
