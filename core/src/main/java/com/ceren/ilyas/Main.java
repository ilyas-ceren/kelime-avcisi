package com.ceren.ilyas;

import com.badlogic.gdx.Game;
import com.ceren.ilyas.screen.WordGameScreen;
import com.ceren.ilyas.service.WordService;
import com.ceren.ilyas.util.Resources;

/** Main game class shared by all platforms. */
public class Main extends Game {
    private WordService wordService;

    @Override
    public void create() {
        wordService = new WordService();
        setScreen(new WordGameScreen(wordService));
    }

    @Override
    public void dispose() {
        super.dispose();
        if (wordService != null) {
            // WordService doesn't hold resources, but good practice
        }
        // Dispose shared resources
        Resources.disposeAll();
    }
}