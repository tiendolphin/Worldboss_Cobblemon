package com.cobbleverse.activities;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.class_1799;
import net.minecraft.class_2168;
import net.minecraft.class_2170;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_5250;
import net.minecraft.class_9334;

import static com.cobbleverse.activities.RewardHelper.*;

public final class ActivitiesCommands {
    private ActivitiesCommands() {}

    public static void register(CommandDispatcher<class_2168> dispatcher, ActivitiesManager manager) {
        // /menu, /hub, /chucnang — 100% PURE public Server Feature Hub GUI (no need to memorize commands!)
        for (String alias : new String[]{"menu", "hub", "chucnang"}) {
            dispatcher.register(
                class_2170.method_9247(alias)
                    .requires(src -> true)
                    .executes(ctx -> {
                        class_3222 p = ctx.getSource().method_44023();
                        if (p == null) {
                            ctx.getSource().method_9226(() -> txt("COBBLEVERSE Hub: /menu | /nv | /bingo | /chotroi | /shop | /thinh | /wb | /doiten", GOLD), false);
                            return 1;
                        }
                        manager.openHubMenu(p);
                        return 1;
                    })
            );
        }

        // 100% PUBLIC player commands (explicit .requires(src -> true), ZERO OP subcommands attached to /chotroi!)
        for (String alias : new String[]{"nv", "quest", "quests"}) {
            dispatcher.register(
                class_2170.method_9247(alias)
                    .requires(src -> true)
                    .executes(ctx -> {
                        class_3222 p = ctx.getSource().method_44023();
                        if (p == null) {
                            ctx.getSource().method_9226(() -> txt("Daily=" + manager.getState().dailyQuests.size()
                                + "/" + QuestCatalog.DAILY_POOL.size()
                                + " Weekly=" + manager.getState().weeklyQuests.size()
                                + "/" + QuestCatalog.WEEKLY_POOL.size(), AQUA), false);
                            return 1;
                        }
                        manager.openQuestsMenu(p, false);
                        return 1;
                    })
                    .then(class_2170.method_9247("tuan")
                        .requires(src -> true)
                        .executes(ctx -> {
                            class_3222 p = ctx.getSource().method_44023();
                            if (p != null) manager.openQuestsMenu(p, true);
                            return 1;
                        }))
                    .then(class_2170.method_9247("weekly")
                        .requires(src -> true)
                        .executes(ctx -> {
                            class_3222 p = ctx.getSource().method_44023();
                            if (p != null) manager.openQuestsMenu(p, true);
                            return 1;
                        }))
                    .then(class_2170.method_9247("resetdaily")
                        .requires(src -> src.method_9259(2))
                        .executes(ctx -> {
                            manager.regenerateDailyQuests(true);
                            ctx.getSource().method_9226(() -> txt("✔ Đã làm mới " + manager.getState().dailyQuests.size() + " Nhiệm vụ Ngày (từ kho 50 nhiệm vụ)!", GREEN), true);
                            return 1;
                        }))
                    .then(class_2170.method_9247("resetweekly")
                        .requires(src -> src.method_9259(2))
                        .executes(ctx -> {
                            manager.regenerateWeeklyQuests(true);
                            ctx.getSource().method_9226(() -> txt("✔ Đã làm mới " + manager.getState().weeklyQuests.size() + " Nhiệm vụ Tuần (từ kho 75 nhiệm vụ)!", GREEN), true);
                            return 1;
                        }))
            );
        }

        // /bingo — 100% public
        dispatcher.register(
            class_2170.method_9247("bingo")
                .requires(src -> true)
                .executes(ctx -> {
                    class_3222 p = ctx.getSource().method_44023();
                    if (p == null) {
                        ctx.getSource().method_9226(() -> txt("Bingo cells: " + manager.getState().bingo.speciesNames.size()
                            + " (" + String.join(", ", manager.getState().bingo.speciesNames.subList(0, Math.min(5, manager.getState().bingo.speciesNames.size()))) + "...)", AQUA), false);
                        return 1;
                    }
                    manager.openBingoMenu(p);
                    return 1;
                })
                .then(class_2170.method_9247("reset")
                    .requires(src -> src.method_9259(2))
                    .executes(ctx -> {
                        manager.regenerateBingoBoard(true);
                        ctx.getSource().method_9226(() -> txt("✔ Đã tạo bảng Bingo 5×5 mới!", GREEN), true);
                        return 1;
                    }))
        );

        // /chotroi, /market, /ct, /cho — 100% PURE public leaf commands (ZERO OP children!)
        for (String alias : new String[]{"chotroi", "market", "ct", "cho"}) {
            dispatcher.register(
                class_2170.method_9247(alias)
                    .requires(src -> true)
                    .executes(ctx -> {
                        class_3222 p = ctx.getSource().method_44023();
                        if (p == null) {
                            StringBuilder sb = new StringBuilder("Chợ Trời (" + manager.getState().market.listings.size() + " slots): ");
                            for (int i = 0; i < Math.min(4, manager.getState().market.listings.size()); i++) {
                                ActivitiesState.MarketListing l = manager.getState().market.listings.get(i);
                                sb.append(l.displayName).append("=").append(fmtNum(l.price)).append(" CD ");
                            }
                            final String out = sb.toString();
                            ctx.getSource().method_9226(() -> txt(out, GOLD), false);
                            return 1;
                        }
                        manager.openMarketMenu(p);
                        return 1;
                    })
            );
        }

        // /shop, /cuahang — 100% PURE public Ores (Galar Particle) & Building Blocks Shop (CobbleDollars)
        for (String alias : new String[]{"shop", "cuahang"}) {
            dispatcher.register(
                class_2170.method_9247(alias)
                    .requires(src -> true)
                    .executes(ctx -> {
                        class_3222 p = ctx.getSource().method_44023();
                        if (p == null) {
                            ctx.getSource().method_9226(() -> txt("Cửa Hàng Quặng & Block: "
                                + ServerShopCatalog.CATEGORIES.size() + " danh mục, "
                                + ServerShopCatalog.totalItemCount() + " vật phẩm (CobbleDollars)", AQUA), false);
                            return 1;
                        }
                        manager.openShopMenu(p, 0);
                        return 1;
                    })
            );
        }

        // /thinh, /airdrop — 100% public view
        for (String alias : new String[]{"thinh", "airdrop"}) {
            dispatcher.register(
                class_2170.method_9247(alias)
                    .requires(src -> true)
                    .executes(ctx -> {
                        class_3222 p = ctx.getSource().method_44023();
                        if (p != null) {
                            manager.sendAirdropInfo(p);
                        } else {
                            ActivitiesState.ActiveAirdrop d = manager.getState().activeAirdrop;
                            if (d != null) {
                                ctx.getSource().method_9226(() -> txt("Active Airdrop: (" + d.x + ", " + d.y + ", " + d.z + ") [" + d.biomeName + "]", AQUA), false);
                            } else {
                                long sec = Math.max(0L, (manager.getState().nextAirdropAtMs - System.currentTimeMillis()) / 1000L);
                                ctx.getSource().method_9226(() -> txt("No active Airdrop. Next in " + fmtTime(sec), YELLOW), false);
                            }
                        }
                        return 1;
                    })
                    .then(class_2170.method_9247("spawn")
                        .requires(src -> src.method_9259(2))
                        .executes(ctx -> {
                            class_3222 p = ctx.getSource().method_44023();
                            ActivitiesState.ActiveAirdrop d = manager.spawnAirdrop(p, null);
                            if (d != null) {
                                ctx.getSource().method_9226(() -> txt("✔ Đã thả Hòm Thính tại (" + d.x + ", " + d.y + ", " + d.z + ") [" + d.biomeName + "]!", GREEN), true);
                                return 1;
                            }
                            return 0;
                        }))
                    .then(class_2170.method_9247("spawnhere")
                        .requires(src -> src.method_9259(2))
                        .executes(ctx -> {
                            class_3222 p = ctx.getSource().method_44023();
                            if (p == null) {
                                ctx.getSource().method_9213(txt("Lệnh spawnhere chỉ dùng được trong game bởi người chơi!", RED));
                                return 0;
                            }
                            class_243 look = p.method_5720();
                            double len = Math.hypot(look.field_1352, look.field_1350);
                            double dx = len > 0.01 ? (look.field_1352 / len) * 4.0 : 4.0;
                            double dz = len > 0.01 ? (look.field_1350 / len) * 4.0 : 0.0;
                            int x = (int) Math.floor(p.method_23317() + dx);
                            int y = (int) Math.floor(p.method_23318());
                            int z = (int) Math.floor(p.method_23321() + dz);
                            class_3218 overworld = ctx.getSource().method_9211().method_30002();
                            String biome = SafeAirdropSpotFinder.resolveBiomeName(overworld, new class_2338(x, y, z));
                            ActivitiesState.ActiveAirdrop d = manager.spawnAirdrop(p, new SafeAirdropSpotFinder.Spot(x, y, z, biome));
                            if (d != null) {
                                ctx.getSource().method_9226(() -> txt("✔ Đã thả Hòm Thính trước mặt tại (" + d.x + ", " + d.y + ", " + d.z + ")!", GREEN), true);
                                return 1;
                            }
                            return 0;
                        }))
                    .then(class_2170.method_9247("tp")
                        .requires(src -> src.method_9259(2))
                        .executes(ctx -> {
                            class_3222 p = ctx.getSource().method_9207();
                            ActivitiesState.ActiveAirdrop d = manager.getState().activeAirdrop;
                            if (d == null) {
                                ctx.getSource().method_9213(txt("Hiện không có Hòm Thính nào đang rơi.", RED));
                                return 0;
                            }
                            class_3218 overworld = ctx.getSource().method_9211().method_30002();
                            p.method_14251(overworld, d.x + 2.5, d.y + 1.0, d.z + 0.5, 90.0f, 0.0f);
                            ctx.getSource().method_9226(() -> txt("✦ Đã dịch chuyển tới Hòm Thính!", GREEN), false);
                            return 1;
                        }))
                    .then(class_2170.method_9247("clear")
                        .requires(src -> src.method_9259(2))
                        .executes(ctx -> {
                            if (manager.removeAirdropBlocksAndClear(false)) {
                                ctx.getSource().method_9226(() -> txt("✔ Đã thu hồi sạch Hòm Thính & xả chunk!", YELLOW), true);
                                return 1;
                            }
                            ctx.getSource().method_9213(txt("Không có Hòm Thính nào đang tồn tại.", RED));
                            return 0;
                        }))
            );
        }

        // /doiten & /rename — 100% PUBLIC colored item renaming (supports &, &#RRGGBB, gradients, and 'reset')
        for (String alias : new String[]{"doiten", "rename"}) {
            dispatcher.register(
                class_2170.method_9247(alias)
                    .requires(src -> true)
                    .executes(ctx -> showRenameHelp(ctx.getSource()))
                    .then(class_2170.method_9244("ten", StringArgumentType.greedyString())
                        .executes(ctx -> executeRename(ctx.getSource(), StringArgumentType.getString(ctx, "ten"))))
            );
        }

        // /ram (inspect RAM, chunks, forced chunks, top entities, per-player hotspots) & /ram clear
        dispatcher.register(
            class_2170.method_9247("ram")
                .requires(src -> src.method_9259(2))
                .executes(ctx -> showRamReport(ctx.getSource()))
                .then(class_2170.method_9247("clear")
                    .executes(ctx -> runRamClear(ctx.getSource(), false)))
                .then(class_2170.method_9247("force")
                    .executes(ctx -> runRamClear(ctx.getSource(), true)))
        );

        // /xaram, /clearram (1-command chunk unload + RAM cleanup)
        for (String alias : new String[]{"xaram", "clearram"}) {
            dispatcher.register(
                class_2170.method_9247(alias)
                    .requires(src -> src.method_9259(2))
                    .executes(ctx -> runRamClear(ctx.getSource(), false))
                    .then(class_2170.method_9247("force")
                        .executes(ctx -> runRamClear(ctx.getSource(), true)))
            );
        }

        // /activities admin hub
        dispatcher.register(
            class_2170.method_9247("activities")
                .requires(src -> src.method_9259(2))
                .then(class_2170.method_9247("reload")
                    .executes(ctx -> {
                        manager.reloadConfig();
                        ctx.getSource().method_9226(() -> txt("✔ Đã tải lại config/cobbleverse_activities.json!", GREEN), true);
                        return 1;
                    }))
                .then(class_2170.method_9247("refresh")
                    .executes(ctx -> {
                        manager.refreshMarket(true);
                        ctx.getSource().method_9226(() -> txt("✔ Đã làm mới Chợ Trời Pokémon!", GREEN), true);
                        return 1;
                    }))
                .then(class_2170.method_9247("ram")
                    .executes(ctx -> showRamReport(ctx.getSource())))
                .then(class_2170.method_9247("gc")
                    .executes(ctx -> runRamClear(ctx.getSource(), false)))
                .then(class_2170.method_9247("selftest")
                    .executes(ctx -> {
                        String res = manager.runLiveEdgeCaseSelfTest();
                        ctx.getSource().method_9226(() -> txt(res, res.contains("ALL_PASS=true") ? GREEN : RED), false);
                        return res.contains("ALL_PASS=true") ? 1 : 0;
                    }))
        );
    }

    private static int showRenameHelp(class_2168 src) {
        src.method_9226(() -> txt("✦ [HƯỚNG DẪN ĐỔI TÊN VẬT PHẨM CÓ MÀU] ✦", GOLD, BOLD), false);
        src.method_9226(() -> txt("1. Trong Đe (Anvil): ", YELLOW, BOLD)
            .method_10852(txt("Gõ trực tiếp mã ", WHITE))
            .method_10852(txt("&", AQUA, BOLD))
            .method_10852(txt(", ", WHITE))
            .method_10852(txt("&#RRGGBB", LIGHT_PURPLE, BOLD))
            .method_10852(txt(" hoặc ", WHITE))
            .method_10852(txt("<#FF0000:#00FFFF>Chữ", GREEN, BOLD)), false);
        src.method_9226(() -> txt("2. Lệnh nhanh: ", YELLOW, BOLD)
            .method_10852(txt("/doiten <tên_mới>", AQUA, BOLD))
            .method_10852(txt(" (đổi món đang cầm) | ", GRAY))
            .method_10852(txt("/doiten reset", RED))
            .method_10852(txt(" (về tên gốc)", GRAY)), false);
        src.method_9226(() -> ColorTextParser.parse("&7Mã màu: &0&&0 &1&&1 &2&&2 &3&&3 &4&&4 &5&&5 &6&&6 &7&&7 &8&&8 &9&&9 &a&&a &b&&b &c&&c &d&&d &e&&e &f&&f"), false);
        src.method_9226(() -> ColorTextParser.parse("&7Kiểu chữ: &f&lIn Đậm(&&l)&r &f&oNghiêng(&&o)&r &f&nGạch Chân(&&n)&r &f&mGạch Ngang(&&m)&r"), false);
        src.method_9226(() -> txt("Ví dụ: ", GRAY)
            .method_10852(ColorTextParser.parse("&6&lKiếm Rồng"))
            .method_10852(txt(" | ", DARK_GRAY))
            .method_10852(ColorTextParser.parse("&#FF66CC&lTrượng Tiên"))
            .method_10852(txt(" | ", DARK_GRAY))
            .method_10852(ColorTextParser.parse("<#FF3B3B:#FFD700:#00E5FF>&lCầu Vồng</g>")), false);
        return 1;
    }

    private static int executeRename(class_2168 src, String rawName) {
        class_3222 player = src.method_44023();
        if (player == null) {
            src.method_9213(txt("Lệnh /doiten chỉ dùng được trong game bởi người chơi!", RED));
            return 0;
        }
        class_1799 held = player.method_6047();
        if (held == null || held.method_7960()) {
            src.method_9213(txt("✘ Bạn cần cầm vật phẩm trên tay chính trước khi gõ /doiten!", RED));
            return 0;
        }
        String trimmed = rawName == null ? "" : rawName.trim();
        if (trimmed.isEmpty()) {
            return showRenameHelp(src);
        }
        if ("reset".equalsIgnoreCase(trimmed)) {
            held.method_57381(class_9334.field_49631);
            src.method_9226(() -> txt("✔ Đã khôi phục tên gốc cho vật phẩm: ", GREEN)
                .method_10852(held.method_7964()), false);
            return 1;
        }
        if (trimmed.length() > 220) {
            src.method_9213(txt("✘ Chuỗi mã màu quá dài (tối đa 220 ký tự)!", RED));
            return 0;
        }
        class_5250 parsed = ColorTextParser.parse(trimmed);
        String visible = parsed.getString();
        if (visible.isBlank()) {
            src.method_9213(txt("✘ Tên vật phẩm không được để trống!", RED));
            return 0;
        }
        if (visible.length() > 64) {
            src.method_9213(txt("✘ Tên hiển thị quá dài (tối đa 64 ký tự chữ)!", RED));
            return 0;
        }

        held.method_57379(class_9334.field_49631, parsed);
        try {
            player.method_17356(class_3417.field_14709, class_3419.field_15248, 0.7f, 1.35f);
        } catch (Throwable ignored) {}
        src.method_9226(() -> txt("✔ Đã đổi tên vật phẩm thành: ", GREEN).method_10852(parsed), false);
        return 1;
    }

    private static int showRamReport(class_2168 src) {
        for (class_5250 line : ChunkRamCleaner.buildRamReport(src.method_9211())) {
            final class_5250 l = line;
            src.method_9226(() -> l, false);
        }
        return 1;
    }

    private static int runRamClear(class_2168 src, boolean clearForced) {
        ChunkRamCleaner.CleanupReport r = ChunkRamCleaner.runFullCleanup(src.method_9211(), true, clearForced);
        int chunksFreed = Math.max(0, r.chunksBefore() - r.chunksAfter());
        long mbFreed = Math.max(0L, r.heapUsedBeforeMb() - r.heapUsedAfterMb());

        src.method_9226(() -> txt("✔ [XẢ CHUNK & RAM HOÀN TẤT]", GREEN, BOLD), true);
        src.method_9226(() -> txt("▶ Chunks: ", GRAY)
            .method_10852(txt(r.chunksBefore() + " → " + r.chunksAfter() + " chunks", AQUA, BOLD))
            .method_10852(txt(" (đã xả " + chunksFreed + " chunks" + (r.forcedCleared() > 0 ? ", gỡ " + r.forcedCleared() + " forced chunks" : "") + ")", WHITE)), false);
        src.method_9226(() -> txt("▶ Java Heap: ", GRAY)
            .method_10852(txt(r.heapUsedBeforeMb() + " MB → " + r.heapUsedAfterMb() + " MB / " + r.heapMaxMb() + " MB", YELLOW, BOLD))
            .method_10852(txt(" (giải phóng " + mbFreed + " MB, OS đang giữ " + r.heapCommittedMb() + " MB)", WHITE)), false);
        if (r.disableExplicitGcFlag()) {
            src.method_9226(() -> txt("ℹ Lưu ý: Máy chủ đang bật cờ -XX:+DisableExplicitGC nên Java bỏ qua System.gc(); chunk đã được xả sạch!", YELLOW), false);
        }
        return 1;
    }
}
