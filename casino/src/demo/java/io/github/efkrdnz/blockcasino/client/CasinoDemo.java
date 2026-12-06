package io.github.efkrdnz.blockcasino.client;

import io.github.efkrdnz.blockbank.server.BankServer;
import io.github.efkrdnz.blockcasino.game.Cards;
import io.github.efkrdnz.blockcasino.game.Shoe;
import io.github.efkrdnz.blockcasino.server.CasinoServer;
import io.github.efkrdnz.blockphone.client.handheld.HandheldPhone;
import io.github.efkrdnz.blockphone.client.screen.PhoneHomeScreen;
import io.github.efkrdnz.blockphone.item.PhoneItems;
import java.util.UUID;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.level.LevelInfo;
import org.lwjgl.glfw.GLFW;

/**
 * Development only: a scripted tour of BlockCasino that clicks through the real screens, saves
 * screenshots in casino/build/demo/screenshots, then quits. ./gradlew :casino:runDemo
 */
public class CasinoDemo implements ClientModInitializer {
    private static final String WORLD = "CasinoDemo" + System.currentTimeMillis();
    private boolean started;
    private int tick = -1;
    private CasinoScreen casino;

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if ((screen instanceof TitleScreen || screen instanceof AccessibilityOnboardingScreen) && !started) {
                started = true;
                client.options.onboardAccessibility = false;
                client.options.pauseOnLostFocus = false;
                LevelInfo info = new LevelInfo(WORLD, GameMode.CREATIVE, false, Difficulty.PEACEFUL, true,
                        new GameRules(), DataConfiguration.SAFE_MODE);
                client.createIntegratedServerLoader().createAndStart(WORLD, info, new GeneratorOptions(42L, false, false),
                        registries -> registries.get(RegistryKeys.WORLD_PRESET).getOrThrow(WorldPresets.FLAT)
                                .createDimensionsRegistryHolder(),
                        new TitleScreen());
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void click(double x, double y) {
        casino.clickCanvas(x, y, 0);
    }

    private void tick(MinecraftClient client) {
        if (client.player == null || client.getServer() == null) {
            return;
        }
        tick++;
        client.getToastManager().clear();
        MinecraftServer server = client.getServer();
        UUID self = client.player.getUuid();
        switch (tick) {
            case 30 -> client.getTutorialManager().setStep(net.minecraft.client.tutorial.TutorialStep.NONE);
            case 40 -> server.execute(() -> setUpWorld(server, self));
            case 80 -> client.setScreen(new PhoneHomeScreen());
            case 95 -> shot(client, "1_home");
            case 100 -> {
                casino = new CasinoScreen(new PhoneHomeScreen());
                client.setScreen(casino);
            }
            case 104 -> shot(client, "2_opening");
            case 130 -> shot(client, "3_lobby");
            // Blackjack: clear the bet, put 25 + 25 on, deal.
            case 135 -> click(122, 114);
            case 145 -> click(318, 211);
            case 147 -> click(64, 211);
            case 149 -> click(64, 211);
            case 155 -> shot(client, "4_blackjack_bet");
            case 160 -> click(386, 211);
            // The dealer's hands, frame by frame through the first cards.
            case 162 -> shot(client, "5a_deal");
            case 163 -> shot(client, "5b_deal");
            case 164 -> shot(client, "5c_deal");
            case 165 -> shot(client, "5d_deal");
            case 167 -> shot(client, "5e_deal");
            case 170 -> shot(client, "5f_deal");
            case 177 -> shot(client, "5_blackjack_dealing");
            case 200 -> shot(client, "6_blackjack_play");
            // Hit: a 4 makes 21; the dealer turns over a 7 and draws a 10.
            case 205 -> click(142, 211);
            case 222 -> shot(client, "7_blackjack_dealer");
            case 270 -> shot(client, "8_blackjack_result");
            // Roulette: 25 on 17, red and the second dozen; 5 on 20 and 14; spin. The wheel says 17.
            case 275 -> casino.keyPressed(GLFW.GLFW_KEY_ESCAPE, 0, 0);
            case 280 -> click(306, 114);
            case 285 -> click(264, 148);
            case 287 -> click(294, 64);
            case 289 -> click(286, 120);
            case 291 -> click(302, 104);
            case 293 -> click(240, 148);
            case 295 -> click(318, 64);
            case 297 -> click(270, 84);
            case 305 -> shot(client, "9_roulette_bets");
            case 310 -> click(372, 173);
            case 335 -> shot(client, "10_roulette_spinning");
            case 430 -> shot(client, "11_roulette_result");
            case 440 -> {
                client.setScreen(null);
                client.player.getInventory().selectedSlot = 0;
                HandheldPhone.show(new CasinoHandheldView());
            }
            case 480 -> shot(client, "12_in_hand");
            case 490 -> client.scheduleStop();
            default -> {
            }
        }
    }

    private void setUpWorld(MinecraftServer server, UUID self) {
        ServerPlayerEntity player = server.getPlayerManager().getPlayer(self);
        BankServer.change(server, self, 500, "deposit", "", "");
        player.getInventory().setStack(0, new ItemStack(PhoneItems.PHONE));
        player.getServerWorld().setTimeOfDay(6000);
        // A hand worth showing: K 7 against a 6, hit to 21, the dealer busts.
        CasinoServer.stackShoe(self, Shoe.stacked(Cards.of(13, Cards.SPADES), Cards.of(6, Cards.HEARTS),
                Cards.of(7, Cards.DIAMONDS), Cards.of(7, Cards.CLUBS), Cards.of(4, Cards.CLUBS), Cards.of(10, Cards.HEARTS)));
        CasinoServer.wheel = () -> 17;
    }

    private static void shot(MinecraftClient client, String name) {
        ScreenshotRecorder.saveScreenshot(client.runDirectory, name + ".png", client.getFramebuffer(),
                message -> System.out.println("DEMO " + message.getString()));
    }
}
