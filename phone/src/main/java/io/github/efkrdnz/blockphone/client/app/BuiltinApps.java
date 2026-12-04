package io.github.efkrdnz.blockphone.client.app;

import io.github.efkrdnz.blockphone.BlockPhone;
import io.github.efkrdnz.blockphone.client.api.PhoneApp;
import io.github.efkrdnz.blockphone.client.api.PhoneApps;
import io.github.efkrdnz.blockphone.client.camera.CameraMode;
import io.github.efkrdnz.blockphone.client.gallery.GalleryScreen;
import io.github.efkrdnz.blockphone.client.handheld.GalleryHandheldView;
import io.github.efkrdnz.blockphone.client.handheld.MinimapView;
import io.github.efkrdnz.blockphone.client.maps.MapScreen;
import io.github.efkrdnz.blockphone.client.notes.NotesHandheldView;
import io.github.efkrdnz.blockphone.client.notes.NotesScreen;
import io.github.efkrdnz.blockphone.client.screen.PlaceholderAppScreen;
import io.github.efkrdnz.blockphone.client.settings.SettingsScreen;
import io.github.efkrdnz.blockphone.client.store.StoreScreen;
import java.util.function.Function;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** The apps that ship with the phone. The ones not built yet show a placeholder. */
public final class BuiltinApps {
    private BuiltinApps() {
    }

    public static void register() {
        PhoneApps.register(BlockPhone.id("camera"), Text.translatable("app.blockphone.camera"), icon("camera"), home -> {
            CameraMode.enter();
            return null; // Close the phone: the camera takes over the whole view.
        });
        PhoneApps.register(BlockPhone.id("gallery"), Text.translatable("app.blockphone.gallery"), icon("gallery"),
                GalleryScreen::new, GalleryHandheldView::new);
        PhoneApps.builder(BlockPhone.id("notes"), Text.translatable("app.blockphone.notes"), icon("notes"))
                .screen(NotesScreen::new)
                .handheld(NotesHandheldView::new)
                .register();
        PhoneApps.register(BlockPhone.id("maps"), Text.translatable("app.blockphone.maps"), icon("maps"),
                MapScreen::new, MinimapView::new);
        placeholder("browser", 0xFF3A6FC4);
        placeholder("blockweb", 0xFF8A5A2B);
        fixed("settings", SettingsScreen::new);
        fixed("store", StoreScreen::new);
    }

    private static void placeholder(String name, int accentColor) {
        Identifier id = BlockPhone.id(name);
        Text title = Text.translatable("app.blockphone." + name);
        Identifier icon = icon(name);
        Text description = Text.translatable("app.blockphone." + name + ".description");
        PhoneApps.register(id, title, icon,
                home -> new PlaceholderAppScreen(title, icon, description, home, accentColor));
    }

    /** An app that always stays on the home screen. */
    private static void fixed(String name, Function<Screen, Screen> factory) {
        Identifier id = BlockPhone.id(name);
        Text title = Text.translatable("app.blockphone." + name);
        PhoneApps.register(new PhoneApp() {
            @Override
            public Identifier id() {
                return id;
            }

            @Override
            public Text name() {
                return title;
            }

            @Override
            public Identifier icon() {
                return BuiltinApps.icon(name);
            }

            @Override
            public Screen open(Screen home) {
                return factory.apply(home);
            }

            @Override
            public boolean removable() {
                return false;
            }
        });
    }

    private static Identifier icon(String name) {
        return BlockPhone.id("textures/gui/app/" + name + ".png");
    }
}
