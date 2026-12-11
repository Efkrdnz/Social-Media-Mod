package io.github.efkrdnz.maidlink.client;

import io.github.efkrdnz.blockphone.client.screen.PhoneSounds;
import io.github.efkrdnz.blockphone.client.screen.PixelButton;
import io.github.efkrdnz.blockphone.client.screen.ScrollingAppScreen;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Texting a maid: the conversation, and a box to write in. The camera button calls her. */
public class MaidChatScreen extends ScrollingAppScreen {
    static final int MINE = MaidLinkClient.ACCENT;
    static final int HERS = 0xFF2E2E3C;
    private static final int BAR = 18;

    private final MaidEntry maid;
    private final MaidChats.Conversation chat;
    private TextFieldWidget input;
    private PixelButton send;
    private int seenLines = -1;
    private boolean seenWaiting;

    public MaidChatScreen(Screen parent, MaidEntry maid) {
        super(Text.literal(maid.name()), parent, MaidLinkClient.ACCENT);
        this.maid = maid;
        this.chat = MaidChats.get(maid.id(), maid.name());
        addTitleButton(MaidListScreen.CAMERA, () -> {
            PhoneSounds.click();
            client.setScreen(new MaidCallScreen(parent, maid));
        });
    }

    @Override
    protected void init() {
        super.init();
        int left = frame.screenLeft();
        int right = frame.screenRight();
        int bottom = frame.screenBottom();
        String draft = input == null ? "" : input.getText();
        input = new TextFieldWidget(textRenderer, left + 3, bottom - 15, right - left - 22, 12,
                Text.translatable("maidlink.chat.placeholder"));
        input.setMaxLength(500);
        input.setPlaceholder(Text.translatable("maidlink.chat.placeholder"));
        input.setText(draft);
        addDrawableChild(input);
        setInitialFocus(input);
        send = new PixelButton(right - 17, bottom - 15, 14, 12);
        MaidChats.viewing = maid.id();
        MaidChats.markRead(chat);
    }

    @Override
    protected int scrollBottom() {
        return frame.screenBottom() - BAR;
    }

    @Override
    protected int renderScrolled(DrawContext ctx, int left, int top, int width, int mouseX, int mouseY) {
        MaidChats.markRead(chat);
        int y = top + 4;
        List<MaidChats.Line> lines = chat.visible();
        if (lines.isEmpty() && !chat.waiting) {
            y += drawCentered(ctx, Text.translatable("maidlink.chat.empty", maid.name()), y + 16) + 20;
        }
        int maxWidth = (int) (width * 0.74f);
        for (MaidChats.Line line : lines) {
            if (line.note()) {
                y += drawCentered(ctx, Text.literal(line.text()), y + 2) + 6;
                continue;
            }
            y += bubble(ctx, line.text(), line.me(), left, y, width, maxWidth) + 4;
        }
        if (chat.waiting) {
            y += typing(ctx, left + 4, y) + 4;
        } else if (chat.error != null) {
            int h = drawWrapped(ctx, chat.error, left + 8, y + 2, width - 16, 0xFFFF7A7A);
            y += h + 4;
            PixelButton retry = new PixelButton(left + 8, y, 50, 12);
            retry.draw(ctx, textRenderer, Text.translatable("maidlink.retry"), 0xFF7A3A3A, mouseX, mouseY);
            hit(retry.x(), retry.y(), retry.width(), retry.height(), this::retry);
            y += 16;
        }
        return y + 4 - top;
    }

    /** A message bubble; returns its height. */
    private int bubble(DrawContext ctx, String text, boolean mine, int left, int y, int width, int maxWidth) {
        List<OrderedText> wrapped = textRenderer.wrapLines(Text.literal(text), maxWidth - 8);
        int w = 0;
        for (OrderedText line : wrapped) {
            w = Math.max(w, textRenderer.getWidth(line));
        }
        int h = wrapped.size() * 9 + 6;
        int x = mine ? left + width - w - 14 : left + 4;
        if (visible(y, h)) {
            int color = mine ? MINE : HERS;
            ctx.fill(x + 1, y, x + w + 7, y + h, color);
            ctx.fill(x, y + 1, x + w + 8, y + h - 1, color);
            for (int i = 0; i < wrapped.size(); i++) {
                ctx.drawText(textRenderer, wrapped.get(i), x + 4, y + 3 + i * 9, 0xFFFFFFFF, false);
            }
        }
        return h;
    }

    /** Three dots bouncing in her colour while she writes. */
    private int typing(DrawContext ctx, int x, int y) {
        ctx.fill(x + 1, y, x + 25, y + 13, HERS);
        ctx.fill(x, y + 1, x + 26, y + 12, HERS);
        long t = System.currentTimeMillis() / 160;
        for (int i = 0; i < 3; i++) {
            int lift = (t % 6) == i * 2 || (t % 6) == i * 2 + 1 ? 1 : 0;
            ctx.fill(x + 6 + i * 6, y + 6 - lift, x + 9 + i * 6, y + 9 - lift, 0xFFB8B8C8);
        }
        return 13;
    }

    @Override
    protected void renderFixed(DrawContext ctx, int mouseX, int mouseY) {
        int left = frame.screenLeft();
        int right = frame.screenRight();
        int bottom = frame.screenBottom();
        ctx.fill(left, bottom - BAR, right, bottom, 0xFF101018);
        ctx.fill(left, bottom - BAR, right, bottom - BAR + 1, 0x30FFFFFF);
        send.draw(ctx, textRenderer, Text.literal(">"), MaidLinkClient.ACCENT, mouseX, mouseY);
        // Keep the newest line in view when something arrives.
        int count = chat.lines.size();
        if (count != seenLines || chat.waiting != seenWaiting) {
            seenLines = count;
            seenWaiting = chat.waiting;
            scroll = Integer.MAX_VALUE;
        }
    }

    private void submit() {
        String text = input.getText().strip();
        if (text.isEmpty() || chat.waiting) {
            return;
        }
        input.setText("");
        MaidSounds.sent();
        MaidChats.send(chat, text, false);
    }

    private void retry() {
        if (chat.waiting) {
            return;
        }
        // Ask again for a reply to what's already there.
        List<MaidChats.Line> lines = chat.lines;
        if (!lines.isEmpty() && lines.getLast().me()) {
            MaidChats.Line last = lines.removeLast();
            MaidChats.send(chat, last.text(), false);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && send.contains(mouseX, mouseY)) {
            PhoneSounds.click();
            submit();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if ((keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) && input.isFocused()) {
            submit();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void removed() {
        if (maid.id().equals(MaidChats.viewing)) {
            MaidChats.viewing = null;
        }
    }

    /** For the demo: types and sends a message as a player would. */
    public void demoSend(String text) {
        input.setText(text);
        submit();
    }
}
