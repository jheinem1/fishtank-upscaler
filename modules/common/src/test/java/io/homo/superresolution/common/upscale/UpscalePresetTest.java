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

import org.junit.After;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class UpscalePresetTest {
    @After
    public void clearProperty() {
        System.clearProperty(UpscalePreset.QUALIFICATION_PROPERTY);
    }

    @Test
    public void onlyTestedPresetsAreOffered() {
        assertEquals(List.of(UpscalePreset.NATIVE_AA, UpscalePreset.QUALITY), UpscalePreset.selectablePresets());
        assertTrue(UpscalePreset.DEFAULT.selectable());
    }

    @Test
    public void ratiosAreTheOnesAmdDefinesAndNothingElse() {
        assertEquals(List.of(1.0f, 1.5f, 1.7f, 2.0f, 3.0f),
                Arrays.stream(UpscalePreset.values()).map(UpscalePreset::ratio).toList());
    }

    @Test
    public void nearbyRatiosAreNotRounded() {
        for (float ratio : new float[]{0.5f, 0.99f, 1.01f, 1.3f, 1.49f, 1.51f, 3.01f, Float.NaN, Float.POSITIVE_INFINITY}) {
            assertFalse("ratio " + ratio, UpscalePreset.isSelectableRatio(ratio));
            assertTrue("ratio " + ratio, UpscalePreset.fromRatio(ratio).isEmpty());
        }
    }

    @Test
    public void pendingPresetsNeedTheDeveloperProperty() {
        assertFalse(UpscalePreset.isSelectableRatio(1.7f));
        assertFalse(UpscalePreset.isSelectableRatio(2.0f));
        assertFalse(UpscalePreset.isSelectableRatio(3.0f));
        System.setProperty(UpscalePreset.QUALIFICATION_PROPERTY, "true");
        assertEquals(List.of(UpscalePreset.values()), UpscalePreset.selectablePresets());
        assertFalse(UpscalePreset.isSelectableRatio(1.3f));
    }
}
