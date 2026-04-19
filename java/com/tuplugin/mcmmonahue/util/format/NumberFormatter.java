package com.tuplugin.mcmmonahue.util.format;

import java.text.DecimalFormat;

public final class NumberFormatter {
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0.##");

    private NumberFormatter() {
    }

    public static String format(double value) {
        return DECIMAL_FORMAT.format(value);
    }

    public static String format(int value) {
        return DECIMAL_FORMAT.format(value);
    }
}
