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
package net.cubexa.caseopening.utils.messages;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/**
 * Provides utility methods for formatting gems, cases, and converting stack traces to strings.
 */
public class TextFormatUtil {

    private static DecimalFormat DF_GEMS;
    private static DecimalFormat DF_CASES;

    private static boolean GEMS_FORMAT_NUMBERS_ENABLED;
    private static String GEMS_NAME_SINGULAR;
    private static String GEMS_NAME_PLURAL;

    private static boolean CASES_FORMAT_NUMBERS_ENABLED;
    private static String CASES_UNIT_SINGULAR;
    private static String CASES_UNIT_PLURAL;

    /**
     * Initializes the formatting settings from a {@link YamlConfiguration}. <br>
     * Sets up number formatting symbols and singular/plural names for gems and cases.
     *
     * @param settingsConfig The {@link YamlConfiguration} containing the formatting settings.
     */
    public static void init(YamlConfiguration settingsConfig) {
        DecimalFormatSymbols gemsSplittingSymbol = new DecimalFormatSymbols();
        gemsSplittingSymbol.setGroupingSeparator(settingsConfig.getString("gems.format-numbers.splitting-char", ",").charAt(0));
        DF_GEMS = new DecimalFormat("#,###", gemsSplittingSymbol);

        DecimalFormatSymbols casesSplittingSymbol = new DecimalFormatSymbols();
        casesSplittingSymbol.setGroupingSeparator(settingsConfig.getString("cases.format-numbers.splitting-char", ",").charAt(0));
        DF_CASES = new DecimalFormat("#,###", casesSplittingSymbol);

        GEMS_FORMAT_NUMBERS_ENABLED = settingsConfig.getBoolean("gems.format-numbers.enabled", true);
        GEMS_NAME_SINGULAR = settingsConfig.getString("gems.name.singular", "gem");
        GEMS_NAME_PLURAL = settingsConfig.getString("gems.name.plural", "gems");

        CASES_FORMAT_NUMBERS_ENABLED = settingsConfig.getBoolean("cases.format-numbers.enabled", true);
        CASES_UNIT_SINGULAR = settingsConfig.getString("cases.unit.singular", "case");
        CASES_UNIT_PLURAL = settingsConfig.getString("cases.unit.plural", "cases");
    }

    /**
     * Returns a formatted string representing the number of gems.
     *
     * @param i The number of gems.
     * @return A formatted string of the gem amount based on the configuration.
     */
    public static String getFormattedGems(int i) {
        return GEMS_FORMAT_NUMBERS_ENABLED ? DF_GEMS.format(i) : String.valueOf(i);
    }

    /**
     * Returns the singular or plural name for gems based on the amount.
     *
     * @param i The number of gems.
     * @return {@code GEMS_NAME_SINGULAR} if {@code i == 1}; {@code GEMS_NAME_PLURAL} otherwise.
     */
    public static String getGemsUnit(int i) {
        return i == 1 ? GEMS_NAME_SINGULAR : GEMS_NAME_PLURAL;
    }

    /**
     * Returns a formatted string representing the number of cases.
     *
     * @param i The number of cases.
     * @return A formatted string of the case amount based on the configuration.
     */
    public static String getFormattedCases(int i) {
        return CASES_FORMAT_NUMBERS_ENABLED ? DF_CASES.format(i) : String.valueOf(i);
    }

    /**
     * Returns the singular or plural name for cases based on the amount.
     *
     * @param i The number of cases.
     * @return {@code CASES_UNIT_SINGULAR} if {@code i == 1}; {@code CASES_UNIT_PLURAL} otherwise.
     */
    public static String getCasesUnit(int i) {
        return i == 1 ? CASES_UNIT_SINGULAR : CASES_UNIT_PLURAL;
    }

    /**
     * Converts a {@link Throwable}'s stack trace into a string.
     *
     * @param ex The {@link Throwable} to convert.
     * @return A string representation of the stack trace.
     */
    public static String stackTraceToString(Throwable ex) {
        StringWriter stringWriter = new StringWriter();
        ex.printStackTrace(new PrintWriter(stringWriter));
        return stringWriter.toString();
    }
}