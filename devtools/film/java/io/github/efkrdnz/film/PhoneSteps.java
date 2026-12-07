package io.github.efkrdnz.film;

import io.github.efkrdnz.blockphone.client.api.PhoneApp;
import io.github.efkrdnz.blockphone.client.handheld.HandheldPhone;
import io.github.efkrdnz.blockphone.client.screen.PhoneFrame;
import io.github.efkrdnz.blockphone.client.screen.PhoneScreen;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

/** Development only: script steps for the phone, shared by every mod's clips. */
public final class PhoneSteps {
    private PhoneSteps() {
    }

    /** The frame of the open phone screen. */
    public static PhoneFrame frame(MinecraftClient client) {
        try {
            var field = PhoneScreen.class.getDeclaredField("frame");
            field.setAccessible(true);
            return (PhoneFrame) field.get(client.currentScreen);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /** Moves the finger to the phone's home button and taps it. */
    public static void tapHome(int ticks) {
        Film.moveTo(c -> new double[] {frame(c).homeButtonX() + 5, frame(c).homeButtonY() + 5}, ticks);
        Film.waitTicks(3);
        Film.tap();
    }

    /** Arrow keys on the phone in hand until the app with this id path is selected, a few ticks apart. */
    public static void selectInHand(String appPath) {
        Film.then(new KeysToApp(appPath));
    }

    private static final class KeysToApp implements Film.Step {
        private final String path;
        private int index = -1;
        private int pressed;
        private int wait;

        KeysToApp(String path) {
            this.path = path;
        }

        @Override
        @SuppressWarnings("unchecked")
        public boolean tick(MinecraftClient client) {
            if (index < 0) {
                List<PhoneApp> apps = (List<PhoneApp>) Film.invoke(HandheldPhone.class, "apps", new Class<?>[0]);
                index = 0;
                for (int i = 0; i < apps.size(); i++) {
                    if (apps.get(i).id().getPath().equals(path)) {
                        index = i;
                    }
                }
            }
            int downs = index / 3;
            int rights = index % 3;
            if (pressed >= downs + rights) {
                return true;
            }
            if (wait-- > 0) {
                return false;
            }
            wait = 6;
            int key = pressed < downs ? GLFW.GLFW_KEY_DOWN : GLFW.GLFW_KEY_RIGHT;
            long window = client.getWindow().getHandle();
            client.keyboard.onKey(window, key, 0, GLFW.GLFW_PRESS, 0);
            client.keyboard.onKey(window, key, 0, GLFW.GLFW_RELEASE, 0);
            pressed++;
            return false;
        }
    }
}
