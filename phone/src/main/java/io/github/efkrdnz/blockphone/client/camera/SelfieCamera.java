package io.github.efkrdnz.blockphone.client.camera;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.RaycastContext;

/**
 * The selfie view: the phone held out at arm's length in front of your face, a little to
 * the side of the hand holding it, looking back at you. Turning your head swings the phone
 * around you, and your arm stays pointed at the lens.
 */
public final class SelfieCamera {
    /*
     * The phone is the camera, held in the hand at the end of the arm, as in a real selfie:
     * the lens sits just past the hand, so the arm reaches into the picture from a lower corner.
     * The shoulder is about 0.33 blocks below the eyes and 0.3 to the side; an arm is 0.7 blocks
     * long. These place the lens about 0.8 blocks from the shoulder, in front of the face.
     */
    /** How far in front of the eyes the phone is held, in blocks. */
    private static final double REACH = 0.72;
    /** How far the phone sits to the side of the holding hand, in blocks (about shoulder width). */
    private static final double SIDE = 0.30;
    /** How far the phone is raised above the eyes, in blocks. */
    private static final double RAISE = 0.05;
    /**
     * The hand ends this far below the lens, and {@link #HAND_OUT} further out to the side, so
     * the forearm passes just outside the picture and only the upper arm shows in the corner.
     */
    private static final double HAND_DROP = 0.22;
    private static final double HAND_OUT = 0.12;
    /** Angles that point the arm from the shoulder at the hand's spot. */
    private static final float ARM_RAISE = (float) Math.atan2(0.33 + RAISE - HAND_DROP, REACH);
    private static final float ARM_OUT = (float) Math.atan2(HAND_OUT, REACH);
    /** Keeps the view out of walls when the phone would be inside one. */
    private static final double WALL_MARGIN = 0.15;
    /** Field of view of the front camera: wide, so head, shoulders and some background fit. */
    public static final double FOV = 90.0;

    /** Direction from the eyes to the lens, in world degrees, from the latest {@link #place}. */
    private static float gazeYaw;
    private static float gazePitch;

    private SelfieCamera() {
    }

    public record View(Vec3d pos, float yaw, float pitch) {
    }

    /** Whether {@code entity} is the local player taking a selfie. */
    public static boolean isSelfieTaker(Entity entity) {
        return CameraMode.isSelfieActive() && entity == MinecraftClient.getInstance().player;
    }

    /** Where the camera goes for this frame. */
    public static View place(BlockView world, Entity player, float tickDelta) {
        float yaw = player.getYaw(tickDelta);
        float pitch = player.getPitch(tickDelta);
        if (player instanceof LivingEntity living) {
            // Square the shoulders to the camera: normally the body lags up to 50 degrees behind
            // the head, which would swing the shoulder (and the arm) away from the lens.
            living.setBodyYaw(yaw);
            living.prevBodyYaw = yaw;
            living.setHeadYaw(yaw);
            living.prevHeadYaw = yaw;
        }
        Vec3d eye = player.getCameraPosVec(tickDelta);
        Vec3d look = Vec3d.fromPolar(pitch, yaw);
        // Horizontal vector to the player's right (Minecraft yaw: 0 = south, 90 = west).
        Vec3d right = Vec3d.fromPolar(0.0F, yaw + 90.0F);
        double side = player instanceof LivingEntity living && living.getMainArm() == Arm.LEFT ? -SIDE : SIDE;
        Vec3d phone = eye.add(look.multiply(REACH)).add(right.multiply(side)).add(0, RAISE, 0);

        // Pull the phone in if a block is in the way, as the vanilla third-person camera does.
        BlockHitResult hit = world.raycast(new RaycastContext(eye, phone, RaycastContext.ShapeType.VISUAL,
                RaycastContext.FluidHandling.NONE, player));
        if (hit.getType() != HitResult.Type.MISS) {
            Vec3d toPhone = phone.subtract(eye);
            double distance = Math.max(0.2, hit.getPos().distanceTo(eye) - WALL_MARGIN);
            phone = eye.add(toPhone.normalize().multiply(distance));
        }

        // The player looks into the lens: remember the direction for the head pose.
        Vec3d toLens = phone.subtract(eye);
        gazeYaw = (float) (MathHelper.atan2(toLens.z, toLens.x) * (180.0 / Math.PI)) - 90.0F;
        gazePitch = (float) -(MathHelper.atan2(toLens.y, Math.sqrt(toLens.x * toLens.x + toLens.z * toLens.z)) * (180.0 / Math.PI));

        // Look back at the face.
        Vec3d toFace = eye.subtract(phone);
        double horizontal = Math.sqrt(toFace.x * toFace.x + toFace.z * toFace.z);
        float viewYaw = (float) (MathHelper.atan2(toFace.z, toFace.x) * (180.0 / Math.PI)) - 90.0F;
        float viewPitch = (float) -(MathHelper.atan2(toFace.y, horizontal) * (180.0 / Math.PI));
        return new View(phone, viewYaw, viewPitch);
    }

    /**
     * Poses the selfie: the holding arm out toward the phone, and the head turned to look
     * straight into the lens whichever way the phone is held.
     */
    public static void pose(BipedEntityModel<?> model, LivingEntity player) {
        poseArm(model, player);
        // The body faces the player's yaw (see place), so the head turns relative to that.
        model.head.yaw = MathHelper.wrapDegrees(gazeYaw - player.getYaw()) * MathHelper.RADIANS_PER_DEGREE;
        model.head.pitch = gazePitch * MathHelper.RADIANS_PER_DEGREE;
        model.head.roll = 0.0F;
        model.hat.copyTransform(model.head);
    }

    /** Points the holding arm at the phone, like the vanilla bow pose but raised toward face height. */
    private static void poseArm(BipedEntityModel<?> model, LivingEntity player) {
        boolean right = player.getMainArm() == Arm.RIGHT;
        var arm = right ? model.rightArm : model.leftArm;
        arm.pitch = model.head.pitch - (float) (Math.PI / 2) - ARM_RAISE;
        // Positive yaw turns an arm toward the player's right: outward for the right arm.
        arm.yaw = model.head.yaw + (right ? ARM_OUT : -ARM_OUT);
        arm.roll = 0.0F;
    }

    /**
     * The stack drawn in the holding hand: nothing, because the phone is the camera itself and
     * anything held would sit right on the lens.
     */
    public static ItemStack heldStack() {
        return ItemStack.EMPTY;
    }
}
