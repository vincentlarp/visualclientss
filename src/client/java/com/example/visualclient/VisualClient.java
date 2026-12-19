package com.example.visualclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class VisualClient implements ClientModInitializer {
    private static KeyMapping wheelKey, mobKey, settingsKey;
    private static WheelScreen openWheel;

    @Override
    public void onInitializeClient() {
        VisualConfig.load();
        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("visualclient", "main"));
        wheelKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.visualclient.wheel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, cat));
        mobKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.visualclient.skeleton", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, cat));
        settingsKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.visualclient.settings", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, cat));

        VisualHud.register();

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            AuraManager.tick(mc);
            EffectsManager.tick(mc);
            while (mobKey.consumeClick()) FakeEntities.spawnSelected(mc);
            while (settingsKey.consumeClick()) {
                if (mc.screen == null && mc.player != null) mc.setScreen(new SettingsScreen());
            }

            if (wheelKey.isDown() && mc.screen == null && mc.player != null) {
                openWheel = new WheelScreen();
                mc.setScreen(openWheel);
            } else if (!wheelKey.isDown() && openWheel != null && mc.screen == openWheel) {
                WheelScreen w = openWheel;
                openWheel = null;
                w.confirm();
            }
        });
    }
}
