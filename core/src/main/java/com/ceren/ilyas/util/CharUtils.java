package com.ceren.ilyas.util;

import java.util.Locale;

/**
 * Character utilities for locale-aware normalization.
 */
public final class CharUtils {
    public static final Locale TURKISH = Locale.forLanguageTag("tr-TR");

    private CharUtils() {
        // utility
    }

    /**
     * Returns the uppercase form of the given character using the Turkish locale.
     */
    public static char toUpperTurkish(char c) {
        return String.valueOf(c).toUpperCase(TURKISH).charAt(0);
    }
}

