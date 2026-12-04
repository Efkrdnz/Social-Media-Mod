package io.github.efkrdnz.blockphone.client.api;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * An app on the phone's home screen. Other mods (such as BlockSocial) add apps by
 * calling {@link PhoneApps#register(PhoneApp)} from their client entrypoint.
 */
public interface PhoneApp {
    /** Unique id, e.g. {@code blockphone:camera}. */
    Identifier id();

    /** Name shown under the icon. */
    Text name();

    /** 16x16 pixel-art icon texture, drawn at 2x on the home screen. */
    Identifier icon();

    /**
     * Creates the screen shown when the app is tapped.
     *
     * @param home the home screen, to return to when the app closes
     */
    Screen open(Screen home);
}
