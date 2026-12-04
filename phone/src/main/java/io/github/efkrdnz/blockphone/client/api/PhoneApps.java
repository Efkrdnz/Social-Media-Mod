package io.github.efkrdnz.blockphone.client.api;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

/** Registry of home screen apps, kept in registration order. */
public final class PhoneApps {
    private static final Map<Identifier, PhoneApp> APPS = new LinkedHashMap<>();

    private PhoneApps() {
    }

    public static PhoneApp register(PhoneApp app) {
        if (APPS.putIfAbsent(app.id(), app) != null) {
            throw new IllegalArgumentException("Duplicate phone app id: " + app.id());
        }
        return app;
    }

    /** Shortcut for apps that are just a screen. */
    public static PhoneApp register(Identifier id, Text name, Identifier icon, Function<Screen, Screen> factory) {
        return register(id, name, icon, factory, null);
    }

    /** Shortcut for apps with a screen and a view for the phone in hand. */
    public static PhoneApp register(Identifier id, Text name, Identifier icon, Function<Screen, Screen> factory,
                                    @Nullable Supplier<HandheldView> handheld) {
        return register(id, name, icon, factory, handheld, () -> 0);
    }

    /** Shortcut for apps with a screen, an optional hand view and a badge count. */
    public static PhoneApp register(Identifier id, Text name, Identifier icon, Function<Screen, Screen> factory,
                                    @Nullable Supplier<HandheldView> handheld, IntSupplier badge) {
        return register(new PhoneApp() {
            @Override
            public Identifier id() {
                return id;
            }

            @Override
            public Text name() {
                return name;
            }

            @Override
            public Identifier icon() {
                return icon;
            }

            @Override
            public Screen open(Screen home) {
                return factory.apply(home);
            }

            @Override
            public HandheldView createHandheldView() {
                return handheld == null ? null : handheld.get();
            }

            @Override
            public int badge() {
                return badge.getAsInt();
            }
        });
    }

    public static List<PhoneApp> all() {
        return Collections.unmodifiableList(new ArrayList<>(APPS.values()));
    }
}
