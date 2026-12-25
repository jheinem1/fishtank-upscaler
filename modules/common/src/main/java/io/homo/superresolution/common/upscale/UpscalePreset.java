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

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * The only upscale ratios this fork accepts. They are the ratios AMD defines for FSR 3.1.
 *
 * <p>A preset is offered only once it has been checked in the game <em>and</em> its image has been measured
 * (see docs/PRESETS.md, which also lists the known defects). The others stay listed here so that verifying one is a one-word change, but the
 * configuration refuses them.
 */
public enum UpscalePreset {
    NATIVE_AA("native_aa", 1.0f, Status.TESTED),
    QUALITY("quality", 1.5f, Status.TESTED),
    BALANCED("balanced", 1.7f, Status.PENDING),
    PERFORMANCE("performance", 2.0f, Status.PENDING),
    ULTRA_PERFORMANCE("ultra_performance", 3.0f, Status.PENDING);

    public enum Status {TESTED, PENDING}

    /** Lets a developer run a pending preset in order to verify it. Never set this for normal play. */
    public static final String QUALIFICATION_PROPERTY = "fishtank.upscaler.allowPendingPresets";
    public static final UpscalePreset DEFAULT = QUALITY;

    private final String id;
    private final float ratio;
    private final Status status;

    UpscalePreset(String id, float ratio, Status status) {
        this.id = id;
        this.ratio = ratio;
        this.status = status;
    }

    public String id() {
        return id;
    }

    /** Output size divided by render size, on each axis. */
    public float ratio() {
        return ratio;
    }

    public Status status() {
        return status;
    }

    public boolean selectable() {
        return status == Status.TESTED || Boolean.getBoolean(QUALIFICATION_PROPERTY);
    }

    public String translationKey() {
        return "superresolution.preset." + id;
    }

    /** The preset with exactly this ratio. A nearby ratio is not rounded to a preset. */
    public static Optional<UpscalePreset> fromRatio(float ratio) {
        return Arrays.stream(values()).filter(preset -> Float.compare(preset.ratio, ratio) == 0).findFirst();
    }

    public static boolean isSelectableRatio(float ratio) {
        return fromRatio(ratio).filter(UpscalePreset::selectable).isPresent();
    }

    public static List<UpscalePreset> selectablePresets() {
        return Arrays.stream(values()).filter(UpscalePreset::selectable).toList();
    }
}
