package io.github.efkrdnz.blockphone.client;

import io.github.efkrdnz.blockphone.client.app.BuiltinApps;
import io.github.efkrdnz.blockphone.client.screen.PhoneHomeScreen;
import io.github.efkrdnz.blockphone.item.PhoneItem;
import io.github.efkrdnz.blockphone.item.PhoneItems;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class BlockPhoneClient implements ClientModInitializer {
    private static KeyBinding openPhoneKey;

    @Override
    public void onInitializeClient() {
        BuiltinApps.register();
        PhoneItem.clientOpener = BlockPhoneClient::openPhone;

        openPhoneKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.blockphone.open", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_P, "key.categories.blockphone"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openPhoneKey.wasPressed()) {
                if (client.player == null || client.currentScreen != null) {
                    continue;
                }
                if (hasPhone(client.player.getInventory())) {
                    openPhone();
                } else {
                    client.player.sendMessage(Text.translatable("message.blockphone.no_phone"), true);
                }
            }
        });
    }

    public static void openPhone() {
        MinecraftClient.getInstance().setScreen(new PhoneHomeScreen());
    }

    private static boolean hasPhone(PlayerInventory inventory) {
        for (int i = 0; i < inventory.size(); i++) {
            if (inventory.getStack(i).isOf(PhoneItems.PHONE)) {
                return true;
            }
        }
        return false;
    }
}
