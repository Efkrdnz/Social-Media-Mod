package io.github.efkrdnz.blockphone.client.screen;

import io.github.efkrdnz.blockphone.client.handheld.HandheldPhone;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

/**
 * Base class for every screen shown on the phone: draws the body, the screen and
 * the status bar, and handles the home button. Subclasses draw in
 * {@link #renderContent}; widgets they add are drawn on top of it.
 */
public abstract class PhoneScreen extends Screen {
    @Nullable
    protected final Screen parent;
    protected PhoneFrame frame;

    protected PhoneScreen(Text title, @Nullable Screen parent) {
        super(title);
        this.parent = parent;
    }

    @Override
    protected void init() {
        frame = PhoneFrame.centered(width, height);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (!isLifted()) {
            super.renderBackground(ctx, mouseX, mouseY, delta);
            frame.drawBody(ctx, frame.isOverHomeButton(mouseX, mouseY));
        } else {
            frame.drawHomeButton(ctx, frame.isOverHomeButton(mouseX, mouseY));
        }
        // Lifted, the phone in hand is the body, with the world clear behind it.
        ctx.enableScissor(frame.screenLeft(), frame.screenTop(), frame.screenRight(), frame.screenBottom());
        renderScreenBackground(ctx);
        renderContent(ctx, mouseX, mouseY, delta);
        StatusBar.draw(ctx, textRenderer, frame);
        ctx.disableScissor();
    }

    /** Whether the phone in hand is up at the face, around this screen. */
    protected boolean isLifted() {
        return frame.lifted() && HandheldPhone.canLift();
    }

    /** Background of the phone screen; the wallpaper unless an app overrides it. */
    protected void renderScreenBackground(DrawContext ctx) {
        frame.drawWallpaper(ctx);
    }

    /** Draws the app, clipped to the phone screen, below the status bar. */
    protected abstract void renderContent(DrawContext ctx, int mouseX, int mouseY, float delta);

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && frame.isOverHomeButton(mouseX, mouseY)) {
            PhoneSounds.click();
            onHomeButton();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** The home button goes back one screen; on the home screen it closes the phone. */
    protected void onHomeButton() {
        close();
    }

    @Override
    public void close() {
        if (client != null) {
            client.setScreen(parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
