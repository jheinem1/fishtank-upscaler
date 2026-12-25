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

package io.homo.superresolution.testsupport;

import io.homo.superresolution.api.platform.EnvironmentType;
import io.homo.superresolution.api.platform.Platform;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Stands in for the loader so that the configuration can be tested without a game. */
public final class TestPlatform extends Platform {
    private static final Path GAME_FOLDER = createGameFolder();

    private static Path createGameFolder() {
        try {
            return Files.createTempDirectory("fishtank-upscaler-test");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public boolean isModLoaded(String modId) {
        return false;
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return false;
    }

    @Override
    public String getModVersionString(String modId) {
        return "test";
    }

    @Override
    public EnvironmentType getEnv() {
        return EnvironmentType.CLIENT;
    }

    @Override
    public Path getGameFolder() {
        return GAME_FOLDER;
    }

    @Override
    public void init() {
    }

    @Override
    public String getMinecraftVersion() {
        return "1.21.1";
    }

    @Override
    public boolean isForge() {
        return false;
    }

    @Override
    public boolean isNeoForge() {
        return true;
    }

    @Override
    public boolean isForgeLike() {
        return true;
    }

    @Override
    public boolean isFabric() {
        return false;
    }
}
