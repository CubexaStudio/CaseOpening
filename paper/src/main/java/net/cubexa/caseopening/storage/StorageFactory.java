/*
 * Ultimate CaseOpening, a Minecraft plugin by Cubexa Studio
 * Copyright (C) 2025 Cubexa Studio <https://github.com/CubexaStudio>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package net.cubexa.caseopening.storage;

import net.cubexa.caseopening.storage.types.H2Storage;
import net.cubexa.caseopening.storage.types.MySqlStorage;
import net.cubexa.caseopening.storage.types.PostgreSqlStorage;
import net.cubexa.caseopening.storage.types.SQLiteStorage;

/**
 * Factory class for creating instances of {@link Storage} based on the specified type.
 * <p>
 * Currently, support for SQLite, H2, MySQL and PostgreSQL is implemented. Support for
 * more database types can be added in the future.
 */
public class StorageFactory {

    /**
     * Creates a {@link Storage} instance for the given database type.
     *
     * @param type The type of storage to create.
     * @return An instance of {@link Storage} corresponding to the specified type.
     * @throws IllegalArgumentException If the provided type is not supported.
     */
    public static Storage build(String type) {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("(StorageFactory) Storage type cannot be null or empty");
        }

        switch (type.toLowerCase()) {
            case "postgresql" -> {
                return new PostgreSqlStorage();
            }
            case "mysql" -> {
                return new MySqlStorage();
            }
            case "sqlite" -> {
                return new SQLiteStorage();
            }
            case "h2" -> {
                return new H2Storage();
            }

            default -> throw new IllegalArgumentException("(StorageFactory) There is no storage method with the type: " + type);
        }
    }
}