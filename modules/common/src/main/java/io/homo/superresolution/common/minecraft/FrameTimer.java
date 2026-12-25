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

/** Time spent in the last complete game tick loop iteration. The upscaler needs it for temporal accumulation. */
public final class FrameTimer {
    private static final float FALLBACK_MS = 1000.0f / 60.0f;
    private static long start;
    private static long lastNanos;

    private FrameTimer() {
    }

    public static void begin() {
        start = System.nanoTime();
    }

    public static void end() {
        lastNanos = System.nanoTime() - start;
    }

    /** Milliseconds, as FSR expects. A 60 Hz frame until the first one has finished. */
    public static float lastFrameMs() {
        return lastNanos > 0L ? lastNanos / 1_000_000f : FALLBACK_MS;
    }
}
