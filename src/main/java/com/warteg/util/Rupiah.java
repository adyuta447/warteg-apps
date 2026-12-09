package com.warteg.util;

import java.text.NumberFormat;
import java.util.Locale;

/** Bagian: Dinda Aulia */
public final class Rupiah {

    private static final NumberFormat FORMAT = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    static {
        FORMAT.setMaximumFractionDigits(0);
    }

    private Rupiah() {
    }

    public static String format(double amount) {
        return FORMAT.format(amount);
    }
}
