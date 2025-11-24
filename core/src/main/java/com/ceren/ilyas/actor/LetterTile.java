package com.ceren.ilyas.actor;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.utils.DragListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ceren.ilyas.service.SlotManager;
import com.ceren.ilyas.service.SlotManager.AcceptResult;
import com.ceren.ilyas.util.Resources;

/**
 * A draggable letter tile used by the word game.
 * Cleaned up to follow single responsibility and clearer method decomposition.
 */
public class LetterTile extends Actor {
    public interface WrongPlacementListener {
        void onWrongPlacement();
    }

    // Logger for this class
    private static final Logger logger = LoggerFactory.getLogger(LetterTile.class);

    private static final float TILE_WIDTH = 80f;
    private static final float TILE_HEIGHT = 80f;
    private static final Color DEFAULT_COLOR = new Color(0.4f, 0.5f, 0.7f, 1f);
    private static final Color DRAGGING_COLOR = new Color(0.6f, 0.7f, 0.9f, 1f);

    private final char letter;
    private final BitmapFont font;
    private boolean isPlaced;
    private float originalX;
    private float originalY;
    private boolean isDragging;
    private WrongPlacementListener wrongPlacementListener;
    private SlotManager slotManager; // optional; if set, used instead of stage scanning

    public LetterTile(char letter, BitmapFont font) {
        this.letter = letter;
        this.font = font;
        this.isPlaced = false;
        this.setSize(TILE_WIDTH, TILE_HEIGHT);
        this.setColor(DEFAULT_COLOR);
        // Ensure origin is centered so rotation is around the tile center
        setOrigin(getWidth() / 2f, getHeight() / 2f);

        // Setup input handling (dragging behavior)
        setupDragListener();
    }

    public void setSlotManager(SlotManager manager) {
        this.slotManager = manager;
    }

    private void setupDragListener() {
        addListener(new DragListener() {
            @Override
            public void dragStart(InputEvent event, float x, float y, int pointer) {
                onDragStart();
            }

            @Override
            public void drag(InputEvent event, float x, float y, int pointer) {
                onDragging(event);
            }

            @Override
            public void dragStop(InputEvent event, float x, float y, int pointer) {
                onDragStop(event);
            }
        });
    }

    private void onDragStart() {
        if (isPlaced) return;
        isDragging = true;
        originalX = getX();
        originalY = getY();
        setColor(DRAGGING_COLOR);

        // Hide all slot letters when dragging starts
        if (slotManager != null) {
            slotManager.hideAllLetters();
        }
    }

    private void onDragging(InputEvent event) {
        if (isPlaced || !isDragging) return;
        setPosition(event.getStageX() - getWidth() / 2, event.getStageY() - getHeight() / 2);
    }

    private void onDragStop(InputEvent event) {
        if (isPlaced || !isDragging) return;
        isDragging = false;
        setColor(DEFAULT_COLOR);

        com.badlogic.gdx.scenes.scene2d.Stage stage = getStage();
        if (stage != null) {
            float dropX = event.getStageX();
            float dropY = event.getStageY();

            if (slotManager != null) {
                AcceptResult res = slotManager.findAcceptingSlot(dropX, dropY, letter, this);
                if (res.slot != null) {
                    res.slot.placeLetter(this);
                    return;
                }
                if (res.handledWrongDrop) {
                    // SlotManager already triggered the tile animation; don't reset position here.
                    return;
                }
            } else {
                WordSlot target = findAcceptingSlot(stage, dropX, dropY);
                if (target != null) {
                    target.placeLetter(this);
                    return;
                }
            }
        }

        // restore original position if nothing accepted the tile
        setPosition(originalX, originalY);
    }

    private WordSlot findAcceptingSlot(com.badlogic.gdx.scenes.scene2d.Stage stage, float dropX, float dropY) {
        for (Actor actor : stage.getActors()) {
            if (actor instanceof WordSlot slot) {
                WordSlot result = evaluateSlotForDrop(slot, dropX, dropY);
                if (result != null) return result;
            }
        }
        return null;
    }

    private WordSlot evaluateSlotForDrop(WordSlot slot, float dropX, float dropY) {
        if (!isDropWithin(slot, dropX, dropY)) return null;

        logger.debug("Dropped letter '" + letter + "' on slot expecting '" + slot.getExpectedLetter() + "'");

        if (slot.canAcceptLetter(letter)) {
            logger.debug("Letter accepted!");
            return slot;
        }

        logger.debug("Letter rejected - wrong letter or slot filled");
        // Let the tile play a wrong-drop animation, which will notify the listener
        if (!slot.isFilled()) {
            indicateWrongDrop();
        }
        return null;
    }

    private boolean isDropWithin(WordSlot slot, float dropX, float dropY) {
        return dropX >= slot.getX() && dropX <= slot.getX() + slot.getWidth()
                && dropY >= slot.getY() && dropY <= slot.getY() + slot.getHeight();
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        Color color = isPlaced ? Color.GREEN : (isDragging ? DRAGGING_COLOR : DEFAULT_COLOR);
        batch.setColor(color.r, color.g, color.b, parentAlpha);
        // Draw rotated background and text using TextureRegion and Actor rotation
        TextureRegion region = Resources.getWhiteRegion();
        batch.draw(region, getX(), getY(), getOriginX(), getOriginY(), getWidth(), getHeight(), 1f, 1f, getRotation());
        batch.setColor(Color.WHITE);

        font.setColor(Color.WHITE);
        String letterText = String.valueOf(letter);
        GlyphLayout layout = new GlyphLayout(font, letterText);
        // Draw the rotated text by temporarily using the same rotation as the actor
        font.getData().setScale(1f);
        batch.flush();
        // The background draw above used getRotation(); now draw the text positioned so it follows rotation
        font.draw(batch, letterText,
                getX() + getWidth() / 2 - layout.width / 2,
                getY() + getHeight() / 2 + layout.height / 2);
        batch.flush();
    }

    public char getLetter() {
        return letter;
    }

    public void setPlaced(boolean placed) {
        this.isPlaced = placed;
        if (placed) {
            setColor(Color.GREEN);
        } else {
            setColor(DEFAULT_COLOR);
            isDragging = false;
        }
    }

    public void setOriginalPosition(float x, float y) {
        this.originalX = x;
        this.originalY = y;
    }

    public void setWrongPlacementListener(WrongPlacementListener listener) {
        this.wrongPlacementListener = listener;
    }

    /**
     * Visually indicate a wrong drop by shaking the tile angularly around its center for 0.3s,
     * then returning it to its original position and notifying the wrongPlacementListener.
     */
    public void indicateWrongDrop() {
        // Stop any current actions, set origin to center so rotation is about the tile center
        clearActions();
        // Disable further touch/input while animating
        setTouchable(Touchable.disabled);
        setOrigin(getWidth() / 2f, getHeight() / 2f);

        float totalShakeDuration = 0.3f;
        // number of swings (back and forth). We'll use 4 intermediate swings + return step
        int swings = 4;
        float perSwing = totalShakeDuration / swings;
        float angle1 = -15f;
        float angle2 = 12f;
        float angle3 = -8f;
        float angle4 = 6f;

        // After shaking, move back to original position and reset rotation, then notify listener
        float returnDuration = 0.08f;

        addAction(Actions.sequence(
            Actions.rotateTo(angle1, perSwing),
            Actions.rotateTo(angle2, perSwing),
            Actions.rotateTo(angle3, perSwing),
            Actions.rotateTo(angle4, perSwing),
            Actions.parallel(
                Actions.moveTo(originalX, originalY, returnDuration),
                Actions.rotateTo(0f, returnDuration)
            ),
            Actions.run(() -> {
                // Re-enable touch and ensure dragging flag is reset
                setTouchable(Touchable.enabled);
                isDragging = false;
                if (wrongPlacementListener != null) {
                    wrongPlacementListener.onWrongPlacement();
                }
            })
        ));
    }

    @Override
    public boolean remove() {
        // Do NOT dispose the shared texture here. The shared texture lives for the app's lifetime.
        return super.remove();
    }
}
