package com.cobbleverse.activities;

import java.util.*;

/**
 * Complete catalog of 50 Daily Quests (D01-D50) and 75 Weekly Quests (W01-W75)
 * across 7 diverse gameplay pillars (Explore, Catch, Combat, Training, Care/Farm, Survival, Server Activities).
 * Smart balanced picker guarantees all 7 pillars are represented with zero duplicate groups per cycle!
 */
public final class QuestCatalog {
    private QuestCatalog() {}

    public static final String PILLAR_EXPLORE = "THÁM HIỂM";
    public static final String PILLAR_CATCH = "SĂN BẮT";
    public static final String PILLAR_COMBAT = "CHIẾN ĐẤU";
    public static final String PILLAR_TRAIN = "HUẤN LUYỆN";
    public static final String PILLAR_CARE = "CHĂM SÓC";
    public static final String PILLAR_SURVIVAL = "SINH TỒN";
    public static final String PILLAR_SERVER = "SỰ KIỆN SV";

    public record QuestTemplate(
        String id,
        String pillar,
        String dedupGroup,
        ActivitiesState.QuestAction action,
        String param,
        String title,
        int goal,
        String iconId
    ) {
        public ActivitiesState.QuestDef toQuestDef() {
            ActivitiesState.QuestDef q = new ActivitiesState.QuestDef();
            q.id = id;
            q.pillar = pillar;
            q.action = action;
            q.targetType = param;
            q.targetTypeVi = pillar;
            q.title = title;
            q.goal = goal;
            q.iconId = iconId;
            return q;
        }
    }

    public static final List<QuestTemplate> DAILY_POOL = List.of(
        // ==================== 1. THÁM HIỂM, POKÉDEX & DI CHUYỂN (8: D01-D08) ====================
        new QuestTemplate("D01", PILLAR_EXPLORE, "scan", ActivitiesState.QuestAction.SCAN_POKEMON, "",
            "Dùng Pokédex soi quét 6 Pokémon hoang dã", 6, "minecraft:spyglass"),
        new QuestTemplate("D02", PILLAR_EXPLORE, "pokedex", ActivitiesState.QuestAction.REGISTER_POKEDEX, "",
            "Đăng ký 2 loài mới vào Pokédex", 2, "minecraft:writable_book"),
        new QuestTemplate("D03", PILLAR_EXPLORE, "biome", ActivitiesState.QuestAction.VISIT_BIOME, "",
            "Du lịch qua 5 quần xã (Biome) khác nhau", 5, "minecraft:compass"),
        new QuestTemplate("D04", PILLAR_EXPLORE, "travel", ActivitiesState.QuestAction.TRAVEL_METERS, "",
            "Cưỡi Pokémon hoặc khám phá 1,500 mét", 1500, "minecraft:saddle"),
        new QuestTemplate("D05", PILLAR_EXPLORE, "catch_nether", ActivitiesState.QuestAction.CATCH_DIMENSION, "nether",
            "Bắt 2 Pokémon tại Nether", 2, "minecraft:netherrack"),
        new QuestTemplate("D06", PILLAR_EXPLORE, "catch_cave", ActivitiesState.QuestAction.CATCH_BELOW_Y, "45",
            "Bắt 3 Pokémon ở dưới lòng đất (Y < 45)", 3, "minecraft:deepslate"),
        new QuestTemplate("D07", PILLAR_EXPLORE, "catch_peak", ActivitiesState.QuestAction.CATCH_ABOVE_Y, "110",
            "Bắt 3 Pokémon ở vùng núi cao (Y > 110)", 3, "minecraft:snow_block"),
        new QuestTemplate("D08", PILLAR_EXPLORE, "catch_night", ActivitiesState.QuestAction.CATCH_NIGHT, "",
            "Bắt 3 Pokémon vào ban đêm", 3, "minecraft:clock"),

        // ==================== 2. SĂN BẮT ĐA DẠNG & KỸ NĂNG BÓNG (10: D09-D18) ====================
        new QuestTemplate("D09", PILLAR_CATCH, "catch_any", ActivitiesState.QuestAction.CATCH_ANY, "",
            "Bắt 6 Pokémon bất kỳ", 6, "cobblemon:poke_ball"),
        new QuestTemplate("D10", PILLAR_CATCH, "catch_unique", ActivitiesState.QuestAction.CATCH_UNIQUE_SPECIES, "",
            "Bắt 4 loài Pokémon khác nhau trong ngày", 4, "cobblemon:great_ball"),
        new QuestTemplate("D11", PILLAR_CATCH, "catch_lv", ActivitiesState.QuestAction.CATCH_MIN_LEVEL, "35",
            "Bắt 3 Pokémon cấp Lv.35+", 3, "cobblemon:ultra_ball"),
        new QuestTemplate("D12", PILLAR_CATCH, "catch_ball_poke", ActivitiesState.QuestAction.CATCH_BALL_GROUP, "poke",
            "Bắt 2 Pokémon bằng Poké Ball thường", 2, "cobblemon:poke_ball"),
        new QuestTemplate("D13", PILLAR_CATCH, "catch_ball_spec", ActivitiesState.QuestAction.CATCH_BALL_GROUP, "special",
            "Bắt 2 Pokémon bằng bóng chuyên dụng (Quick/Dusk/Net...)", 2, "cobblemon:quick_ball"),
        new QuestTemplate("D14", PILLAR_CATCH, "catch_evolved", ActivitiesState.QuestAction.CATCH_EVOLVED, "",
            "Bắt 2 Pokémon ở dạng đã tiến hóa (bậc 2+)", 2, "cobblemon:timer_ball"),
        new QuestTemplate("D15", PILLAR_CATCH, "catch_grp_elem", ActivitiesState.QuestAction.CATCH_TYPE_GROUP, "elemental",
            "Bắt 3 Pokémon nhóm Nguyên Tố (Lửa/Nước/Cỏ/Điện)", 3, "minecraft:blaze_powder"),
        new QuestTemplate("D16", PILLAR_CATCH, "catch_grp_nat", ActivitiesState.QuestAction.CATCH_TYPE_GROUP, "nature",
            "Bắt 3 Pokémon nhóm Tự Nhiên (Đất/Đá/Bọ/Bay/Độc)", 3, "minecraft:feather"),
        new QuestTemplate("D17", PILLAR_CATCH, "catch_grp_mys", ActivitiesState.QuestAction.CATCH_TYPE_GROUP, "mystic",
            "Bắt 2 Pokémon nhóm Huyền Bí (Ma/Bóng Tối/Tâm Linh/Tiên)", 2, "minecraft:amethyst_shard"),
        new QuestTemplate("D18", PILLAR_CATCH, "catch_grp_war", ActivitiesState.QuestAction.CATCH_TYPE_GROUP, "warrior",
            "Bắt 2 Pokémon nhóm Chiến Binh (Giác Đấu/Thép/Băng/Rồng)", 2, "minecraft:iron_sword"),

        // ==================== 3. CHIẾN ĐẤU, TRAINER & TUYỆT KỸ (9: D19-D27) ====================
        new QuestTemplate("D19", PILLAR_COMBAT, "defeat_any", ActivitiesState.QuestAction.DEFEAT_ANY, "",
            "Hạ gục 10 Pokémon hoang dã bất kỳ", 10, "minecraft:diamond_sword"),
        new QuestTemplate("D20", PILLAR_COMBAT, "win_wild", ActivitiesState.QuestAction.WIN_WILD_BATTLE, "",
            "Thắng 5 trận đấu Pokémon hoang dã", 5, "minecraft:golden_sword"),
        new QuestTemplate("D21", PILLAR_COMBAT, "defeat_lv", ActivitiesState.QuestAction.DEFEAT_MIN_LEVEL, "40",
            "Hạ gục 5 Pokémon cấp Lv.40+", 5, "minecraft:netherite_sword"),
        new QuestTemplate("D22", PILLAR_COMBAT, "win_trainer", ActivitiesState.QuestAction.WIN_TRAINER_BATTLE, "",
            "Thắng 2 trận đấu với NPC / Trainer (RCT)", 2, "minecraft:shield"),
        new QuestTemplate("D23", PILLAR_COMBAT, "gimmick", ActivitiesState.QuestAction.USE_BATTLE_GIMMICK, "any",
            "Kích hoạt Mega / Terastallize / Z-Move 1 lần", 1, "minecraft:nether_star"),
        new QuestTemplate("D24", PILLAR_COMBAT, "defeat_nether", ActivitiesState.QuestAction.DEFEAT_DIMENSION, "nether",
            "Hạ gục 4 Pokémon tại Nether", 4, "minecraft:magma_cream"),
        new QuestTemplate("D25", PILLAR_COMBAT, "defeat_elite_grp", ActivitiesState.QuestAction.DEFEAT_TYPE_GROUP, "elite",
            "Hạ gục 4 Pokémon nhóm Huyền Bí / Rồng / Thép", 4, "minecraft:dragon_breath"),
        new QuestTemplate("D26", PILLAR_COMBAT, "defeat_grp_elem", ActivitiesState.QuestAction.DEFEAT_TYPE_GROUP, "elemental",
            "Hạ gục 4 Pokémon nhóm Nguyên Tố (Lửa/Nước/Cỏ/Điện)", 4, "minecraft:blaze_powder"),
        new QuestTemplate("D27", PILLAR_COMBAT, "defeat_grp_nat", ActivitiesState.QuestAction.DEFEAT_TYPE_GROUP, "nature",
            "Hạ gục 4 Pokémon nhóm Tự Nhiên (Đất/Đá/Bọ/Bay/Độc)", 4, "minecraft:feather"),

        // ==================== 4. HUẤN LUYỆN PRO, TIẾN HÓA & LAI GIỐNG (7: D28-D34) ====================
        new QuestTemplate("D28", PILLAR_TRAIN, "levelup", ActivitiesState.QuestAction.LEVEL_UP_ANY, "",
            "Tăng tổng cộng 20 cấp cho Pokémon trong đội", 20, "minecraft:experience_bottle"),
        new QuestTemplate("D29", PILLAR_TRAIN, "ev", ActivitiesState.QuestAction.GAIN_EV, "",
            "Cày tổng cộng 20 điểm EV cho Pokémon", 20, "minecraft:golden_carrot"),
        new QuestTemplate("D30", PILLAR_TRAIN, "evolve", ActivitiesState.QuestAction.EVOLVE_POKEMON, "",
            "Tiến hóa 1 Pokémon bất kỳ", 1, "cobblemon:rare_candy"),
        new QuestTemplate("D31", PILLAR_TRAIN, "hatch", ActivitiesState.QuestAction.HATCH_EGG, "",
            "Ấp nở 1 trứng Pokémon (Cobbreeding)", 1, "minecraft:sniffer_egg"),
        new QuestTemplate("D32", PILLAR_TRAIN, "collect_egg", ActivitiesState.QuestAction.COLLECT_EGG, "",
            "Thu thập 1 quả trứng từ Pasture", 1, "minecraft:egg"),
        new QuestTemplate("D33", PILLAR_TRAIN, "exp_candy", ActivitiesState.QuestAction.USE_EXP_CANDY, "",
            "Cho Pokémon ăn 5 viên Kẹo XP (Exp Candy)", 5, "cobblemon:exp_candy_l"),
        new QuestTemplate("D34", PILLAR_TRAIN, "held_item", ActivitiesState.QuestAction.EQUIP_HELD_ITEM, "",
            "Gắn Held Item (đồ cầm tay) cho 2 Pokémon", 2, "minecraft:item_frame"),

        // ==================== 5. CÂU CÁ, NÔNG TRẠI & CHĂM SÓC (8: D35-D42) ====================
        new QuestTemplate("D35", PILLAR_CARE, "fish", ActivitiesState.QuestAction.FISH_POKEMON, "",
            "Câu dính 2 Pokémon bằng Cần Câu (Poké Rod)", 2, "minecraft:fishing_rod"),
        new QuestTemplate("D36", PILLAR_CARE, "fish_bait", ActivitiesState.QuestAction.FISH_WITH_BAIT, "",
            "Dùng mồi câu (Bait) câu thành công 1 Pokémon", 1, "minecraft:tropical_fish"),
        new QuestTemplate("D37", PILLAR_CARE, "apricorn", ActivitiesState.QuestAction.HARVEST_APRICORN, "",
            "Hái 12 quả Apricorn bất kỳ", 12, "minecraft:apple"),
        new QuestTemplate("D38", PILLAR_CARE, "berry", ActivitiesState.QuestAction.HARVEST_BERRY, "",
            "Thu hoạch 10 quả Berry Cobblemon", 10, "minecraft:sweet_berries"),
        new QuestTemplate("D39", PILLAR_CARE, "friendship", ActivitiesState.QuestAction.GAIN_FRIENDSHIP, "",
            "Tăng 15 điểm Thân Thiện (Friendship)", 15, "minecraft:pink_tulip"),
        new QuestTemplate("D40", PILLAR_CARE, "heal", ActivitiesState.QuestAction.HEAL_MACHINE, "",
            "Chữa trị đội hình tại Máy Hồi Máu 3 lần", 3, "cobblemon:healing_machine"),
        new QuestTemplate("D41", PILLAR_CARE, "nick_shoulder", ActivitiesState.QuestAction.NICKNAME_OR_SHOULDER, "",
            "Đặt biệt danh cho 1 Pokémon hoặc đeo lên vai", 1, "minecraft:name_tag"),
        new QuestTemplate("D42", PILLAR_CARE, "feed_snack", ActivitiesState.QuestAction.FEED_OR_SNACK, "",
            "Cho Pokémon ăn thức ăn / Poké Snack 3 lần", 3, "minecraft:cake"),

        // ==================== 6. KHAI THÁC & SINH TỒN (4: D43-D46) ====================
        new QuestTemplate("D43", PILLAR_SURVIVAL, "mine_evo", ActivitiesState.QuestAction.MINE_EVO_STONE_ORE, "",
            "Đào 3 quặng Đá Tiến Hóa (Evolution Stone Ore)", 3, "minecraft:iron_pickaxe"),
        new QuestTemplate("D44", PILLAR_SURVIVAL, "mine_tumble", ActivitiesState.QuestAction.MINE_TUMBLESTONE_OR_ORE, "",
            "Đào 8 khối Tumblestone hoặc Quặng Sắt/Vàng", 8, "minecraft:raw_gold"),
        new QuestTemplate("D45", PILLAR_SURVIVAL, "mine_diamond", ActivitiesState.QuestAction.MINE_DIAMOND_ORE, "",
            "Đào 3 quặng Kim Cương", 3, "minecraft:diamond"),
        new QuestTemplate("D46", PILLAR_SURVIVAL, "wood_crop", ActivitiesState.QuestAction.HARVEST_WOOD_OR_CROP, "",
            "Chặt 24 khúc gỗ hoặc thu hoạch 24 nông sản", 24, "minecraft:wheat"),

        // ==================== 7. HOẠT ĐỘNG SERVER COBBLEVERSE (4: D47-D50) ====================
        new QuestTemplate("D47", PILLAR_SERVER, "bingo_cell", ActivitiesState.QuestAction.BINGO_CELL, "",
            "Hoàn thành 1 ô trong bảng Bingo (/bingo)", 1, "minecraft:filled_map"),
        new QuestTemplate("D48", PILLAR_SERVER, "airdrop", ActivitiesState.QuestAction.LOOT_AIRDROP, "",
            "Nhặt 1 Hòm Thính (/thinh)", 1, "minecraft:beacon"),
        new QuestTemplate("D49", PILLAR_SERVER, "market", ActivitiesState.QuestAction.BUY_MARKET, "",
            "Mua 1 Pokémon trên Chợ Trời (/chotroi)", 1, "minecraft:emerald"),
        new QuestTemplate("D50", PILLAR_SERVER, "gacha", ActivitiesState.QuestAction.SPIN_GACHA, "",
            "Quay Máy Gacha (CobbledGacha) 3 lần", 3, "cobbledgacha:koban_coin")
    );

    public static final List<QuestTemplate> WEEKLY_POOL = List.of(
        // ==================== 1. THÁM HIỂM THẾ GIỚI & POKÉDEX (11: W01-W11) ====================
        new QuestTemplate("W01", PILLAR_EXPLORE, "scan", ActivitiesState.QuestAction.SCAN_POKEMON, "",
            "Dùng Pokédex soi quét 30 Pokémon ngoài tự nhiên", 30, "minecraft:spyglass"),
        new QuestTemplate("W02", PILLAR_EXPLORE, "pokedex", ActivitiesState.QuestAction.REGISTER_POKEDEX, "",
            "Đăng ký 10 loài mới vào Pokédex", 10, "minecraft:writable_book"),
        new QuestTemplate("W03", PILLAR_EXPLORE, "pokedex", ActivitiesState.QuestAction.REGISTER_POKEDEX, "",
            "Đăng ký 20 loài mới vào Pokédex", 20, "minecraft:enchanted_book"),
        new QuestTemplate("W04", PILLAR_EXPLORE, "biome", ActivitiesState.QuestAction.VISIT_BIOME, "",
            "Khám phá 15 quần xã (Biome) khác nhau trong tuần", 15, "minecraft:compass"),
        new QuestTemplate("W05", PILLAR_EXPLORE, "travel", ActivitiesState.QuestAction.TRAVEL_METERS, "",
            "Cưỡi Pokémon hoặc di chuyển 10,000 mét (10 km)", 10000, "minecraft:saddle"),
        new QuestTemplate("W06", PILLAR_EXPLORE, "catch_nether", ActivitiesState.QuestAction.CATCH_DIMENSION, "nether",
            "Bắt 10 Pokémon tại Nether", 10, "minecraft:netherrack"),
        new QuestTemplate("W07", PILLAR_EXPLORE, "catch_end", ActivitiesState.QuestAction.CATCH_DIMENSION, "end",
            "Bắt 6 Pokémon tại The End", 6, "minecraft:end_stone"),
        new QuestTemplate("W08", PILLAR_EXPLORE, "catch_cave", ActivitiesState.QuestAction.CATCH_BELOW_Y, "45",
            "Bắt 15 Pokémon ở dưới lòng đất (Y < 45)", 15, "minecraft:deepslate"),
        new QuestTemplate("W09", PILLAR_EXPLORE, "catch_peak", ActivitiesState.QuestAction.CATCH_ABOVE_Y, "110",
            "Bắt 12 Pokémon ở vùng núi cao (Y > 110)", 12, "minecraft:snow_block"),
        new QuestTemplate("W10", PILLAR_EXPLORE, "catch_night", ActivitiesState.QuestAction.CATCH_NIGHT, "",
            "Bắt 15 Pokémon vào ban đêm", 15, "minecraft:clock"),
        new QuestTemplate("W11", PILLAR_EXPLORE, "catch_rain", ActivitiesState.QuestAction.CATCH_RAIN, "",
            "Bắt 8 Pokémon trong lúc trời mưa / bão", 8, "minecraft:water_bucket"),

        // ==================== 2. THỢ SĂN POKÉMON TINH NHUỆ (15: W12-W26) ====================
        new QuestTemplate("W12", PILLAR_CATCH, "catch_any", ActivitiesState.QuestAction.CATCH_ANY, "",
            "Bắt 35 Pokémon bất kỳ", 35, "cobblemon:poke_ball"),
        new QuestTemplate("W13", PILLAR_CATCH, "catch_any", ActivitiesState.QuestAction.CATCH_ANY, "",
            "Bắt 60 Pokémon bất kỳ", 60, "cobblemon:ultra_ball"),
        new QuestTemplate("W14", PILLAR_CATCH, "catch_unique", ActivitiesState.QuestAction.CATCH_UNIQUE_SPECIES, "",
            "Bắt 20 loài Pokémon khác nhau trong tuần", 20, "cobblemon:great_ball"),
        new QuestTemplate("W15", PILLAR_CATCH, "catch_lv", ActivitiesState.QuestAction.CATCH_MIN_LEVEL, "45",
            "Bắt 12 Pokémon cấp Lv.45+", 12, "cobblemon:ultra_ball"),
        new QuestTemplate("W16", PILLAR_CATCH, "catch_lv", ActivitiesState.QuestAction.CATCH_MIN_LEVEL, "60",
            "Bắt 6 Pokémon cấp Lv.60+", 6, "cobblemon:dusk_ball"),
        new QuestTemplate("W17", PILLAR_CATCH, "catch_evolved", ActivitiesState.QuestAction.CATCH_EVOLVED, "",
            "Bắt 10 Pokémon ở dạng đã tiến hóa (bậc 2+)", 10, "cobblemon:timer_ball"),
        new QuestTemplate("W18", PILLAR_CATCH, "catch_bst", ActivitiesState.QuestAction.CATCH_MIN_BST, "500",
            "Bắt 5 Pokémon mạnh có BST từ 500+", 5, "cobblemon:heavy_ball"),
        new QuestTemplate("W19", PILLAR_CATCH, "catch_iv", ActivitiesState.QuestAction.CATCH_MIN_MAX_IVS, "2",
            "Bắt 4 Pokémon có ít nhất 2 chỉ số IV đạt 31", 4, "obc:bottle_cap"),
        new QuestTemplate("W20", PILLAR_CATCH, "catch_ball_poke", ActivitiesState.QuestAction.CATCH_BALL_GROUP, "poke",
            "Bắt 12 Pokémon bằng Poké Ball thường", 12, "cobblemon:poke_ball"),
        new QuestTemplate("W21", PILLAR_CATCH, "catch_ball_spec", ActivitiesState.QuestAction.CATCH_BALL_GROUP, "special",
            "Bắt 12 Pokémon bằng bóng chuyên dụng", 12, "cobblemon:quick_ball"),
        new QuestTemplate("W22", PILLAR_CATCH, "catch_grp_elem", ActivitiesState.QuestAction.CATCH_TYPE_GROUP, "elemental",
            "Bắt 15 Pokémon nhóm Nguyên Tố (Lửa/Nước/Cỏ/Điện)", 15, "minecraft:blaze_powder"),
        new QuestTemplate("W23", PILLAR_CATCH, "catch_grp_nat", ActivitiesState.QuestAction.CATCH_TYPE_GROUP, "nature",
            "Bắt 15 Pokémon nhóm Tự Nhiên (Đất/Đá/Bọ/Bay/Độc)", 15, "minecraft:feather"),
        new QuestTemplate("W24", PILLAR_CATCH, "catch_grp_mys", ActivitiesState.QuestAction.CATCH_TYPE_GROUP, "mystic",
            "Bắt 12 Pokémon nhóm Huyền Bí (Ma/Bóng Tối/Tâm Linh/Tiên)", 12, "minecraft:amethyst_shard"),
        new QuestTemplate("W25", PILLAR_CATCH, "catch_grp_war", ActivitiesState.QuestAction.CATCH_TYPE_GROUP, "warrior",
            "Bắt 10 Pokémon nhóm Chiến Binh (Giác Đấu/Thép/Băng/Rồng)", 10, "minecraft:iron_sword"),
        new QuestTemplate("W26", PILLAR_CATCH, "catch_special", ActivitiesState.QuestAction.CATCH_SPECIAL_RARE, "",
            "Bắt 1 Pokémon Shiny hoặc Huyền Thoại/Ảo Ảnh/UB/Paradox", 1, "cobblemon:master_ball"),

        // ==================== 3. ĐẤU TRƯỜNG, GYM/TRAINER & QUÁI (13: W27-W39) ====================
        new QuestTemplate("W27", PILLAR_COMBAT, "defeat_any", ActivitiesState.QuestAction.DEFEAT_ANY, "",
            "Hạ gục 50 Pokémon hoang dã bất kỳ", 50, "minecraft:diamond_sword"),
        new QuestTemplate("W28", PILLAR_COMBAT, "win_wild", ActivitiesState.QuestAction.WIN_WILD_BATTLE, "",
            "Thắng 35 trận đấu Pokémon hoang dã", 35, "minecraft:golden_sword"),
        new QuestTemplate("W29", PILLAR_COMBAT, "defeat_lv", ActivitiesState.QuestAction.DEFEAT_MIN_LEVEL, "45",
            "Hạ gục 20 Pokémon cấp Lv.45+", 20, "minecraft:netherite_sword"),
        new QuestTemplate("W30", PILLAR_COMBAT, "win_trainer", ActivitiesState.QuestAction.WIN_TRAINER_BATTLE, "",
            "Thắng 8 trận đấu với NPC / Trainer (RCT)", 8, "minecraft:shield"),
        new QuestTemplate("W31", PILLAR_COMBAT, "win_trainer", ActivitiesState.QuestAction.WIN_TRAINER_BATTLE, "",
            "Thắng 15 trận đấu với NPC / Trainer (RCT)", 15, "minecraft:totem_of_undying"),
        new QuestTemplate("W32", PILLAR_COMBAT, "gimmick_mega", ActivitiesState.QuestAction.USE_BATTLE_GIMMICK, "mega",
            "Kích hoạt Tiến Hóa Mega 5 lần trong trận", 5, "minecraft:nether_star"),
        new QuestTemplate("W33", PILLAR_COMBAT, "gimmick_tz", ActivitiesState.QuestAction.USE_BATTLE_GIMMICK, "tera_z",
            "Kích hoạt Terastallize hoặc Z-Move 5 lần", 5, "minecraft:prismarine_crystals"),
        new QuestTemplate("W34", PILLAR_COMBAT, "defeat_nether", ActivitiesState.QuestAction.DEFEAT_DIMENSION, "nether",
            "Hạ gục 15 Pokémon tại Nether", 15, "minecraft:magma_cream"),
        new QuestTemplate("W35", PILLAR_COMBAT, "defeat_end", ActivitiesState.QuestAction.DEFEAT_DIMENSION, "end",
            "Hạ gục 10 Pokémon tại The End", 10, "minecraft:chorus_fruit"),
        new QuestTemplate("W36", PILLAR_COMBAT, "defeat_elite_grp", ActivitiesState.QuestAction.DEFEAT_TYPE_GROUP, "elite",
            "Hạ gục 15 Pokémon nhóm Rồng/Thép/Tiên/Tâm Linh/Ma", 15, "minecraft:dragon_breath"),
        new QuestTemplate("W37", PILLAR_COMBAT, "defeat_grp_elem", ActivitiesState.QuestAction.DEFEAT_TYPE_GROUP, "elemental",
            "Hạ gục 20 Pokémon nhóm Nguyên Tố (Lửa/Nước/Cỏ/Điện)", 20, "minecraft:blaze_powder"),
        new QuestTemplate("W38", PILLAR_COMBAT, "defeat_grp_nat", ActivitiesState.QuestAction.DEFEAT_TYPE_GROUP, "nature",
            "Hạ gục 20 Pokémon nhóm Tự Nhiên (Đất/Đá/Bọ/Bay/Độc)", 20, "minecraft:feather"),
        new QuestTemplate("W39", PILLAR_COMBAT, "defeat_evolved", ActivitiesState.QuestAction.DEFEAT_EVOLVED, "",
            "Hạ gục 15 Pokémon ở dạng đã tiến hóa (bậc 2+)", 15, "minecraft:netherite_axe"),

        // ==================== 4. HUẤN LUYỆN CHUYÊN SÂU, HÓA THẠCH & LAI GIỐNG (11: W40-W50) ====================
        new QuestTemplate("W40", PILLAR_TRAIN, "fossil", ActivitiesState.QuestAction.REVIVE_FOSSIL, "",
            "Hồi sinh 1 Pokémon cổ đại từ Hóa Thạch", 1, "minecraft:bone"),
        new QuestTemplate("W41", PILLAR_TRAIN, "fossil", ActivitiesState.QuestAction.REVIVE_FOSSIL, "",
            "Hồi sinh 3 Pokémon cổ đại từ Hóa Thạch", 3, "minecraft:skeleton_skull"),
        new QuestTemplate("W42", PILLAR_TRAIN, "hatch", ActivitiesState.QuestAction.HATCH_EGG, "",
            "Ấp nở 6 trứng Pokémon (Cobbreeding)", 6, "minecraft:sniffer_egg"),
        new QuestTemplate("W43", PILLAR_TRAIN, "hatch", ActivitiesState.QuestAction.HATCH_EGG, "",
            "Ấp nở 12 trứng Pokémon (Cobbreeding)", 12, "minecraft:turtle_egg"),
        new QuestTemplate("W44", PILLAR_TRAIN, "collect_egg", ActivitiesState.QuestAction.COLLECT_EGG, "",
            "Thu thập 8 quả trứng từ Pasture", 8, "minecraft:egg"),
        new QuestTemplate("W45", PILLAR_TRAIN, "evolve", ActivitiesState.QuestAction.EVOLVE_POKEMON, "",
            "Tiến hóa 5 Pokémon bất kỳ", 5, "cobblemon:rare_candy"),
        new QuestTemplate("W46", PILLAR_TRAIN, "evolve", ActivitiesState.QuestAction.EVOLVE_POKEMON, "",
            "Tiến hóa 10 Pokémon bất kỳ", 10, "cobblemon:rare_candy"),
        new QuestTemplate("W47", PILLAR_TRAIN, "ev", ActivitiesState.QuestAction.GAIN_EV, "",
            "Cày tổng cộng 252 điểm EV cho đội hình", 252, "minecraft:golden_carrot"),
        new QuestTemplate("W48", PILLAR_TRAIN, "hyper_train", ActivitiesState.QuestAction.HYPER_TRAIN_IV, "",
            "Dùng Bottle Cap cường hóa Hyper Training IV 1 lần", 1, "obc:bottle_cap_gold"),
        new QuestTemplate("W49", PILLAR_TRAIN, "levelup", ActivitiesState.QuestAction.LEVEL_UP_ANY, "",
            "Tăng tổng cộng 100 cấp cho Pokémon trong đội", 100, "minecraft:experience_bottle"),
        new QuestTemplate("W50", PILLAR_TRAIN, "levelup_high", ActivitiesState.QuestAction.LEVEL_UP_HIGH, "70",
            "Tăng tổng cộng 25 cấp cho Pokémon từ Lv.70+", 25, "cobblemon:exp_candy_xl"),

        // ==================== 5. CÂU CÁ, LAI BERRY & CHĂM SÓC (9: W51-W59) ====================
        new QuestTemplate("W51", PILLAR_CARE, "fish", ActivitiesState.QuestAction.FISH_POKEMON, "",
            "Câu dính 10 Pokémon bằng Cần Câu (Poké Rod)", 10, "minecraft:fishing_rod"),
        new QuestTemplate("W52", PILLAR_CARE, "fish_bait", ActivitiesState.QuestAction.FISH_WITH_BAIT, "",
            "Dùng mồi câu (Bait) câu thành công 5 Pokémon", 5, "minecraft:tropical_fish"),
        new QuestTemplate("W53", PILLAR_CARE, "apricorn", ActivitiesState.QuestAction.HARVEST_APRICORN, "",
            "Hái 60 quả Apricorn các màu", 60, "minecraft:apple"),
        new QuestTemplate("W54", PILLAR_CARE, "berry", ActivitiesState.QuestAction.HARVEST_BERRY, "",
            "Thu hoạch 50 quả Berry Cobblemon", 50, "minecraft:sweet_berries"),
        new QuestTemplate("W55", PILLAR_CARE, "berry_mutate", ActivitiesState.QuestAction.MUTATE_BERRY, "",
            "Lai tạo đột biến thành công 1 loại Berry mới", 1, "minecraft:glow_berries"),
        new QuestTemplate("W56", PILLAR_CARE, "friendship", ActivitiesState.QuestAction.GAIN_FRIENDSHIP, "",
            "Tăng tổng cộng 100 điểm Thân Thiện (Friendship)", 100, "minecraft:pink_tulip"),
        new QuestTemplate("W57", PILLAR_CARE, "heal", ActivitiesState.QuestAction.HEAL_MACHINE, "",
            "Chữa trị đội hình tại Máy Hồi Máu 15 lần", 15, "cobblemon:healing_machine"),
        new QuestTemplate("W58", PILLAR_CARE, "feed_snack", ActivitiesState.QuestAction.FEED_OR_SNACK, "",
            "Đặt Poké Snack dụ 5 Pokémon hoặc cho ăn 5 lần", 5, "minecraft:cake"),
        new QuestTemplate("W59", PILLAR_CARE, "exp_candy", ActivitiesState.QuestAction.USE_EXP_CANDY, "",
            "Cho Pokémon ăn 30 viên Kẹo XP (Exp Candy)", 30, "cobblemon:exp_candy_l"),

        // ==================== 6. KHAI THÁC, TÀI NGUYÊN & DÂN LÀNG (7: W60-W66) ====================
        new QuestTemplate("W60", PILLAR_SURVIVAL, "mine_evo", ActivitiesState.QuestAction.MINE_EVO_STONE_ORE, "",
            "Đào 15 quặng Đá Tiến Hóa (Evolution Stone Ore)", 15, "minecraft:diamond_pickaxe"),
        new QuestTemplate("W61", PILLAR_SURVIVAL, "mine_tumble", ActivitiesState.QuestAction.MINE_TUMBLESTONE, "",
            "Đào 30 khối Tumblestone (Thường/Sky/Black)", 30, "minecraft:amethyst_cluster"),
        new QuestTemplate("W62", PILLAR_SURVIVAL, "mine_diamond", ActivitiesState.QuestAction.MINE_DIAMOND_ORE, "",
            "Đào 15 quặng Kim Cương", 15, "minecraft:diamond"),
        new QuestTemplate("W63", PILLAR_SURVIVAL, "mine_debris", ActivitiesState.QuestAction.MINE_ANCIENT_DEBRIS, "",
            "Đào 4 khối Ancient Debris (Netherite)", 4, "minecraft:ancient_debris"),
        new QuestTemplate("W64", PILLAR_SURVIVAL, "mine_ore", ActivitiesState.QuestAction.MINE_PRECIOUS_ORE, "",
            "Đào 60 quặng Vàng / Sắt / Đồng / Ngọc Lục Bảo", 60, "minecraft:raw_gold"),
        new QuestTemplate("W65", PILLAR_SURVIVAL, "crop", ActivitiesState.QuestAction.HARVEST_CROP, "",
            "Thu hoạch 100 cây nông sản Vanilla", 100, "minecraft:wheat"),
        new QuestTemplate("W66", PILLAR_SURVIVAL, "villager", ActivitiesState.QuestAction.VILLAGER_TRADE, "",
            "Giao dịch thành công 10 lần với Dân Làng", 10, "minecraft:emerald_block"),

        // ==================== 7. HOẠT ĐỘNG CỘNG ĐỒNG & SỰ KIỆN SERVER (9: W67-W75) ====================
        new QuestTemplate("W67", PILLAR_SERVER, "bingo_cell", ActivitiesState.QuestAction.BINGO_CELL, "",
            "Hoàn thành 5 ô trong bảng Bingo (/bingo)", 5, "minecraft:filled_map"),
        new QuestTemplate("W68", PILLAR_SERVER, "bingo_line", ActivitiesState.QuestAction.BINGO_LINE, "",
            "Hoàn thành 1 hàng trong bảng Bingo (/bingo)", 1, "minecraft:enchanted_golden_apple"),
        new QuestTemplate("W69", PILLAR_SERVER, "airdrop", ActivitiesState.QuestAction.LOOT_AIRDROP, "",
            "Nhặt 3 Hòm Thính (/thinh)", 3, "minecraft:beacon"),
        new QuestTemplate("W70", PILLAR_SERVER, "world_boss", ActivitiesState.QuestAction.FIGHT_WORLD_BOSS, "",
            "Tham gia đánh World Boss (/wb) 1 lần", 1, "minecraft:dragon_head"),
        new QuestTemplate("W71", PILLAR_SERVER, "world_boss", ActivitiesState.QuestAction.FIGHT_WORLD_BOSS, "",
            "Tham gia đánh World Boss (/wb) 3 lần", 3, "minecraft:dragon_head"),
        new QuestTemplate("W72", PILLAR_SERVER, "market", ActivitiesState.QuestAction.BUY_MARKET, "",
            "Mua 3 Pokémon trên Chợ Trời (/chotroi)", 3, "minecraft:emerald"),
        new QuestTemplate("W73", PILLAR_SERVER, "gacha", ActivitiesState.QuestAction.SPIN_GACHA, "",
            "Quay Máy Gacha (CobbledGacha) 15 lần", 15, "cobbledgacha:koban_coin"),
        new QuestTemplate("W74", PILLAR_SERVER, "trade", ActivitiesState.QuestAction.TRADE_POKEMON, "",
            "Trao đổi (Trade) Pokémon với bạn 1 lần", 1, "minecraft:lead"),
        new QuestTemplate("W75", PILLAR_SERVER, "daily_meta", ActivitiesState.QuestAction.COMPLETE_DAILY_QUEST, "",
            "Hoàn thành tổng cộng 15 Nhiệm Vụ Ngày trong tuần", 15, "minecraft:sunflower")
    );

    /**
     * Picks `count` quests from the catalog using round-robin pillar sampling with dedupGroup protection,
     * so every 15-task board covers ALL 7 pillars with maximum variety and zero redundant pairs!
     */
    public static List<ActivitiesState.QuestDef> pickBalanced(List<QuestTemplate> pool, int count, Random rng) {
        Map<String, List<QuestTemplate>> byPillar = new LinkedHashMap<>();
        for (QuestTemplate t : pool) {
            byPillar.computeIfAbsent(t.pillar(), k -> new ArrayList<>()).add(t);
        }
        List<String> pillars = new ArrayList<>(byPillar.keySet());
        for (List<QuestTemplate> list : byPillar.values()) {
            Collections.shuffle(list, rng);
        }
        Collections.shuffle(pillars, rng);

        List<QuestTemplate> chosen = new ArrayList<>(count);
        Set<String> usedIds = new HashSet<>();
        Set<String> usedGroups = new HashSet<>();

        // Pass 1: Round-robin across all 7 pillars respecting dedupGroup
        boolean progress = true;
        while (chosen.size() < count && progress) {
            progress = false;
            for (String p : pillars) {
                if (chosen.size() >= count) break;
                List<QuestTemplate> candidates = byPillar.get(p);
                for (QuestTemplate t : candidates) {
                    if (!usedIds.contains(t.id()) && !usedGroups.contains(t.dedupGroup())) {
                        chosen.add(t);
                        usedIds.add(t.id());
                        usedGroups.add(t.dedupGroup());
                        progress = true;
                        break;
                    }
                }
            }
        }

        // Pass 2: Fallback if count exceeds unique dedupGroups (still never duplicates id)
        if (chosen.size() < count) {
            List<QuestTemplate> rest = new ArrayList<>(pool);
            Collections.shuffle(rest, rng);
            for (QuestTemplate t : rest) {
                if (chosen.size() >= count) break;
                if (usedIds.add(t.id())) {
                    chosen.add(t);
                }
            }
        }

        // Sort chosen neatly by pillar order for a super clean, organized GUI presentation!
        List<String> displayOrder = List.of(
            PILLAR_EXPLORE, PILLAR_CATCH, PILLAR_COMBAT, PILLAR_TRAIN, PILLAR_CARE, PILLAR_SURVIVAL, PILLAR_SERVER
        );
        chosen.sort(Comparator.comparingInt(t -> {
            int idx = displayOrder.indexOf(t.pillar());
            return idx >= 0 ? idx : 99;
        }));

        List<ActivitiesState.QuestDef> out = new ArrayList<>(chosen.size());
        for (QuestTemplate t : chosen) {
            out.add(t.toQuestDef());
        }
        return out;
    }

    public static boolean matchesTypeGroup(Set<String> types, String group) {
        if (types == null || types.isEmpty() || group == null) return false;
        return switch (group.toLowerCase(Locale.ROOT)) {
            case "elemental" -> hasAny(types, "fire", "water", "grass", "electric");
            case "nature" -> hasAny(types, "ground", "rock", "bug", "flying", "poison");
            case "mystic" -> hasAny(types, "ghost", "dark", "psychic", "fairy");
            case "warrior" -> hasAny(types, "fighting", "steel", "ice", "dragon");
            case "elite" -> hasAny(types, "ghost", "dark", "psychic", "fairy", "dragon", "steel");
            default -> types.contains(group.toLowerCase(Locale.ROOT));
        };
    }

    private static boolean hasAny(Set<String> set, String... vals) {
        for (String v : vals) {
            if (set.contains(v)) return true;
        }
        return false;
    }

    public static boolean matchesBallGroup(String ballId, String group) {
        if (ballId == null || group == null) return false;
        String b = ballId.toLowerCase(Locale.ROOT);
        if ("poke".equalsIgnoreCase(group)) {
            return b.endsWith(":poke_ball") || b.equals("poke_ball");
        }
        if ("special".equalsIgnoreCase(group)) {
            // Any specialized ball (everything except basic poke/great/ultra/master)
            return !b.endsWith(":poke_ball") && !b.endsWith(":great_ball")
                && !b.endsWith(":ultra_ball") && !b.endsWith(":master_ball");
        }
        return b.contains(group.toLowerCase(Locale.ROOT));
    }
}
