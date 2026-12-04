package io.github.efkrdnz.blockphone.client.api;

import net.minecraft.client.gui.DrawContext;

/**
 * An app as shown on the phone in the player's hand, driven by arrow keys instead of
 * the mouse. Apps without one open their full screen when selected in hand.
 *
 * <p>Views are drawn into a small pixel-sized texture 20 times a second, so draw at
 * 1:1 pixels and keep it simple. Scissor (clipping) does not work here.
 */
public interface HandheldView {
    /**
     * Draws the view below the status bar.
     *
     * @param width  width in pixels
     * @param height height in pixels
     */
    void render(DrawContext ctx, int width, int height);

    /**
     * Handles a button. Return false to let the phone handle it: {@link PhoneNav#BACK}
     * then closes the app.
     */
    default boolean onNavigate(PhoneNav nav) {
        return false;
    }

    /** Called every client tick while the view is open. */
    default void tick() {
    }

    /** Called when the view is closed, to free textures and the like. */
    default void onClose() {
    }
}
