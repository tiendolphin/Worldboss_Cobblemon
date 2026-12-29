package com.cobbleverse.activities;

import net.minecraft.class_1297;
import net.minecraft.class_2960;
import net.minecraft.class_3215;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_7923;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.management.BufferPoolMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.util.*;

import static com.cobbleverse.activities.RewardHelper.*;

/**
 * Live Server RAM Diagnostics (/ram) and Safe Chunk/Memory Unloader (/xaram).
 * Unloads unreferenced chunks cleanly across all dimensions via ServerChunkCache.tick(() -> true, false)
 * right after Airdrops are looted or World Bosses finish, preventing chunk/RAM buildup!
 */
public final class ChunkRamCleaner {
    private static final Logger LOGGER = LoggerFactory.getLogger("CobbleverseActivities");

    private ChunkRamCleaner() {}

    public record CleanupReport(
        int chunksBefore,
        int chunksAfter,
        int forcedCleared,
        long heapUsedBeforeMb,
        long heapUsedAfterMb,
        long heapCommittedMb,
        long heapMaxMb,
        boolean disableExplicitGcFlag
    ) {}

    /**
     * Immediately purges stale chunk tickets and drains all unreferenced chunks in a single dimension.
     */
    public static int unloadWorldUnusedChunks(class_3218 level, boolean flushSave) {
        if (level == null) return 0;
        try {
            class_3215 chunkSource = level.method_14178();
            int before = chunkSource.method_14151();
            if (flushSave) {
                chunkSource.method_17298(false); // flush dirty chunks without blocking
            }
            // Purge stale tickets + run DistanceManager updates + drain ChunkMap unload queue!
            chunkSource.method_12127(() -> true, false);
            chunkSource.method_12127(() -> true, false);
            int after = chunkSource.method_14151();
            return Math.max(0, before - after);
        } catch (Throwable t) {
            LOGGER.warn("[CobbleverseActivities] Failed unloading chunks in {}: {}", level.method_27983().method_29177(), t.getMessage());
            return 0;
        }
    }

    /**
     * Unloads all unreferenced chunks across ALL dimensions on the server + optional explicit GC.
     */
    public static CleanupReport runFullCleanup(MinecraftServer server, boolean runGc, boolean clearForcedChunks) {
        int chunksBefore = countAllLoadedChunks(server);
        long heapBefore = usedHeapMb();
        int forcedCleared = 0;

        for (class_3218 level : server.method_3738()) {
            try {
                if (clearForcedChunks) {
                    long[] forced = level.method_17984().toLongArray();
                    for (long chunkLong : forced) {
                        int cx = (int) chunkLong;
                        int cz = (int) (chunkLong >> 32);
                        if (level.method_17988(cx, cz, false)) {
                            forcedCleared++;
                        }
                    }
                }
                unloadWorldUnusedChunks(level, true);
            } catch (Throwable t) {
                LOGGER.warn("[CobbleverseActivities] Cleanup error in {}: {}", level.method_27983().method_29177(), t.getMessage());
            }
        }

        boolean disableExplicitGc = hasDisableExplicitGcFlag();
        if (runGc && !disableExplicitGc) {
            System.gc();
        }

        int chunksAfter = countAllLoadedChunks(server);
        MemoryUsage heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        long heapAfter = heap.getUsed() / (1024L * 1024L);
        long heapCommitted = heap.getCommitted() / (1024L * 1024L);
        long heapMax = Math.max(1L, heap.getMax() / (1024L * 1024L));

        return new CleanupReport(chunksBefore, chunksAfter, forcedCleared, heapBefore, heapAfter, heapCommitted, heapMax, disableExplicitGc);
    }

    public static int countAllLoadedChunks(MinecraftServer server) {
        int total = 0;
        for (class_3218 level : server.method_3738()) {
            total += level.method_14178().method_14151();
        }
        return total;
    }

    public static long usedHeapMb() {
        return ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed() / (1024L * 1024L);
    }

    public static boolean hasDisableExplicitGcFlag() {
        try {
            for (String arg : ManagementFactory.getRuntimeMXBean().getInputArguments()) {
                if ("-XX:+DisableExplicitGC".equalsIgnoreCase(arg)) return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static long directBufferMb() {
        long bytes = 0L;
        try {
            for (BufferPoolMXBean pool : ManagementFactory.getPlatformMXBeans(BufferPoolMXBean.class)) {
                bytes += Math.max(0L, pool.getMemoryUsed());
            }
        } catch (Throwable ignored) {}
        return bytes / (1024L * 1024L);
    }

    /**
     * Builds a comprehensive live Vietnamese RAM & resource breakdown report for /ram.
     */
    public static List<net.minecraft.class_5250> buildRamReport(MinecraftServer server) {
        List<net.minecraft.class_5250> lines = new ArrayList<>();
        MemoryMXBean mem = ManagementFactory.getMemoryMXBean();
        MemoryUsage heap = mem.getHeapMemoryUsage();
        MemoryUsage nonHeap = mem.getNonHeapMemoryUsage();

        long usedMb = heap.getUsed() / (1024L * 1024L);
        long committedMb = heap.getCommitted() / (1024L * 1024L);
        long maxMb = Math.max(1L, heap.getMax() / (1024L * 1024L));
        int pct = (int) Math.round(usedMb * 100.0 / maxMb);
        long nonHeapMb = Math.max(0L, nonHeap.getUsed() / (1024L * 1024L));
        long directMb = directBufferMb();

        lines.add(txt("══════════ BÁO CÁO RAM & TẢI SERVER ══════════", GOLD, BOLD));
        lines.add(txt("▶ Java Heap (đang dùng thật): ", GRAY)
            .method_10852(txt(usedMb + " MB / " + maxMb + " MB (" + pct + "%)", pct >= 85 ? RED : (pct >= 65 ? YELLOW : GREEN), BOLD))
            .method_10852(txt(" | Đã giữ của OS: " + committedMb + " MB", WHITE)));
        lines.add(txt("▶ Off-Heap (Metaspace/CodeCache/Direct): ", GRAY)
            .method_10852(txt(nonHeapMb + " MB + Direct " + directMb + " MB", AQUA))
            .method_10852(txt(" | Threads: " + Thread.activeCount(), GRAY)));

        int totalChunks = 0;
        int totalForced = 0;
        int totalEntities = 0;
        Map<String, Integer> entityCounts = new HashMap<>();

        lines.add(txt("▶ Chunks & Thực thể theo Dimension:", GOLD));
        for (class_3218 level : server.method_3738()) {
            String dim = level.method_27983().method_29177().method_12832();
            int chunks = level.method_14178().method_14151();
            int forced = level.method_17984().size();
            int players = level.method_18456().size();
            int ents = 0;
            for (class_1297 e : level.method_27909()) {
                ents++;
                class_2960 tid = class_7923.field_41177.method_10221(e.method_5864());
                String key = tid == null ? "unknown" : tid.toString();
                entityCounts.merge(key, 1, Integer::sum);
            }
            totalChunks += chunks;
            totalForced += forced;
            totalEntities += ents;
            if (chunks > 0 || ents > 0 || players > 0 || forced > 0) {
                lines.add(txt("  • " + dim + ": ", AQUA)
                    .method_10852(txt(chunks + " chunks", chunks > 1500 ? RED : WHITE))
                    .method_10852(forced > 0 ? txt(" (forced: " + forced + "!)", RED, BOLD) : txt("", GRAY))
                    .method_10852(txt(" | " + ents + " entities | " + players + " người", GRAY)));
            }
        }
        lines.add(txt("▶ Tổng cộng: ", GRAY)
            .method_10852(txt(totalChunks + " chunks", YELLOW, BOLD))
            .method_10852(txt(" (forced: " + totalForced + ") | ", totalForced > 0 ? RED : GRAY))
            .method_10852(txt(totalEntities + " entities", YELLOW, BOLD)));

        // Top 6 entity types
        List<Map.Entry<String, Integer>> topEnts = new ArrayList<>(entityCounts.entrySet());
        topEnts.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
        if (!topEnts.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < Math.min(6, topEnts.size()); i++) {
                if (i > 0) sb.append(", ");
                sb.append(topEnts.get(i).getKey()).append("=").append(topEnts.get(i).getValue());
            }
            lines.add(txt("▶ Top Entity chiếm tài nguyên: ", GOLD)
                .method_10852(txt(sb.toString(), WHITE)));
        }

        // Per-player hotspot check ("ai đang chiếm dụng")
        List<class_3222> online = server.method_3760().method_14571();
        if (!online.isEmpty()) {
            lines.add(txt("▶ Người chơi đang tải bản đồ (" + online.size() + " online):", GOLD));
            for (class_3222 p : online) {
                class_3218 pw = p.method_51469();
                String dim = pw.method_27983().method_29177().method_12832();
                int nearEnts = 0;
                for (class_1297 e : pw.method_27909()) {
                    if (e.method_5858(p) <= 128.0 * 128.0) nearEnts++;
                }
                lines.add(txt("  • " + p.method_5477().getString(), AQUA, BOLD)
                    .method_10852(txt(" [" + dim + " (" + (int) p.method_23317() + ", " + (int) p.method_23321() + ")] — ", GRAY))
                    .method_10852(txt(nearEnts + " entities xung quanh (128b)", nearEnts > 150 ? RED : WHITE)));
            }
        }

        lines.add(txt("▶ Lệnh xả chunk & RAM ngay: ", GREEN)
            .method_10852(txt("/xaram", YELLOW, BOLD))
            .method_10852(txt(" | Soi sâu từng mod: ", GRAY))
            .method_10852(txt("spark heapsummary", AQUA)));
        return lines;
    }
}
