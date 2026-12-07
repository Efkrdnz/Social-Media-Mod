package io.github.efkrdnz.blockbank.client;

import com.google.gson.JsonObject;
import io.github.efkrdnz.blockphone.client.screen.AppScreen;
import io.github.efkrdnz.blockphone.client.screen.PhoneSounds;
import io.github.efkrdnz.blockphone.client.screen.PixelButton;
import io.github.efkrdnz.blockphone.client.screen.ScrollingAppScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Sending emeralds to one player: an amount, an optional note, and Send. */
public class TransferScreen extends AppScreen {
    private final BankScreen bank;
    private final String recipient;
    private final String name;
    private TextFieldWidget amountField;
    private TextFieldWidget noteField;
    private String amountText = "";
    private String noteText = "";
    private PixelButton sendButton;
    private Text status;
    private int statusColor = ScrollingAppScreen.MUTED;
    private boolean sending;

    public TransferScreen(BankScreen bank, String recipient, String name) {
        super(Text.translatable("bank.blockbank.send"), bank, BankScreen.ACCENT);
        this.bank = bank;
        this.recipient = recipient;
        this.name = name;
    }

    @Override
    protected void init() {
        super.init();
        int left = frame.screenLeft() + 4;
        int width = frame.screenWidth() - 8;
        int top = appTop();
        amountField = new TextFieldWidget(textRenderer, left, top + 42, width, 12, Text.translatable("bank.blockbank.amount"));
        amountField.setMaxLength(9);
        amountField.setPlaceholder(Text.translatable("bank.blockbank.amount"));
        amountField.setTextPredicate(text -> text.chars().allMatch(Character::isDigit));
        amountField.setText(amountText);
        amountField.setChangedListener(text -> amountText = text);
        addDrawableChild(amountField);
        noteField = new TextFieldWidget(textRenderer, left, top + 70, width, 12, Text.translatable("bank.blockbank.note"));
        noteField.setMaxLength(60);
        noteField.setPlaceholder(Text.translatable("bank.blockbank.note"));
        noteField.setText(noteText);
        noteField.setChangedListener(text -> noteText = text);
        addDrawableChild(noteField);
        setInitialFocus(amountField);
        sendButton = new PixelButton(left, top + 90, width, 14);
    }

    @Override
    protected void renderApp(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int left = frame.screenLeft() + 4;
        int width = frame.screenWidth() - 8;
        int top = appTop();
        ctx.drawText(textRenderer, Text.translatable("bank.blockbank.to"), left, top + 5, ScrollingAppScreen.MUTED, false);
        ctx.drawText(textRenderer, Statement.fit(textRenderer, name, width - 16), left + 14, top + 5, ScrollingAppScreen.TEXT, false);
        Text available = Text.translatable("bank.blockbank.available", Money.text(BankClient.balance()));
        ctx.drawText(textRenderer, available, left, top + 17, ScrollingAppScreen.MUTED, false);
        ctx.drawText(textRenderer, Text.translatable("bank.blockbank.amount"), left, top + 32, ScrollingAppScreen.TEXT, false);
        ctx.drawText(textRenderer, Text.translatable("bank.blockbank.note_label"), left, top + 60, ScrollingAppScreen.TEXT, false);
        sendButton.draw(ctx, textRenderer, Text.translatable(sending ? "bank.blockbank.sending" : "bank.blockbank.send"),
                sending ? 0xFF4A4A58 : BankScreen.ACCENT, mouseX, mouseY);
        if (status != null) {
            int y = top + 110;
            for (var line : textRenderer.wrapLines(status, width)) {
                ctx.drawText(textRenderer, line, left, y, statusColor, false);
                y += 10;
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && sendButton.contains(mouseX, mouseY)) {
            PhoneSounds.click();
            send();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            send();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void send() {
        if (sending) {
            return;
        }
        long amount = Money.parse(amountText);
        if (amount < 0) {
            fail(Text.translatable("bank.blockbank.error.bad_amount"));
            return;
        }
        if (BankClient.known() && amount > BankClient.balance()) {
            fail(Text.translatable("bank.blockbank.error.insufficient"));
            return;
        }
        JsonObject args = new JsonObject();
        args.addProperty("to", recipient);
        args.addProperty("amount", amount);
        args.addProperty("note", noteText.strip());
        sending = true;
        status = null;
        BankClient.request("send", args).whenComplete((json, error) -> {
            sending = false;
            if (error != null) {
                fail(BankException.describe(error));
                return;
            }
            BankClient.takeBalance(json);
            if (client != null && client.currentScreen == this) {
                client.setScreen(bank);
            }
        });
    }

    private void fail(Text message) {
        status = message;
        statusColor = Money.MINUS;
    }
}
