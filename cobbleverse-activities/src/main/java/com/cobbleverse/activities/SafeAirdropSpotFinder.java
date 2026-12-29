package com.cobbleverse.activities;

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
 * Finds a safe dry Overworld surface coordinate within [minRadius, maxRadius] around an anchor (online player).
 * Briefly force-loads ONLY 1 candidate chunk at a time and IMMEDIATELY releases it in finally{} — 0 chunk/RAM leak!
 */
public final class SafeAirdropSpotFinder {
    private SafeAirdropSpotFinder() {}

    public record Spot(int x, int y, int z, String biomeName) {}

    public static Spot findAround(class_3218 overworld, int centerX, int centerZ, int minRadius, int maxRadius, Random rng) {
        Spot fallbackWater = null;
        for (int attempt = 0; attempt < 12; attempt++) {
            double angle = rng.nextDouble() * Math.PI * 2.0;
            double dist = minRadius + rng.nextDouble() * Math.max(1, maxRadius - minRadius);
            int x = centerX + (int) Math.round(Math.cos(angle) * dist);
            int z = centerZ + (int) Math.round(Math.sin(angle) * dist);
            int cx = x >> 4;
            int cz = z >> 4;

            boolean forcedByUs = false;
            try {
                forcedByUs = overworld.method_17988(cx, cz, true);
                int surfaceY = overworld.method_8624(class_2902.class_2903.field_13203, x, z);
                if (surfaceY <= 52 || surfaceY >= 240) continue;

                class_2338 chestPos = new class_2338(x, surfaceY, z);
                class_2338 basePos = chestPos.method_10074();
                class_2338 abovePos = chestPos.method_10084();

                class_2680 baseState = overworld.method_8320(basePos);
                class_3610 baseFluid = overworld.method_8316(basePos);
                class_2680 chestState = overworld.method_8320(chestPos);
                class_3610 chestFluid = overworld.method_8316(chestPos);
                class_2680 aboveState = overworld.method_8320(abovePos);

                if (baseFluid.method_15767(class_3486.field_15518) || chestFluid.method_15767(class_3486.field_15518)) {
                    continue; // never lava
                }
                if (!chestState.method_26215() || !aboveState.method_26215()) {
                    continue;
                }

                String biome = resolveBiomeName(overworld, chestPos);
                // Prefer dry solid ground
                if (!baseState.method_26215() && baseFluid.method_15769()) {
                    ChunkRamCleaner.unloadWorldUnusedChunks(overworld, false);
                    return new Spot(x, surfaceY, z, biome);
                }
                if (fallbackWater == null && baseFluid.method_15767(class_3486.field_15517)) {
                    fallbackWater = new Spot(x, surfaceY + 1, z, biome);
                }
            } finally {
                if (forcedByUs) {
                    overworld.method_17988(cx, cz, false);
                }
            }
        }
        // Immediately unload rejected candidate chunks so they never bloat server RAM
        ChunkRamCleaner.unloadWorldUnusedChunks(overworld, false);
        if (fallbackWater != null) return fallbackWater;
        int fx = centerX + minRadius;
        int fz = centerZ;
        int fy = Math.max(64, overworld.method_8624(class_2902.class_2903.field_13203, fx, fz));
        return new Spot(fx, fy, fz, resolveBiomeName(overworld, new class_2338(fx, fy, fz)));
    }

    public static String resolveBiomeName(class_3218 level, class_2338 pos) {
        try {
            class_6880<class_1959> holder = level.method_23753(pos);
            Optional<class_5321<class_1959>> keyOpt = holder.method_40230();
            if (keyOpt.isPresent()) {
                class_2960 id = keyOpt.get().method_29177();
                String path = id.method_12832();
                int slash = path.lastIndexOf('/');
                if (slash >= 0 && slash + 1 < path.length()) path = path.substring(slash + 1);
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
        } catch (Throwable ignored) {}
        return "Overworld";
    }
}
