package io.github.efkrdnz.blockphone.client.notes;

import io.github.efkrdnz.blockphone.client.screen.ScrollingAppScreen;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** The Notes app: pinned notes first, then the most recently edited; a search box; + for a new note. */
public class NotesScreen extends ScrollingAppScreen {
    public static final int ACCENT = 0xFFD9A62E;
    private static final int ROW = 26;
    private static final int SEARCH = 18;

    private TextFieldWidget search;
    private String query = "";

    public NotesScreen(Screen parent) {
        super(Text.translatable("app.blockphone.notes"), parent, ACCENT);
        addTitleButton(NoteIcons.PLUS, () -> client.setScreen(new NoteEditorScreen(this, NoteStore.create(), true)));
    }

    @Override
    protected void init() {
        super.init();
        search = new TextFieldWidget(textRenderer, frame.screenLeft() + 4, appTop() + 3, frame.screenWidth() - 8, 12,
                Text.translatable("notes.blockphone.search"));
        search.setPlaceholder(Text.translatable("notes.blockphone.search").copy().withColor(MUTED));
        search.setText(query);
        search.setChangedListener(value -> {
            query = value;
            scroll = 0;
        });
        addDrawableChild(search);
    }

    @Override
    protected int scrollTop() {
        return appTop() + SEARCH;
    }

    @Override
    protected int renderScrolled(DrawContext ctx, int left, int top, int width, int mouseX, int mouseY) {
        List<Note> notes = NoteStore.search(query);
        if (notes.isEmpty()) {
            Text empty = Text.translatable(query.isBlank() ? "notes.blockphone.empty" : "notes.blockphone.no_results");
            return drawCentered(ctx, empty, top + 20) + 30;
        }
        int y = top;
        for (Note note : notes) {
            if (visible(y, ROW)) {
                boolean hover = hovered(left, y, width, ROW, mouseX, mouseY);
                ctx.fill(left + 2, y + 1, left + width - 2, y + ROW - 1, hover ? 0xFF2A2A36 : CARD);
                int textX = left + 6;
                if (note.pinned) {
                    drawPattern(ctx, NoteIcons.PIN, left + 4, y + 4, ACCENT);
                    textX = left + 14;
                }
                String date = NoteTime.format(note.edited);
                int dateW = textRenderer.getWidth(date);
                int titleW = width - (textX - left) - dateW - 10;
                ctx.drawText(textRenderer, textRenderer.trimToWidth(note.title(), titleW), textX, y + 4, TEXT, false);
                ctx.drawText(textRenderer, date, left + width - dateW - 5, y + 4, MUTED, false);
                String preview = note.preview();
                if (!preview.isEmpty()) {
                    ctx.drawText(textRenderer, textRenderer.trimToWidth(preview, width - (textX - left) - 6), textX, y + 14, MUTED, false);
                }
                hit(left, y, width, ROW, () -> client.setScreen(new NoteEditorScreen(this, note, false)));
            }
            y += ROW;
        }
        return y - top + 4;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (search != null && !search.isMouseOver(mouseX, mouseY)) {
            search.setFocused(false);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
