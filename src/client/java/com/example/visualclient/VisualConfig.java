package com.example.visualclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Simple JSON-backed settings. All values are local to your client. */
public class VisualConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("visualclient.json");
    public static VisualConfig INSTANCE = new VisualConfig();

    // Aura
    public boolean auraEnabled = true;
    public String auraStyle = "END_ROD";
    public int auraDensity = 3;
    public double auraRadius = 1.2;
    public double auraSpeed = 0.15;

    // World effects
    public String ambientStyle = "OFF";   // OFF, FIREFLIES, SNOW, ASH, LEAVES
    public int ambientDensity = 3;
    public boolean trailEnabled = false;
    public String trailStyle = "SOUL_FIRE_FLAME";

    // Fakes
    public String mobType = "SKELETON";

    // HUD
    public boolean hudEnabled = true;
    public boolean hudCoords = true;
    public boolean hudFps = true;
    public boolean hudDirection = true;

    // Theme
    public String accent = "Purple";

    public static final String[] ACCENT_NAMES = {"Purple", "Cyan", "Pink", "Green", "Orange", "Red"};
    private static final int[] ACCENT_VALUES = {0xFF8D76FF, 0xFF4DD2FF, 0xFFFF6BB5, 0xFF5CE08A, 0xFFFF9A4D, 0xFFFF5C5C};

    public int accentArgb() {
        for (int i = 0; i < ACCENT_NAMES.length; i++) if (ACCENT_NAMES[i].equals(accent)) return ACCENT_VALUES[i];
        return ACCENT_VALUES[0];
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                VisualConfig loaded = GSON.fromJson(Files.readString(FILE), VisualConfig.class);
                if (loaded != null) INSTANCE = loaded;
            }
        } catch (Exception e) { INSTANCE = new VisualConfig(); }
    }

    public static void save() {
        try { Files.writeString(FILE, GSON.toJson(INSTANCE)); } catch (Exception ignored) {}
    }
}
