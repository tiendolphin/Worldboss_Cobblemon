package com.cobbleverse.worldboss;

import net.minecraft.class_1959;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_2902;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3486;
import net.minecraft.class_3610;
import net.minecraft.class_5321;
import net.minecraft.class_6880;

import java.util.Optional;
import java.util.Random;

/**
 * Finds a safe Overworld surface location within [minCoord, maxCoord] by briefly force-loading
 * ONLY a single candidate chunk, inspecting surface safety, and immediately releasing it.
 * Guarantees 0 chunks remain permanently force-loaded (zero RAM bloat on 8GB PikaMC).
 */
public final class SafeLocationFinder {
    private SafeLocationFinder() {}

    public record SpawnSpot(int x, int y, int z, String biomeName) {}

    public static SpawnSpot findSafeOverworldSpot(class_3218 overworld, int minCoord, int maxCoord, Random rng) {
        int span = Math.max(1, maxCoord - minCoord + 1);
        SpawnSpot waterFallback = null;

        for (int attempt = 0; attempt < 12; attempt++) {
            int x = minCoord + rng.nextInt(span);
            int z = minCoord + rng.nextInt(span);
            int cx = x >> 4;
            int cz = z >> 4;

            boolean forcedByUs = false;
            try {
                // Temporarily force-load only this single chunk to read heightmap + blocks safely
                forcedByUs = overworld.method_17988(cx, cz, true);
                int surfaceY = overworld.method_8624(class_2902.class_2903.field_13203, x, z);
                if (surfaceY <= 48 || surfaceY >= 240) {
                    continue;
                }

                class_2338 feetPos = new class_2338(x, surfaceY, z);
                class_2338 groundPos = feetPos.method_10074();
                class_2338 headPos = feetPos.method_10084();
                class_2338 topPos = feetPos.method_10086(2);

                class_2680 ground = overworld.method_8320(groundPos);
                class_3610 groundFluid = overworld.method_8316(groundPos);
                class_2680 feet = overworld.method_8320(feetPos);
                class_3610 feetFluid = overworld.method_8316(feetPos);
                class_2680 head = overworld.method_8320(headPos);
                class_2680 top = overworld.method_8320(topPos);

                // Never spawn in or above lava
                if (groundFluid.method_15767(class_3486.field_15518) || feetFluid.method_15767(class_3486.field_15518)) {
                    continue;
                }
                // Need clear headroom for a 2.2x giant boss
                if (!feet.method_26215() || !head.method_26215() || !top.method_26215()) {
                    continue;
                }

                String biome = resolveBiomeName(overworld, feetPos);

                // Prefer dry solid ground
                if (!ground.method_26215() && groundFluid.method_15769()) {
                    // Flush any rejected candidate chunks immediately to keep RAM clean
                    overworld.method_14178().method_12127(() -> true, false);
                    return new SpawnSpot(x, surfaceY, z, biome);
                }

                // Keep a water surface spot as backup if RNG lands on oceans repeatedly
                if (waterFallback == null && groundFluid.method_15767(class_3486.field_15517)) {
                    waterFallback = new SpawnSpot(x, surfaceY + 1, z, biome);
                }
            } finally {
                if (forcedByUs) {
                    overworld.method_17988(cx, cz, false);
                }
            }
        }

        overworld.method_14178().method_12127(() -> true, false);
        if (waterFallback != null) {
            return waterFallback;
        }

        // Ultra-rare fallback near origin surface
        int fx = 0;
        int fz = 0;
        int fy = Math.max(64, overworld.method_8624(class_2902.class_2903.field_13203, fx, fz));
        return new SpawnSpot(fx, fy, fz, resolveBiomeName(overworld, new class_2338(fx, fy, fz)));
    }

    public static String resolveBiomeName(class_3218 level, class_2338 pos) {
        try {
            class_6880<class_1959> holder = level.method_23753(pos);
            Optional<class_5321<class_1959>> keyOpt = holder.method_40230();
            if (keyOpt.isPresent()) {
                class_2960 id = keyOpt.get().method_29177();
                return prettifyPath(id.method_12832());
            }
        } catch (Throwable ignored) {}
        return "Overworld";
    }

    private static String prettifyPath(String path) {
        if (path == null || path.isEmpty()) return "Overworld";
        // Strip leading subfolder (e.g. terralith paths like "temperate/lavender_forest")
        int slash = path.lastIndexOf('/');
        if (slash >= 0 && slash + 1 < path.length()) {
            path = path.substring(slash + 1);
        }
        String[] parts = path.split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(p.charAt(0)));
            if (p.length() > 1) sb.append(p.substring(1));
        }
        return sb.length() == 0 ? "Overworld" : sb.toString();
    }
}
