package io.github.efkrdnz.blockphone.client.app;

import io.github.efkrdnz.blockphone.BlockPhone;
import io.github.efkrdnz.blockphone.client.api.PhoneApps;
import io.github.efkrdnz.blockphone.client.screen.PlaceholderAppScreen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** The apps that ship with the phone. Each is a placeholder until it is built. */
public final class BuiltinApps {
    private BuiltinApps() {
    }

    public static void register() {
        placeholder("camera", 0xFF3A3A44);
        placeholder("gallery", 0xFFC0504D);
        placeholder("notes", 0xFFD9A62E);
        placeholder("maps", 0xFF3F8F4F);
        placeholder("browser", 0xFF3A6FC4);
        placeholder("blockweb", 0xFF8A5A2B);
        placeholder("settings", 0xFF5A5A66);
    }

    private static void placeholder(String name, int accentColor) {
        Identifier id = BlockPhone.id(name);
        Text title = Text.translatable("app.blockphone." + name);
        Identifier icon = BlockPhone.id("textures/gui/app/" + name + ".png");
        Text description = Text.translatable("app.blockphone." + name + ".description");
        PhoneApps.register(id, title, icon,
                home -> new PlaceholderAppScreen(title, icon, description, home, accentColor));
    }
}
