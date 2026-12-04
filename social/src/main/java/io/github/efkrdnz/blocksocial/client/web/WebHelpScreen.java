package io.github.efkrdnz.blocksocial.client.web;

import io.github.efkrdnz.blocksocial.client.ui.SocialScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** The markup cheat-sheet: what to type, and what it makes. */
public class WebHelpScreen extends SocialScreen {
    private static final String[][] EXAMPLES = {
            {"# Title", "big"},
            {"## Heading", "small"},
            {"Some words", "text"},
            {"- Item", "bullet"},
            {"> Words", "quote"},
            {"---", "divider"},
            {"[Shop](shop)", "page_link"},
            {"[Hi](bob.block)", "site_link"},
            {"![Caption](img:...)", "image"},
    };

    public WebHelpScreen(Screen parent) {
        super(Text.translatable("web.blocksocial.help_title"), parent, WebHomeScreen.ACCENT);
    }

    @Override
    protected int renderScrolled(DrawContext ctx, int left, int top, int width, int mouseX, int mouseY) {
        int x = left + 4;
        int inner = width - 8;
        int y = top + 4;
        y += drawWrapped(ctx, Text.translatable("web.blocksocial.help.intro"), x, y, inner, MUTED) + 5;
        for (String[] example : EXAMPLES) {
            if (visible(y, 12)) {
                ctx.fill(x, y, x + inner, y + 12, 0xFF0B0B10);
                ctx.drawText(textRenderer, textRenderer.trimToWidth(example[0], inner - 6), x + 3, y + 2, 0xFFE8C070, false);
            }
            y += 13;
            y += drawWrapped(ctx, Text.translatable("web.blocksocial.help." + example[1]), x + 2, y, inner - 2, TEXT) + 5;
        }
        y += drawWrapped(ctx, Text.translatable("web.blocksocial.help.outro"), x, y, inner, MUTED);
        return y - top + 6;
    }
}
