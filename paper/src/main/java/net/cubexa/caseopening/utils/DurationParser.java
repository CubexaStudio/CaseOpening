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

import net.cubexa.caseapi.models.DurationUnit;

/**
 * Provides methods for parsing duration strings into {@link ParsedDuration} objects.
 */
public class DurationParser {

    /**
     * Parses a string into a {@link ParsedDuration}. <br>
     * Accepts numeric values followed by time units.
     * <p>
     * Special values {@code infinite}, {@code 0}, and {@code -1} are interpreted as infinite duration.
     *
     * @param input The duration string to parse.
     * @return A {@link ParsedDuration} object representing the parsed duration, or {@code null} if the input is invalid.
     */
    public static ParsedDuration parse(String input) {
        if (input == null || input.isEmpty()) {
            return null;
        }

        if (input.equalsIgnoreCase("infinite") || input.equalsIgnoreCase("0") || input.equalsIgnoreCase("-1")) {
            return new ParsedDuration(0, DurationUnit.INFINITE);
        }

        input = input.toLowerCase();

        String numberPart = input.replaceAll("[^0-9]", "");
        String unitPart = input.replaceAll("[0-9]", "");

        if (numberPart.isEmpty() || unitPart.isEmpty()) {
            return null;
        }

        long amount;
        try {
            amount = Long.parseLong(numberPart);
        } catch (NumberFormatException e) {
            return null;
        }

        DurationUnit unit = switch (unitPart) {
            case "s", "second", "seconds"   -> DurationUnit.SECONDS;
            case "min", "minute", "minutes" -> DurationUnit.MINUTES;
            case "h", "hour", "hours"       -> DurationUnit.HOURS;
            case "d", "day", "days"         -> DurationUnit.DAYS;
            case "w", "week", "weeks"       -> DurationUnit.WEEKS;
            case "mon", "month", "months"   -> DurationUnit.MONTHS;
            case "y", "year", "years"       -> DurationUnit.YEARS;
            default -> null;
        };

        if (unit == null) {
            return null;
        }

        return new ParsedDuration(amount, unit);
    }

    /**
     * Represents a parsed duration consisting of an amount and a {@link DurationUnit}.
     *
     * @param amount The numeric amount of the duration.
     * @param unit The {@link DurationUnit} of the duration.
     */
    public record ParsedDuration(long amount, DurationUnit unit) { }
}