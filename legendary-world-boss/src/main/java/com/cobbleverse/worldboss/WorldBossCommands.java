package com.cobbleverse.worldboss;

import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.pokemon.Species;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.class_124;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_5250;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class WorldBossCommands {
    private static final class_124 GOLD = class_124.method_533("gold");
    private static final class_124 YELLOW = class_124.method_533("yellow");
    private static final class_124 RED = class_124.method_533("red");
    private static final class_124 GREEN = class_124.method_533("green");
    private static final class_124 AQUA = class_124.method_533("aqua");
    private static final class_124 LIGHT_PURPLE = class_124.method_533("light_purple");
    private static final class_124 GRAY = class_124.method_533("gray");
    private static final class_124 WHITE = class_124.method_533("white");
    private static final class_124 BOLD = class_124.method_533("bold");

    private WorldBossCommands() {}

    public static void register(CommandDispatcher<class_2168> dispatcher, WorldBossManager manager) {
        registerRoot(dispatcher, "worldboss", manager);
        registerRoot(dispatcher, "wb", manager);
    }

    private static void registerRoot(CommandDispatcher<class_2168> dispatcher, String rootName, WorldBossManager manager) {
        dispatcher.register(
            class_2170.method_9247(rootName)
                .executes(ctx -> showStatus(ctx.getSource(), manager))
                .then(class_2170.method_9247("status")
                    .executes(ctx -> showStatus(ctx.getSource(), manager)))
                .then(class_2170.method_9247("fight")
                    .executes(ctx -> {
                        class_3222 player = ctx.getSource().method_44023();
                        if (player == null) {
                            ctx.getSource().method_9213(WorldBossManager.literal("Lệnh /wb fight chỉ dùng được trong game bởi người chơi!", RED));
                            return 0;
                        }
                        return manager.joinActiveBossBattle(player) ? 1 : 0;
                    }))
                .then(class_2170.method_9247("spawn")
                    .requires(src -> src.method_9259(2))
                    .executes(ctx -> doSpawn(ctx.getSource(), manager, null, null, null, null, false))
                    .then(class_2170.method_9244("species", StringArgumentType.word())
                        .executes(ctx -> doSpawn(ctx.getSource(), manager, StringArgumentType.getString(ctx, "species"), null, null, null, false))
                        .then(class_2170.method_9244("level", IntegerArgumentType.integer(1, 100))
                            .executes(ctx -> doSpawn(ctx.getSource(), manager,
                                StringArgumentType.getString(ctx, "species"),
                                IntegerArgumentType.getInteger(ctx, "level"), null, null, false))
                            .then(class_2170.method_9244("hpMultiplier", IntegerArgumentType.integer(1, 100))
                                .executes(ctx -> doSpawn(ctx.getSource(), manager,
                                    StringArgumentType.getString(ctx, "species"),
                                    IntegerArgumentType.getInteger(ctx, "level"),
                                    IntegerArgumentType.getInteger(ctx, "hpMultiplier"), null, false))
                                .then(class_2170.method_9244("scale", FloatArgumentType.floatArg(1.0f, 30.0f))
                                    .executes(ctx -> doSpawn(ctx.getSource(), manager,
                                        StringArgumentType.getString(ctx, "species"),
                                        IntegerArgumentType.getInteger(ctx, "level"),
                                        IntegerArgumentType.getInteger(ctx, "hpMultiplier"),
                                        FloatArgumentType.getFloat(ctx, "scale"), false)))))))
                .then(class_2170.method_9247("spawnhere")
                    .requires(src -> src.method_9259(2))
                    .executes(ctx -> doSpawn(ctx.getSource(), manager, null, null, null, null, true))
                    .then(class_2170.method_9244("species", StringArgumentType.word())
                        .executes(ctx -> doSpawn(ctx.getSource(), manager, StringArgumentType.getString(ctx, "species"), null, null, null, true))
                        .then(class_2170.method_9244("level", IntegerArgumentType.integer(1, 100))
                            .executes(ctx -> doSpawn(ctx.getSource(), manager,
                                StringArgumentType.getString(ctx, "species"),
                                IntegerArgumentType.getInteger(ctx, "level"), null, null, true))
                            .then(class_2170.method_9244("hpMultiplier", IntegerArgumentType.integer(1, 100))
                                .executes(ctx -> doSpawn(ctx.getSource(), manager,
                                    StringArgumentType.getString(ctx, "species"),
                                    IntegerArgumentType.getInteger(ctx, "level"),
                                    IntegerArgumentType.getInteger(ctx, "hpMultiplier"), null, true))
                                .then(class_2170.method_9244("scale", FloatArgumentType.floatArg(1.0f, 30.0f))
                                    .executes(ctx -> doSpawn(ctx.getSource(), manager,
                                        StringArgumentType.getString(ctx, "species"),
                                        IntegerArgumentType.getInteger(ctx, "level"),
                                        IntegerArgumentType.getInteger(ctx, "hpMultiplier"),
                                        FloatArgumentType.getFloat(ctx, "scale"), true)))))))
                .then(class_2170.method_9247("tp")
                    .requires(src -> src.method_9259(2))
                    .executes(ctx -> {
                        class_3222 player = ctx.getSource().method_9207();
                        if (manager.teleportToBoss(player)) {
                            ctx.getSource().method_9226(() -> WorldBossManager.literal("✦ Đã dịch chuyển tới vị trí World Boss!", GREEN), false);
                            return 1;
                        }
                        ctx.getSource().method_9213(WorldBossManager.literal("Hiện không có World Boss nào đang hoạt động.", RED));
                        return 0;
                    }))
                .then(class_2170.method_9247("forcecatch")
                    .requires(src -> src.method_9259(2))
                    .executes(ctx -> {
                        if (manager.forceEnterCatchPhase()) {
                            ctx.getSource().method_9226(() -> WorldBossManager.literal("✦ Đã chuyển Boss sang trạng thái CHOÁNG (có thể ném bóng)!", GREEN), true);
                            return 1;
                        }
                        ctx.getSource().method_9213(WorldBossManager.literal("Không có Boss đang trong giai đoạn chiến đấu.", RED));
                        return 0;
                    }))
                .then(class_2170.method_9247("clear")
                    .requires(src -> src.method_9259(2))
                    .executes(ctx -> {
                        int removed = manager.clearActiveBoss(true);
                        if (removed > 0) {
                            final int n = removed;
                            ctx.getSource().method_9226(() -> WorldBossManager.literal("✔ Đã xóa sạch " + n + " World Boss trên bản đồ!", YELLOW), true);
                            return n;
                        }
                        ctx.getSource().method_9213(WorldBossManager.literal("Không tìm thấy World Boss nào đang tồn tại.", RED));
                        return 0;
                    }))
                .then(class_2170.method_9247("purge")
                    .requires(src -> src.method_9259(2))
                    .executes(ctx -> {
                        int removed = manager.clearActiveBoss(false);
                        final int n = removed;
                        ctx.getSource().method_9226(() -> WorldBossManager.literal("✔ Đã quét và xóa " + n + " World Boss tồn đọng trên toàn bộ chunk đang tải!", GREEN), true);
                        return n;
                    }))
                .then(class_2170.method_9247("reload")
                    .requires(src -> src.method_9259(2))
                    .executes(ctx -> {
                        manager.reloadConfig();
                        ctx.getSource().method_9226(() -> WorldBossManager.literal("✔ Đã tải lại config/legendary_world_boss.json!", GREEN), true);
                        return 1;
                    }))
                .then(class_2170.method_9247("selftest")
                    .requires(src -> src.method_9259(2))
                    .executes(ctx -> {
                        String res = manager.runLiveSelfTest();
                        ctx.getSource().method_9226(() -> WorldBossManager.literal(res, res.contains("ALL_PASS=true") ? GREEN : RED), false);
                        return res.contains("ALL_PASS=true") ? 1 : 0;
                    }))
        );
    }

    private static int showStatus(class_2168 src, WorldBossManager manager) {
        BossState st = manager.getState();
        long now = System.currentTimeMillis();

        if (st.activeBoss != null) {
            BossState.ActiveBoss b = st.activeBoss;
            long remainSec = Math.max(0L, (b.expiresAtMs - now) / 1000L);

            src.method_9226(() -> WorldBossManager.literal("═══ TRẠNG THÁI WORLD BOSS ═══", GOLD, BOLD), false);
            src.method_9226(() -> WorldBossManager.literal("▶ Boss: ", GRAY)
                .method_10852(WorldBossManager.literal(b.displayName + " Lv." + b.level, b.isMythical ? LIGHT_PURPLE : GOLD, BOLD))
                .method_10852(b.bossShiny ? WorldBossManager.literal(" ✨ SHINY", YELLOW, BOLD) : WorldBossManager.literal("", WHITE)), false);
            src.method_9226(() -> WorldBossManager.literal("▶ Tọa độ: ", GRAY)
                .method_10852(WorldBossManager.literal("(" + b.spawnX + ", " + b.spawnY + ", " + b.spawnZ + ")", AQUA, BOLD))
                .method_10852(WorldBossManager.literal(" [" + b.biomeName + "]", GREEN)), false);

            if (b.phase == BossState.Phase.BATTLE) {
                int pct = (int) Math.round(b.currentHp * 100.0 / Math.max(1, b.maxHp));
                int fighters = manager.getActiveFighterCount();
                src.method_9226(() -> WorldBossManager.literal("▶ Giai đoạn: ", GRAY)
                    .method_10852(WorldBossManager.literal("ĐANG CHIẾN ĐẤU HỘI ĐỒNG (" + fighters + " người đang đánh • Bấm R hoặc /wb fight)", RED, BOLD)), false);
                src.method_9226(() -> WorldBossManager.literal("▶ Máu: ", GRAY)
                    .method_10852(WorldBossManager.literal(b.currentHp + " / " + b.maxHp + " HP (" + pct + "%)", RED, BOLD))
                    .method_10852(WorldBossManager.literal(" | Còn: " + WorldBossManager.formatTime(remainSec), YELLOW)), false);

                List<Map.Entry<String, Integer>> top = manager.getSortedDamageLeaderboard(b);
                if (!top.isEmpty()) {
                    src.method_9226(() -> WorldBossManager.literal("▶ Top Sát Thương:", GOLD), false);
                    int i = 1;
                    for (Map.Entry<String, Integer> e : top) {
                        if (i > 5) break;
                        final int rank = i++;
                        final String name = b.playerNames.getOrDefault(e.getKey(), "Trainer");
                        final int dmg = e.getValue();
                        src.method_9226(() -> WorldBossManager.literal("  #" + rank + " " + name + ": " + dmg + " HP", WHITE), false);
                    }
                }
            } else {
                src.method_9226(() -> WorldBossManager.literal("▶ Giai đoạn: ", GRAY)
                    .method_10852(WorldBossManager.literal("ĐÃ BỊ HẠ - NÉM BÓNG BẮT NGAY!", GREEN, BOLD)), false);
                src.method_9226(() -> WorldBossManager.literal("▶ Thời gian bắt còn: ", GRAY)
                    .method_10852(WorldBossManager.literal(WorldBossManager.formatTime(remainSec), YELLOW, BOLD))
                    .method_10852(WorldBossManager.literal(" | Đã bắt: " + b.caughtPlayers.size() + " người", AQUA)), false);

                class_3222 player = src.method_44023();
                if (player != null) {
                    String pid = player.method_5667().toString();
                    boolean caught = b.caughtPlayers.contains(pid);
                    boolean limitHit = manager.getConfig().maxThrowsPerPlayer > 0 && b.attemptedCatchers.contains(pid);
                    class_5250 chanceLine;
                    if (caught) {
                        chanceLine = WorldBossManager.literal("▶ Trạng thái của bạn: ĐÃ BẮT THÀNH CÔNG (không thể bắt thêm đợt này)", GREEN, BOLD);
                    } else if (limitHit) {
                        chanceLine = WorldBossManager.literal("▶ Trạng thái của bạn: ĐÃ HẾT LƯỢT NÉM", RED, BOLD);
                    } else {
                        chanceLine = WorldBossManager.literal("▶ Trạng thái của bạn: CHƯA BẮT (có thể ném bóng bắt ngay — tối đa 1 con!)", AQUA, BOLD);
                    }
                    src.method_9226(() -> chanceLine, false);
                }
            }
            return 1;
        }

        long fixedSec = Math.max(0L, (st.nextFixedSpawnAtMs - now) / 1000L);
        long randSec = Math.max(0L, (st.nextRandomCheckAtMs - now) / 1000L);
        int chancePct = (int) Math.round(manager.getConfig().randomSpawnChance * 100.0);

        src.method_9226(() -> WorldBossManager.literal("═══ WORLD BOSS HIỆN CHƯA XUẤT HIỆN ═══", GOLD, BOLD), false);
        src.method_9226(() -> WorldBossManager.literal("▶ Đợt cố định (6h) kế tiếp: ", GRAY)
            .method_10852(WorldBossManager.literal(WorldBossManager.formatTime(fixedSec), AQUA, BOLD)), false);
        src.method_9226(() -> WorldBossManager.literal("▶ Lần quay Boss đột xuất (" + chancePct + "%) kế tiếp: ", GRAY)
            .method_10852(WorldBossManager.literal(WorldBossManager.formatTime(randSec), YELLOW, BOLD)), false);
        return 1;
    }

    private static int doSpawn(class_2168 src, WorldBossManager manager, String species, Integer level, Integer hpMultiplier, Float scale, boolean here) {
        SafeLocationFinder.SpawnSpot spot = null;
        if (here) {
            class_3222 player = src.method_44023();
            if (player == null) {
                src.method_9213(WorldBossManager.literal("Lệnh spawnhere chỉ dùng được trong game bởi người chơi!", RED));
                return 0;
            }
            // Spawn cleanly ahead of the player based on Kaiju scale so it towers in front without swallowing camera
            float estScale;
            if (scale != null) {
                estScale = scale;
            } else if (hpMultiplier != null) {
                Species sp = (species != null && !species.isEmpty()) ? WorldBossManager.resolveSpecies(species) : null;
                estScale = manager.computeScaleForHpMultiplier(sp, hpMultiplier);
            } else {
                estScale = 10.0f;
            }
            double dist = Math.min(28.0, 6.0 + estScale * 0.95);
            class_243 look = player.method_5720();
            double horizLen = Math.hypot(look.field_1352, look.field_1350);
            double dx = (horizLen > 0.01) ? (look.field_1352 / horizLen) * dist : dist;
            double dz = (horizLen > 0.01) ? (look.field_1350 / horizLen) * dist : 0.0;
            int x = (int) Math.floor(player.method_23317() + dx);
            int y = (int) Math.floor(player.method_23318());
            int z = (int) Math.floor(player.method_23321() + dz);
            class_3218 overworld = src.method_9211().method_30002();
            String biome = SafeLocationFinder.resolveBiomeName(overworld, new class_2338(x, y, z));
            spot = new SafeLocationFinder.SpawnSpot(x, y, z, biome);
        }

        BossState.ActiveBoss spawned = manager.spawnWorldBoss(species, level, hpMultiplier, scale, spot, false);
        if (spawned == null) {
            src.method_9213(WorldBossManager.literal("Không tìm thấy Pokémon '" + species + "' hoặc không có loài hợp lệ!", RED));
            return 0;
        }
        src.method_9226(() -> WorldBossManager.literal("✔ Đã triệu hồi World Boss " + spawned.displayName
            + " Lv." + spawned.level + " [" + spawned.maxHp + " HP | " + spawned.battleDurationMinutes + " phút] tại ("
            + spawned.spawnX + ", " + spawned.spawnY + ", " + spawned.spawnZ + ")!", GREEN), true);
        return 1;
    }
}
