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
package net.cubexa.caseopening.utils;

/**
 * Holds various utility value structures.
 */
public class ValueHolders {

    /**
     * Represents a pair of two values.
     *
     * @param first The 1st value of the pair.
     * @param second The 2nd value of the pair.
     * @param <A> The type of the 1st value.
     * @param <B> The type of the 2nd value.
     */
    public record Pair<A, B>(A first, B second) { }
}