package io.github.efkrdnz.blockcasino.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.village.VillagerProfession;
import net.minecraft.village.VillagerType;
import net.minecraft.village.VillagerData;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The blackjack dealer: a real villager model drawn in the screen. It looks where the cards go
 * and shakes its head when the player wins. Only on this client: the server never knows it.
 */
final class Dealer {
    private VillagerEntity villager;
    private float yaw;
    private float pitch;
    private float targetYaw;
    private float targetPitch;
    private int age;

    /** Looks towards a point: {@code side} from -1 (far left) to 1 (far right), {@code down} 0 to 1. */
    void lookAt(float side, float down) {
        targetYaw = MathHelper.clamp(side, -1, 1) * 38;
        targetPitch = 4 + MathHelper.clamp(down, 0, 1) * 34;
    }

    /** Shakes its head "no", as villagers do. */
    void shakeHead() {
        if (villager != null) {
            villager.setHeadRollingTimeLeft(30);
        }
    }

    void tick() {
        age++;
        if (villager != null) {
            villager.age = age;
            if (villager.getHeadRollingTimeLeft() > 0) {
                villager.setHeadRollingTimeLeft(villager.getHeadRollingTimeLeft() - 1);
            }
        }
    }

    /** Draws the villager with its feet at (x, feet), {@code height} pixels tall. */
    void draw(DrawContext ctx, float x, float feet, float height, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            return;
        }
        if (villager == null || villager.getWorld() != client.world) {
            villager = new VillagerEntity(EntityType.VILLAGER, client.world);
            // The librarian's red and gold cap makes a good croupier's hat.
            villager.setVillagerData(new VillagerData(VillagerType.PLAINS, VillagerProfession.LIBRARIAN, 1));
        }
        // Ease the head towards where it should look.
        float k = Math.min(1, 0.18f * (1 + delta));
        yaw += (targetYaw - yaw) * k;
        pitch += (targetPitch - pitch) * k;
        float sway = MathHelper.sin((age + delta) * 0.05f) * 3;
        villager.bodyYaw = 180;
        villager.prevBodyYaw = 180;
        villager.headYaw = 180 + yaw + sway;
        villager.prevHeadYaw = villager.headYaw;
        villager.setYaw(180);
        villager.setPitch(pitch);
        villager.prevPitch = pitch;
        float size = height / villager.getHeight();
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI);
        InventoryScreen.drawEntity(ctx, x, feet - height / 2, size,
                new Vector3f(0, villager.getHeight() / 2, 0), rotation, null, villager);
    }
}
