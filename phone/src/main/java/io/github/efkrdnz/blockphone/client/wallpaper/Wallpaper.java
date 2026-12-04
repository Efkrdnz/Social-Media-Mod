package io.github.efkrdnz.blockphone.client.wallpaper;

import java.nio.file.Path;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

/**
 * A phone wallpaper, saved as text: {@code image:<texture id>} for a picture from a mod or
 * resource pack, {@code gradient:RRGGBB,RRGGBB} for colours (top, bottom; the same twice for
 * a solid colour) and {@code photo:<file>} for a photo or screenshot from the Gallery.
 */
public record Wallpaper(Kind kind, String value) {
    public enum Kind { IMAGE, GRADIENT, PHOTO }

    public static final Wallpaper DEFAULT = gradient(0xFF2E4A7A, 0xFF7A4A8C);

    public static Wallpaper image(Identifier texture) {
        return new Wallpaper(Kind.IMAGE, texture.toString());
    }

    public static Wallpaper gradient(int top, int bottom) {
        return new Wallpaper(Kind.GRADIENT, String.format("%06X,%06X", top & 0xFFFFFF, bottom & 0xFFFFFF));
    }

    public static Wallpaper photo(Path file) {
        return new Wallpaper(Kind.PHOTO, file.toAbsolutePath().toString());
    }

    /** Parses a saved wallpaper; the default if it is empty or not understood. */
    public static Wallpaper parse(@Nullable String text) {
        if (text == null) {
            return DEFAULT;
        }
        int colon = text.indexOf(':');
        if (colon < 0) {
            return DEFAULT;
        }
        String value = text.substring(colon + 1);
        Wallpaper wallpaper = switch (text.substring(0, colon)) {
            case "image" -> Identifier.tryParse(value) != null ? new Wallpaper(Kind.IMAGE, value) : null;
            case "gradient" -> value.matches("[0-9A-Fa-f]{6},[0-9A-Fa-f]{6}") ? new Wallpaper(Kind.GRADIENT, value.toUpperCase()) : null;
            case "photo" -> value.isEmpty() ? null : new Wallpaper(Kind.PHOTO, value);
            default -> null;
        };
        return wallpaper != null ? wallpaper : DEFAULT;
    }

    @Override
    public String toString() {
        return kind.name().toLowerCase() + ":" + value;
    }

    int top() {
        return 0xFF000000 | Integer.parseInt(value.substring(0, 6), 16);
    }

    int bottom() {
        return 0xFF000000 | Integer.parseInt(value.substring(7, 13), 16);
    }
}
