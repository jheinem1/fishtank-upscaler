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

package io.homo.superresolution.common.minecraft.handler.shadercompat;

import io.homo.superresolution.common.upscale.AlgorithmDescriptions;
import org.junit.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class AlgorithmMacrosTest {
    private static Map<String, String> macros() {
        Map<String, String> macros = new HashMap<>();
        AlgorithmMacros.register(macros::put);
        return macros;
    }

    @Test
    public void packsStillFindEveryMacroOfTheInterface() {
        for (String name : new String[]{"NONE", "FSR", "XESS", "DLSS", "DLSSRR", "FSR1", "FSR2", "SGSR1", "SGSR2", "ANIME4K"}) {
            assertNotNull(name, macros().get("SR_ALGO_" + name));
        }
    }

    @Test
    public void algorithmIdsAreDistinct() {
        Map<String, String> ids = new HashMap<>(macros());
        ids.keySet().removeIf(key -> key.contains("RENDERPRESET"));
        assertEquals(ids.size(), new HashSet<>(ids.values()).size());
    }

    @Test
    public void onlyFsrOrNoneEverRuns() {
        assertEquals(macros().get("SR_ALGO_FSR"), AlgorithmMacros.runningId(AlgorithmDescriptions.FSR));
        assertEquals(macros().get("SR_ALGO_NONE"), AlgorithmMacros.runningId(AlgorithmDescriptions.NONE));
        assertEquals(macros().get("SR_ALGO_NONE"), AlgorithmMacros.runningId(null));
    }
}
