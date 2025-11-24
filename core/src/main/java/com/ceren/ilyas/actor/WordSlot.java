package com.ceren.ilyas.actor;


import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.scenes.scene2d.Actor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ceren.ilyas.util.CharUtils;
import com.ceren.ilyas.util.Resources;

public class WordSlot extends Actor {
    private static final float SLOT_WIDTH = 80f;
    private static final float SLOT_HEIGHT = 80f;
    private static final Color DEFAULT_COLOR = new Color(0.2f, 0.2f, 0.3f, 1f);
    private static final Color FILLED_COLOR = new Color(0.2f, 0.6f, 0.2f, 1f);

    // Logger for this class
    private static final Logger logger = LoggerFactory.getLogger(WordSlot.class);

    private final char expectedLetter;
    private LetterTile placedLetter;
    private final BitmapFont font;
    private boolean shouldShowLetter;

    public WordSlot(int position, char expectedLetter, BitmapFont font) {
        this.expectedLetter = expectedLetter;
        this.font = font;
        this.shouldShowLetter = true;
        this.setSize(SLOT_WIDTH, SLOT_HEIGHT);
        this.setColor(DEFAULT_COLOR);
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        Color color = (placedLetter != null) ? FILLED_COLOR : DEFAULT_COLOR;

        batch.setColor(color.r, color.g, color.b, parentAlpha);
        batch.draw(Resources.getWhiteTexture(), getX(), getY(), getWidth(), getHeight());
        batch.setColor(Color.WHITE);

        if (placedLetter == null && shouldShowLetter) {
            font.setColor(Color.WHITE);
            String letterText = String.valueOf(expectedLetter);
            GlyphLayout layout = new GlyphLayout(font, letterText);
            font.draw(batch, letterText,
                    getX() + getWidth() / 2 - layout.width / 2,
                    getY() + getHeight() / 2 + layout.height / 2);
        }
    }

    @Override
    public boolean remove() {
        // WordSlot no longer owns textures; Resources handles lifecycle.
        return super.remove();
    }

    public boolean canAcceptLetter(char letter) {
        char upperLetter = CharUtils.toUpperTurkish(letter);
        char upperExpected = CharUtils.toUpperTurkish(expectedLetter);
        boolean isEmpty = placedLetter == null;
        boolean matches = upperLetter == upperExpected;

        logger.debug(String.format("canAcceptLetter: letter='%c' expected='%c' isEmpty=%s matches=%s result=%s",
                letter, expectedLetter, isEmpty, matches, isEmpty && matches));

        return isEmpty && matches;
    }

    public void placeLetter(LetterTile letterTile) {
        if (canAcceptLetter(letterTile.getLetter())) {
            this.placedLetter = letterTile;
            letterTile.setPosition(getX(), getY());
            letterTile.setPlaced(true);
            logger.debug("Letter placed successfully");
            return;
        }
        logger.debug("Letter placement failed");
    }


    public boolean isFilled() {
        return placedLetter != null;
    }

    public char getExpectedLetter() {
        return expectedLetter;
    }


    public LetterTile getPlacedLetter() {
        return placedLetter;
    }

    /**
     * Hide the expected letter hint. Called when a drag operation starts.
     */
    public void hideLetter() {
        this.shouldShowLetter = false;
    }

    /**
     * Show the expected letter hint. Called on new word or wrong placement.
     */
    public void showLetter() {
        this.shouldShowLetter = true;
    }
}