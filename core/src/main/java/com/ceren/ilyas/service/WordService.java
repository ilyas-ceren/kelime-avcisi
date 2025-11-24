package com.ceren.ilyas.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.Logger;
import com.ceren.ilyas.model.WordData;
import com.ceren.ilyas.util.GameConfig;

public class WordService {
    private static final String WORDS_FILE = "words.json";
    private final List<WordData> words;
    private final Random random;
    private final Json json;

    // Precomputed mapping from level (word length) to list of WordData
    private final Map<Integer, List<WordData>> levelMap = new HashMap<>();
    // Track used indices per level to avoid repeats until exhausted
    private final Map<Integer, Set<Integer>> usedIndicesPerLevel = new HashMap<>();

    // Logger for this class
    private static final Logger logger = new Logger(WordService.class.getSimpleName(), Logger.DEBUG);

    public WordService() {
        this.json = new Json();
        this.random = GameConfig.RANDOMIZE_SEED ? new Random(System.nanoTime()) : new Random();
        this.words = loadWords();
        initLevelMap();
    }

    private List<WordData> loadWords() {
        List<WordData> wordList = new ArrayList<>();
        try {
            FileHandle fileHandle = Gdx.files.internal(WORDS_FILE);
            if (fileHandle.exists()) {
                WordData[] wordArray = json.fromJson(WordData[].class, fileHandle);
                if (wordArray != null) {
                    for (WordData word : wordArray) {
                        if (word != null && word.getWord() != null && !word.getWord().isEmpty()) {
                            wordList.add(word);
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Error loading words file", e);
        }
        return wordList;
    }

    private void initLevelMap() {
        levelMap.clear();
        usedIndicesPerLevel.clear();
        for (int i = 0; i <= 30; i++) { // preallocate some levels up to length 30
            levelMap.put(i, new ArrayList<>());
            usedIndicesPerLevel.put(i, new HashSet<>());
        }

        for (WordData wd : words) {
            if (wd == null || wd.getWord() == null) continue;
            int len = wd.getWord().length();
            levelMap.computeIfAbsent(len, k -> new ArrayList<>()).add(wd);
        }

        logger.debug("Initialized level map with " + levelMap.size() + " levels");
    }


    /**
     * Returns a random word of the given level (word length). Ensures words for that level are not
     * repeated until all candidates for that level have been used.
     */
    public synchronized WordData getRandomWordByLevel(int level) {
        List<WordData> candidates = levelMap.get(level);
        if (candidates == null || candidates.isEmpty()) {
            logger.debug("No words found for level " + level);
            return null;
        }

        Set<Integer> used = usedIndicesPerLevel.computeIfAbsent(level, k -> new HashSet<>());

        // If all used, reset the used set (start reusing)
        if (used.size() >= candidates.size()) {
            used.clear();
            logger.debug("All words used for level " + level + "; resetting used set");
        }

        int idx;
        int attempts = 0;
        do {
            idx = random.nextInt(candidates.size());
            attempts++;
            if (attempts > candidates.size() * 2) break; // fallback
        } while (used.contains(idx));

        used.add(idx);
        WordData selected = candidates.get(idx);
        logger.debug("Selected word for level " + level + ": " + selected.getWord() + " (index " + idx + ")");
        return selected;
    }

    public boolean hasWords() {
        return !words.isEmpty();
    }
}
