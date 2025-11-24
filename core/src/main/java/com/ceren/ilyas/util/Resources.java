package com.ceren.ilyas.util;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * Centralized shared resources (textures, fonts, etc.).
 * Keeps resource lifecycle in one place.
 */
public final class Resources {
    private Resources() {}

    private static Texture whiteTexture;
    private static TextureRegion whiteRegion;

    public static synchronized Texture getWhiteTexture() {
        if (whiteTexture == null) {
            Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pixmap.setColor(com.badlogic.gdx.graphics.Color.WHITE);
            pixmap.fill();
            whiteTexture = new Texture(pixmap);
            pixmap.dispose();
            whiteRegion = new TextureRegion(whiteTexture);
        }
        return whiteTexture;
    }

    public static synchronized TextureRegion getWhiteRegion() {
        if (whiteRegion == null) {
            getWhiteTexture();
        }
        return whiteRegion;
    }

    public static synchronized void disposeAll() {
        if (whiteTexture != null) {
            whiteTexture.dispose();
            whiteTexture = null;
            whiteRegion = null;
        }
    }
}
