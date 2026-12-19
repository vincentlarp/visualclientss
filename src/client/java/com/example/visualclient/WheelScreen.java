package com.example.visualclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

/** Hold-to-open radial wheel. Move the mouse toward a slice and release the key to select. */
public class WheelScreen extends Screen {
    private record Slice(Supplier<String> label, Runnable action) {}

    private final Slice[] slices;
    private int hovered = -1;

    public WheelScreen() {
        super(Component.literal("Visual Wheel"));
        VisualConfig c = VisualConfig.INSTANCE;
        Minecraft mc = Minecraft.getInstance();
        slices = new Slice[] {
            new Slice(() -> "Aura " + (c.auraEnabled ? "ON" : "OFF"), () -> c.auraEnabled = !c.auraEnabled),
            new Slice(() -> AuraManager.pretty(c.auraStyle), () -> c.auraStyle = AuraManager.next(c.auraStyle)),
            new Slice(() -> "Ambient: " + c.ambientStyle.toLowerCase(), () -> c.ambientStyle = EffectsManager.nextAmbient(c.ambientStyle)),
            new Slice(() -> "Trail " + (c.trailEnabled ? "ON" : "OFF"), () -> c.trailEnabled = !c.trailEnabled),
            new Slice(() -> "Spawn " + AuraManager.pretty(c.mobType), () -> FakeEntities.spawnSelected(mc)),
            new Slice(() -> "Mob type", () -> c.mobType = FakeEntities.nextMob(c.mobType)),
            new Slice(() -> "Parade", () -> FakeEntities.spawnParade(mc)),
            new Slice(() -> "Explosion", () -> FakeEntities.fakeExplosion(mc)),
            new Slice(() -> "Clear fakes", FakeEntities::clearAll),
            new Slice(() -> "Settings", () -> mc.setScreen(new SettingsScreen())),
        };
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        int accent = VisualConfig.INSTANCE.accentArgb();
        int cx = width / 2, cy = height / 2, r = 125;
        g.fill(0, 0, width, height, 0x88000000);
        double dx = mx - cx, dy = my - cy;
        hovered = Math.hypot(dx, dy) > 20 ? sliceAt(dx, dy) : -1;

        for (int i = 0; i < slices.length; i++) {
            double a = Math.PI * 2 * i / slices.length - Math.PI / 2;
            int x = cx + (int) (Math.cos(a) * r), y = cy + (int) (Math.sin(a) * r);
            int w = 36, h = 12;
            boolean on = i == hovered;
            g.fill(x - w, y - h, x + w, y + h, on ? accent : 0xCC202028);
            g.fill(x - w, y + h - 2, x + w, y + h, accent);
            g.drawCenteredString(font, slices[i].label.get(), x, y - 4, on ? 0xFF000000 : 0xFFFFFFFF);
        }
        g.drawCenteredString(font, hovered >= 0 ? "Release to select" : "Visual Wheel", cx, cy - 4, 0xFFFFFFFF);
    }

    private int sliceAt(double dx, double dy) {
        double ang = Math.atan2(dy, dx) + Math.PI / 2;
        if (ang < 0) ang += Math.PI * 2;
        return (int) Math.round(ang / (Math.PI * 2 / slices.length)) % slices.length;
    }

    /** Called when the wheel key is released. */
    public void confirm() {
        int pick = hovered;
        onClose();
        if (pick >= 0) { slices[pick].action.run(); VisualConfig.save(); }
    }

    @Override public boolean isPauseScreen() { return false; }
}
