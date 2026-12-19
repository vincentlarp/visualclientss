package com.example.visualclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

/** Orbiting particle aura around the local player. Particles are client-only. */
public class AuraManager {
    public static final String[] STYLES = {
        "END_ROD", "FLAME", "HEART", "SNOWFLAKE", "PORTAL", "ENCHANT",
        "SOUL_FIRE_FLAME", "GLOW", "ELECTRIC_SPARK", "CHERRY_LEAVES"
    };
    private static double angle = 0;

    public static ParticleOptions styleToParticle(String s) {
        return switch (s) {
            case "FLAME" -> ParticleTypes.FLAME;
            case "HEART" -> ParticleTypes.HEART;
            case "SNOWFLAKE" -> ParticleTypes.SNOWFLAKE;
            case "PORTAL" -> ParticleTypes.PORTAL;
            case "ENCHANT" -> ParticleTypes.ENCHANT;
            case "SOUL_FIRE_FLAME" -> ParticleTypes.SOUL_FIRE_FLAME;
            case "GLOW" -> ParticleTypes.GLOW;
            case "ELECTRIC_SPARK" -> ParticleTypes.ELECTRIC_SPARK;
            case "CHERRY_LEAVES" -> ParticleTypes.CHERRY_LEAVES;
            default -> ParticleTypes.END_ROD;
        };
    }

    public static String next(String cur) {
        for (int i = 0; i < STYLES.length; i++) if (STYLES[i].equals(cur)) return STYLES[(i + 1) % STYLES.length];
        return STYLES[0];
    }

    public static String pretty(String s) {
        return s.toLowerCase().replace('_', ' ');
    }

    public static void tick(Minecraft mc) {
        VisualConfig c = VisualConfig.INSTANCE;
        if (!c.auraEnabled || mc.level == null || mc.player == null) return;
        LocalPlayer p = mc.player;
        ParticleOptions type = styleToParticle(c.auraStyle);
        angle += c.auraSpeed;
        for (int i = 0; i < c.auraDensity; i++) {
            double a = angle + i * (Math.PI * 2 / Math.max(1, c.auraDensity));
            double x = p.getX() + Math.cos(a) * c.auraRadius;
            double z = p.getZ() + Math.sin(a) * c.auraRadius;
            double y = p.getY() + 0.1 + (Math.sin(angle * 2 + i) * 0.5 + 0.5) * p.getBbHeight();
            mc.level.addParticle(type, x, y, z, 0, 0.01, 0);
        }
    }
}
