package com.tsomain;

import com.tsomain.mixin.PlayerAccessor;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class Trailer {
    public static boolean running;
    public static int t;
    public static OtherClientPlayerEntity actor;
    public static final WardenEntity[] wardens = new WardenEntity[10];
    public static Vec3d origin;
    private static Vec3d fwd, right;
    private static float yaw;
    private static ClientWorld world;
    private static Perspective oldView;

    public static void start() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        stop();
        world = mc.world;
        origin = mc.player.getPos();
        yaw = mc.player.getYaw();
        double rad = Math.toRadians(yaw);
        fwd = new Vec3d(-Math.sin(rad), 0, Math.cos(rad));
        right = new Vec3d(-fwd.z, 0, fwd.x);

        actor = new OtherClientPlayerEntity(world, mc.player.getGameProfile());
        actor.getDataTracker().set(PlayerAccessor.tsomain$modelParts(), (byte) 127);
        place(actor, origin, yaw);
        actor.resetPosition();
        world.addPlayer(-9000, actor);

        for (int i = 0; i < 10; i++) {
            WardenEntity w = new WardenEntity(EntityType.WARDEN, world);
            place(w, wardenPos(i, 0), yaw + 180);
            w.resetPosition();
            world.addEntity(-9001 - i, w);
            wardens[i] = w;
        }
        oldView = mc.options.getPerspective();
        mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        t = 0;
        running = true;
    }

    public static void stop() {
        if (!running) return;
        running = false;
        MinecraftClient mc = MinecraftClient.getInstance();
        mc.options.setPerspective(oldView);
        removeAll();
        actor = null;
    }

    private static void removeAll() {
        if (actor != null) world.removeEntity(actor.getId(), Entity.RemovalReason.DISCARDED);
        removeWardens();
    }

    private static void removeWardens() {
        for (int i = 0; i < 10; i++) {
            if (wardens[i] != null) world.removeEntity(wardens[i].getId(), Entity.RemovalReason.DISCARDED);
            wardens[i] = null;
        }
    }

    public static Vec3d at(double f, double r, double up) {
        return origin.add(fwd.multiply(f)).add(right.multiply(r)).add(0, up, 0);
    }

    private static Vec3d ground(Vec3d p) {
        BlockPos.Mutable pos = new BlockPos.Mutable();
        for (int dy = 4; dy >= -6; dy--) {
            pos.set(p.x, origin.y + dy, p.z);
            BlockState below = world.getBlockState(pos.down());
            if (!below.getCollisionShape(world, pos.down()).isEmpty()
                    && world.getBlockState(pos).getCollisionShape(world, pos).isEmpty()) {
                return new Vec3d(p.x, pos.getY(), p.z);
            }
        }
        return p;
    }

    private static Vec3d wardenPos(int i, int time) {
        double march = Math.min(1, Math.max(0, (time - 40) / 230.0));
        double f = 13 + (i % 2) * 3 - march * 6;
        double r = (i - 4.5) * 1.7;
        return ground(at(f, r, 0));
    }

    private static void place(LivingEntity e, Vec3d p, float y) {
        e.prevX = e.lastRenderX = e.getX();
        e.prevY = e.lastRenderY = e.getY();
        e.prevZ = e.lastRenderZ = e.getZ();
        e.setPosition(p.x, p.y, p.z);
        e.prevYaw = e.getYaw();
        e.prevBodyYaw = e.bodyYaw;
        e.prevHeadYaw = e.headYaw;
        e.setYaw(y);
        e.bodyYaw = y;
        e.headYaw = y;
    }

    private static void sound(SoundEvent s, float pitch) {
        MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(s, pitch, 1.0f));
    }

    public static void tick() {
        if (!running) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world != world || mc.player == null) {
            running = false;
            mc.options.setPerspective(oldView);
            actor = null;
            return;
        }
        if (mc.isPaused()) return;
        KeyBinding.unpressAll();
        t++;

        for (int i = 0; i < 10; i++) {
            WardenEntity w = wardens[i];
            if (w == null) continue;
            place(w, wardenPos(i, t), yaw + 180);
            if (t > 40 && t < 270) w.limbAnimator.updateLimbs(0.6f, 0.5f);
        }

        if (t >= 450 && t < 520) {
            int hit = (t - 450) / 7;
            WardenEntity w = wardens[hit % 10];
            if (w != null) {
                double side = hit % 2 == 0 ? 1.8 : -1.8;
                Vec3d p = w.getPos().add(right.multiply(side));
                place(actor, p, yaw + (side > 0 ? 90 : -90));
                if ((t - 450) % 7 == 0) {
                    actor.resetPosition();
                    w.hurtTime = w.maxHurtTime = 10;
                    world.addParticle(ParticleTypes.SWEEP_ATTACK, w.getX(), w.getY() + 1.5, w.getZ(), 0, 0, 0);
                    for (int k = 0; k < 12; k++) {
                        world.addParticle(ParticleTypes.CRIT, w.getX(), w.getY() + 1.5, w.getZ(),
                                Math.random() - 0.5, Math.random() - 0.5, Math.random() - 0.5);
                    }
                    sound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 0.8f + (float) Math.random() * 0.6f);
                }
            }
        } else if (t == 520) {
            place(actor, origin, yaw);
            actor.resetPosition();
        }

        if (t > 40 && t < 200 && t % 20 == 0) sound(SoundEvents.ENTITY_WARDEN_HEARTBEAT, 1f);
        if (t == 140) sound(SoundEvents.ENTITY_WARDEN_ROAR, 0.8f);
        if (t == 185) sound(SoundEvents.ENTITY_WARDEN_NEARBY_CLOSEST, 0.6f);
        if (t == 270) sound(SoundEvents.BLOCK_END_PORTAL_SPAWN, 0.8f);
        if (t == 390) sound(SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 0.6f);
        if (t == 525 || t == 532) sound(SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, 0.6f);
        if (t == 548) {
            sound(SoundEvents.BLOCK_GLASS_BREAK, 0.5f);
            removeWardens();
        }
        if (t == 575) sound(SoundEvents.ENTITY_WARDEN_HEARTBEAT, 0.5f);
        if (t >= 680) stop();
    }
}
