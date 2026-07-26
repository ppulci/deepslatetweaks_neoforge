package com.syco.deepslatetweaks;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Per-block hardness / blast resistance, read early enough to be used from {@code Blocks.<clinit>}.
 *
 * <p>NeoForge's own config system cannot be used here — including {@link
 * net.neoforged.fml.config.ModConfig.Type#STARTUP}. Configs are registered from the mod
 * constructor, and the constructor runs <em>after</em> {@code Blocks.<clinit>}. Verified
 * empirically: reading a STARTUP spec from {@code <clinit>} throws
 * {@code IllegalStateException: Cannot get config value before config is loaded}. So this reads the
 * TOML directly with NightConfig, the same library FML uses internally.
 *
 * <p>Consequence: values are baked in at class-init, so edits require a game restart. That is
 * inherent to block properties, which are constructed once during registry bootstrap.
 */
public final class DeepslateTweaksConfig {

    /** Vanilla-sane bounds; values outside these are clamped rather than rejected. */
    private static final double MIN_HARDNESS = 0.0D;
    private static final double MAX_HARDNESS = 100.0D;
    private static final double MIN_RESISTANCE = 0.0D;
    private static final double MAX_RESISTANCE = 3600.0D;

    /** Block key -> {hardness, blastResistance}. Defaults are the mod's pre-config values. */
    private static final Map<String, double[]> DEFAULTS = new LinkedHashMap<>();

    static {
        // Stone-like base blocks.
        DEFAULTS.put("deepslate", new double[] {1.5D, 6.0D});
        DEFAULTS.put("cobbled_deepslate", new double[] {2.0D, 6.0D});
        // Ores: vanilla stone-ore strength.
        DEFAULTS.put("deepslate_coal_ore", new double[] {3.0D, 3.0D});
        DEFAULTS.put("deepslate_copper_ore", new double[] {3.0D, 3.0D});
        DEFAULTS.put("deepslate_iron_ore", new double[] {3.0D, 3.0D});
        DEFAULTS.put("deepslate_gold_ore", new double[] {3.0D, 3.0D});
        DEFAULTS.put("deepslate_lapis_ore", new double[] {3.0D, 3.0D});
        DEFAULTS.put("deepslate_redstone_ore", new double[] {3.0D, 3.0D});
        DEFAULTS.put("deepslate_emerald_ore", new double[] {3.0D, 3.0D});
        DEFAULTS.put("deepslate_diamond_ore", new double[] {3.0D, 3.0D});
    }

    private static final Map<String, double[]> VALUES = new LinkedHashMap<>();

    static {
        load();
    }

    private DeepslateTweaksConfig() {}

    public static double hardness(String key) {
        return VALUES.getOrDefault(key, DEFAULTS.get(key))[0];
    }

    public static double blastResistance(String key) {
        return VALUES.getOrDefault(key, DEFAULTS.get(key))[1];
    }

    /** Block keys in a stable order. Both sides must agree on this to compare snapshots. */
    public static java.util.List<String> keys() {
        return java.util.List.copyOf(DEFAULTS.keySet());
    }

    /**
     * Flat view of every value as {hardness, blastResistance} pairs in {@link #keys()} order.
     * Sent to clients on join so config mismatches can be detected.
     */
    public static java.util.List<Double> snapshot() {
        java.util.List<Double> out = new java.util.ArrayList<>(DEFAULTS.size() * 2);
        for (String key : DEFAULTS.keySet()) {
            out.add(hardness(key));
            out.add(blastResistance(key));
        }
        return out;
    }

    private static void load() {
        // Start from defaults so a missing/broken file always yields working values.
        DEFAULTS.forEach((k, v) -> VALUES.put(k, new double[] {v[0], v[1]}));

        Path path;
        try {
            path = FMLPaths.CONFIGDIR.get().resolve("deepslatetweaks.toml");
        } catch (Throwable t) {
            // FMLPaths not initialised (shouldn't happen in-game, but never fail block registration).
            System.out.println("[deepslatetweaks] Could not resolve config dir, using defaults: " + t);
            return;
        }

        try {
            if (!path.toFile().exists()) {
                write(path);
                return;
            }
            try (CommentedFileConfig cfg = CommentedFileConfig.builder(path).build()) {
                cfg.load();
                for (Map.Entry<String, double[]> e : DEFAULTS.entrySet()) {
                    String key = e.getKey();
                    double[] def = e.getValue();
                    VALUES.put(key, new double[] {
                            clamp(read(cfg, key + ".hardness", def[0]), MIN_HARDNESS, MAX_HARDNESS),
                            clamp(read(cfg, key + ".blast_resistance", def[1]), MIN_RESISTANCE, MAX_RESISTANCE)
                    });
                }
            }
        } catch (Throwable t) {
            // A malformed config must never stop the game from loading.
            System.out.println("[deepslatetweaks] Failed to read config, using defaults: " + t);
        }
    }

    /** Reads a numeric value tolerantly — TOML gives ints for unquoted whole numbers. */
    private static double read(CommentedFileConfig cfg, String path, double fallback) {
        Object raw = cfg.get(path);
        if (raw instanceof Number n) {
            return n.doubleValue();
        }
        if (raw instanceof String s) {
            try {
                return Double.parseDouble(s.trim());
            } catch (NumberFormatException ignored) {
                // fall through to default
            }
        }
        return fallback;
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    /**
     * Written as text rather than through NightConfig: its backing map does not preserve insertion
     * order, and this file is meant to be edited by hand, so stable ordering and comments matter.
     */
    private static void write(Path path) {
        StringBuilder sb = new StringBuilder();
        sb.append("# Deepslate Tweaks — per-block mining and explosion settings.\n")
          .append("#\n")
          .append("# hardness         = how long the block takes to mine. Lower is faster.\n")
          .append("# blast_resistance = how well the block resists explosions. Nothing to do with mining.\n")
          .append("#\n")
          .append("# Vanilla values for reference:\n")
          .append("#\n")
          .append("#     Block                hardness    blast_resistance\n")
          .append("#     Dirt                      0.5                 0.5\n")
          .append("#     Stone                     1.5                 6.0\n")
          .append("#     Cobblestone               2.0                 6.0\n")
          .append("#     Deepslate                 3.0                 6.0\n")
          .append("#     Cobbled Deepslate         3.5                 6.0\n")
          .append("#     Obsidian                 50.0              1200.0\n")
          .append("#\n")
          .append("# Suggested ranges for normal play:\n")
          .append("#     hardness           0.5 to 10.0   (0.0 breaks instantly; above ~50 is obsidian-slow\n")
          .append("#                                       and impractical to mine by hand)\n")
          .append("#     blast_resistance   3.0 to 1200.0 (1200 is fully blast-proof, like obsidian)\n")
          .append("#\n")
          .append("# Hard limits — values outside these are clamped, not rejected:\n")
          .append("#     hardness           ").append(fmt(MIN_HARDNESS)).append(" to ").append(fmt(MAX_HARDNESS)).append('\n')
          .append("#     blast_resistance   ").append(fmt(MIN_RESISTANCE)).append(" to ").append(fmt(MAX_RESISTANCE)).append('\n')
          .append("#\n")
          .append("# Changes take effect on the next game start.\n")
          .append("# In multiplayer every player needs this mod, and their config should match the\n")
          .append("# server's — mismatches are reported in chat and in the log on join.\n");

        DEFAULTS.forEach((key, def) -> sb.append('\n')
                .append('[').append(key).append("]\n")
                .append("\thardness = ").append(fmt(def[0])).append('\n')
                .append("\tblast_resistance = ").append(fmt(def[1])).append('\n'));

        try {
            java.nio.file.Files.createDirectories(path.getParent());
            java.nio.file.Files.writeString(path, sb.toString());
        } catch (Throwable t) {
            System.out.println("[deepslatetweaks] Could not write default config: " + t);
        }
    }

    /** TOML needs a decimal point, or the value reads back as an integer. */
    private static String fmt(double v) {
        return String.valueOf(v);
    }
}
