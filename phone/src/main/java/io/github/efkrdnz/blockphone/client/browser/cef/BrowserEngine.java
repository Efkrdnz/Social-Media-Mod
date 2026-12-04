package io.github.efkrdnz.blockphone.client.browser.cef;

import io.github.efkrdnz.blockphone.client.api.HandheldView;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screen.Screen;

/**
 * The only way into the classes that use MCEF. {@code BrowserApp} calls these only when MCEF is
 * installed, so without it none of them is ever loaded.
 */
public final class BrowserEngine {
    private BrowserEngine() {
    }

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> PhoneBrowser.tick());
    }

    public static Screen screen(Screen parent) {
        return new BrowserScreen(parent);
    }

    public static HandheldView handheld() {
        return new BrowserHandheldView();
    }

    public static void clearCookies() {
        PhoneBrowser.clearCookies();
    }
}
