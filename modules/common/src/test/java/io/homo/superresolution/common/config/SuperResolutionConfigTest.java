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

import io.homo.superresolution.common.upscale.AlgorithmDescriptions;
import io.homo.superresolution.common.upscale.UpscalePreset;
import io.homo.superresolution.common.upscale.algo.ffxfsr.FSRVersion;
import io.homo.superresolution.core.SuperResolutionConstants;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/** Settings files written by Super Resolution must not bring back anything this fork does not support. */
public class SuperResolutionConfigTest {
    @BeforeClass
    public static void registerAlgorithms() {
        AlgorithmDescriptions.registryAlgorithms();
    }

    @After
    public void clearProperty() {
        System.clearProperty(UpscalePreset.QUALIFICATION_PROPERTY);
    }

    private static void loadStored(String text) throws IOException {
        SuperResolutionConfig.SPEC.getConfigData(); // Opens the file first.
        Files.writeString(SuperResolutionConstants.CONFIG_FILE, text);
        SuperResolutionConfig.SPEC.load();
    }

    @Test
    public void supportedRatiosSurvive() throws IOException {
        for (UpscalePreset preset : UpscalePreset.selectablePresets()) {
            loadStored("upscale_ratio = " + preset.ratio() + "\n");
            assertEquals(preset.ratio(), SuperResolutionConfig.getUpscaleRatio(), 0.0f);
        }
    }

    @Test
    public void unsupportedStoredRatiosBecomeQuality() throws IOException {
        for (String ratio : new String[]{"1.3", "1.7", "2.0", "3.0", "0.5", "8.0", "\"text\""}) {
            loadStored("upscale_ratio = " + ratio + "\n");
            assertEquals("stored " + ratio, 1.5f, SuperResolutionConfig.getUpscaleRatio(), 0.0f);
            assertFalse(Files.readString(SuperResolutionConstants.CONFIG_FILE).contains("upscale_ratio = " + ratio + "\n"));
        }
    }

    @Test
    public void settingAPendingRatioIsRefused() throws IOException {
        loadStored("upscale_ratio = 1.5\n");
        assertThrows(RuntimeException.class, () -> SuperResolutionConfig.setUpscaleRatio(1.7f));
        assertThrows(RuntimeException.class, () -> SuperResolutionConfig.setUpscaleRatio(1.3f));
        assertEquals(1.5f, SuperResolutionConfig.getUpscaleRatio(), 0.0f);
    }

    @Test
    public void removedUpscalersBecomeFsr() throws IOException {
        for (String algorithm : new String[]{"dlss", "xess", "fsr1", "sgsr1", "sgsr2"}) {
            loadStored("upscale_algo = \"" + algorithm + "\"\n");
            assertEquals("stored " + algorithm, "fsr", SuperResolutionConfig.UPSCALE_ALGO.get());
        }
    }

    @Test
    public void removedFsrVersionsBecomeFsr31() throws IOException {
        for (String version : new String[]{"V2", "V4", "AUTO", "other"}) {
            loadStored("[special.fsr]\nversion = \"" + version + "\"\n");
            assertEquals("stored " + version, FSRVersion.V3, SuperResolutionConfig.SPECIAL.FSR.VERSION.get());
        }
    }

    @Test
    public void oneUnreadableValueDoesNotResetTheOthers() throws IOException {
        loadStored("enable_upscale = false\nupscale_ratio = 1.0\n[special.fsr]\nversion = \"V2\"\n");
        assertFalse(SuperResolutionConfig.isEnableUpscaleOriginal());
        assertEquals(1.0f, SuperResolutionConfig.getUpscaleRatio(), 0.0f);
        loadStored("enable_upscale = false\nupscale_ratio = \"text\"\n");
        assertFalse(SuperResolutionConfig.isEnableUpscaleOriginal());
    }

    @Test
    public void offIsKept() throws IOException {
        loadStored("enable_upscale = false\n");
        assertFalse(SuperResolutionConfig.isEnableUpscaleOriginal());
        loadStored("enable_upscale = true\n");
        assertTrue(SuperResolutionConfig.isEnableUpscaleOriginal());
    }
}
