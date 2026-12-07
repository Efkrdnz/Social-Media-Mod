package io.github.efkrdnz.blockphone.film;

import io.github.efkrdnz.blockphone.client.BlockPhoneClient;
import io.github.efkrdnz.blockphone.item.PhoneItems;
import io.github.efkrdnz.film.Film;
import io.github.efkrdnz.film.PhoneSteps;
import io.github.efkrdnz.film.Scenes;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import org.lwjgl.glfw.GLFW;

/** Development only: films BlockPhone's clips. FILM_CLIP picks one (P1 by default). */
public class PhoneFilm implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Film.start("PhoneFilm", Scenes.SEED, false, GameMode.SURVIVAL, Difficulty.PEACEFUL, Scenes::calmRules);
        switch (System.getenv().getOrDefault("FILM_CLIP", "P1")) {
            case "SCOUT" -> scout();
            default -> p1();
        }
    }

    /** Shows where the street walk would start for FILM_SEED: films one second there and quits. */
    private static void scout() {
        Scenes.setUp(1000L);
        Film.server(server -> Scenes.toVillageStreet(server, server.getPlayerManager().getPlayerList().get(0)));
        Film.waitUntil(() -> Scenes.streetStart != null, 6000);
        Scenes.waitForWorld();
        Film.record("SCOUT_" + Scenes.SEED);
        Film.waitTicks(20);
        Film.quit();
    }

    /** P1: walking down a village street with the live minimap in hand, then the big phone. */
    private static void p1() {
        Scenes.setUp(1000L);
        Film.server(server -> {
            var player = server.getPlayerManager().getPlayerList().get(0);
            var inv = player.getInventory();
            inv.clear();
            inv.setStack(0, new ItemStack(PhoneItems.PHONE));
            inv.setStack(1, new ItemStack(Items.IRON_SWORD));
            inv.setStack(2, new ItemStack(Items.IRON_PICKAXE));
            inv.setStack(3, new ItemStack(Items.BREAD, 12));
            inv.setStack(4, new ItemStack(Items.TORCH, 32));
            inv.selectedSlot = 0;
            Scenes.toVillageStreet(server, player);
        });
        Film.waitUntil(() -> Scenes.streetStart != null, 6000);
        Scenes.waitForWorld();
        Film.record("P1");
        Film.waitTicks(15);
        // On the phone in hand: arrow keys to Maps, then Enter opens the live minimap.
        PhoneSteps.selectInHand("maps");
        Film.waitTicks(8);
        Film.key(GLFW.GLFW_KEY_ENTER);
        Film.waitTicks(15);
        Film.hold(o -> o.forwardKey, true);
        Film.waitUntil(() -> MinecraftClient.getInstance().player.getPos().distanceTo(Scenes.streetStart)
                >= Math.min(Scenes.streetLength - 2, 18), 110);
        Film.hold(o -> o.forwardKey, false);
        Film.waitTicks(10);
        // Right-click: the big phone opens on the full map.
        Film.run(BlockPhoneClient::openPhone);
        Film.waitTicks(25);
        Film.moveTo(c -> new double[] {PhoneSteps.frame(c).x() + PhoneSteps.frame(c).width() * 0.8,
                PhoneSteps.frame(c).y() + PhoneSteps.frame(c).height() * 0.55}, 0);
        Film.showPointer(true);
        Film.waitTicks(4);
        PhoneSteps.tapHome(14);
        Film.waitTicks(35);
        Film.quit();
    }
}
