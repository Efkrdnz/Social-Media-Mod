package io.github.efkrdnz.blockphone.client.api;

import net.minecraft.util.Identifier;

/**
 * A texture for the whole screen of the phone in hand (see {@link HandheldView#screenImage}),
 * with its size in pixels. Its rows run from the top down, as in an ordinary texture.
 */
public record ScreenImage(Identifier texture, int width, int height) {
}
