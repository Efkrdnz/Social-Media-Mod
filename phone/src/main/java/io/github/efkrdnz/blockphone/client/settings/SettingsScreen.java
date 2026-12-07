package io.github.efkrdnz.blockphone.client.settings;

import io.github.efkrdnz.blockphone.client.api.PhoneApp;
import io.github.efkrdnz.blockphone.client.api.PhoneApps;
import io.github.efkrdnz.blockphone.client.screen.PhoneHomeScreen;
import io.github.efkrdnz.blockphone.client.screen.ScrollingAppScreen;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Identifier;
import io.github.efkrdnz.blockphone.client.wallpaper.WallpaperScreen;
import io.github.efkrdnz.blockphone.client.wallpaper.Wallpapers;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** The Settings app: wallpaper, notifications, apps' own settings, and the phone's version. */
public class SettingsScreen extends ScrollingAppScreen {
    public static final int ACCENT = 0xFF5A5A66;
    private static final int ROW = 22;

    public SettingsScreen(Screen parent) {
        super(Text.translatable("app.blockphone.settings"), parent, ACCENT);
    }

    @Override
    protected int renderScrolled(DrawContext ctx, int left, int top, int width, int mouseX, int mouseY) {
        int y = top + 4;
        y += drawHeading(ctx, Text.translatable("settings.blockphone.personalise"), left + 4, y);
        // Wallpaper, with a small preview.
        boolean hover = hovered(left, y, width, ROW + 8, mouseX, mouseY);
        ctx.fill(left + 2, y, left + width - 2, y + ROW + 8, hover ? 0xFF2A2A36 : CARD);
        Wallpapers.draw(ctx, left + 6, y + 3, 15, 24);
        int textW = width - 40;
        ctx.drawText(textRenderer, Text.translatable("settings.blockphone.wallpaper"), left + 26, y + 6, TEXT, false);
        ctx.drawText(textRenderer, textRenderer.trimToWidth(Text.translatable("settings.blockphone.wallpaper.hint"), textW).getString(),
                left + 26, y + 16, MUTED, false);
        ctx.drawText(textRenderer, ">", left + width - 10, y + 11, MUTED, false);
        hit(left, y, width, ROW + 8, () -> client.setScreen(new WallpaperScreen(this)));
        y += ROW + 12;

        y = row(ctx, Text.translatable("settings.blockphone.notifications"),
                Text.translatable(PhoneSettings.get().doNotDisturb ? "settings.blockphone.dnd_on" : "settings.blockphone.notifications.hint"),
                null, left, y, width, mouseX, mouseY, () -> client.setScreen(new NotificationsScreen(this)));
        y = row(ctx, Text.translatable("settings.blockphone.ringtone"),
                io.github.efkrdnz.blockphone.client.api.PhoneRingtones.name(io.github.efkrdnz.blockphone.client.api.PhoneRingtones.selected()),
                null, left, y, width, mouseX, mouseY, () -> client.setScreen(new RingtoneScreen(this)));
        y += 4;

        // Apps with their own settings page.
        List<PhoneApp> withSettings = new ArrayList<>();
        for (PhoneApp app : PhoneApps.all()) {
            if (app.available() && app.createSettingsScreen(this) != null) {
                withSettings.add(app);
            }
        }
        if (!withSettings.isEmpty()) {
            y += drawHeading(ctx, Text.translatable("settings.blockphone.apps"), left + 4, y);
            for (PhoneApp app : withSettings) {
                y = row(ctx, app.name(), null, app.icon(), left, y, width, mouseX, mouseY, () -> {
                    Screen screen = app.createSettingsScreen(this);
                    if (screen != null) {
                        client.setScreen(screen);
                    }
                });
            }
            y += 4;
        }

        y += drawHeading(ctx, Text.translatable("settings.blockphone.about"), left + 4, y);
        String version = FabricLoader.getInstance().getModContainer("blockphone")
                .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("?");
        ctx.fill(left + 2, y, left + width - 2, y + ROW, CARD);
        ctx.drawText(textRenderer, Text.translatable("settings.blockphone.version", version), left + 6, y + 7, TEXT, false);
        y += ROW + 4;
        return y - top;
    }

    /** A tappable row with an optional icon and second line; returns the y below it. */
    private int row(DrawContext ctx, Text label, Text hint, Identifier icon, int left, int y, int width,
                    int mouseX, int mouseY, Runnable action) {
        boolean hover = hovered(left, y, width, ROW, mouseX, mouseY);
        ctx.fill(left + 2, y, left + width - 2, y + ROW - 2, hover ? 0xFF2A2A36 : CARD);
        int textX = left + 6;
        if (icon != null) {
            PhoneHomeScreen.drawIcon(ctx, icon, left + 5, y + 2, 16);
            textX = left + 26;
        }
        int textW = width - (textX - left) - 14;
        if (hint == null) {
            ctx.drawText(textRenderer, textRenderer.trimToWidth(label, textW).getString(), textX, y + 6, TEXT, false);
        } else {
            ctx.drawText(textRenderer, textRenderer.trimToWidth(label, textW).getString(), textX, y + 2, TEXT, false);
            ctx.drawText(textRenderer, textRenderer.trimToWidth(hint, textW).getString(), textX, y + 11, MUTED, false);
        }
        ctx.drawText(textRenderer, ">", left + width - 10, y + 6, MUTED, false);
        hit(left, y, width, ROW - 2, action);
        return y + ROW;
    }
}
