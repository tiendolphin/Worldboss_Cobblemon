package com.cobbleverse.activities;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class ActivitiesState {
    private static final Logger LOGGER = LoggerFactory.getLogger("CobbleverseActivities");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    public enum QuestAction {
        // Legacy & Core
        CATCH_ANY,
        CATCH_TYPE,
        DEFEAT_ANY,
        DEFEAT_TYPE,
        HATCH_EGG,
        EVOLVE_POKEMON,
        // 1. Explore & Pokédex
        SCAN_POKEMON,
        REGISTER_POKEDEX,
        VISIT_BIOME,
        TRAVEL_METERS,
        CATCH_DIMENSION,
        CATCH_BELOW_Y,
        CATCH_ABOVE_Y,
        CATCH_DAY,
        CATCH_NIGHT,
        CATCH_RAIN,
        // 2. Diverse Catching
        CATCH_UNIQUE_SPECIES,
        CATCH_MIN_LEVEL,
        CATCH_BALL_GROUP,
        CATCH_EVOLVED,
        CATCH_DUAL_TYPE,
        CATCH_HEAVY,
        CATCH_MIN_BST,
        CATCH_MIN_MAX_IVS,
        CATCH_TYPE_GROUP,
        CATCH_SPECIAL_RARE,
        // 3. Combat, Trainer & Gimmicks
        WIN_WILD_BATTLE,
        DEFEAT_MIN_LEVEL,
        WIN_TRAINER_BATTLE,
        USE_BATTLE_GIMMICK,
        DEFEAT_DIMENSION,
        DEFEAT_TYPE_GROUP,
        DEFEAT_EVOLVED,
        KILL_HOSTILE_MOB,
        KILL_SPECIFIC_MOB,
        KILL_SURVIVAL_BOSS,
        // 4. Pro Training & Breeding
        LEVEL_UP_ANY,
        LEVEL_UP_HIGH,
        GAIN_EV,
        COLLECT_EGG,
        USE_EXP_CANDY,
        EQUIP_HELD_ITEM,
        REVIVE_FOSSIL,
        HYPER_TRAIN_IV,
        // 5. Fishing, Farming & Care
        FISH_POKEMON,
        FISH_WITH_BAIT,
        HARVEST_APRICORN,
        HARVEST_BERRY,
        MUTATE_BERRY,
        GAIN_FRIENDSHIP,
        HEAL_MACHINE,
        NICKNAME_OR_SHOULDER,
        FEED_OR_SNACK,
        // 6. Mining & Survival
        MINE_EVO_STONE_ORE,
        MINE_TUMBLESTONE_OR_ORE,
        MINE_TUMBLESTONE,
        MINE_DIAMOND_ORE,
        MINE_ANCIENT_DEBRIS,
        MINE_PRECIOUS_ORE,
        HARVEST_WOOD_OR_CROP,
        HARVEST_CROP,
        VILLAGER_TRADE,
        // 7. Server Activities
        BINGO_CELL,
        BINGO_LINE,
        LOOT_AIRDROP,
        BUY_MARKET,
        BUY_SHOP,
        SPIN_GACHA,
        FIGHT_WORLD_BOSS,
        TRADE_POKEMON,
        COMPLETE_DAILY_QUEST
    }

    public static class QuestDef {
        public String id;
        public String pillar = "";
        public QuestAction action;
        public String targetType = "";
        public String targetTypeVi = "";
        public String title;
        public int goal;
        public String iconId = "";
    }

    public static class PlayerQuestData {
        public String dailyKey = "";
        public int[] dailyProgress = new int[15];
        public boolean[] dailyClaimed = new boolean[15];
        public boolean[] dailyMilestonesClaimed = new boolean[3]; // 5, 10, 15
        public boolean dailyAllBonusClaimed = false; // legacy compat
        public Set<String> dailyVisitedBiomes = new LinkedHashSet<>();
        public Set<String> dailyCaughtSpecies = new LinkedHashSet<>();
        public double dailyTravelMeters = 0.0;

        public String weeklyKey = "";
        public int[] weeklyProgress = new int[15];
        public boolean[] weeklyClaimed = new boolean[15];
        public boolean[] weeklyMilestonesClaimed = new boolean[3]; // 5, 10, 15
        public boolean weeklyAllBonusClaimed = false; // legacy compat
        public Set<String> weeklyVisitedBiomes = new LinkedHashSet<>();
        public Set<String> weeklyCaughtSpecies = new LinkedHashSet<>();
        public double weeklyTravelMeters = 0.0;
    }

    /**
     * Safe persistent Unclaimed Rewards Mailbox per player:
     * - Stores any completed-but-unclaimed Daily/Weekly quest rewards swept during reset.
     * - Stores any overflow reward items when a player's 36-slot inventory is FULL (never dropped into lava/void!).
     */
    public static class PlayerMailbox {
        public long pendingDollars = 0L;
        public Map<String, Integer> pendingItems = new LinkedHashMap<>();

        public boolean isEmpty() {
            if (pendingDollars > 0L) return false;
            if (pendingItems != null) {
                for (Integer c : pendingItems.values()) {
                    if (c != null && c > 0) return false;
                }
            }
            return true;
        }

        public int totalItemStacks() {
            int sum = 0;
            if (pendingItems != null) {
                for (Integer c : pendingItems.values()) {
                    if (c != null && c > 0) sum += c;
                }
            }
            return sum;
        }

        public void addItem(String itemId, int count) {
            if (itemId == null || count <= 0) return;
            if (pendingItems == null) pendingItems = new LinkedHashMap<>();
            pendingItems.merge(itemId, count, Integer::sum);
        }
    }

    public static class BingoBoard {
        public String boardId = "";
        public long createdAtMs = 0L;
        public long expiresAtMs = 0L;
        public List<String> speciesIds = new ArrayList<>();
        public List<String> speciesNames = new ArrayList<>();
        public Map<Integer, String> lineFirstBloodBy = new LinkedHashMap<>();
        public String blackoutFirstBy = null;
        public Map<String, String> playerNames = new LinkedHashMap<>();
        public Map<String, PlayerBingoProgress> players = new LinkedHashMap<>();
    }

    public static class PlayerBingoProgress {
        public Set<Integer> caughtCells = new LinkedHashSet<>();
        public Set<Integer> claimedLines = new LinkedHashSet<>();
        public boolean blackoutClaimed = false;
    }

    public static class MarketListing {
        public int slotIndex;
        public String speciesId;
        public String displayName;
        public int level;
        public boolean shiny;
        public boolean legendary;
        public boolean rare;
        public String natureId;
        public String natureName;
        public String abilityId;
        public String abilityName;
        public int ivHp;
        public int ivAtk;
        public int ivDef;
        public int ivSpa;
        public int ivSpd;
        public int ivSpe;
        public long price;
        public boolean sold;
        public String boughtByName;
    }

    public static class MarketData {
        public long rotationId = 0L;
        public long nextRefreshAtMs = 0L;
        public List<MarketListing> listings = new ArrayList<>();
    }

    public static class SavedBlock {
        public int x;
        public int y;
        public int z;
        public String blockId;

        public SavedBlock() {}
        public SavedBlock(int x, int y, int z, String blockId) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.blockId = blockId;
        }
    }

    public static class ActiveAirdrop {
        public String dropId;
        public int x;
        public int y;
        public int z;
        public String biomeName;
        public String hologramUuid;
        public String originalChestBlockId = "minecraft:air";
        public String originalBaseBlockId = "minecraft:grass_block";
        public List<SavedBlock> savedBlocks = new ArrayList<>();
        public long spawnedAtMs;
        public long expiresAtMs;
        public String firstLooterName = null;
        public Set<String> claimedPlayers = new LinkedHashSet<>();
        public boolean reminded5m = false;
    }

    public String currentDailyKey = "";
    public List<QuestDef> dailyQuests = new ArrayList<>();
    public String currentWeeklyKey = "";
    public List<QuestDef> weeklyQuests = new ArrayList<>();
    public Map<String, PlayerQuestData> playerQuests = new LinkedHashMap<>();
    public Map<String, PlayerMailbox> playerMailboxes = new LinkedHashMap<>();

    public BingoBoard bingo = new BingoBoard();
    public MarketData market = new MarketData();

    public long nextAirdropAtMs = 0L;
    public ActiveAirdrop activeAirdrop = null;

    public static ActivitiesState load(Path path) {
        if (Files.exists(path)) {
            try {
                String json = Files.readString(path, StandardCharsets.UTF_8);
                ActivitiesState loaded = GSON.fromJson(json, ActivitiesState.class);
                if (loaded != null) {
                    loaded.ensureNonNulls();
                    return loaded;
                }
            } catch (Exception e) {
                LOGGER.warn("[CobbleverseActivities] Could not load state {}, starting fresh: {}", path, e.getMessage());
            }
        }
        ActivitiesState fresh = new ActivitiesState();
        fresh.ensureNonNulls();
        return fresh;
    }

    public void ensureNonNulls() {
        if (dailyQuests == null) dailyQuests = new ArrayList<>();
        if (weeklyQuests == null) weeklyQuests = new ArrayList<>();
        if (playerQuests == null) playerQuests = new LinkedHashMap<>();
        for (PlayerQuestData pq : playerQuests.values()) {
            if (pq.dailyProgress == null || pq.dailyProgress.length < 15) {
                pq.dailyProgress = pq.dailyProgress == null ? new int[15] : Arrays.copyOf(pq.dailyProgress, 15);
            }
            if (pq.dailyClaimed == null || pq.dailyClaimed.length < 15) {
                pq.dailyClaimed = pq.dailyClaimed == null ? new boolean[15] : Arrays.copyOf(pq.dailyClaimed, 15);
            }
            if (pq.dailyMilestonesClaimed == null || pq.dailyMilestonesClaimed.length < 3) {
                pq.dailyMilestonesClaimed = new boolean[3];
            }
            if (pq.dailyVisitedBiomes == null) pq.dailyVisitedBiomes = new LinkedHashSet<>();
            if (pq.dailyCaughtSpecies == null) pq.dailyCaughtSpecies = new LinkedHashSet<>();

            if (pq.weeklyProgress == null || pq.weeklyProgress.length < 15) {
                pq.weeklyProgress = pq.weeklyProgress == null ? new int[15] : Arrays.copyOf(pq.weeklyProgress, 15);
            }
            if (pq.weeklyClaimed == null || pq.weeklyClaimed.length < 15) {
                pq.weeklyClaimed = pq.weeklyClaimed == null ? new boolean[15] : Arrays.copyOf(pq.weeklyClaimed, 15);
            }
            if (pq.weeklyMilestonesClaimed == null || pq.weeklyMilestonesClaimed.length < 3) {
                pq.weeklyMilestonesClaimed = new boolean[3];
            }
            if (pq.weeklyVisitedBiomes == null) pq.weeklyVisitedBiomes = new LinkedHashSet<>();
            if (pq.weeklyCaughtSpecies == null) pq.weeklyCaughtSpecies = new LinkedHashSet<>();
        }
        if (playerMailboxes == null) playerMailboxes = new LinkedHashMap<>();
        for (PlayerMailbox m : playerMailboxes.values()) {
            if (m.pendingItems == null) m.pendingItems = new LinkedHashMap<>();
        }
        if (bingo == null) bingo = new BingoBoard();
        if (bingo.speciesIds == null) bingo.speciesIds = new ArrayList<>();
        if (bingo.speciesNames == null) bingo.speciesNames = new ArrayList<>();
        if (bingo.lineFirstBloodBy == null) bingo.lineFirstBloodBy = new LinkedHashMap<>();
        if (bingo.playerNames == null) bingo.playerNames = new LinkedHashMap<>();
        if (bingo.players == null) bingo.players = new LinkedHashMap<>();
        for (PlayerBingoProgress p : bingo.players.values()) {
            if (p.caughtCells == null) p.caughtCells = new LinkedHashSet<>();
            if (p.claimedLines == null) p.claimedLines = new LinkedHashSet<>();
        }
        if (market == null) market = new MarketData();
        if (market.listings == null) market.listings = new ArrayList<>();
        if (activeAirdrop != null) {
            if (activeAirdrop.claimedPlayers == null) activeAirdrop.claimedPlayers = new LinkedHashSet<>();
            if (activeAirdrop.savedBlocks == null) activeAirdrop.savedBlocks = new ArrayList<>();
        }
    }

    public void save(Path path) {
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.error("[CobbleverseActivities] Failed to save state {}: {}", path, e.getMessage());
        }
    }
}
