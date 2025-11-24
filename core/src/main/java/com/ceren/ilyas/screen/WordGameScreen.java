package com.ceren.ilyas.screen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Array;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.ceren.ilyas.actor.LetterTile;
import com.ceren.ilyas.actor.WordSlot;
import com.ceren.ilyas.model.GameState;
import com.ceren.ilyas.model.WordData;
import com.ceren.ilyas.service.WordService;
import com.ceren.ilyas.service.SlotManager;
import com.ceren.ilyas.util.GameConfig;

public class WordGameScreen implements Screen {
    private static final float SLOT_SIZE = 80f;
    private static final float TILE_SIZE = 80f;
    private static final float SLOT_SPACING = 10f;
    private static final float TILE_SPACING = 10f;
    private static final float TOP_MARGIN = 100f;
    private static final float BOTTOM_MARGIN = 150f;

    // Use Turkish locale for uppercasing/comparisons so characters like 'i' -> 'İ' are handled correctly
    private static final Locale TURKISH_LOCALE = Locale.forLanguageTag("tr-TR");

    // Logger for this class
    private static final Logger logger = LoggerFactory.getLogger(WordGameScreen.class);

    private final Stage stage;
    private final WordService wordService;
    private final BitmapFont font;
    private final Array<WordSlot> wordSlots;
    private final Array<LetterTile> letterTiles;
    private final SlotManager slotManager;
    private GameState gameState;
    private TextButton nextButton;
    
    private int currentLevel;
    private int correctStreak;
    private boolean hasMadeMistake;
    private static final int STREAK_NEEDED = GameConfig.STREAK_NEEDED;
    private static final int MIN_LEVEL = GameConfig.MIN_LEVEL;
    private static final int MAX_LEVEL = GameConfig.MAX_LEVEL;

    public WordGameScreen(WordService wordService) {
        this.wordService = wordService;
        this.stage = new Stage(new ScreenViewport());
        this.font = createTurkishFont();
        this.wordSlots = new Array<>();
        this.letterTiles = new Array<>();
        this.slotManager = new SlotManager();
        this.gameState = GameState.PLAYING;
        this.currentLevel = MIN_LEVEL;
        this.correctStreak = 0;
        this.hasMadeMistake = false;

        setupNextButton();
        loadNewWord();
    }

    private BitmapFont createTurkishFont() {
        final String[] assetFontCandidates = {
            "fonts/arial.ttf",
            "fonts/NotoSans-Regular.ttf",
            "fonts/DejaVuSans.ttf"
        };

        FileHandle fontFile = null;
        for (String candidate : assetFontCandidates) {
            FileHandle handle = safeInternal(candidate);
            if (handle != null && handle.exists()) {
                fontFile = handle;
                break;
            }
        }

        if (fontFile == null) {
            fontFile = locateSystemFont();
        }

        if (fontFile != null && fontFile.exists()) {
            FreeTypeFontGenerator generator = null;
            try {
                generator = new FreeTypeFontGenerator(fontFile);
                FreeTypeFontParameter parameter = new FreeTypeFontParameter();
                parameter.size = 72;
                parameter.characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
                    + "ÇĞİÖŞÜçğıöşü" + " .,!?;:()[]{}+-*/=<>\"'|&_@#%";
                parameter.minFilter = TextureFilter.Linear;
                parameter.magFilter = TextureFilter.Linear;
                BitmapFont bitmapFont = generator.generateFont(parameter);
                bitmapFont.getData().markupEnabled = true;
                return bitmapFont;
            } catch (Exception e) {
                logger.error("Failed to generate Turkish font", e);
            } finally {
                if (generator != null) {
                    generator.dispose();
                }
            }
        }

        BitmapFont fallback = new BitmapFont();
        fallback.getData().setScale(1.5f);
        return fallback;
    }

    private FileHandle safeInternal(String path) {
        try {
            FileHandle handle = Gdx.files.internal(path);
            return handle.exists() ? handle : null;
        } catch (Exception ex) {
            return null;
        }
    }

    private FileHandle locateSystemFont() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String[] candidates;
        if (os.contains("win")) {
            candidates = new String[] {
                "C:/Windows/Fonts/arial.ttf",
                "C:/Windows/Fonts/segoeui.ttf",
                "C:/Windows/Fonts/calibri.ttf"
            };
        } else if (os.contains("mac")) {
            candidates = new String[] {
                "/System/Library/Fonts/Supplemental/Arial.ttf",
                "/System/Library/Fonts/Supplemental/Helvetica.ttc"
            };
        } else {
            candidates = new String[] {
                "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
                "/usr/share/fonts/truetype/liberation/LiberationSans-Regular.ttf"
            };
        }

        for (String candidate : candidates) {
            try {
                FileHandle handle = Gdx.files.absolute(candidate);
                if (handle.exists()) {
                    return handle;
                }
            } catch (Exception ignored) {
                // ignore
            }
        }
        return null;
    }

    private void setupNextButton() {
        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = font;
        buttonStyle.fontColor = Color.WHITE;
        
        nextButton = new TextButton("Sonraki Kelime", buttonStyle);
        nextButton.setSize(200, 50);
        nextButton.setPosition(
            Gdx.graphics.getWidth() / 2f - nextButton.getWidth() / 2f,
            50
        );
        nextButton.setVisible(false);

        nextButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                loadNewWord();
            }
        });

        stage.addActor(nextButton);
    }

    private void loadNewWord() {
        clearCurrentWord();
        
        if (!wordService.hasWords()) {
            logger.error("No words available");
            return;
        }

        WordData current = wordService.getRandomWordByLevel(currentLevel);
        if (current == null || current.getWord() == null) {
            logger.error("No word found for level {}", currentLevel);
            return;
        }

        // Use Turkish-aware uppercasing so characters like 'i' become 'İ' correctly
        String word = current.getWord().toUpperCase(TURKISH_LOCALE);
        gameState = GameState.PLAYING;
        nextButton.setVisible(false);
        hasMadeMistake = false;

        createWordSlots(word);
        createLetterTiles(word);

        // Show all letters at the start of a new word
        slotManager.showAllLetters();
    }

    private void createWordSlots(String word) {
        float screenWidth = Gdx.graphics.getWidth();
        float totalSlotsWidth = word.length() * SLOT_SIZE + (word.length() - 1) * SLOT_SPACING;
        float startX = (screenWidth - totalSlotsWidth) / 2;
        float y = Gdx.graphics.getHeight() - TOP_MARGIN;

        for (int i = 0; i < word.length(); i++) {
            char letter = word.charAt(i);
            WordSlot slot = new WordSlot(i, letter, font);
            slot.setPosition(startX + i * (SLOT_SIZE + SLOT_SPACING), y);
            wordSlots.add(slot);
            slotManager.register(slot);
            stage.addActor(slot);
        }
    }

    private void createLetterTiles(String word) {
        List<Character> letters = new ArrayList<>();
        for (char c : word.toCharArray()) {
            letters.add(c);
        }
        Collections.shuffle(letters);

        float screenWidth = Gdx.graphics.getWidth();
        float totalTilesWidth = letters.size() * TILE_SIZE + (letters.size() - 1) * TILE_SPACING;
        float startX = (screenWidth - totalTilesWidth) / 2;

        for (int i = 0; i < letters.size(); i++) {
            LetterTile tile = new LetterTile(letters.get(i), font);
            tile.setPosition(startX + i * (TILE_SIZE + TILE_SPACING), BOTTOM_MARGIN);
            tile.setOriginalPosition(tile.getX(), tile.getY());
            tile.setWrongPlacementListener(this::handleWrongPlacement);
            tile.setSlotManager(slotManager);
            letterTiles.add(tile);
            stage.addActor(tile);
        }
    }

    private void clearCurrentWord() {
        for (WordSlot slot : wordSlots) {
            slot.remove();
            slotManager.unregister(slot);
        }
        wordSlots.clear();

        for (LetterTile tile : letterTiles) {
            tile.remove();
        }
        letterTiles.clear();
        slotManager.clear();
    }

    private void checkWordCompletion() {
        if (gameState == GameState.COMPLETED) {
            return;
        }

        boolean allFilled = true;
        boolean allCorrect = true;

        for (WordSlot slot : wordSlots) {
            if (!slot.isFilled()) {
                allFilled = false;
                break;
            }
            LetterTile placed = slot.getPlacedLetter();
            if (placed != null) {
                // Use locale-aware uppercasing for character comparison
                char placedLetter = String.valueOf(placed.getLetter()).toUpperCase(TURKISH_LOCALE).charAt(0);
                char expectedLetter = String.valueOf(slot.getExpectedLetter()).toUpperCase(TURKISH_LOCALE).charAt(0);
                if (placedLetter != expectedLetter) {
                    allCorrect = false;
                    break;
                }
            }
        }

        if (allFilled && allCorrect) {
            gameState = GameState.COMPLETED;
            nextButton.setVisible(true);
            handleCorrectCompletion();
        } else if (!allFilled) {
            gameState = GameState.PLAYING;
            nextButton.setVisible(false);
        }
    }

    private void handleCorrectCompletion() {
        if (!hasMadeMistake) {
            correctStreak++;
            logger.debug("Correct streak: {} at level {}", correctStreak, currentLevel);

            if (correctStreak >= STREAK_NEEDED && currentLevel < MAX_LEVEL) {
                currentLevel++;
                correctStreak = 0;
                logger.debug("Level increased to: {}", currentLevel);
             }
         } else {
             correctStreak = 0;
         }
     }

    public void handleWrongPlacement() {
        hasMadeMistake = true;

        // Show all letters again on wrong placement
        slotManager.showAllLetters();

        if (currentLevel >= 4) {
            logger.debug("Wrong placement at level {} - continuing at same level", currentLevel);
        } else {
            logger.debug("Wrong placement - resetting to level " + MIN_LEVEL);
            currentLevel = MIN_LEVEL;
            correctStreak = 0;
        }
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.15f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        checkWordCompletion();

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
        
        if (nextButton != null) {
            nextButton.setPosition(
                width / 2f - nextButton.getWidth() / 2f,
                50
            );
        }
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
        stage.dispose();
        font.dispose();
    }
}
