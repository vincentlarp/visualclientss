package com.example.visualclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

/** Tabbed settings menu. Open with Right Shift (rebindable). */
public class SettingsScreen extends Screen {
    private static final String[] TABS = {"Aura", "World", "Fakes", "HUD", "Theme"};
    private static int tab = 0;
    private int row;

    public SettingsScreen() { super(Component.literal("Visual Client")); }

    private static String onOff(boolean b) { return b ? "ON" : "OFF"; }

    private void opt(String label, Supplier<String> value, Runnable click) {
        int x = width / 2 - 100, y = 78 + row * 24;
        addRenderableWidget(Button.builder(Component.literal(label + ": " + value.get()), b -> {
            click.run();
            VisualConfig.save();
            rebuildWidgets();
        }).bounds(x, y, 200, 20).build());
        row++;
    }

    private void action(String label, Runnable click) {
        int x = width / 2 - 100, y = 78 + row * 24;
        addRenderableWidget(Button.builder(Component.literal(label), b -> click.run()).bounds(x, y, 200, 20).build());
        row++;
    }

    @Override
    protected void init() {
        row = 0;
        VisualConfig c = VisualConfig.INSTANCE;
        Minecraft mc = Minecraft.getInstance();

        int tabX = width / 2 - 160;
        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            addRenderableWidget(Button.builder(Component.literal(TABS[i]), b -> { tab = idx; rebuildWidgets(); })
                .bounds(tabX + i * 64, 48, 62, 20).build());
        }

        switch (tab) {
            case 0 -> {
                opt("Aura", () -> onOff(c.auraEnabled), () -> c.auraEnabled = !c.auraEnabled);
                opt("Style", () -> AuraManager.pretty(c.auraStyle), () -> c.auraStyle = AuraManager.next(c.auraStyle));
                opt("Density", () -> String.valueOf(c.auraDensity), () -> c.auraDensity = c.auraDensity % 10 + 1);
                opt("Radius", () -> String.format("%.1f", c.auraRadius),
                    () -> c.auraRadius = c.auraRadius >= 2.4 ? 0.6 : Math.round((c.auraRadius + 0.3) * 10) / 10.0);
                opt("Speed", () -> String.format("%.2f", c.auraSpeed),
                    () -> c.auraSpeed = c.auraSpeed >= 0.45 ? 0.05 : Math.round((c.auraSpeed + 0.05) * 100) / 100.0);
            }
            case 1 -> {
                opt("Ambient", () -> c.ambientStyle.toLowerCase(), () -> c.ambientStyle = EffectsManager.nextAmbient(c.ambientStyle));
                opt("Ambient amount", () -> String.valueOf(c.ambientDensity), () -> c.ambientDensity = c.ambientDensity % 8 + 1);
                opt("Footstep trail", () -> onOff(c.trailEnabled), () -> c.trailEnabled = !c.trailEnabled);
                opt("Trail style", () -> AuraManager.pretty(c.trailStyle), () -> c.trailStyle = AuraManager.next(c.trailStyle));
            }
            case 2 -> {
                opt("Mob type", () -> AuraManager.pretty(c.mobType), () -> c.mobType = FakeEntities.nextMob(c.mobType));
                action("Spawn one", () -> { onClose(); FakeEntities.spawnSelected(mc); });
                action("Spawn parade of 5", () -> { onClose(); FakeEntities.spawnParade(mc); });
                action("Fake explosion (visual only)", () -> { onClose(); FakeEntities.fakeExplosion(mc); });
                action("Clear all fakes", FakeEntities::clearAll);
            }
            case 3 -> {
                opt("HUD", () -> onOff(c.hudEnabled), () -> c.hudEnabled = !c.hudEnabled);
                opt("Coordinates", () -> onOff(c.hudCoords), () -> c.hudCoords = !c.hudCoords);
                opt("Direction", () -> onOff(c.hudDirection), () -> c.hudDirection = !c.hudDirection);
                opt("FPS", () -> onOff(c.hudFps), () -> c.hudFps = !c.hudFps);
            }
            default -> {
                opt("Accent color", () -> c.accent, () -> {
                    for (int i = 0; i < VisualConfig.ACCENT_NAMES.length; i++) {
                        if (VisualConfig.ACCENT_NAMES[i].equals(c.accent)) {
                            c.accent = VisualConfig.ACCENT_NAMES[(i + 1) % VisualConfig.ACCENT_NAMES.length];
                            return;
                        }
                    }
                    c.accent = VisualConfig.ACCENT_NAMES[0];
                });
            }
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        int accent = VisualConfig.INSTANCE.accentArgb();
        int px = width / 2 - 170, px2 = width / 2 + 170, py = 24, py2 = 250;
        g.fill(0, 0, width, height, 0xAA000000);
        g.fill(px, py, px2, py2, 0xEE14152B);
        g.fill(px, py, px2, py + 2, accent);
        g.drawCenteredString(font, "Visual Client", width / 2, py + 10, accent);
        int tabX = width / 2 - 160;
        g.fill(tabX + tab * 64, 70, tabX + tab * 64 + 62, 72, accent);
        super.render(g, mx, my, delta);
        g.drawCenteredString(font, "Client-side only. Other players see nothing.", width / 2, py2 - 12, 0xFF9A9DB8);
    }

    @Override public boolean isPauseScreen() { return false; }
}
