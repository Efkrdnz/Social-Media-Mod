package io.github.efkrdnz.blockphone.client.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** A phone screen with a coloured title bar under the status bar, for app screens. */
public abstract class AppScreen extends PhoneScreen {
    public static final int TITLE_BAR = 14;

    private final int accentColor;

    protected AppScreen(Text title, Screen parent, int accentColor) {
        super(title, parent);
        this.accentColor = accentColor;
    }

    @Override
    protected void renderScreenBackground(DrawContext ctx) {
        ctx.fill(frame.screenLeft(), frame.screenTop(), frame.screenRight(), frame.screenBottom(), 0xFF15151C);
    }

    @Override
    protected final void renderContent(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int top = frame.contentTop();
        ctx.fill(frame.screenLeft(), top, frame.screenRight(), top + TITLE_BAR, accentColor);
        ctx.fill(frame.screenLeft(), top + TITLE_BAR - 1, frame.screenRight(), top + TITLE_BAR, 0x40000000);
        ctx.drawText(textRenderer, title, frame.screenLeft() + 4, top + 3, 0xFFFFFFFF, true);
        renderApp(ctx, mouseX, mouseY, delta);
    }

    /** Top of the app's own area, below the title bar. */
    protected int appTop() {
        return frame.contentTop() + TITLE_BAR;
    }

    protected abstract void renderApp(DrawContext ctx, int mouseX, int mouseY, float delta);
}
