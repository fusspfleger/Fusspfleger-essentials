package de.fusspfleger.styles.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Config {

    public enum LootStyle {
        ITEMS_2D("2D Items"),
        FACING_2D("2D Facing Camera"),
        FACING_3D("3D Items Facing Camera"),
        ITEMS_3D("3D Items"),
        FLAT("Flat Loot");

        public final String label;

        LootStyle(String label) {
            this.label = label;
        }
    }

    public enum EffectType {
        SHOCKWAVE("Shockwave"),
        BURST("Burst"),
        PILLAR("Pillar"),
        SPIRAL("Spiral");

        public final String label;

        EffectType(String label) {
            this.label = label;
        }

        public EffectType next() {
            EffectType[] v = values();
            return v[(ordinal() + 1) % v.length];
        }
    }

    public static class EffectCfg {
        public boolean enabled = true;
        public boolean players = true;
        public boolean mobs = true;
        public EffectType type = EffectType.SHOCKWAVE;
        public int size = 100;
        public int density = 50;
        public int speed = 100;
        public int hue = 261;
        public int saturation = 45;
        public int brightness = 100;

        public int rgb() {
            return hsvToRgb(hue / 360f, saturation / 100f, brightness / 100f);
        }

        public String hex() {
            return String.format("#%06X", rgb());
        }
    }

    public static class HandSide {
        public int size = 100;
        public int x = 0;
        public int y = 0;
        public int z = 0;

        public boolean isDefault() {
            return size == 100 && x == 0 && y == 0 && z == 0;
        }
    }

    public static class HandEntry {
        public HandSide left = new HandSide();
        public HandSide right = new HandSide();
    }

    // Drop protection
    public boolean dropProtection = true;
    public boolean inventoryLock = false;
    public boolean hotbarLock = false;
    public List<String> protectedItems = new ArrayList<>();

    // Dropped loot
    public boolean droppedLootOn = true;
    public LootStyle defaultLootStyle = LootStyle.ITEMS_3D;
    public Map<String, LootStyle> itemLootStyles = new LinkedHashMap<>();

    // Dropped item scale (percent)
    public boolean droppedScaleOn = true;
    public Map<String, Integer> droppedScales = new LinkedHashMap<>();

    // Handheld items size
    public boolean handheldOn = true;
    public Map<String, HandEntry> handheld = new LinkedHashMap<>();

    // Totem pop size
    public boolean totemPopOn = true;
    public int totemPopSize = 100;

    // Effects
    public EffectCfg kill = new EffectCfg();
    public EffectCfg mace = new EffectCfg();
    public EffectCfg totem = new EffectCfg();

    // ---------------------------------------------------------------

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config instance = new Config();

    public static Config get() {
        return instance;
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("fusspfleger_styles.json");
    }

    public static void load() {
        Path p = path();
        if (Files.exists(p)) {
            try {
                Config c = GSON.fromJson(Files.readString(p), Config.class);
                if (c != null) {
                    instance = c;
                }
            } catch (Exception e) {
                System.err.println("[Fusspfleger Styles] Could not read config, using defaults: " + e);
            }
        }
        instance.sanitize();
        save();
    }

    public static void save() {
        try {
            Files.writeString(path(), GSON.toJson(instance));
        } catch (Exception e) {
            System.err.println("[Fusspfleger Styles] Could not save config: " + e);
        }
    }

    private void sanitize() {
        if (protectedItems == null) protectedItems = new ArrayList<>();
        if (defaultLootStyle == null) defaultLootStyle = LootStyle.ITEMS_3D;
        if (itemLootStyles == null) itemLootStyles = new LinkedHashMap<>();
        if (droppedScales == null) droppedScales = new LinkedHashMap<>();
        if (handheld == null) handheld = new LinkedHashMap<>();
        if (kill == null) kill = new EffectCfg();
        if (mace == null) mace = new EffectCfg();
        if (totem == null) totem = new EffectCfg();
        for (EffectCfg e : new EffectCfg[]{kill, mace, totem}) {
            if (e.type == null) e.type = EffectType.SHOCKWAVE;
        }
        itemLootStyles.values().removeIf(v -> v == null);
        droppedScales.values().removeIf(v -> v == null);
        handheld.values().removeIf(v -> v == null);
        for (HandEntry h : handheld.values()) {
            if (h.left == null) h.left = new HandSide();
            if (h.right == null) h.right = new HandSide();
        }
    }

    public static int hsvToRgb(float h, float s, float v) {
        float r, g, b;
        h = h - (float) Math.floor(h);
        float hh = h * 6f;
        int i = (int) Math.floor(hh);
        float f = hh - i;
        float p = v * (1f - s);
        float q = v * (1f - s * f);
        float t = v * (1f - s * (1f - f));
        switch (i % 6) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        int ri = Math.round(r * 255f);
        int gi = Math.round(g * 255f);
        int bi = Math.round(b * 255f);
        return (ri << 16) | (gi << 8) | bi;
    }
}
