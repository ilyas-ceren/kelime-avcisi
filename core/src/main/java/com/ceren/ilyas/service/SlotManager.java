package com.ceren.ilyas.service;

import java.util.ArrayList;
import java.util.List;

import com.ceren.ilyas.actor.WordSlot;
import com.ceren.ilyas.actor.LetterTile;

/**
 * Simple registry for WordSlot actors. Provides a single responsibility
 * place to find an accepting slot instead of scanning the stage actors.
 */
public class SlotManager {
    private final List<WordSlot> slots = new ArrayList<>();

    public static final class AcceptResult {
        public final WordSlot slot;
        public final boolean handledWrongDrop;

        public AcceptResult(WordSlot slot, boolean handledWrongDrop) {
            this.slot = slot;
            this.handledWrongDrop = handledWrongDrop;
        }
    }

    public synchronized void register(WordSlot slot) {
        if (!slots.contains(slot)) {
            slots.add(slot);
        }
    }

    public synchronized void unregister(WordSlot slot) {
        slots.remove(slot);
    }

    /**
     * Find a slot that accepts the given letter at the provided stage coordinates.
     * If a slot is within the drop coordinates and can accept the letter, returns it.
     * If a slot is within the drop coordinates but rejects the letter, triggers the
     * tile's wrong-drop animation (if tile is provided) and returns a handled result.
     */
    public synchronized AcceptResult findAcceptingSlot(float stageX, float stageY, char letter, LetterTile tile) {
        for (WordSlot slot : slots) {
            if (slot == null) continue;
            if (stageX >= slot.getX() && stageX <= slot.getX() + slot.getWidth()
                    && stageY >= slot.getY() && stageY <= slot.getY() + slot.getHeight()) {
                if (slot.canAcceptLetter(letter)) {
                    return new AcceptResult(slot, false);
                } else {
                    if (tile != null) {
                        tile.indicateWrongDrop();
                    }
                    return new AcceptResult(null, true);
                }
            }
        }
        return new AcceptResult(null, false);
    }

    public synchronized void clear() {
        slots.clear();
    }

    /**
     * Hide the expected letter in all registered slots.
     * Called when a drag operation starts.
     */
    public synchronized void hideAllLetters() {
        for (WordSlot slot : slots) {
            if (slot != null) {
                slot.hideLetter();
            }
        }
    }

    /**
     * Show the expected letter in all registered slots.
     * Called on new word load or when wrong placement occurs.
     */
    public synchronized void showAllLetters() {
        for (WordSlot slot : slots) {
            if (slot != null) {
                slot.showLetter();
            }
        }
    }
}
