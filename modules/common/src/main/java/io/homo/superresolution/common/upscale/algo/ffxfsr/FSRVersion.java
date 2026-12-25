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

package io.homo.superresolution.common.upscale.algo.ffxfsr;

/** The FSR provider in the bundled native library. This fork supports FSR 3.1 only. */
public enum FSRVersion {
    V3(0x8000003, "3.1.4");

    final int providerId;
    public final String displayName;

    FSRVersion(int providerId, String displayName) {
        this.providerId = providerId;
        this.displayName = displayName;
    }

    /** Kept for companion mods written against Super Resolution, where a version could stand for another one. */
    public FSRVersion resolve() {
        return this;
    }
}
