package com.example.visualclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;

/** Ambient world particles (fireflies, snow, ash, leaves) and footstep trails. Client-only. */
public class EffectsManager {
    public static final String[] AMBIENT = {"OFF", "FIREFLIES", "SNOW", "ASH", "LEAVES"};

    public static String nextAmbient(String cur) {
        for (int i = 0; i < AMBIENT.length; i++) if (AMBIENT[i].equals(cur)) return AMBIENT[(i + 1) % AMBIENT.length];
        return AMBIENT[0];
    }

    private static double rnd(double range) { return (Math.random() - 0.5) * 2 * range; }

    public static void tick(Minecraft mc) {
        VisualConfig c = VisualConfig.INSTANCE;
        if (mc.level == null || mc.player == null) return;
        ClientLevel level = mc.level;
        LocalPlayer p = mc.player;

        if (c.trailEnabled) {
            var dm = p.getDeltaMovement();
            if (dm.x * dm.x + dm.z * dm.z > 0.002) {
                level.addParticle(AuraManager.styleToParticle(c.trailStyle), p.getX(), p.getY() + 0.1, p.getZ(), 0, 0.02, 0);
            }
        }

        if (!"OFF".equals(c.ambientStyle) && p.tickCount % 2 == 0) {
            for (int i = 0; i < c.ambientDensity; i++) {
                double x = p.getX() + rnd(12), z = p.getZ() + rnd(12);
                double low = p.getY() + Math.random() * 5 - 1;
                double high = p.getY() + 4 + Math.random() * 5;
                switch (c.ambientStyle) {
                    case "FIREFLIES" -> level.addParticle(ParticleTypes.GLOW, x, low, z, rnd(0.02), rnd(0.02), rnd(0.02));
                    case "SNOW" -> level.addParticle(ParticleTypes.SNOWFLAKE, x, high, z, rnd(0.02), -0.05, rnd(0.02));
                    case "ASH" -> level.addParticle(ParticleTypes.ASH, x, low, z, rnd(0.02), -0.01, rnd(0.02));
                    case "LEAVES" -> level.addParticle(ParticleTypes.CHERRY_LEAVES, x, high, z, rnd(0.02), -0.03, rnd(0.02));
                    default -> { }
                }
            }
        }
    }
}
