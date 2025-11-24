package com.ceren.ilyas.util;

/**
 * Centralized game configuration parameters. Change values here to tune game behavior.
 */
public final class GameConfig {
    private GameConfig() {}

    // Levels
    public static final int MIN_LEVEL = 2;
    public static final int MAX_LEVEL = 7;

    // How many correct in a row are needed to consider progression
    public static final int STREAK_NEEDED = 1;

    // Batch size support (start with 2 words per session/round if you want)
    public static final int INITIAL_WORDS_PER_ROUND = 2;

    // If you want words-per-round to grow over time, configure this threshold (unused by default)
    public static final int WORDS_INCREASE_AFTER_STREAK = 5;

    // Random seed behavior: if true, WordService will reseed less frequently
    public static final boolean RANDOMIZE_SEED = true;
}

