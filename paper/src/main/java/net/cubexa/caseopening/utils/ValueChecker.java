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
 * Provides utility methods to validate common value types such as integers, doubles, and booleans.
 */
public class ValueChecker {

    /**
     * Checks if a string can be parsed as a valid integer.
     *
     * @param s The string to check.
     * @param withZeroCheck If {@code true}, the integer must be greater than 0. If {@code false}, the integer can be 0 or greater.
     * @return {@code true} if the string is a valid integer according to the specified zero check; {@code false} otherwise.
     */
    public static boolean isValidInt(String s, boolean withZeroCheck) {
        try {
            int i = Integer.parseInt(s);
            return withZeroCheck ? i > 0 : i >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Checks if a string can be parsed as a valid double.
     *
     * @param s The string to check.
     * @param withZeroCheck If {@code true}, the double must be greater than 0. If {@code false}, the double can be 0 or greater.
     * @return {@code true} if the string is a valid double according to the specified zero check; {@code false} otherwise.
     */
    public static boolean isValidDouble(String s, boolean withZeroCheck) {
        try {
            double b = Double.parseDouble(s);
            return withZeroCheck ? b > 0 : b >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Checks if a string does not represent a boolean value.
     *
     * @param s The string to check.
     * @return {@code true} if the string is neither "true" nor "false" (case-insensitive); {@code false} otherwise.
     */
    public static boolean isInvalidBoolean(String s) {
        return !s.equalsIgnoreCase("true") && !s.equalsIgnoreCase("false");
    }
}