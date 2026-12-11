package io.github.efkrdnz.maidlink.client.messages;

import io.github.efkrdnz.blocksocial.client.api.PhoneCalls;
import io.github.efkrdnz.blocksocial.client.call.CallScreen;
import io.github.efkrdnz.blocksocial.client.call.Calls;
import io.github.efkrdnz.blocksocial.client.call.VideoCall;
import io.github.efkrdnz.blocktech.client.CameraFeed;
import io.github.efkrdnz.maidlink.client.MaidChats;
import io.github.efkrdnz.maidlink.client.MaidDirectory;
import io.github.efkrdnz.maidlink.client.MaidEntry;
import io.github.efkrdnz.maidlink.client.MaidListScreen;
import io.github.efkrdnz.maidlink.client.MaidSounds;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.jetbrains.annotations.Nullable;

/**
 * Maids on the phone's calls: calling one from Messages is a call like any other, with the
 * same screen, bar and keys. She picks up after a couple of rings. On a video call her picture
 * is the world seen from a phone held up in front of her (or, flipped, through her eyes). She
 * can't hear you, so you type, and her answers show as subtitles.
 */
public final class MaidPhoneCalls implements PhoneCalls.Callee {
    /** Call ids of maids: this, then her UUID. */
    public static final String PREFIX = "maidlink:";
    /** How long she lets it ring. */
    private static final long RING_MS = 2400;
    /** How long a subtitle stays up. */
    private static final long SUBTITLE_MS = 9000;
    /** How far in front of her face the phone is held, in blocks. */
    private static final double LENS_DISTANCE = 2.6;

    private static final MaidPhoneCalls INSTANCE = new MaidPhoneCalls();

    /** The maid being called, and when it started ringing; null when no maid call is on. */
    @Nullable
    private String ringing;
    private long ringingSince;
    @Nullable
    private String talking;
    private long talkingSince;
    private float smoothYaw = Float.NaN;
    private double smoothDistance = LENS_DISTANCE;
    private long lastFrame;
    private boolean lastFront = true;

    private MaidPhoneCalls() {
    }

    public static void register() {
        PhoneCalls.register(INSTANCE);
        ClientTickEvents.END_CLIENT_TICK.register(client -> INSTANCE.tick());
        // Her picture is the world, behind the call screen: keep it up while that screen is open.
        CameraFeed.addHost(screen -> screen instanceof CallScreen && Calls.callee() == INSTANCE);
    }

    public static String peer(MaidEntry maid) {
        return PREFIX + maid.id();
    }

    /** Calls her, or shows the call with her that's already on. */
    public static void call(Screen parent, MaidEntry maid, boolean video) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!PhoneCalls.inCallWith(peer(maid))) {
            if (!PhoneCalls.canCall()) {
                // On another call: show that one.
                client.setScreen(new CallScreen(parent));
                return;
            }
            PhoneCalls.call(peer(maid), maid.name(), video);
        }
        client.setScreen(new CallScreen(parent));
    }

    /** Whether you're on a call with her that she has answered. */
    public static boolean onCallWith(String maidId) {
        return PhoneCalls.talkingWith(PREFIX + maidId);
    }

    private static String maidId(String peer) {
        return peer.substring(PREFIX.length());
    }

    private static MaidEntry maid(String peer) {
        MaidEntry maid = MaidDirectory.find(maidId(peer));
        return maid != null ? maid : MaidEntry.away(maidId(peer), Calls.name());
    }

    private static MaidChats.Conversation chat(String peer) {
        return MaidChats.get(maidId(peer), maid(peer).name());
    }

    @Override
    public boolean handles(String peer) {
        return peer.startsWith(PREFIX);
    }

    @Override
    public void dial(String peer, boolean video) {
        ringing = peer;
        ringingSince = System.currentTimeMillis();
        talking = null;
        smoothYaw = Float.NaN;
        lastFront = true;
    }

    private void tick() {
        if (ringing != null && System.currentTimeMillis() - ringingSince >= RING_MS) {
            String peer = ringing;
            ringing = null;
            if (!PhoneCalls.inCallWith(peer)) {
                return;
            }
            talking = peer;
            talkingSince = System.currentTimeMillis();
            PhoneCalls.answered(peer);
            MaidChats.prompt(chat(peer), "(You picked up your master's "
                    + (VideoCall.isVideoCall() ? "video" : "phone")
                    + " call. Greet them in a sentence, in character.)", true);
        }
        if (talking != null && !PhoneCalls.inCallWith(talking)) {
            talking = null; // Ended some other way, such as leaving the world.
        }
    }

    @Override
    public void hungUp(String peer) {
        if (peer.equals(talking)) {
            long seconds = Math.max(0, (System.currentTimeMillis() - talkingSince) / 1000);
            MaidChats.note(chat(peer), Text.translatable("maidlink.call.ended",
                    String.format("%d:%02d", seconds / 60, seconds % 60)).getString());
        }
        ringing = null;
        talking = null;
        CameraFeed.stop();
    }

    @Override
    public void drawFace(DrawContext ctx, String peer, int x, int y, int size) {
        MaidEntry maid = maid(peer);
        MaidListScreen.drawAvatar(ctx, maid, maid.onClient(), x, y, size, x + size / 2, y);
    }

    @Override
    public boolean typing(String peer) {
        return true;
    }

    @Override
    public void say(String peer, String text) {
        MaidSounds.sent();
        MaidChats.send(chat(peer), text, true);
    }

    @Override
    public boolean thinking(String peer) {
        return chat(peer).waiting;
    }

    @Nullable
    @Override
    public String subtitle(String peer) {
        MaidChats.Conversation chat = chat(peer);
        if (chat.error != null) {
            return chat.error.getString();
        }
        long now = System.currentTimeMillis();
        if (chat.lastReply.isEmpty() || now - chat.lastReplyAt > SUBTITLE_MS || chat.lastReplyAt < talkingSince) {
            return null;
        }
        return chat.lastReply;
    }

    @Nullable
    @Override
    public Text noVideo(String peer) {
        MaidEntry maid = maid(peer);
        return Text.translatable(maid.live() ? "maidlink.call.no_video" : "maidlink.call.no_video_far");
    }

    @Override
    public boolean drawSelf(DrawContext ctx, int x, int y, int w, int h) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null) {
            return false;
        }
        ctx.fillGradient(x, y, x + w, y + h, 0xFF5A6A8A, 0xFF2A3040);
        ctx.enableScissor(x, y, x + w, y + h);
        // Head to feet, standing in the middle of the picture, however big it is.
        int scale = Math.round(Math.min(w * 0.62f, h * 0.36f));
        InventoryScreen.drawEntity(ctx, x, y, x + w, y + h, scale, 0.0625f, x + w / 2f, y + h / 2f, client.player);
        ctx.disableScissor();
        return true;
    }

    // ---- Her picture ---------------------------------------------------------------------

    @Override
    public boolean showVideo(String peer, float delta) {
        Entity entity = maid(peer).onClient();
        if (entity == null) {
            CameraFeed.stop();
            return false;
        }
        long now = System.currentTimeMillis();
        float frameSeconds = lastFrame == 0 ? 0.016f : Math.min(0.2f, (now - lastFrame) / 1000f);
        lastFrame = now;
        aim(entity, delta, frameSeconds, VideoCall.selfie());
        return CameraFeed.active();
    }

    @Override
    public void hideVideo(String peer) {
        CameraFeed.stop();
        lastFrame = 0;
    }

    /**
     * Points the feed at her: a phone held up in front of her face looking back at her (her
     * front camera), or out of her eyes (flipped).
     */
    private void aim(Entity entity, float delta, float frameSeconds, boolean front) {
        if (front != lastFront) {
            lastFront = front;
            smoothYaw = Float.NaN;
        }
        float headYaw = entity instanceof LivingEntity living
                ? MathHelper.lerpAngleDegrees(delta, living.prevHeadYaw, living.headYaw) : entity.getYaw(delta);
        if (Float.isNaN(smoothYaw)) {
            smoothYaw = headYaw;
        }
        // Follows her head, but gently: a hand-held phone, not a camera bolted to her face.
        float follow = 1 - (float) Math.exp(-frameSeconds * 4);
        smoothYaw += MathHelper.wrapDegrees(headYaw - smoothYaw) * follow;
        double eyeHeight = entity.getStandingEyeHeight();
        if (entity instanceof TameableEntity tame && tame.isInSittingPose()) {
            eyeHeight -= 0.45; // Sitting maids are drawn lower than their hitbox says.
        }
        Vec3d eye = entity.getLerpedPos(delta).add(0, eyeHeight, 0);
        if (!front) {
            Vec3d forward = Vec3d.fromPolar(0, headYaw);
            CameraFeed.followAt(entity, eye.add(forward.multiply(0.25)), headYaw, entity.getPitch(delta), 1);
            return;
        }
        Vec3d forward = Vec3d.fromPolar(0, smoothYaw);
        // Don't put the phone inside a wall: hold it closer if something is in the way.
        double distance = LENS_DISTANCE;
        Vec3d far = eye.add(forward.multiply(LENS_DISTANCE + 0.3));
        BlockHitResult hit = entity.getWorld().raycast(new RaycastContext(eye, far, RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE, entity));
        if (hit.getType() == HitResult.Type.BLOCK) {
            distance = Math.max(0.5, hit.getPos().distanceTo(eye) - 0.35);
        }
        smoothDistance += (distance - smoothDistance) * (distance < smoothDistance ? 1 : follow);
        // Held a little above her eyes, looking down at her face and shoulders: a selfie angle.
        Vec3d lens = eye.add(forward.multiply(smoothDistance)).add(0, 0.2, 0);
        float pitch = (float) Math.toDegrees(Math.atan2(0.3, smoothDistance));
        CameraFeed.look(entity, lens, smoothYaw + 180, pitch, 1);
    }
}
