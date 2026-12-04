package io.github.efkrdnz.blockphone.client.handheld;

import io.github.efkrdnz.blockphone.client.api.HandheldView;
import io.github.efkrdnz.blockphone.client.api.PhoneApp;
import io.github.efkrdnz.blockphone.client.api.PhoneApps;
import io.github.efkrdnz.blockphone.client.api.PhoneNav;
import io.github.efkrdnz.blockphone.client.camera.CameraMode;
import io.github.efkrdnz.blockphone.client.screen.PhoneHomeScreen;
import io.github.efkrdnz.blockphone.item.PhoneItems;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.InputUtil;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The phone in the player's hand, GTA style. While a phone is held its screen is live
 * (so the Maps app works as a minimap). Press Up or right-click to raise it, then the
 * arrow keys move around, Enter opens, and Backspace goes back. Right-click again to
 * lower it with the current app still on screen. The player keeps moving and looking
 * around the whole time.
 */
public final class HandheldPhone {
    /** Ticks to raise or lower the phone. */
    private static final float RAISE_TICKS = 4.0F;

    private static final Map<PhoneNav, KeyBinding> KEYS = new EnumMap<>(PhoneNav.class);

    private static boolean raised;
    /** Holding right-click repeats item use; only a fresh press toggles. */
    private static boolean useReleased = true;
    private static float raise;
    private static float lastRaise;
    private static final HandheldHome HOME = new HandheldHome();
    @Nullable
    private static HandheldView view;

    private HandheldPhone() {
    }

    public static void init() {
        key(PhoneNav.UP, "up", GLFW.GLFW_KEY_UP);
        key(PhoneNav.DOWN, "down", GLFW.GLFW_KEY_DOWN);
        key(PhoneNav.LEFT, "left", GLFW.GLFW_KEY_LEFT);
        key(PhoneNav.RIGHT, "right", GLFW.GLFW_KEY_RIGHT);
        key(PhoneNav.SELECT, "select", GLFW.GLFW_KEY_ENTER);
        key(PhoneNav.BACK, "back", GLFW.GLFW_KEY_BACKSPACE);
        ClientTickEvents.END_CLIENT_TICK.register(HandheldPhone::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
            closeView();
            raised = false;
            raise = lastRaise = 0;
        }));
    }

    private static void key(PhoneNav nav, String name, int defaultKey) {
        KEYS.put(nav, KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.blockphone.hand." + name, InputUtil.Type.KEYSYM, defaultKey, CameraMode.KEY_CATEGORY)));
    }

    public static KeyBinding key(PhoneNav nav) {
        return KEYS.get(nav);
    }

    /** Whether the player holds a phone in either hand. */
    public static boolean isHolding(@Nullable ClientPlayerEntity player) {
        return player != null && (player.getMainHandStack().isOf(PhoneItems.PHONE) || player.getOffHandStack().isOf(PhoneItems.PHONE));
    }

    /** The hand whose phone is raised: the main hand if it holds one. */
    public static Hand activeHand(PlayerEntity player) {
        return player.getMainHandStack().isOf(PhoneItems.PHONE) ? Hand.MAIN_HAND : Hand.OFF_HAND;
    }

    /** Right-click with the phone: raise it, or lower it again (keeping the open app). */
    public static void toggleRaised() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!isHolding(client.player) || CameraMode.isActive() || !useReleased) {
            return;
        }
        useReleased = false;
        raised = !raised;
        click(client, raised ? 1.2F : 1.0F);
    }

    public static boolean isRaised() {
        return raised;
    }

    /** How far the phone is raised, 0 (at the side) to 1 (in front of the face), smoothed. */
    public static float raiseAmount(float tickDelta) {
        float t = MathHelper.lerp(tickDelta, lastRaise, raise);
        return t * t * (3 - 2 * t);
    }

    private static void tick(MinecraftClient client) {
        ClientPlayerEntity player = client.player;
        boolean holding = isHolding(player);
        if (!client.options.useKey.isPressed()) {
            useReleased = true;
        }
        boolean canUse = holding && client.currentScreen == null && !CameraMode.isActive();

        if (!holding) {
            raised = false;
        }
        for (PhoneNav nav : PhoneNav.values()) {
            KeyBinding key = KEYS.get(nav);
            while (key.wasPressed()) {
                if (canUse) {
                    navigate(client, nav);
                }
            }
        }

        lastRaise = raise;
        float step = 1.0F / RAISE_TICKS;
        raise = MathHelper.clamp(raise + (raised ? step : -step), 0.0F, 1.0F);

        if (holding) {
            if (view != null) {
                view.tick();
            }
            HandheldScreenTexture.draw(client, HandheldPhone::paint);
        }
    }

    private static void navigate(MinecraftClient client, PhoneNav nav) {
        if (!raised) {
            // Only Up does anything while the phone is down: it raises it.
            if (nav == PhoneNav.UP) {
                raised = true;
                click(client, 1.2F);
            }
            return;
        }
        click(client, 1.6F);
        if (view != null) {
            if (!view.onNavigate(nav) && nav == PhoneNav.BACK) {
                closeView();
            }
            return;
        }
        switch (nav) {
            case BACK -> {
                raised = false;
                click(client, 1.0F);
            }
            case SELECT -> openApp(client, HOME.selectedApp());
            default -> HOME.move(nav);
        }
    }

    private static void openApp(MinecraftClient client, @Nullable PhoneApp app) {
        if (app == null) {
            return;
        }
        HandheldView handheld = app.createHandheldView();
        if (handheld != null) {
            view = handheld;
            return;
        }
        // No hand view: open the app full screen, as from the phone's home screen.
        raised = false;
        Screen screen = app.open(new PhoneHomeScreen());
        client.setScreen(screen);
    }

    private static void closeView() {
        if (view != null) {
            view.onClose();
            view = null;
        }
    }

    private static void paint(DrawContext ctx) {
        int w = HandheldScreenTexture.WIDTH;
        int h = HandheldScreenTexture.HEIGHT;
        int bar = HandheldStatusBar.HEIGHT;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, bar, 0);
        if (view != null) {
            ctx.fill(0, 0, w, h - bar, 0xFF15151C);
            view.render(ctx, w, h - bar);
        } else {
            HOME.render(ctx, w, h - bar);
        }
        ctx.getMatrices().pop();
        HandheldStatusBar.draw(ctx, w);
    }

    private static void click(MinecraftClient client, float pitch) {
        client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK.value(), pitch, 0.25F));
    }

    static List<PhoneApp> apps() {
        return PhoneApps.all();
    }
}
