package io.github.efkrdnz.blocksocial.client.web;

import com.google.gson.JsonObject;
import io.github.efkrdnz.blockphone.client.screen.PixelButton;
import io.github.efkrdnz.blocksocial.client.net.SocialClient;
import io.github.efkrdnz.blocksocial.client.net.SocialException;
import io.github.efkrdnz.blocksocial.client.ui.SocialIcons;
import java.util.List;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

/** A site's title and colour, its pages (add or delete), and deleting the whole site. */
public class SiteSettingsScreen extends WebScreen {
    static final int MAX_PAGES = 10;
    private static final int FIXED = 74;
    private static final int ROW = 13;

    private final WebPageScreen page;
    private TextFieldWidget titleField;
    private String title;
    private int color;
    private boolean busy;
    private boolean error;
    /** The page whose trash can was tapped once, or "" for the whole site. */
    @Nullable
    private String confirming;
    private PixelButton save;

    public SiteSettingsScreen(WebPageScreen page) {
        super(Text.translatable("web.blocksocial.settings"), page);
        this.page = page;
        JsonObject site = page.site();
        this.title = site == null ? "" : site.get("title").getAsString();
        this.color = site == null ? 0 : site.get("color").getAsInt();
    }

    @Override
    protected void init() {
        super.init();
        int x = frame.screenLeft() + 4;
        int w = frame.screenWidth() - 8;
        titleField = new TextFieldWidget(textRenderer, x, appTop() + 15, w, 12, Text.translatable("web.blocksocial.site_title"));
        titleField.setMaxLength(40);
        titleField.setText(title);
        titleField.setChangedListener(text -> title = text);
        addDrawableChild(titleField);
        save = new PixelButton(x, appTop() + 56, w, 13);
    }

    @Override
    protected int scrollTop() {
        return appTop() + FIXED;
    }

    @Override
    protected void renderFixed(DrawContext ctx, int mouseX, int mouseY) {
        if (!SocialClient.available()) {
            return;
        }
        int x = frame.screenLeft() + 4;
        int top = appTop();
        ctx.drawText(textRenderer, Text.translatable("web.blocksocial.site_title"), x, top + 5, MUTED, false);
        ctx.drawText(textRenderer, Text.translatable("web.blocksocial.color"), x, top + 31, MUTED, false);
        drawSwatches(ctx, x, top + 42, color, c -> color = c);
        save.draw(ctx, textRenderer, Text.translatable(busy ? "social.blocksocial.loading" : "web.blocksocial.save"),
                busy ? 0xFF505060 : WebHomeScreen.ACCENT, mouseX, mouseY);
        hit(save.x(), save.y(), save.width(), save.height(), this::saveSettings);
        ctx.fill(frame.screenLeft(), scrollTop() - 1, frame.screenRight(), scrollTop(), 0xFF2A2A34);
    }

    @Override
    protected int renderScrolled(DrawContext ctx, int left, int top, int width, int mouseX, int mouseY) {
        int x = left + 4;
        int inner = width - 8;
        int y = top + 4;
        if (status != null) {
            y += drawWrapped(ctx, status, x, y, inner, error ? 0xFFE06060 : 0xFF70D070) + 4;
        }
        List<String> pages = List.copyOf(page.pages());
        ctx.drawText(textRenderer, Text.translatable("web.blocksocial.pages", pages.size(), MAX_PAGES), x, y, MUTED, false);
        y += 11;
        for (String name : pages) {
            boolean hover = mouseX >= left && mouseX < left + width && mouseY >= y && mouseY < y + ROW;
            boolean asking = name.equals(confirming);
            if (visible(y, ROW)) {
                if (hover) {
                    ctx.fill(left, y, left + width, y + ROW, 0xFF1E1E28);
                }
                ctx.drawText(textRenderer, asking ? Text.translatable("web.blocksocial.delete_page_confirm") : Text.literal(name),
                        x, y + 3, asking ? 0xFFE06060 : TEXT, false);
                if (!name.equals("home")) {
                    SocialIcons.draw(ctx, SocialIcons.TRASH, left + width - 12, y + 3, asking ? 0xFFE06060 : 0xFFB0B0C0, 0);
                }
            }
            if (!name.equals("home")) {
                hit(left + width - 15, y, 15, ROW, () -> deletePage(name));
            }
            hit(left, y, width - 15, ROW, () -> client.setScreen(new WebPageScreen(page, page.address(), name)));
            y += ROW;
        }
        if (pages.size() < MAX_PAGES) {
            PixelButton add = new PixelButton(x, y + 2, inner, 13);
            if (visible(add.y(), add.height())) {
                add.draw(ctx, textRenderer, Text.translatable("web.blocksocial.add_page"), 0xFF3A3A48, mouseX, mouseY);
            }
            hit(add.x(), add.y(), add.width(), add.height(), () -> client.setScreen(new NewPageScreen(page)));
            y += 17;
        }
        y += 10;
        boolean asking = "".equals(confirming);
        PixelButton delete = new PixelButton(x, y, inner, 13);
        if (visible(delete.y(), delete.height())) {
            delete.draw(ctx, textRenderer, Text.translatable(asking ? "web.blocksocial.delete_site_confirm" : "web.blocksocial.delete_site"),
                    asking ? 0xFFC04848 : 0xFF6A2E2E, mouseX, mouseY);
        }
        hit(delete.x(), delete.y(), delete.width(), delete.height(), this::deleteSite);
        y += 17;
        return y - top + 4;
    }

    private void saveSettings() {
        if (busy) {
            return;
        }
        busy = true;
        status = null;
        JsonObject args = new JsonObject();
        args.addProperty("address", page.address());
        args.addProperty("title", title);
        args.addProperty("color", color);
        SocialClient.request("web_settings", args).whenComplete((json, failure) -> {
            busy = false;
            if (failure != null) {
                fail(failure);
                return;
            }
            page.updateSite(json.getAsJsonObject("site"));
            error = false;
            status = Text.translatable("web.blocksocial.saved");
        });
    }

    private void deletePage(String name) {
        if (busy) {
            return;
        }
        if (!name.equals(confirming)) {
            confirming = name;
            return;
        }
        confirming = null;
        busy = true;
        JsonObject args = new JsonObject();
        args.addProperty("address", page.address());
        args.addProperty("page", name);
        SocialClient.request("web_delete_page", args).whenComplete((json, failure) -> {
            busy = false;
            if (failure != null) {
                fail(failure);
                return;
            }
            page.updateSite(json.getAsJsonObject("site"));
            page.pageDeleted(name);
        });
    }

    private void deleteSite() {
        if (busy) {
            return;
        }
        if (!"".equals(confirming)) {
            confirming = "";
            return;
        }
        busy = true;
        JsonObject args = new JsonObject();
        args.addProperty("address", page.address());
        SocialClient.request("web_delete_site", args).whenComplete((json, failure) -> {
            busy = false;
            if (failure != null) {
                fail(failure);
                return;
            }
            client.setScreen(page.root());
        });
    }

    private void fail(Throwable failure) {
        error = true;
        status = SocialException.describe(failure);
        scroll = 0;
    }
}
