package com.example.visualclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;

import java.util.ArrayList;
import java.util.List;

/**
 * Client-only fake entities and effects. They exist only in your ClientLevel; the server
 * never hears about them and other players can't see them.
 */
public class FakeEntities {
    public static final String[] MOBS = {"SKELETON", "ZOMBIE", "CREEPER", "WITHER_SKELETON", "SPIDER", "ENDERMAN"};
    private static final List<Entity> FAKES = new ArrayList<>();
    private static int nextId = -100000; // negative ids avoid colliding with server entity ids

    public static String nextMob(String cur) {
        for (int i = 0; i < MOBS.length; i++) if (MOBS[i].equals(cur)) return MOBS[(i + 1) % MOBS.length];
        return MOBS[0];
    }

    private static EntityType<?> typeOf(String name) {
        return switch (name) {
            case "ZOMBIE" -> EntityType.ZOMBIE;
            case "CREEPER" -> EntityType.CREEPER;
            case "WITHER_SKELETON" -> EntityType.WITHER_SKELETON;
            case "SPIDER" -> EntityType.SPIDER;
            case "ENDERMAN" -> EntityType.ENDERMAN;
            default -> EntityType.SKELETON;
        };
    }

    /** Spawn one fake mob, 'dist' blocks ahead and 'side' blocks to the right. */
    private static void spawn(Minecraft mc, EntityType<?> type, double dist, double side) {
        ClientLevel level = mc.level;
        if (level == null || mc.player == null) return;
        Entity e = type.create(level, EntitySpawnReason.COMMAND);
        if (e == null) return;
        var look = mc.player.getLookAngle();
        double fx = look.x, fz = look.z;
        double len = Math.max(0.001, Math.hypot(fx, fz));
        fx /= len; fz /= len;
        double rx = -fz, rz = fx; // perpendicular
        e.setPos(mc.player.getX() + fx * dist + rx * side, mc.player.getY(), mc.player.getZ() + fz * dist + rz * side);
        e.setYRot(mc.player.getYRot() + 180f);
        e.setId(nextId--);
        level.addEntity(e);
        FAKES.add(e);
    }

    public static void spawnSelected(Minecraft mc) {
        spawn(mc, typeOf(VisualConfig.INSTANCE.mobType), 3, 0);
    }

    public static void spawnParade(Minecraft mc) {
        EntityType<?> t = typeOf(VisualConfig.INSTANCE.mobType);
        for (int i = -2; i <= 2; i++) spawn(mc, t, 4, i * 1.6);
    }

    public static void fakeExplosion(Minecraft mc) {
        if (mc.level == null || mc.player == null) return;
        var look = mc.player.getLookAngle();
        double x = mc.player.getX() + look.x * 5, y = mc.player.getY() + 1, z = mc.player.getZ() + look.z * 5;
        mc.level.addParticle(ParticleTypes.EXPLOSION_EMITTER, x, y, z, 0, 0, 0);
        for (int i = 0; i < 40; i++) {
            mc.level.addParticle(ParticleTypes.CLOUD, x, y, z,
                (Math.random() - 0.5) * 0.6, Math.random() * 0.5, (Math.random() - 0.5) * 0.6);
        }
    }

    public static void clearAll() {
        for (Entity e : FAKES) e.discard();
        FAKES.clear();
    }
}
