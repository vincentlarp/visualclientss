package com.example.visualclient;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

/** Small info overlay: coordinates, FPS, facing direction. */
public class VisualHud {
    private static long last = System.nanoTime();
    private static int frames = 0, fps = 0;

    public static void register() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("visualclient", "info"), (g, dt) -> render(g));
    }

    private static void render(GuiGraphics g) {
        VisualConfig c = VisualConfig.INSTANCE;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (!c.hudEnabled || p == null) return;

        frames++;
        long now = System.nanoTime();
        if (now - last >= 1_000_000_000L) { fps = frames; frames = 0; last = now; }

        List<String> lines = new ArrayList<>();
        if (c.hudCoords) lines.add(String.format("XYZ  %.1f  %.1f  %.1f", p.getX(), p.getY(), p.getZ()));
        if (c.hudDirection) lines.add("Facing  " + p.getDirection().getName());
        if (c.hudFps) lines.add("FPS  " + fps);
        if (lines.isEmpty()) return;

        int w = 0;
        for (String s : lines) w = Math.max(w, mc.font.width(s));
        int accent = c.accentArgb();
        g.fill(4, 4, 4 + w + 10, 4 + lines.size() * 11 + 6, 0x99101020);
        g.fill(4, 4, 6, 4 + lines.size() * 11 + 6, accent);
        for (int i = 0; i < lines.size(); i++) {
            g.drawString(mc.font, lines.get(i), 10, 7 + i * 11, 0xFFFFFFFF);
        }
    }
}
