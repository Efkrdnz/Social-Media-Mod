package io.github.efkrdnz.maidlink.client;

import io.github.efkrdnz.blockphone.client.screen.AppScreen;
import io.github.efkrdnz.blockphone.client.screen.PhoneSounds;
import io.github.efkrdnz.blockphone.client.screen.PixelButton;
import io.github.efkrdnz.maidlink.ai.AiClient;
import io.github.efkrdnz.maidlink.ai.AiException;
import io.github.efkrdnz.maidlink.ai.AiProvider;
import io.github.efkrdnz.maidlink.ai.AiSettings;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.jetbrains.annotations.Nullable;

/**
 * Which AI the maids think with: Claude, Gemini, or GPT and other OpenAI-compatible servers,
 * with your own key. Saved on this computer only.
 */
public class MaidSettingsScreen extends AppScreen {
    private final AiSettings settings = AiSettings.get();
    private TextFieldWidget keyField;
    private TextFieldWidget modelField;
    @Nullable
    private TextFieldWidget baseField;
    private final PixelButton[] providers = new PixelButton[AiProvider.values().length];
    private PixelButton listButton;
    private PixelButton bubblesButton;
    private PixelButton testButton;
    @Nullable
    private Text result;
    private boolean resultGood;
    private boolean testing;
    private int bottomY;

    public MaidSettingsScreen(Screen parent) {
        super(Text.translatable("maidlink.settings.title"), parent, MaidLinkClient.ACCENT);
    }

    @Override
    protected void init() {
        super.init();
        AiProvider p = settings.provider;
        int left = frame.screenLeft() + 4;
        int w = frame.screenWidth() - 8;
        int y = appTop() + 4;
        int bw = (w - 4) / 3;
        for (int i = 0; i < providers.length; i++) {
            providers[i] = new PixelButton(left + i * (bw + 2), y, bw, 13);
        }
        y += 17;
        y += 10;
        keyField = new TextFieldWidget(textRenderer, left, y, w, 12, Text.translatable("maidlink.settings.key"));
        keyField.setMaxLength(400);
        keyField.setText(settings.key(p));
        keyField.setPlaceholder(Text.translatable(p.keyOptional() ? "maidlink.settings.key.optional" : "maidlink.settings.key.hint")
                .formatted(Formatting.DARK_GRAY));
        // Keys are secret: show stars, and the last four characters so you can tell which.
        keyField.setRenderTextProvider((visible, first) -> OrderedText.styledForwardsVisitedString(mask(visible, first), Style.EMPTY));
        keyField.setChangedListener(text -> {
            settings.setKey(settings.provider, text);
            result = null;
        });
        addDrawableChild(keyField);
        y += 16;
        y += 10;
        modelField = new TextFieldWidget(textRenderer, left, y, w - 34, 12, Text.translatable("maidlink.settings.model"));
        modelField.setMaxLength(200);
        modelField.setText(settings.model(p));
        modelField.setCursorToStart(false);
        modelField.setPlaceholder(Text.translatable("maidlink.settings.model.auto").formatted(Formatting.DARK_GRAY));
        modelField.setChangedListener(text -> {
            settings.setModel(settings.provider, text);
            result = null;
        });
        addDrawableChild(modelField);
        listButton = new PixelButton(left + w - 32, y, 32, 12);
        y += 16;
        baseField = null;
        if (p == AiProvider.OPENAI) {
            y += 10;
            baseField = new TextFieldWidget(textRenderer, left, y, w, 12, Text.translatable("maidlink.settings.base"));
            baseField.setMaxLength(300);
            baseField.setText(settings.base(p));
            baseField.setChangedListener(text -> {
                settings.setBase(AiProvider.OPENAI, text);
                result = null;
            });
            addDrawableChild(baseField);
            y += 16;
        }
        bubblesButton = new PixelButton(left, y, w, 13);
        y += 16;
        testButton = new PixelButton(left, y, w, 13);
        y += 17;
        bottomY = y;
    }

    private String mask(String visible, int first) {
        String all = keyField.getText();
        StringBuilder out = new StringBuilder(visible.length());
        for (int i = 0; i < visible.length(); i++) {
            int at = first + i;
            out.append(at >= all.length() - 4 ? visible.charAt(i) : '*');
        }
        return out.toString();
    }

    @Override
    protected void renderApp(DrawContext ctx, int mouseX, int mouseY, float delta) {
        AiProvider p = settings.provider;
        int left = frame.screenLeft() + 4;
        int w = frame.screenWidth() - 8;
        for (int i = 0; i < providers.length; i++) {
            AiProvider option = AiProvider.values()[i];
            boolean on = option == p;
            providers[i].draw(ctx, textRenderer, Text.translatable("maidlink.provider." + option.key()),
                    on ? MaidLinkClient.ACCENT : 0xFF3A3A48, mouseX, mouseY);
        }
        label(ctx, Text.translatable(p.keyOptional() ? "maidlink.settings.key.optional_label" : "maidlink.settings.key"),
                left, keyField.getY() - 9);
        label(ctx, Text.translatable("maidlink.settings.model"), left, modelField.getY() - 9);
        listButton.draw(ctx, textRenderer, Text.translatable("maidlink.settings.list"), 0xFF4A4A60, mouseX, mouseY);
        if (baseField != null) {
            label(ctx, Text.translatable("maidlink.settings.base"), left, baseField.getY() - 9);
        }
        bubblesButton.draw(ctx, textRenderer, Text.translatable(settings.bubbles ? "maidlink.settings.bubbles.on"
                : "maidlink.settings.bubbles.off"), 0xFF3A3A48, mouseX, mouseY);
        testButton.draw(ctx, textRenderer, Text.translatable(testing ? "maidlink.settings.testing" : "maidlink.settings.test"),
                MaidLinkClient.ACCENT, mouseX, mouseY);
        int y = bottomY;
        Text below = result != null ? result : Text.translatable("maidlink.settings.where." + p.key());
        int color = result == null ? 0xFF9090A0 : resultGood ? 0xFF7CE08A : 0xFFFF8A8A;
        for (OrderedText line : textRenderer.wrapLines(below, w)) {
            ctx.drawText(textRenderer, line, left, y, color, false);
            y += 9;
        }
        y += 3;
        for (OrderedText line : textRenderer.wrapLines(Text.translatable("maidlink.settings.privacy"), w)) {
            if (y + 9 > frame.screenBottom()) {
                break;
            }
            ctx.drawText(textRenderer, line, left, y, 0xFF6A6A7A, false);
            y += 9;
        }
    }

    private void label(DrawContext ctx, Text text, int x, int y) {
        ctx.drawText(textRenderer, text, x, y, 0xFFB0B0C0, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int i = 0; i < providers.length; i++) {
                if (providers[i].contains(mouseX, mouseY)) {
                    PhoneSounds.click();
                    settings.provider = AiProvider.values()[i];
                    result = null;
                    settings.save();
                    clearAndInit();
                    return true;
                }
            }
            if (listButton.contains(mouseX, mouseY)) {
                PhoneSounds.click();
                settings.save();
                client.setScreen(new MaidModelsScreen(this));
                return true;
            }
            if (bubblesButton.contains(mouseX, mouseY)) {
                PhoneSounds.click();
                settings.bubbles = !settings.bubbles;
                settings.save();
                return true;
            }
            if (testButton.contains(mouseX, mouseY) && !testing) {
                PhoneSounds.click();
                test();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** Asks the model for one line, to show that the key and model work. */
    private void test() {
        settings.save();
        testing = true;
        result = null;
        AiProvider p = settings.provider;
        AiClient start = AiClient.of(settings);
        var ready = start.model().isEmpty()
                ? start.models().thenApply(models -> {
                    String picked = AiClient.pick(p, models);
                    if (picked.isEmpty()) {
                        throw new AiException("no_model", "");
                    }
                    client.execute(() -> {
                        settings.setModel(p, picked);
                        settings.save();
                        modelField.setText(picked);
                    });
                    return new AiClient(p, settings.key(p), picked, settings.base(p));
                })
                : java.util.concurrent.CompletableFuture.completedFuture(start);
        ready.thenCompose(ai -> ai.chat("You are a cheerful maid. Answer in one short sentence.",
                        List.of(new AiClient.Turn(true, "Can you hear me? This is a phone test."))))
                .whenComplete((reply, error) -> client.execute(() -> {
                    testing = false;
                    if (error != null) {
                        AiException e = AiException.of(error);
                        resultGood = false;
                        result = Text.translatable("maidlink.error.ai." + e.code);
                    } else {
                        resultGood = true;
                        result = Text.translatable("maidlink.settings.works", reply);
                    }
                }));
    }

    @Override
    public void removed() {
        settings.save();
    }

    /** Sets the model, from the model list. */
    void chooseModel(String model) {
        settings.setModel(settings.provider, model);
        settings.save();
        result = null;
    }
}
