package com.cobbleverse.activities;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.abilities.Abilities;
import com.cobblemon.mod.common.api.abilities.AbilityTemplate;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.ActorType;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.events.battles.BattleFaintedEvent;
import com.cobblemon.mod.common.api.events.battles.BattleStartedEvent;
import com.cobblemon.mod.common.api.events.battles.BattleVictoryEvent;
import com.cobblemon.mod.common.api.events.battles.instruction.MegaEvolutionEvent;
import com.cobblemon.mod.common.api.events.battles.instruction.TerastallizationEvent;
import com.cobblemon.mod.common.api.events.battles.instruction.ZMoveUsedEvent;
import com.cobblemon.mod.common.api.events.berry.BerryHarvestEvent;
import com.cobblemon.mod.common.api.events.berry.BerryMutationResultEvent;
import com.cobblemon.mod.common.api.events.cooking.PokeSnackSpawnPokemonEvent;
import com.cobblemon.mod.common.api.events.farming.ApricornHarvestEvent;
import com.cobblemon.mod.common.api.events.fishing.BobberSpawnPokemonEvent;
import com.cobblemon.mod.common.api.events.pokedex.scanning.PokemonScannedEvent;
import com.cobblemon.mod.common.api.events.pokemon.*;
import com.cobblemon.mod.common.api.events.pokemon.evolution.EvolutionCompleteEvent;
import com.cobblemon.mod.common.api.events.pokemon.healing.PokemonHealedEvent;
import com.cobblemon.mod.common.api.events.pokemon.interaction.ExperienceCandyUseEvent;
import com.cobblemon.mod.common.api.pokedex.PokedexEntryProgress;
import com.cobblemon.mod.common.api.pokemon.Natures;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.api.spawning.CobblemonSpawnPools;
import com.cobblemon.mod.common.api.spawning.detail.PokemonSpawnDetail;
import com.cobblemon.mod.common.api.spawning.detail.SpawnDetail;
import com.cobblemon.mod.common.api.storage.party.PlayerPartyStore;
import com.cobblemon.mod.common.api.storage.pc.PCStore;
import com.cobblemon.mod.common.api.types.ElementalType;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.item.PokemonItem;
import com.cobblemon.mod.common.pokemon.Nature;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.Species;
import com.cobblemon.mod.common.trade.PlayerTradeParticipant;
import com.cobblemon.mod.common.util.PlayerExtensionsKt;
import com.mojang.authlib.GameProfile;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.class_124;
import net.minecraft.class_1259;
import net.minecraft.class_1268;
import net.minecraft.class_1269;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1311;
import net.minecraft.class_1531;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2390;
import net.minecraft.class_2398;
import net.minecraft.class_2561;
import net.minecraft.class_2680;
import net.minecraft.class_2960;
import net.minecraft.class_3213;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3468;
import net.minecraft.class_5250;
import net.minecraft.class_7923;
import net.minecraft.server.MinecraftServer;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;
import java.math.BigInteger;
import java.nio.file.Path;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

import static com.cobbleverse.activities.RewardHelper.*;

public class ActivitiesManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("CobbleverseActivities");
    private static final String AIRDROP_HOLOGRAM_TAG = "cva_airdrop_hologram";
    private static final class_2390 RED_AIRDROP_DUST = new class_2390(new Vector3f(1.0f, 0.08f, 0.08f), 2.8f);

    private static final String ITEM_KOBAN = "cobbledgacha:koban_coin";
    private static final String ITEM_LOCATOR_CHIP = "lumymon:locator_chip";
    private static final String ITEM_MASTER_BALL = "cobblemon:master_ball";
    private static final String ITEM_ULTRA_BALL = "cobblemon:ultra_ball";
    private static final String ITEM_BEAST_BALL = "cobblemon:beast_ball";
    private static final String ITEM_QUICK_BALL = "cobblemon:quick_ball";
    private static final String ITEM_DREAM_BALL = "cobblemon:dream_ball";
    private static final String ITEM_EXP_L = "cobblemon:exp_candy_l";
    private static final String ITEM_EXP_XL = "cobblemon:exp_candy_xl";
    private static final String ITEM_RARE_CANDY = "cobblemon:rare_candy";
    private static final String ITEM_BOTTLE_CAP = "obc:bottle_cap";
    private static final String ITEM_GOLD_BOTTLE_CAP = "obc:bottle_cap_gold";
    private static final String ITEM_ABILITY_PATCH = "cobblemon:ability_patch";
    private static final String ITEM_NOTCH_APPLE = "minecraft:enchanted_golden_apple";

    private static final String[] GOOD_MINTS = new String[]{
        "cobblemon:adamant_mint", "cobblemon:jolly_mint", "cobblemon:modest_mint", "cobblemon:timid_mint",
        "cobblemon:bold_mint", "cobblemon:calm_mint", "cobblemon:impish_mint", "cobblemon:careful_mint"
    };

    private static final String[][] ELEMENT_TYPES_VI = new String[][]{
        {"water", "Nước"}, {"fire", "Lửa"}, {"grass", "Cỏ"}, {"electric", "Điện"},
        {"flying", "Bay"}, {"bug", "Bọ"}, {"normal", "Thường"}, {"rock", "Đá"},
        {"ground", "Đất"}, {"poison", "Độc"}, {"psychic", "Tâm Linh"}, {"fighting", "Giác Đấu"},
        {"dark", "Bóng Tối"}, {"ghost", "Ma"}, {"steel", "Thép"}, {"ice", "Băng"},
        {"dragon", "Rồng"}, {"fairy", "Tiên"}
    };

    private static final Set<String> POPULAR_RARE_NAMES = Set.of(
        "bulbasaur", "charmander", "squirtle", "chikorita", "cyndaquil", "totodile",
        "treecko", "torchic", "mudkip", "turtwig", "chimchar", "piplup",
        "snivy", "tepig", "oshawott", "chespin", "fennekin", "froakie",
        "rowlet", "litten", "popplio", "grookey", "scorbunny", "sobble",
        "sprigatito", "fuecoco", "quaxly", "eevee", "riolu", "lucario",
        "dratini", "dragonair", "dragonite", "larvitar", "pupitar", "tyranitar",
        "bagon", "shelgon", "salamence", "beldum", "metang", "metagross",
        "gible", "gabite", "garchomp", "deino", "zweilous", "hydreigon",
        "goomy", "sliggoo", "goodra", "jangmoo", "hakamoo", "kommoo",
        "dreepy", "drakloak", "dragapult", "frigibax", "arctibax", "baxcalibur",
        "zorua", "zoroark", "ralts", "gardevoir", "gallade", "scizor", "gengar",
        "gyarados", "snorlax", "lapras", "mimikyu", "ceruledge", "armarouge", "tinkaton"
    );

    // 100% symmetric 5x6 layout (30 slots) on 9-wide Chest GUI (3 left + golden divider col 4 + 3 right)
    private static final int[] MARKET_GUI_SLOTS = new int[]{
         1,  2,  3,  5,  6,  7,
        10, 11, 12, 14, 15, 16,
        19, 20, 21, 23, 24, 25,
        28, 29, 30, 32, 33, 34,
        37, 38, 39, 41, 42, 43
    };

    private static final int[][] BINGO_LINES = new int[][]{
        {0, 1, 2, 3, 4},       // Hàng 1
        {5, 6, 7, 8, 9},       // Hàng 2
        {10, 11, 12, 13, 14},  // Hàng 3
        {15, 16, 17, 18, 19},  // Hàng 4
        {20, 21, 22, 23, 24},  // Hàng 5
        {0, 5, 10, 15, 20},    // Cột 1
        {1, 6, 11, 16, 21},    // Cột 2
        {2, 7, 12, 17, 22},    // Cột 3
        {3, 8, 13, 18, 23},    // Cột 4
        {4, 9, 14, 19, 24},    // Cột 5
        {0, 6, 12, 18, 24},    // Chéo chính
        {4, 8, 12, 16, 20}     // Chéo phụ
    };

    private static Method ARMOR_STAND_SET_MARKER;
    static {
        try {
            ARMOR_STAND_SET_MARKER = class_1531.class.getDeclaredMethod("method_6902", boolean.class);
            ARMOR_STAND_SET_MARKER.setAccessible(true);
        } catch (Throwable ignored) {}
    }

    // 15-task 3x5 symmetric Quest Grid slots & 3 Milestone slots (5 / 10 / 15) on 54-slot Chest GUI
    private static final int[] QUEST_GRID_SLOTS = new int[]{
        11, 12, 13, 14, 15,
        20, 21, 22, 23, 24,
        29, 30, 31, 32, 33
    };
    private static final int[] QUEST_MILESTONE_SLOTS = new int[]{38, 40, 42};

    private record PendingPurchase(long rotationId, int slotIndex, long expiresAtMs) {}
    private record PlayerPosSample(String dimId, double x, double z) {}

    private final Path configPath;
    private final Path statePath;
    private final Random rng = new Random();
    private final Object marketLock = new Object();

    private ActivitiesConfig config;
    private ActivitiesState state;
    private MinecraftServer server;

    private class_3213 airdropBossBar;
    private long tickCounter = 0L;
    private boolean stateDirty = false;
    private final Map<UUID, PendingPurchase> pendingMarketConfirm = new HashMap<>();
    private final Set<UUID> shopBulkPickerMode = new HashSet<>();
    // Lightweight per-player runtime trackers (cleared on stop/prune, zero leak!)
    private final Map<UUID, PlayerPosSample> lastPlayerPos = new HashMap<>();
    private final Map<UUID, Integer> lastVillagerTrades = new HashMap<>();
    private final Map<UUID, Long> lastHealCreditMs = new HashMap<>();
    private final Map<UUID, Long> lastGachaCreditMs = new HashMap<>();
    // Deferred discards for stale Airdrop holograms (BUG-06 safe — never discard inside ENTITY_LOAD!)
    private final List<class_1297> pendingDiscards = new ArrayList<>();
    // Scheduled post-event chunk-unload ticks (+5s and +30s after Airdrop ends)
    private final Queue<Long> scheduledChunkCleanupTicks = new ArrayDeque<>();
    private long autoReclaimAirdropAtTick = -1L;

    public ActivitiesManager(Path configDir) {
        this.configPath = configDir.resolve("cobbleverse_activities.json");
        this.statePath = configDir.resolve("cobbleverse_activities_state.json");
        this.config = ActivitiesConfig.load(configPath);
        this.state = ActivitiesState.load(statePath);
    }

    public ActivitiesConfig getConfig() { return config; }
    public ActivitiesState getState() { return state; }

    public void reloadConfig() {
        this.config = ActivitiesConfig.load(configPath);
        LOGGER.info("[CobbleverseActivities] Reloaded config/cobbleverse_activities.json");
    }

    public void onServerStarted(MinecraftServer srv) {
        this.server = srv;
        this.config = ActivitiesConfig.load(configPath);
        this.state = ActivitiesState.load(statePath);

        long now = System.currentTimeMillis();
        replaceBingoQuestsInPlace();
        ensureQuestsUpToDate(false);
        ensureBingoUpToDate(false);
        ensureMarketUpToDate(false);

        if (state.nextAirdropAtMs <= 0L) {
            scheduleNextAirdrop(now);
        }

        if (state.activeAirdrop != null) {
            if (now >= state.activeAirdrop.expiresAtMs) {
                removeAirdropBlocksAndClear(false);
            } else {
                ensureAirdropBossBar();
                updateAirdropBossBar();
            }
        }

        state.save(statePath);
        LOGGER.info("[CobbleverseActivities] Ready (v1.7.1)! Daily={}/{}, Weekly={}/{}, Milestones=5/10/15(x1/x2/x4, DailyChipMaster=0/1/1), Reset={} ({}), Bingo={}, MarketSlots={}, ShopCats={}, ShopItems={}, InPlaceGUI=ON, ZeroHitchDeltaSync=ON, ColoredAnvil+/doiten=ON, FossilNbtFix=ON, NextAirdrop={}m",
            state.dailyQuests.size(), QuestCatalog.DAILY_POOL.size(),
            state.weeklyQuests.size(), QuestCatalog.WEEKLY_POOL.size(),
            String.format("%02d:00", config.dailyResetHour), config.resetTimeZone,
            state.bingo.speciesIds.size(),
            state.market.listings.size(), ServerShopCatalog.CATEGORIES.size(), ServerShopCatalog.totalItemCount(), Math.max(0L, (state.nextAirdropAtMs - now) / 60_000L));
    }

    public void onServerStopping() {
        if (airdropBossBar != null) {
            airdropBossBar.method_14094();
        }
        pendingMarketConfirm.clear();
        shopBulkPickerMode.clear();
        lastPlayerPos.clear();
        lastVillagerTrades.clear();
        lastHealCreditMs.clear();
        lastGachaCreditMs.clear();
        state.save(statePath);
        this.server = null;
    }

    public void onEntityLoaded(class_1297 entity, class_3218 level) {
        if (entity == null || !entity.method_5752().contains(AIRDROP_HOLOGRAM_TAG)) return;
        if (state.activeAirdrop == null
            || state.activeAirdrop.hologramUuid == null
            || !state.activeAirdrop.hologramUuid.equals(entity.method_5667().toString())) {
            pendingDiscards.add(entity);
        }
    }

    public void onPlayerJoin(class_3222 player) {
        if (!config.enabled) return;
        String pid = player.method_5667().toString();
        ensurePlayerQuestData(pid);

        // Remind if player has unclaimed rewards safely stored in their Mailbox!
        ActivitiesState.PlayerMailbox mail = state.playerMailboxes.get(pid);
        if (mail != null && !mail.isEmpty()) {
            player.method_43496(txt("📬 [HÒM THƯ QUÀ CHƯA NHẬN] ", GOLD, BOLD)
                .method_10852(txt("Bạn đang có quà được cất giữ an toàn (" + fmtNum(mail.pendingDollars) + " CobbleDollars & "
                    + mail.totalItemStacks() + " vật phẩm)! Gõ ", YELLOW))
                .method_10852(txt("/nv", AQUA, BOLD))
                .method_10852(txt(" rồi bấm vào Rương Hòm Thư góc trên bên phải để nhận!", WHITE)));
        }

        if (state.activeAirdrop != null) {
            ActivitiesState.ActiveAirdrop d = state.activeAirdrop;
            long remainSec = Math.max(0L, (d.expiresAtMs - System.currentTimeMillis()) / 1000L);
            player.method_43496(txt("📦 [HÒM THÍNH] ", GOLD, BOLD)
                .method_10852(txt("Đang rơi tại ", YELLOW))
                .method_10852(txt("(" + d.x + ", " + d.y + ", " + d.z + ")", AQUA, BOLD))
                .method_10852(txt(" [" + d.biomeName + "] — còn " + fmtTime(remainSec) + "! Chạy tới bấm chuột phải nhận quà!", GRAY)));
        }
    }

    public void onServerTick(MinecraftServer srv) {
        this.server = srv;
        if (!pendingDiscards.isEmpty()) {
            List<class_1297> copy = new ArrayList<>(pendingDiscards);
            pendingDiscards.clear();
            for (class_1297 e : copy) {
                if (!e.method_31481()) e.method_31472();
            }
        }
        if (!config.enabled) return;
        tickCounter++;

        if (tickCounter % 20 == 0) {
            long now = System.currentTimeMillis();
            ensureQuestsUpToDate(true);
            ensureBingoUpToDate(true);
            ensureMarketUpToDate(true);
            tickAirdrop(srv, now);
            tickPlayerExplorationAndStats(srv);

            // Auto-reclaim Airdrop 10s after ALL online players have looted it so its chunks unload promptly!
            if (autoReclaimAirdropAtTick > 0L && tickCounter >= autoReclaimAirdropAtTick) {
                autoReclaimAirdropAtTick = -1L;
                if (state.activeAirdrop != null) {
                    removeAirdropBlocksAndClear(true);
                    scheduleNextAirdrop(now);
                    state.save(statePath);
                }
            }

            // Execute scheduled post-Airdrop chunk unload passes (+5s and +30s)
            while (!scheduledChunkCleanupTicks.isEmpty() && tickCounter >= scheduledChunkCleanupTicks.peek()) {
                scheduledChunkCleanupTicks.poll();
                ChunkRamCleaner.CleanupReport r = ChunkRamCleaner.runFullCleanup(srv, false, false);
                LOGGER.info("[CobbleverseActivities] Auto post-event chunk unload: {} -> {} chunks (Heap {} MB / {} MB)",
                    r.chunksBefore(), r.chunksAfter(), r.heapUsedAfterMb(), r.heapMaxMb());
            }

            // Gentle periodic idle chunk flush every 10 minutes across all 8 dimensions
            if (tickCounter > 0 && tickCounter % 12000 == 0) {
                ChunkRamCleaner.CleanupReport r = ChunkRamCleaner.runFullCleanup(srv, false, false);
                if (r.chunksBefore() > r.chunksAfter()) {
                    LOGGER.info("[CobbleverseActivities] Periodic 10m idle chunk cleanup: {} -> {} chunks",
                        r.chunksBefore(), r.chunksAfter());
                }
            }

            if (stateDirty && tickCounter % 600 == 0) {
                stateDirty = false;
                state.save(statePath);
            }
        }
    }

    // ==================== SAFE MAILBOX & FULL-INVENTORY PROTECTION ====================

    private ActivitiesState.PlayerMailbox getMailbox(String uuid) {
        return state.playerMailboxes.computeIfAbsent(uuid, k -> new ActivitiesState.PlayerMailbox());
    }

    /**
     * Gives items to player inventory. Any item that does NOT fit (full 36/36 inventory) is NEVER dropped on the ground —
     * it is stored safely in the player's persistent Mailbox inside /nv!
     */
    private int giveItemsSafeToInventoryOrMailbox(class_3222 player, Map<String, Integer> rewards) {
        int storedInMailbox = 0;
        String pid = player.method_5667().toString();
        ActivitiesState.PlayerMailbox mail = null;

        for (Map.Entry<String, Integer> e : rewards.entrySet()) {
            String itemId = e.getKey();
            int count = e.getValue() == null ? 0 : e.getValue();
            if (count <= 0) continue;
            int leftover = giveItemReturnLeftover(player, itemId, count);
            if (leftover > 0) {
                if (mail == null) mail = getMailbox(pid);
                mail.addItem(itemId, leftover);
                storedInMailbox += leftover;
            }
        }
        if (storedInMailbox > 0) {
            stateDirty = true;
            player.method_43496(txt("⚠ [TÚI ĐỒ ĐẦY — ĐÃ BẢO VỆ QUÀ] ", YELLOW, BOLD)
                .method_10852(txt(storedInMailbox + " vật phẩm không vừa túi đã được cất AN TOÀN vào ", WHITE))
                .method_10852(txt("Hòm Thư trong /nv", AQUA, BOLD))
                .method_10852(txt(" (không bao giờ bị rơi mất)! Dọn bớt túi rồi gõ /nv bấm Hòm Thư để lấy.", GRAY)));
        }
        return storedInMailbox;
    }

    /**
     * Sweeps any completed-but-unclaimed Daily quests (+ unlocked 5 / 10 / 15 milestones) into the player's safe Mailbox before reset!
     */
    private void sweepUnclaimedDailyToMailbox(String pid, ActivitiesState.PlayerQuestData pq) {
        if (state.dailyQuests.isEmpty() || pq == null) return;
        int doneCount = 0;
        ActivitiesState.PlayerMailbox mail = null;

        for (int i = 0; i < state.dailyQuests.size() && i < pq.dailyProgress.length; i++) {
            ActivitiesState.QuestDef q = state.dailyQuests.get(i);
            if (pq.dailyProgress[i] >= q.goal) {
                doneCount++;
                if (!pq.dailyClaimed[i]) {
                    if (mail == null) mail = getMailbox(pid);
                    mail.pendingDollars += config.dailyTaskDollars;
                    mail.addItem(ITEM_KOBAN, config.dailyTaskKobanCoins);
                    mail.addItem(ITEM_EXP_L, config.dailyTaskExpCandyL);
                    mail.addItem(ITEM_ULTRA_BALL, config.dailyTaskUltraBalls);
                    pq.dailyClaimed[i] = true;
                }
            }
        }
        for (int tier = 0; tier < 3; tier++) {
            int threshold = config.questMilestoneThresholds[tier];
            int mult = config.questMilestoneMultipliers[tier];
            if (doneCount >= threshold && !pq.dailyMilestonesClaimed[tier]) {
                if (mail == null) mail = getMailbox(pid);
                int chips = dailyMilestoneChips(tier);
                int masters = dailyMilestoneMasters(tier);
                mail.pendingDollars += config.dailyAllBonusDollars * mult;
                mail.addItem(ITEM_KOBAN, config.dailyAllBonusKobanCoins * mult);
                if (chips > 0) mail.addItem(ITEM_LOCATOR_CHIP, chips);
                if (masters > 0) mail.addItem(ITEM_MASTER_BALL, masters);
                mail.addItem(ITEM_BOTTLE_CAP, config.dailyAllBonusBottleCaps * mult);
                mail.addItem(ITEM_RARE_CANDY, config.dailyAllBonusRareCandies * mult);
                pq.dailyMilestonesClaimed[tier] = true;
            }
        }
    }

    /**
     * Sweeps any completed-but-unclaimed Weekly quests (+ unlocked 5 / 10 / 15 milestones) into the player's safe Mailbox before reset!
     */
    private void sweepUnclaimedWeeklyToMailbox(String pid, ActivitiesState.PlayerQuestData pq) {
        if (state.weeklyQuests.isEmpty() || pq == null) return;
        int doneCount = 0;
        ActivitiesState.PlayerMailbox mail = null;

        for (int i = 0; i < state.weeklyQuests.size() && i < pq.weeklyProgress.length; i++) {
            ActivitiesState.QuestDef q = state.weeklyQuests.get(i);
            if (pq.weeklyProgress[i] >= q.goal) {
                doneCount++;
                if (!pq.weeklyClaimed[i]) {
                    if (mail == null) mail = getMailbox(pid);
                    mail.pendingDollars += config.weeklyTaskDollars;
                    mail.addItem(ITEM_KOBAN, config.weeklyTaskKobanCoins);
                    mail.addItem(ITEM_LOCATOR_CHIP, config.weeklyTaskLocatorChips);
                    mail.addItem(ITEM_MASTER_BALL, config.weeklyTaskMasterBalls);
                    mail.addItem(ITEM_BOTTLE_CAP, config.weeklyTaskBottleCaps);
                    mail.addItem(ITEM_EXP_XL, config.weeklyTaskExpCandyXL);
                    pq.weeklyClaimed[i] = true;
                }
            }
        }
        for (int tier = 0; tier < 3; tier++) {
            int threshold = config.questMilestoneThresholds[tier];
            int mult = config.questMilestoneMultipliers[tier];
            if (doneCount >= threshold && !pq.weeklyMilestonesClaimed[tier]) {
                if (mail == null) mail = getMailbox(pid);
                mail.pendingDollars += config.weeklyAllBonusDollars * mult;
                mail.addItem(ITEM_KOBAN, config.weeklyAllBonusKobanCoins * mult);
                mail.addItem(ITEM_LOCATOR_CHIP, config.weeklyAllBonusLocatorChips * mult);
                mail.addItem(ITEM_MASTER_BALL, config.weeklyAllBonusMasterBalls * mult);
                mail.addItem(ITEM_GOLD_BOTTLE_CAP, config.weeklyAllBonusGoldBottleCaps * mult);
                mail.addItem(ITEM_ABILITY_PATCH, config.weeklyAllBonusAbilityPatches * mult);
                pq.weeklyMilestonesClaimed[tier] = true;
            }
        }
    }

    public boolean claimMailbox(class_3222 player) {
        String pid = player.method_5667().toString();
        ActivitiesState.PlayerMailbox mail = state.playerMailboxes.get(pid);
        if (mail == null || mail.isEmpty()) {
            player.method_43496(txt("📬 Hòm Thư hiện đang trống — không có quà tồn đọng.", GRAY));
            return false;
        }

        long dollarsClaimed = 0L;
        if (mail.pendingDollars > 0L) {
            if (addBalance(player, mail.pendingDollars)) {
                dollarsClaimed = mail.pendingDollars;
                mail.pendingDollars = 0L;
            }
        }

        int itemsDelivered = 0;
        int itemsStillLeft = 0;
        Map<String, Integer> remainingMap = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> e : mail.pendingItems.entrySet()) {
            int want = e.getValue() == null ? 0 : e.getValue();
            if (want <= 0) continue;
            int leftover = giveItemReturnLeftover(player, e.getKey(), want);
            itemsDelivered += (want - leftover);
            if (leftover > 0) {
                remainingMap.put(e.getKey(), leftover);
                itemsStillLeft += leftover;
            }
        }
        mail.pendingItems = remainingMap;
        if (mail.isEmpty()) {
            state.playerMailboxes.remove(pid);
        }
        state.save(statePath);

        if (dollarsClaimed > 0L || itemsDelivered > 0) {
            player.method_43496(txt("📬 [RÚT HÒM THƯ THÀNH CÔNG] ", GREEN, BOLD)
                .method_10852(txt("Đã nhận " + fmtNum(dollarsClaimed) + " CobbleDollars & " + itemsDelivered + " vật phẩm!", YELLOW))
                .method_10852(itemsStillLeft > 0
                    ? txt(" (Còn " + itemsStillLeft + " vật phẩm giữ an toàn vì túi đầy — dọn túi rồi bấm nhận tiếp!)", RED)
                    : txt(" Hòm thư đã sạch!", AQUA)));
            player.method_17356(class_3417.field_14709, class_3419.field_15248, 1.0f, 1.15f);
            return true;
        } else {
            player.method_43496(txt("⚠ Túi đồ của bạn vẫn đang đầy 100%! Hãy dọn ít nhất 1 ô trống rồi bấm lại Hòm Thư.", RED, BOLD));
            player.method_17356(class_3417.field_15008, class_3419.field_15248, 0.9f, 0.9f);
            return false;
        }
    }

    // ==================== 1. DAILY & WEEKLY QUESTS ====================

    private ZoneId getResetZone() {
        try {
            if (config != null && config.resetTimeZone != null && !config.resetTimeZone.isBlank()) {
                return ZoneId.of(config.resetTimeZone);
            }
        } catch (Exception ignored) {}
        return ZoneId.of("Asia/Ho_Chi_Minh");
    }

    private String todayKey() {
        return dayKeyAt(ZonedDateTime.now(getResetZone()));
    }

    private String dayKeyAt(ZonedDateTime zdt) {
        return zdt.minusHours(config.dailyResetHour).toLocalDate().toString();
    }

    private String weekKey() {
        LocalDate logicalDate = ZonedDateTime.now(getResetZone()).minusHours(config.dailyResetHour).toLocalDate();
        LocalDate monday = logicalDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return "W-" + monday;
    }

    private long secondsUntilNextDay() {
        ZoneId z = getResetZone();
        ZonedDateTime now = ZonedDateTime.now(z);
        ZonedDateTime todayCutoff = now.toLocalDate().atTime(config.dailyResetHour, 0).atZone(z);
        ZonedDateTime next = now.isBefore(todayCutoff) ? todayCutoff : todayCutoff.plusDays(1);
        return Math.max(0L, Duration.between(now, next).getSeconds());
    }

    private long secondsUntilNextMonday() {
        ZoneId z = getResetZone();
        ZonedDateTime now = ZonedDateTime.now(z);
        LocalDate logicalDate = now.minusHours(config.dailyResetHour).toLocalDate();
        LocalDate thisMonday = logicalDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        ZonedDateTime next = thisMonday.plusWeeks(1).atTime(config.dailyResetHour, 0).atZone(z);
        return Math.max(0L, Duration.between(now, next).getSeconds());
    }

    private boolean hasLegacyRemovedQuest(List<ActivitiesState.QuestDef> list) {
        if (list == null) return false;
        for (ActivitiesState.QuestDef q : list) {
            if (q != null && (q.action == ActivitiesState.QuestAction.KILL_HOSTILE_MOB
                || q.action == ActivitiesState.QuestAction.KILL_SPECIFIC_MOB
                || q.action == ActivitiesState.QuestAction.KILL_SURVIVAL_BOSS
                || q.action == ActivitiesState.QuestAction.SCAN_POKEMON
                || q.action == ActivitiesState.QuestAction.REGISTER_POKEDEX)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Surgically replaces ONLY Bingo quest slots (BINGO_CELL / BINGO_LINE) in-place on the active
     * Daily/Weekly boards with a fresh non-duplicate non-Bingo task, WITHOUT resetting any other tasks
     * or wiping ANY player's current quest progress or milestone credit!
     */
    private boolean replaceBingoQuestsInPlace() {
        boolean changed = false;
        changed |= replaceBingoSlotsInBoard(state.dailyQuests, QuestCatalog.DAILY_POOL, true);
        changed |= replaceBingoSlotsInBoard(state.weeklyQuests, QuestCatalog.WEEKLY_POOL, false);
        if (changed) {
            state.save(statePath);
        }
        return changed;
    }

    private boolean replaceBingoSlotsInBoard(
        List<ActivitiesState.QuestDef> board,
        List<QuestCatalog.QuestTemplate> pool,
        boolean isDaily
    ) {
        if (board == null || board.isEmpty()) return false;
        Set<String> usedIds = new HashSet<>();
        Set<String> usedGroups = new HashSet<>();
        Map<String, QuestCatalog.QuestTemplate> byId = new HashMap<>();
        for (QuestCatalog.QuestTemplate t : pool) byId.put(t.id(), t);

        for (ActivitiesState.QuestDef q : board) {
            if (q == null) continue;
            if (q.action == ActivitiesState.QuestAction.BINGO_CELL || q.action == ActivitiesState.QuestAction.BINGO_LINE) continue;
            if (q.id != null) {
                usedIds.add(q.id);
                QuestCatalog.QuestTemplate tpl = byId.get(q.id);
                if (tpl != null) usedGroups.add(tpl.dedupGroup());
            }
        }

        boolean replacedAny = false;
        for (int i = 0; i < board.size(); i++) {
            ActivitiesState.QuestDef oldQ = board.get(i);
            if (oldQ == null) continue;
            if (oldQ.action != ActivitiesState.QuestAction.BINGO_CELL
                && oldQ.action != ActivitiesState.QuestAction.BINGO_LINE) {
                continue;
            }

            QuestCatalog.QuestTemplate pick = pickReplacementTemplate(pool, usedIds, usedGroups);
            if (pick == null) continue;
            ActivitiesState.QuestDef newQ = pick.toQuestDef();
            board.set(i, newQ);
            usedIds.add(pick.id());
            usedGroups.add(pick.dedupGroup());
            replacedAny = true;

            for (ActivitiesState.PlayerQuestData pq : state.playerQuests.values()) {
                if (pq == null) continue;
                int[] prog = isDaily ? pq.dailyProgress : pq.weeklyProgress;
                boolean[] claimed = isDaily ? pq.dailyClaimed : pq.weeklyClaimed;
                if (i >= prog.length || i >= claimed.length) continue;
                boolean alreadyDone = claimed[i] || prog[i] >= oldQ.goal;
                if (alreadyDone) {
                    // Keep completed/claimed credit so 5/10/15 milestones are NEVER lost!
                    prog[i] = newQ.goal;
                } else {
                    prog[i] = 0;
                    claimed[i] = false;
                }
            }
            LOGGER.info("[CobbleverseActivities] Surgically replaced {} Bingo quest at slot {} ('{}') -> '{}' (ZERO progress reset!)",
                isDaily ? "DAILY" : "WEEKLY", i, oldQ.title, newQ.title);
        }
        return replacedAny;
    }

    private QuestCatalog.QuestTemplate pickReplacementTemplate(
        List<QuestCatalog.QuestTemplate> pool,
        Set<String> usedIds,
        Set<String> usedGroups
    ) {
        // Pass 1: Prefer PILLAR_SERVER non-duplicate template so the 7-pillar balance stays intact!
        List<QuestCatalog.QuestTemplate> preferred = new ArrayList<>();
        List<QuestCatalog.QuestTemplate> fallbackNoDup = new ArrayList<>();
        List<QuestCatalog.QuestTemplate> fallbackAny = new ArrayList<>();
        for (QuestCatalog.QuestTemplate t : pool) {
            if (t.action() == ActivitiesState.QuestAction.BINGO_CELL
                || t.action() == ActivitiesState.QuestAction.BINGO_LINE) continue;
            if (usedIds.contains(t.id())) continue;
            if (!usedGroups.contains(t.dedupGroup())) {
                if (QuestCatalog.PILLAR_SERVER.equals(t.pillar())) preferred.add(t);
                else fallbackNoDup.add(t);
            } else {
                fallbackAny.add(t);
            }
        }
        if (!preferred.isEmpty()) return preferred.get(rng.nextInt(preferred.size()));
        if (!fallbackNoDup.isEmpty()) return fallbackNoDup.get(rng.nextInt(fallbackNoDup.size()));
        if (!fallbackAny.isEmpty()) return fallbackAny.get(rng.nextInt(fallbackAny.size()));
        return null;
    }

    private void ensureQuestsUpToDate(boolean announce) {
        replaceBingoQuestsInPlace();
        String dKey = todayKey();
        if (!dKey.equals(state.currentDailyKey) || state.dailyQuests.size() != config.dailyQuestCount || hasLegacyRemovedQuest(state.dailyQuests)) {
            regenerateDailyQuests(announce);
        }
        String wKey = weekKey();
        if (!wKey.equals(state.currentWeeklyKey) || state.weeklyQuests.size() != config.weeklyQuestCount || hasLegacyRemovedQuest(state.weeklyQuests)) {
            regenerateWeeklyQuests(announce);
        }
    }

    public void regenerateDailyQuests(boolean announce) {
        // FIRST: Sweep ALL completed-but-unclaimed Daily quests (+ unlocked 5/10/15 milestones) into safe Mailbox!
        for (Map.Entry<String, ActivitiesState.PlayerQuestData> entry : state.playerQuests.entrySet()) {
            sweepUnclaimedDailyToMailbox(entry.getKey(), entry.getValue());
        }

        state.currentDailyKey = todayKey();
        state.dailyQuests.clear();
        state.dailyQuests.addAll(QuestCatalog.pickBalanced(QuestCatalog.DAILY_POOL, config.dailyQuestCount, rng));

        for (ActivitiesState.PlayerQuestData pq : state.playerQuests.values()) {
            pq.dailyKey = state.currentDailyKey;
            Arrays.fill(pq.dailyProgress, 0);
            Arrays.fill(pq.dailyClaimed, false);
            Arrays.fill(pq.dailyMilestonesClaimed, false);
            pq.dailyAllBonusClaimed = false;
            pq.dailyVisitedBiomes.clear();
            pq.dailyCaughtSpecies.clear();
            pq.dailyTravelMeters = 0.0;
        }
        state.save(statePath);

        if (announce && server != null) {
            broadcast(txt("☀ [NHIỆM VỤ NGÀY] ", GOLD, BOLD)
                .method_10852(txt(state.dailyQuests.size() + " Nhiệm vụ Ngày mới (chọn từ kho 50 nhiệm vụ) vừa mở! Quà cũ chưa nhận đã cất an toàn vào Hòm Thư trong ", YELLOW))
                .method_10852(txt("/nv", AQUA, BOLD))
                .method_10852(txt(" — Mốc 5 / 10 / 15 nhân đôi quà mỗi bậc!", WHITE)));
        }
    }

    public void regenerateWeeklyQuests(boolean announce) {
        // FIRST: Sweep ALL completed-but-unclaimed Weekly quests (+ unlocked 5/10/15 milestones) into safe Mailbox!
        for (Map.Entry<String, ActivitiesState.PlayerQuestData> entry : state.playerQuests.entrySet()) {
            sweepUnclaimedWeeklyToMailbox(entry.getKey(), entry.getValue());
        }

        state.currentWeeklyKey = weekKey();
        state.weeklyQuests.clear();
        state.weeklyQuests.addAll(QuestCatalog.pickBalanced(QuestCatalog.WEEKLY_POOL, config.weeklyQuestCount, rng));

        for (ActivitiesState.PlayerQuestData pq : state.playerQuests.values()) {
            pq.weeklyKey = state.currentWeeklyKey;
            Arrays.fill(pq.weeklyProgress, 0);
            Arrays.fill(pq.weeklyClaimed, false);
            Arrays.fill(pq.weeklyMilestonesClaimed, false);
            pq.weeklyAllBonusClaimed = false;
            pq.weeklyVisitedBiomes.clear();
            pq.weeklyCaughtSpecies.clear();
            pq.weeklyTravelMeters = 0.0;
        }
        state.save(statePath);

        if (announce && server != null) {
            broadcast(txt("★ [NHIỆM VỤ TUẦN] ", LIGHT_PURPLE, BOLD)
                .method_10852(txt(state.weeklyQuests.size() + " Nhiệm vụ Tuần mới (chọn từ kho 75 nhiệm vụ) vừa mở! Quà tuần cũ chưa nhận đã cất vào Hòm Thư trong ", YELLOW))
                .method_10852(txt("/nv tuan", AQUA, BOLD))
                .method_10852(txt(" — Mốc 5 / 10 / 15 nhân đôi quà mỗi bậc!", WHITE)));
        }
    }

    private ActivitiesState.PlayerQuestData ensurePlayerQuestData(String uuid) {
        ActivitiesState.PlayerQuestData pq = state.playerQuests.computeIfAbsent(uuid, k -> new ActivitiesState.PlayerQuestData());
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

        if (!state.currentDailyKey.equals(pq.dailyKey)) {
            pq.dailyKey = state.currentDailyKey;
            Arrays.fill(pq.dailyProgress, 0);
            Arrays.fill(pq.dailyClaimed, false);
            Arrays.fill(pq.dailyMilestonesClaimed, false);
            pq.dailyAllBonusClaimed = false;
            pq.dailyVisitedBiomes.clear();
            pq.dailyCaughtSpecies.clear();
            pq.dailyTravelMeters = 0.0;
        }
        if (!state.currentWeeklyKey.equals(pq.weeklyKey)) {
            pq.weeklyKey = state.currentWeeklyKey;
            Arrays.fill(pq.weeklyProgress, 0);
            Arrays.fill(pq.weeklyClaimed, false);
            Arrays.fill(pq.weeklyMilestonesClaimed, false);
            pq.weeklyAllBonusClaimed = false;
            pq.weeklyVisitedBiomes.clear();
            pq.weeklyCaughtSpecies.clear();
            pq.weeklyTravelMeters = 0.0;
        }
        return pq;
    }

    @FunctionalInterface
    private interface QuestPredicate {
        boolean test(ActivitiesState.QuestDef q);
    }

    private void advanceQuests(class_3222 player, ActivitiesState.QuestAction action, int amount) {
        advanceQuestsMatching(player, q -> q.action == action, amount, true, true);
    }

    private void advanceQuestsParam(class_3222 player, ActivitiesState.QuestAction action, String expectedParam, int amount) {
        advanceQuestsMatching(player, q -> q.action == action
            && (q.targetType == null || q.targetType.isEmpty() || q.targetType.equalsIgnoreCase(expectedParam)), amount, true, true);
    }

    private void advanceQuestsMatching(class_3222 player, QuestPredicate predicate, int amount, boolean checkDaily, boolean checkWeekly) {
        if (player == null || !config.enabled || amount <= 0) return;
        ActivitiesState.PlayerQuestData pq = ensurePlayerQuestData(player.method_5667().toString());
        boolean changed = false;
        int newlyCompletedDaily = 0;

        if (checkDaily) {
            for (int i = 0; i < state.dailyQuests.size() && i < pq.dailyProgress.length; i++) {
                ActivitiesState.QuestDef q = state.dailyQuests.get(i);
                if (pq.dailyProgress[i] >= q.goal) continue;
                if (predicate.test(q)) {
                    pq.dailyProgress[i] = Math.min(q.goal, pq.dailyProgress[i] + amount);
                    changed = true;
                    if (pq.dailyProgress[i] == q.goal) {
                        newlyCompletedDaily++;
                        notifyQuestReady(player, "NGÀY", q.title);
                    }
                }
            }
        }

        if (checkWeekly) {
            for (int i = 0; i < state.weeklyQuests.size() && i < pq.weeklyProgress.length; i++) {
                ActivitiesState.QuestDef q = state.weeklyQuests.get(i);
                if (pq.weeklyProgress[i] >= q.goal) continue;
                if (predicate.test(q)) {
                    pq.weeklyProgress[i] = Math.min(q.goal, pq.weeklyProgress[i] + amount);
                    changed = true;
                    if (pq.weeklyProgress[i] == q.goal) {
                        notifyQuestReady(player, "TUẦN", q.title);
                    }
                }
            }
        }

        // Meta Weekly quest W75: Hoàn thành tổng cộng 15 Nhiệm Vụ Ngày trong tuần!
        if (newlyCompletedDaily > 0) {
            advanceQuestsMatching(player, q -> q.action == ActivitiesState.QuestAction.COMPLETE_DAILY_QUEST, newlyCompletedDaily, false, true);
        }

        if (changed) stateDirty = true;
    }

    private void notifyQuestReady(class_3222 player, String tier, String title) {
        player.method_43496(txt("✔ [NHIỆM VỤ " + tier + " HOÀN THÀNH] ", GREEN, BOLD)
            .method_10852(txt(title + " — ", WHITE))
            .method_10852(txt("Gõ /nv để nhận thưởng (quên nhận tự cất vào Hòm Thư)!", YELLOW, BOLD)));
        player.method_17356(class_3417.field_14709, class_3419.field_15248, 0.9f, 1.2f);
    }

    private Set<String> getTypeNames(Pokemon mon) {
        Set<String> set = new HashSet<>();
        if (mon == null) return set;
        try {
            for (ElementalType t : mon.getTypes()) {
                if (t != null && t.getName() != null) {
                    set.add(t.getName().toLowerCase(Locale.ROOT));
                }
            }
        } catch (Throwable ignored) {}
        return set;
    }

    private String getDimensionKey(class_1937 world) {
        if (world == null) return "overworld";
        var key = world.method_27983();
        if (key.equals(class_1937.field_25180)) return "nether";
        if (key.equals(class_1937.field_25181)) return "end";
        return "overworld";
    }

    private int countMaxIvs(Pokemon mon) {
        if (mon == null) return 0;
        int count = 0;
        try {
            var ivs = mon.getIvs();
            if (ivs.getEffectiveBattleIV(Stats.HP) >= 31) count++;
            if (ivs.getEffectiveBattleIV(Stats.ATTACK) >= 31) count++;
            if (ivs.getEffectiveBattleIV(Stats.DEFENCE) >= 31) count++;
            if (ivs.getEffectiveBattleIV(Stats.SPECIAL_ATTACK) >= 31) count++;
            if (ivs.getEffectiveBattleIV(Stats.SPECIAL_DEFENCE) >= 31) count++;
            if (ivs.getEffectiveBattleIV(Stats.SPEED) >= 31) count++;
        } catch (Throwable ignored) {}
        return count;
    }

    private boolean isSpecialRarePokemon(Pokemon mon) {
        if (mon == null) return false;
        if (mon.getShiny()) return true;
        try {
            Set<String> labels = mon.getSpecies().getLabels();
            return labels.contains("legendary") || labels.contains("mythical")
                || labels.contains("ultra_beast") || labels.contains("paradox");
        } catch (Throwable ignored) {
            return false;
        }
    }

    private int parseParamInt(String raw, int fallback) {
        if (raw == null || raw.isBlank()) return fallback;
        try { return Integer.parseInt(raw.trim()); } catch (Exception e) { return fallback; }
    }

    // ==================== LIGHTWEIGHT PERIODIC EXPLORATION & VILLAGER STATS TICK ====================

    private void tickPlayerExplorationAndStats(MinecraftServer srv) {
        if (srv == null) return;
        List<class_3222> online = srv.method_3760().method_14571();
        Set<UUID> activeIds = new HashSet<>();
        boolean checkBiomeAndTrade = (tickCounter % 40 == 0);

        for (class_3222 p : online) {
            try {
                UUID uid = p.method_5667();
                activeIds.add(uid);
                String pid = uid.toString();
                ActivitiesState.PlayerQuestData pq = ensurePlayerQuestData(pid);

                // 1. Travel distance (blocks walked / sprinted / flown / ridden on Pokemon, anti-teleport > 60m/s!)
                class_1937 w = p.method_37908();
                String dimId = getDimensionKey(w);
                double px = p.method_23317();
                double pz = p.method_23321();
                PlayerPosSample prev = lastPlayerPos.put(uid, new PlayerPosSample(dimId, px, pz));
                if (prev != null && prev.dimId().equals(dimId)) {
                    double dist = Math.hypot(px - prev.x(), pz - prev.z());
                    if (dist >= 0.5 && dist <= 60.0) {
                        int oldD = (int) Math.floor(pq.dailyTravelMeters);
                        pq.dailyTravelMeters += dist;
                        int addD = (int) Math.floor(pq.dailyTravelMeters) - oldD;
                        if (addD > 0) {
                            advanceQuestsMatching(p, q -> q.action == ActivitiesState.QuestAction.TRAVEL_METERS, addD, true, false);
                        }

                        int oldW = (int) Math.floor(pq.weeklyTravelMeters);
                        pq.weeklyTravelMeters += dist;
                        int addW = (int) Math.floor(pq.weeklyTravelMeters) - oldW;
                        if (addW > 0) {
                            advanceQuestsMatching(p, q -> q.action == ActivitiesState.QuestAction.TRAVEL_METERS, addW, false, true);
                        }
                    }
                }

                // 2. Unique Biomes visited & Villager Trades (checked every 2 seconds)
                if (checkBiomeAndTrade) {
                    if (w instanceof class_3218 sw) {
                        String biomeName = SafeAirdropSpotFinder.resolveBiomeName(sw, p.method_24515());
                        if (biomeName != null && !biomeName.isBlank()) {
                            if (pq.dailyVisitedBiomes.add(biomeName)) {
                                advanceQuestsMatching(p, q -> q.action == ActivitiesState.QuestAction.VISIT_BIOME, 1, true, false);
                            }
                            if (pq.weeklyVisitedBiomes.add(biomeName)) {
                                advanceQuestsMatching(p, q -> q.action == ActivitiesState.QuestAction.VISIT_BIOME, 1, false, true);
                            }
                        }
                    }

                    int curTrades = p.method_14248().method_15024(class_3468.field_15419, class_3468.field_15378);
                    Integer prevTrades = lastVillagerTrades.put(uid, curTrades);
                    if (prevTrades != null && curTrades > prevTrades) {
                        advanceQuests(p, ActivitiesState.QuestAction.VILLAGER_TRADE, curTrades - prevTrades);
                    }
                }
            } catch (Throwable ignored) {}
        }

        if (tickCounter % 600 == 0) {
            lastPlayerPos.keySet().retainAll(activeIds);
            lastVillagerTrades.keySet().retainAll(activeIds);
        }
    }

    // ==================== COBBLEMON & FABRIC EVENT LISTENERS (ALL 7 PILLARS) ====================

    public void onPokemonCaptured(PokemonCapturedEvent event) {
        if (!config.enabled || event == null) return;
        try {
            class_3222 player = event.getPlayer();
            Pokemon mon = event.getPokemon();
            if (player == null || mon == null) return;

            Set<String> types = getTypeNames(mon);
            String dim = getDimensionKey(player.method_37908());
            double yPos = player.method_23318();
            long dayTime = player.method_37908().method_8532() % 24000L;
            boolean isNight = dayTime >= 13000L && dayTime <= 23000L;
            boolean isRain = player.method_37908().method_8419();
            int level = mon.getLevel();
            int bst = computeBst(mon.getSpecies());
            int maxIvs = countMaxIvs(mon);
            boolean isEvolved = (mon.getPreEvolution() != null) || (mon.getForm() != null && mon.getForm().getPreEvolution() != null);
            boolean isDualType = types.size() >= 2;
            float weightHectograms = mon.getSpecies().getWeight();
            boolean isSpecial = isSpecialRarePokemon(mon);
            String ballId = "";
            try {
                if (mon.getCaughtBall() != null && mon.getCaughtBall().getName() != null) {
                    ballId = mon.getCaughtBall().getName().toString();
                }
            } catch (Throwable ignored) {}

            // Unique species caught tracking (D10 / W14)
            ActivitiesState.PlayerQuestData pq = ensurePlayerQuestData(player.method_5667().toString());
            String spId = mon.getSpecies().getResourceIdentifier().toString();
            if (pq.dailyCaughtSpecies.add(spId)) {
                advanceQuestsMatching(player, q -> q.action == ActivitiesState.QuestAction.CATCH_UNIQUE_SPECIES, 1, true, false);
            }
            if (pq.weeklyCaughtSpecies.add(spId)) {
                advanceQuestsMatching(player, q -> q.action == ActivitiesState.QuestAction.CATCH_UNIQUE_SPECIES, 1, false, true);
            }

            final String fBallId = ballId;
            advanceQuestsMatching(player, q -> switch (q.action) {
                case CATCH_ANY -> true;
                case CATCH_TYPE -> types.contains(q.targetType.toLowerCase(Locale.ROOT));
                case CATCH_TYPE_GROUP -> QuestCatalog.matchesTypeGroup(types, q.targetType);
                case CATCH_DIMENSION -> dim.equalsIgnoreCase(q.targetType);
                case CATCH_BELOW_Y -> yPos < parseParamInt(q.targetType, 45);
                case CATCH_ABOVE_Y -> yPos > parseParamInt(q.targetType, 110);
                case CATCH_DAY -> !isNight;
                case CATCH_NIGHT -> isNight;
                case CATCH_RAIN -> isRain;
                case CATCH_MIN_LEVEL -> level >= parseParamInt(q.targetType, 35);
                case CATCH_BALL_GROUP -> QuestCatalog.matchesBallGroup(fBallId, q.targetType);
                case CATCH_EVOLVED -> isEvolved;
                case CATCH_DUAL_TYPE -> isDualType;
                case CATCH_HEAVY -> weightHectograms >= parseParamInt(q.targetType, 1000);
                case CATCH_MIN_BST -> bst >= parseParamInt(q.targetType, 500);
                case CATCH_MIN_MAX_IVS -> maxIvs >= parseParamInt(q.targetType, 2);
                case CATCH_SPECIAL_RARE -> isSpecial;
                default -> false;
            }, 1, true, true);

            checkBingoCapture(player, mon);
        } catch (Throwable t) {
            LOGGER.warn("[CobbleverseActivities] onPokemonCaptured error: {}", t.getMessage());
        }
    }

    public void onBattleFainted(BattleFaintedEvent event) {
        if (!config.enabled || event == null || server == null) return;
        try {
            BattlePokemon killed = event.getKilled();
            PokemonBattle battle = event.getBattle();
            if (killed == null || battle == null) return;

            BattleActor killedActor = killed.getActor();
            if (killedActor == null || killedActor.getType() == ActorType.PLAYER) return;

            Pokemon orig = killed.getOriginalPokemon();
            Set<String> types = getTypeNames(orig);
            int level = orig != null ? orig.getLevel() : 1;
            boolean isEvolved = orig != null && ((orig.getPreEvolution() != null)
                || (orig.getForm() != null && orig.getForm().getPreEvolution() != null));

            for (BattleActor actor : battle.getActors()) {
                if (actor.getType() == ActorType.PLAYER) {
                    class_3222 p = server.method_3760().method_14602(actor.getUuid());
                    if (p != null) {
                        String dim = getDimensionKey(p.method_37908());
                        advanceQuestsMatching(p, q -> switch (q.action) {
                            case DEFEAT_ANY -> true;
                            case DEFEAT_TYPE -> types.contains(q.targetType.toLowerCase(Locale.ROOT));
                            case DEFEAT_TYPE_GROUP -> QuestCatalog.matchesTypeGroup(types, q.targetType);
                            case DEFEAT_MIN_LEVEL -> level >= parseParamInt(q.targetType, 40);
                            case DEFEAT_DIMENSION -> dim.equalsIgnoreCase(q.targetType);
                            case DEFEAT_EVOLVED -> isEvolved;
                            default -> false;
                        }, 1, true, true);
                    }
                }
            }
        } catch (Throwable t) {
            LOGGER.warn("[CobbleverseActivities] onBattleFainted error: {}", t.getMessage());
        }
    }

    public void onBattleVictory(BattleVictoryEvent event) {
        if (!config.enabled || event == null || server == null) return;
        try {
            PokemonBattle battle = event.getBattle();
            if (battle == null) return;
            boolean isWild = battle.isPvW();
            boolean isNpc = battle.isPvN();
            for (BattleActor winner : event.getWinners()) {
                if (winner.getType() == ActorType.PLAYER) {
                    class_3222 p = server.method_3760().method_14602(winner.getUuid());
                    if (p != null) {
                        if (isWild) advanceQuests(p, ActivitiesState.QuestAction.WIN_WILD_BATTLE, 1);
                        if (isNpc) advanceQuests(p, ActivitiesState.QuestAction.WIN_TRAINER_BATTLE, 1);
                    }
                }
            }
        } catch (Throwable t) {
            LOGGER.warn("[CobbleverseActivities] onBattleVictory error: {}", t.getMessage());
        }
    }

    public void onBattleStartedPost(BattleStartedEvent.Post event) {
        if (!config.enabled || event == null || server == null) return;
        try {
            PokemonBattle battle = event.getBattle();
            if (battle == null) return;
            boolean hasWorldBoss = false;
            for (BattleActor actor : battle.getActors()) {
                if (actor.getType() != ActorType.PLAYER) {
                    for (BattlePokemon bp : actor.getPokemonList()) {
                        Pokemon orig = bp.getOriginalPokemon();
                        if (orig != null && orig.getPersistentData().method_10545("lwb_boss_id")) {
                            hasWorldBoss = true;
                            break;
                        }
                    }
                }
                if (hasWorldBoss) break;
            }
            if (hasWorldBoss) {
                for (BattleActor actor : battle.getActors()) {
                    if (actor.getType() == ActorType.PLAYER) {
                        class_3222 p = server.method_3760().method_14602(actor.getUuid());
                        if (p != null) {
                            advanceQuests(p, ActivitiesState.QuestAction.FIGHT_WORLD_BOSS, 1);
                        }
                    }
                }
            }
        } catch (Throwable t) {
            LOGGER.warn("[CobbleverseActivities] onBattleStartedPost error: {}", t.getMessage());
        }
    }

    public void onMegaEvolution(MegaEvolutionEvent event) {
        if (!config.enabled || event == null || server == null) return;
        try {
            BattlePokemon bp = event.getPokemon();
            if (bp != null && bp.getActor() != null && bp.getActor().getType() == ActorType.PLAYER) {
                class_3222 p = server.method_3760().method_14602(bp.getActor().getUuid());
                if (p != null) {
                    advanceQuestsMatching(p, q -> q.action == ActivitiesState.QuestAction.USE_BATTLE_GIMMICK
                        && ("any".equalsIgnoreCase(q.targetType) || "mega".equalsIgnoreCase(q.targetType)), 1, true, true);
                }
            }
        } catch (Throwable ignored) {}
    }

    public void onTerastallization(TerastallizationEvent event) {
        if (!config.enabled || event == null || server == null) return;
        try {
            BattlePokemon bp = event.getPokemon();
            if (bp != null && bp.getActor() != null && bp.getActor().getType() == ActorType.PLAYER) {
                class_3222 p = server.method_3760().method_14602(bp.getActor().getUuid());
                if (p != null) {
                    advanceQuestsMatching(p, q -> q.action == ActivitiesState.QuestAction.USE_BATTLE_GIMMICK
                        && ("any".equalsIgnoreCase(q.targetType) || "tera_z".equalsIgnoreCase(q.targetType)), 1, true, true);
                }
            }
        } catch (Throwable ignored) {}
    }

    public void onZMoveUsed(ZMoveUsedEvent event) {
        if (!config.enabled || event == null || server == null) return;
        try {
            BattlePokemon bp = event.getPokemon();
            if (bp != null && bp.getActor() != null && bp.getActor().getType() == ActorType.PLAYER) {
                class_3222 p = server.method_3760().method_14602(bp.getActor().getUuid());
                if (p != null) {
                    advanceQuestsMatching(p, q -> q.action == ActivitiesState.QuestAction.USE_BATTLE_GIMMICK
                        && ("any".equalsIgnoreCase(q.targetType) || "tera_z".equalsIgnoreCase(q.targetType)), 1, true, true);
                }
            }
        } catch (Throwable ignored) {}
    }

    public void onEggHatched(HatchEggEvent.Post event) {
        if (!config.enabled || event == null) return;
        class_3222 player = event.getPlayer();
        if (player != null) advanceQuests(player, ActivitiesState.QuestAction.HATCH_EGG, 1);
    }

    public void onEggCollected(CollectEggEvent event) {
        if (!config.enabled || event == null) return;
        class_3222 player = event.getPlayer();
        if (player != null) advanceQuests(player, ActivitiesState.QuestAction.COLLECT_EGG, 1);
    }

    public void onEvolutionComplete(EvolutionCompleteEvent event) {
        if (!config.enabled || event == null) return;
        Pokemon mon = event.getPokemon();
        if (mon == null) return;
        class_3222 player = mon.getOwnerPlayer();
        if (player != null) advanceQuests(player, ActivitiesState.QuestAction.EVOLVE_POKEMON, 1);
    }

    public void onPokemonLevelUp(LevelUpEvent event) {
        if (!config.enabled || event == null) return;
        try {
            Pokemon mon = event.getPokemon();
            if (mon == null) return;
            class_3222 player = mon.getOwnerPlayer();
            if (player == null) return;
            int delta = Math.max(0, event.getNewLevel() - event.getOldLevel());
            if (delta <= 0) return;
            advanceQuests(player, ActivitiesState.QuestAction.LEVEL_UP_ANY, delta);
            int oldLv = event.getOldLevel();
            int newLv = event.getNewLevel();
            advanceQuestsMatching(player, q -> {
                if (q.action != ActivitiesState.QuestAction.LEVEL_UP_HIGH) return false;
                int minLv = parseParamInt(q.targetType, 70);
                return newLv >= minLv && (newLv - Math.max(oldLv, minLv - 1)) > 0;
            }, Math.max(1, newLv - Math.max(oldLv, 69)), true, true);
        } catch (Throwable ignored) {}
    }

    public void onEvGained(EvGainedEvent.Post event) {
        if (!config.enabled || event == null) return;
        try {
            int amt = event.getAmount();
            Pokemon mon = event.getPokemon();
            if (amt <= 0 || mon == null) return;
            class_3222 player = mon.getOwnerPlayer();
            if (player != null) advanceQuests(player, ActivitiesState.QuestAction.GAIN_EV, amt);
        } catch (Throwable ignored) {}
    }

    public void onHyperTrainedIv(HyperTrainedIvEvent.Post event) {
        if (!config.enabled || event == null) return;
        try {
            Pokemon mon = event.getPokemon();
            if (mon == null) return;
            class_3222 player = mon.getOwnerPlayer();
            if (player != null) advanceQuests(player, ActivitiesState.QuestAction.HYPER_TRAIN_IV, 1);
        } catch (Throwable ignored) {}
    }

    public void onExpCandyUsed(ExperienceCandyUseEvent.Post event) {
        if (!config.enabled || event == null) return;
        try {
            if (!event.wasCandyConsumed()) return;
            class_3222 player = event.getPlayer();
            if (player != null) advanceQuests(player, ActivitiesState.QuestAction.USE_EXP_CANDY, 1);
        } catch (Throwable ignored) {}
    }

    public void onHeldItemChanged(HeldItemEvent.Post event) {
        if (!config.enabled || event == null) return;
        try {
            if (event.getReceived() == null || event.getReceived().method_7960()) return;
            Pokemon mon = event.getPokemon();
            if (mon == null) return;
            class_3222 player = mon.getOwnerPlayer();
            if (player != null) advanceQuests(player, ActivitiesState.QuestAction.EQUIP_HELD_ITEM, 1);
        } catch (Throwable ignored) {}
    }

    public void onFossilRevived(FossilRevivedEvent event) {
        if (!config.enabled || event == null) return;
        class_3222 player = event.getPlayer();
        if (player != null) advanceQuests(player, ActivitiesState.QuestAction.REVIVE_FOSSIL, 1);
    }

    public void onPokemonScanned(PokemonScannedEvent event) {
        if (!config.enabled || event == null) return;
        class_3222 player = event.getPlayer();
        if (player != null) advanceQuests(player, ActivitiesState.QuestAction.SCAN_POKEMON, 1);
    }

    public void onPokedexDataChanged(PokedexDataChangedEvent.Post event) {
        if (!config.enabled || event == null || server == null) return;
        try {
            if (event.getKnowledge() != PokedexEntryProgress.OWNED) return;
            UUID uid = event.getPlayerUUID();
            if (uid == null) return;
            class_3222 player = server.method_3760().method_14602(uid);
            if (player != null) advanceQuests(player, ActivitiesState.QuestAction.REGISTER_POKEDEX, 1);
        } catch (Throwable ignored) {}
    }

    public void onBobberSpawnPokemon(BobberSpawnPokemonEvent.Post event) {
        if (!config.enabled || event == null) return;
        try {
            var bobber = event.getBobber();
            if (bobber == null) return;
            var owner = bobber.method_6947();
            if (!(owner instanceof class_3222 player)) return;
            advanceQuests(player, ActivitiesState.QuestAction.FISH_POKEMON, 1);
            if (event.getBait() != null && !event.getBait().method_7960()) {
                advanceQuests(player, ActivitiesState.QuestAction.FISH_WITH_BAIT, 1);
            }
        } catch (Throwable ignored) {}
    }

    public void onApricornHarvested(ApricornHarvestEvent event) {
        if (!config.enabled || event == null) return;
        class_3222 player = event.getPlayer();
        if (player != null) advanceQuests(player, ActivitiesState.QuestAction.HARVEST_APRICORN, 1);
    }

    public void onBerryHarvested(BerryHarvestEvent event) {
        if (!config.enabled || event == null) return;
        try {
            class_3222 player = event.getPlayer();
            if (player == null) return;
            int count = 0;
            if (event.getDrops() != null) {
                for (class_1799 st : event.getDrops()) {
                    if (st != null && !st.method_7960()) count += st.method_7947();
                }
            }
            advanceQuests(player, ActivitiesState.QuestAction.HARVEST_BERRY, Math.max(1, count));
        } catch (Throwable ignored) {}
    }

    public void onBerryMutated(BerryMutationResultEvent event) {
        if (!config.enabled || event == null || server == null) return;
        try {
            if (event.getPickedMutation() == null || event.getWorld() == null || event.getPos() == null) return;
            class_3222 nearest = findNearestPlayer(event.getWorld(), event.getPos(), 48.0);
            if (nearest != null) advanceQuests(nearest, ActivitiesState.QuestAction.MUTATE_BERRY, 1);
        } catch (Throwable ignored) {}
    }

    public void onFriendshipUpdated(FriendshipUpdatedEvent event) {
        if (!config.enabled || event == null) return;
        try {
            Pokemon mon = event.getPokemon();
            if (mon == null) return;
            int delta = event.getNewFriendship() - mon.getFriendship();
            if (delta <= 0) return;
            class_3222 player = mon.getOwnerPlayer();
            if (player != null) advanceQuests(player, ActivitiesState.QuestAction.GAIN_FRIENDSHIP, delta);
        } catch (Throwable ignored) {}
    }

    public void onPokemonHealed(PokemonHealedEvent event) {
        if (!config.enabled || event == null) return;
        try {
            if (!event.isHealed()) return;
            Pokemon mon = event.getPokemon();
            if (mon == null) return;
            class_3222 player = mon.getOwnerPlayer();
            if (player == null) return;
            String srcName = event.getSource() != null ? event.getSource().getClass().getSimpleName().toLowerCase(Locale.ROOT) : "";
            if (srcName.contains("heal") || srcName.contains("machine")) {
                creditHealMachineWithCooldown(player);
            }
        } catch (Throwable ignored) {}
    }

    private void creditHealMachineWithCooldown(class_3222 player) {
        long now = System.currentTimeMillis();
        UUID uid = player.method_5667();
        Long last = lastHealCreditMs.get(uid);
        if (last != null && (now - last) < 8_000L) return;
        lastHealCreditMs.put(uid, now);
        advanceQuests(player, ActivitiesState.QuestAction.HEAL_MACHINE, 1);
    }

    public void onPokemonNicknamed(PokemonNicknamedEvent event) {
        if (!config.enabled || event == null) return;
        class_3222 player = event.getPlayer();
        if (player != null) advanceQuests(player, ActivitiesState.QuestAction.NICKNAME_OR_SHOULDER, 1);
    }

    public void onShoulderMount(ShoulderMountEvent event) {
        if (!config.enabled || event == null) return;
        class_3222 player = event.getPlayer();
        if (player != null) advanceQuests(player, ActivitiesState.QuestAction.NICKNAME_OR_SHOULDER, 1);
    }

    public void onFullnessUpdated(FullnessUpdatedEvent event) {
        if (!config.enabled || event == null) return;
        try {
            Pokemon mon = event.getPokemon();
            if (mon == null) return;
            if (event.getNewFullness() <= mon.getCurrentFullness()) return;
            class_3222 player = mon.getOwnerPlayer();
            if (player != null) advanceQuests(player, ActivitiesState.QuestAction.FEED_OR_SNACK, 1);
        } catch (Throwable ignored) {}
    }

    public void onPokeSnackSpawned(PokeSnackSpawnPokemonEvent.Post event) {
        if (!config.enabled || event == null || server == null) return;
        try {
            var be = event.getPokeSnackBlockEntity();
            if (be == null || be.method_10997() == null) return;
            class_3222 nearest = findNearestPlayer(be.method_10997(), be.method_11016(), 48.0);
            if (nearest != null) advanceQuests(nearest, ActivitiesState.QuestAction.FEED_OR_SNACK, 1);
        } catch (Throwable ignored) {}
    }

    public void onTradeCompleted(TradeEvent.Post event) {
        if (!config.enabled || event == null) return;
        try {
            if (event.getTradeParticipant1() instanceof PlayerTradeParticipant p1 && p1.getPlayer() != null) {
                advanceQuests(p1.getPlayer(), ActivitiesState.QuestAction.TRADE_POKEMON, 1);
            }
            if (event.getTradeParticipant2() instanceof PlayerTradeParticipant p2 && p2.getPlayer() != null) {
                advanceQuests(p2.getPlayer(), ActivitiesState.QuestAction.TRADE_POKEMON, 1);
            }
        } catch (Throwable ignored) {}
    }

    public void onBlockBroken(class_3222 player, class_2680 state) {
        if (!config.enabled || player == null || state == null) return;
        try {
            String id = getBlockId(state.method_26204()).toLowerCase(Locale.ROOT);
            if (id.startsWith("cobblemon:") && id.endsWith("_stone_ore")) {
                advanceQuests(player, ActivitiesState.QuestAction.MINE_EVO_STONE_ORE, 1);
            }
            if (id.contains("tumblestone")) {
                advanceQuests(player, ActivitiesState.QuestAction.MINE_TUMBLESTONE, 1);
                advanceQuests(player, ActivitiesState.QuestAction.MINE_TUMBLESTONE_OR_ORE, 1);
            }
            if (id.equals("minecraft:diamond_ore") || id.equals("minecraft:deepslate_diamond_ore")) {
                advanceQuests(player, ActivitiesState.QuestAction.MINE_DIAMOND_ORE, 1);
            }
            if (id.equals("minecraft:ancient_debris")) {
                advanceQuests(player, ActivitiesState.QuestAction.MINE_ANCIENT_DEBRIS, 1);
            }
            if (id.contains("iron_ore") || id.contains("gold_ore") || id.contains("coal_ore")) {
                advanceQuests(player, ActivitiesState.QuestAction.MINE_TUMBLESTONE_OR_ORE, 1);
            }
            if (id.contains("iron_ore") || id.contains("gold_ore") || id.contains("copper_ore")
                || id.contains("emerald_ore") || id.contains("lapis_ore") || id.contains("redstone_ore")) {
                advanceQuests(player, ActivitiesState.QuestAction.MINE_PRECIOUS_ORE, 1);
            }
            boolean isCrop = id.equals("minecraft:wheat") || id.equals("minecraft:carrots")
                || id.equals("minecraft:potatoes") || id.equals("minecraft:beetroots")
                || id.equals("minecraft:pumpkin") || id.equals("minecraft:melon")
                || id.equals("minecraft:nether_wart") || id.equals("minecraft:sugar_cane");
            boolean isLog = id.endsWith("_log") || id.endsWith("_stem");
            if (isCrop) {
                advanceQuests(player, ActivitiesState.QuestAction.HARVEST_CROP, 1);
                advanceQuests(player, ActivitiesState.QuestAction.HARVEST_WOOD_OR_CROP, 1);
            } else if (isLog) {
                advanceQuests(player, ActivitiesState.QuestAction.HARVEST_WOOD_OR_CROP, 1);
            }
        } catch (Throwable ignored) {}
    }

    public void onEntityKilledByPlayer(class_3222 player, class_1309 killed) {
        if (!config.enabled || player == null || killed == null) return;
        try {
            class_2960 typeId = class_7923.field_41177.method_10221(killed.method_5864());
            String id = typeId != null ? typeId.toString().toLowerCase(Locale.ROOT) : "";
            // Ignore Cobblemon Pokemon entities for vanilla mob-kill tasks
            if (id.startsWith("cobblemon:")) return;

            if (killed.method_5864().method_5891() == class_1311.field_6302) {
                advanceQuests(player, ActivitiesState.QuestAction.KILL_HOSTILE_MOB, 1);
            }
            if (id.equals("minecraft:enderman") || id.equals("minecraft:blaze")) {
                advanceQuestsParam(player, ActivitiesState.QuestAction.KILL_SPECIFIC_MOB, "ender_blaze", 1);
                advanceQuestsParam(player, ActivitiesState.QuestAction.KILL_SPECIFIC_MOB, "nether_end_elite", 1);
            } else if (id.equals("minecraft:wither_skeleton")) {
                advanceQuestsParam(player, ActivitiesState.QuestAction.KILL_SPECIFIC_MOB, "nether_end_elite", 1);
            }
            if (id.equals("minecraft:wither") || id.equals("minecraft:elder_guardian") || id.equals("minecraft:warden")) {
                // 1 Survival Boss immediately satisfies goal=3
                advanceQuests(player, ActivitiesState.QuestAction.KILL_SURVIVAL_BOSS, 3);
            } else if (id.equals("minecraft:evoker")) {
                advanceQuests(player, ActivitiesState.QuestAction.KILL_SURVIVAL_BOSS, 1);
            }
        } catch (Throwable ignored) {}
    }

    private class_3222 findNearestPlayer(class_1937 world, class_2338 pos, double maxRange) {
        if (server == null || world == null || pos == null) return null;
        double bestSq = maxRange * maxRange;
        class_3222 best = null;
        for (class_3222 p : server.method_3760().method_14571()) {
            if (p.method_37908() != world) continue;
            double dSq = p.method_5649(pos.method_10263() + 0.5, pos.method_10264() + 0.5, pos.method_10260() + 0.5);
            if (dSq <= bestSq) {
                bestSq = dSq;
                best = p;
            }
        }
        return best;
    }

    // ==================== TABBED 15-TASK QUEST GUI (/nv) & 5/10/15 (x1/x2/x4) MILESTONES ====================

    public void openQuestsMenu(class_3222 player) {
        openQuestsMenu(player, false);
    }

    public void openQuestsMenu(class_3222 player, boolean weeklyTab) {
        ensureQuestsUpToDate(false);
        String pid = player.method_5667().toString();
        ActivitiesState.PlayerQuestData pq = ensurePlayerQuestData(pid);

        int dailyDone = countDoneTasks(state.dailyQuests, pq.dailyProgress);
        int weeklyDone = countDoneTasks(state.weeklyQuests, pq.weeklyProgress);
        int dailyReady = countReadyClaims(state.dailyQuests, pq.dailyProgress, pq.dailyClaimed, pq.dailyMilestonesClaimed, dailyDone);
        int weeklyReady = countReadyClaims(state.weeklyQuests, pq.weeklyProgress, pq.weeklyClaimed, pq.weeklyMilestonesClaimed, weeklyDone);

        class_5250 title = uiText("📜 NHIỆM VỤ NGÀY & TUẦN — MỐC 5/10/15", GOLD, BOLD);

        ServerChestMenu menu = new ServerChestMenu(title, "quests");
        menu.fillBackground(makeIcon("minecraft:gray_stained_glass_pane", 1, uiText(" ", GRAY), null, false));
        String framePane = weeklyTab ? "minecraft:purple_stained_glass_pane" : "minecraft:yellow_stained_glass_pane";
        for (int row = 1; row <= 3; row++) {
            menu.setSlot(row * 9 + 0, makeIcon(framePane, 1, uiText(" ", GRAY), null, false), null);
            menu.setSlot(row * 9 + 1, makeIcon(framePane, 1, uiText(" ", GRAY), null, false), null);
            menu.setSlot(row * 9 + 7, makeIcon(framePane, 1, uiText(" ", GRAY), null, false), null);
            menu.setSlot(row * 9 + 8, makeIcon(framePane, 1, uiText(" ", GRAY), null, false), null);
        }

        // Row 0: Tab Daily (slot 0), Tab Weekly (slot 1), Overview (slot 4), Claim All (slot 7), Mailbox (slot 8)
        String resetLabel = String.format("%02d:00", config.dailyResetHour);
        menu.setSlot(0, makeIcon("minecraft:sunflower", 1,
            uiText((!weeklyTab ? "▶ " : "") + "☀ NHIỆM VỤ NGÀY (" + dailyDone + "/" + state.dailyQuests.size() + ")", !weeklyTab ? GREEN : YELLOW, BOLD),
            List.of(
                uiText("15 task chọn ngẫu nhiên từ kho 50 nhiệm vụ!", GRAY),
                uiText("Reset " + resetLabel + " sáng hàng ngày (còn " + fmtTime(secondsUntilNextDay()) + ")", AQUA),
                uiText("Mốc 5 / 10 / 15: Quà NHÂN ĐÔI mỗi bậc (×1 → ×2 → ×4)!", GOLD),
                dailyReady > 0 ? uiText("✦ Đang có " + dailyReady + " phần thưởng chờ nhận!", GREEN, BOLD) : uiText(" ", GRAY),
                !weeklyTab ? uiText("✔ Đang xem tab Ngày", DARK_GREEN) : uiText("▶ CLICK ĐỂ CHUYỂN SANG TAB NGÀY", YELLOW, BOLD)
            ), !weeklyTab || dailyReady > 0), (p, s, b, a) -> openQuestsMenu(p, false));

        menu.setSlot(1, makeIcon("minecraft:nether_star", 1,
            uiText((weeklyTab ? "▶ " : "") + "★ NHIỆM VỤ TUẦN (" + weeklyDone + "/" + state.weeklyQuests.size() + ")", weeklyTab ? GREEN : LIGHT_PURPLE, BOLD),
            List.of(
                uiText("15 task chọn ngẫu nhiên từ kho 75 nhiệm vụ!", GRAY),
                uiText("Reset " + resetLabel + " Thứ Hai (còn " + fmtTime(secondsUntilNextMonday()) + ")", LIGHT_PURPLE),
                uiText("MỖI task tuần đều có Locator Chip + Master Ball!", AQUA),
                uiText("Mốc 5 / 10 / 15: Quà NHÂN ĐÔI mỗi bậc (×1 → ×2 → ×4)!", GOLD),
                weeklyReady > 0 ? uiText("✦ Đang có " + weeklyReady + " phần thưởng chờ nhận!", GREEN, BOLD) : uiText(" ", GRAY),
                weeklyTab ? uiText("✔ Đang xem tab Tuần", DARK_GREEN) : uiText("▶ CLICK ĐỂ CHUYỂN SANG TAB TUẦN", LIGHT_PURPLE, BOLD)
            ), weeklyTab || weeklyReady > 0), (p, s, b, a) -> openQuestsMenu(p, true));

        BigInteger bal = getBalance(player);
        menu.setSlot(4, makeIcon(ITEM_KOBAN, 1, uiText("★ TỔNG QUAN NHIỆM VỤ", GOLD, BOLD), List.of(
            uiText("Ví của bạn: " + fmtNum(bal) + " CobbleDollars", YELLOW),
            uiText("Tiến độ Ngày: " + dailyDone + "/" + state.dailyQuests.size() + " | Tuần: " + weeklyDone + "/" + state.weeklyQuests.size(), AQUA),
            uiText("Mốc thưởng: 5 (×1) → 10 (×2) → 15 (×4)", GOLD, BOLD),
            uiText("✔ Quên nhận / Túi đầy: Tự cất an toàn vào Hòm Thư!", GREEN)
        ), true), null);

        int activeReady = weeklyTab ? weeklyReady : dailyReady;
        menu.setSlot(7, makeIcon(activeReady > 0 ? "minecraft:experience_bottle" : "minecraft:glass_bottle", Math.max(1, Math.min(64, activeReady)),
            activeReady > 0 ? uiText("✨ NHẬN NHANH TẤT CẢ (" + activeReady + " QUÀ!)", GREEN, BOLD)
                : uiText("✨ NHẬN NHANH TẤT CẢ (Chưa có quà sẵn)", GRAY),
            List.of(
                uiText("Nhận 1 lần toàn bộ task & mốc đã xong", WHITE),
                uiText("trong tab " + (weeklyTab ? "Nhiệm Vụ Tuần" : "Nhiệm Vụ Ngày") + "!", WHITE),
                activeReady > 0 ? uiText("▶ CLICK ĐỂ HỐT SẠCH QUÀ NGAY!", GREEN, BOLD) : uiText("Hoàn thành thêm task để mở khóa.", DARK_GRAY)
            ), activeReady > 0), (p, s, b, a) -> {
            claimAllReadyOnTab(p, weeklyTab);
            openQuestsMenu(p, weeklyTab);
        });

        // Slot 8: Safe Mailbox
        ActivitiesState.PlayerMailbox mail = state.playerMailboxes.get(pid);
        boolean hasMail = (mail != null && !mail.isEmpty());
        List<class_2561> mailLore = new ArrayList<>();
        if (hasMail) {
            mailLore.add(uiText("Quà đang được cất giữ an toàn:", GOLD));
            if (mail.pendingDollars > 0) mailLore.add(uiText(" + " + fmtNum(mail.pendingDollars) + " CobbleDollars", YELLOW));
            int shown = 0;
            for (Map.Entry<String, Integer> e : mail.pendingItems.entrySet()) {
                if (e.getValue() != null && e.getValue() > 0) {
                    mailLore.add(uiText(" + " + e.getValue() + "x " + getItemDisplayName(e.getKey()), AQUA));
                    if (++shown >= 8) {
                        mailLore.add(uiText(" ... và còn thêm vật phẩm khác!", GRAY));
                        break;
                    }
                }
            }
            mailLore.add(uiText(" ", GRAY));
            mailLore.add(uiText("▶ CLICK ĐỂ RÚT QUÀ VỀ TÚI NGAY!", GREEN, BOLD));
        } else {
            mailLore.add(uiText("Hòm Thư đang trống.", GRAY));
            mailLore.add(uiText("Quà quên nhận trước giờ reset hoặc túi đầy", DARK_GRAY));
            mailLore.add(uiText("sẽ tự động cất giữ an toàn tại đây!", WHITE));
        }
        menu.setSlot(8, makeIcon(hasMail ? "minecraft:chest_minecart" : "minecraft:chest", 1,
            hasMail ? uiText("📬 HÒM THƯ QUÀ (CÓ QUÀ!)", GREEN, BOLD) : uiText("📬 HÒM THƯ QUÀ AN TOÀN (Trống)", GRAY),
            mailLore, hasMail), (p, s, b, a) -> {
            claimMailbox(p);
            openQuestsMenu(p, weeklyTab);
        });

        // Rows 1-3 (15 Tasks in centered 3x5 grid)
        List<ActivitiesState.QuestDef> list = weeklyTab ? state.weeklyQuests : state.dailyQuests;
        int[] progressArr = weeklyTab ? pq.weeklyProgress : pq.dailyProgress;
        boolean[] claimedArr = weeklyTab ? pq.weeklyClaimed : pq.dailyClaimed;
        for (int i = 0; i < list.size() && i < QUEST_GRID_SLOTS.length; i++) {
            final int idx = i;
            ActivitiesState.QuestDef q = list.get(i);
            int cur = progressArr[i];
            boolean done = cur >= q.goal;
            boolean claimed = claimedArr[i];

            String iconId = claimed ? "minecraft:lime_dye" : (done ? "minecraft:chest_minecart" : iconForQuest(q));
            String pillarTag = (q.pillar != null && !q.pillar.isEmpty()) ? ("[" + q.pillar + "] ") : "";
            class_5250 name = claimed
                ? uiText("✔ [ĐÃ NHẬN] " + q.title, GREEN)
                : (done ? uiText("★ [BẤM NHẬN] " + q.title, GOLD, BOLD) : uiText("• " + q.title, weeklyTab ? AQUA : WHITE));

            List<class_2561> lore = new ArrayList<>();
            if (!pillarTag.isEmpty()) lore.add(uiText("Nhóm: " + q.pillar, GRAY));
            lore.add(uiText("Tiến độ: " + fmtNum(cur) + " / " + fmtNum(q.goal), done ? GREEN : YELLOW));
            lore.add(uiText(" ", GRAY));
            lore.add(uiText("Phần thưởng:", GOLD));
            if (weeklyTab) {
                lore.add(uiText(" + " + fmtNum(config.weeklyTaskDollars) + " CobbleDollars", YELLOW));
                lore.add(uiText(" + " + config.weeklyTaskKobanCoins + " Koban Coin (Xu Gacha)", AQUA));
                lore.add(uiText(" + " + config.weeklyTaskLocatorChips + " Locator Chip & " + config.weeklyTaskMasterBalls + " Master Ball", LIGHT_PURPLE, BOLD));
                lore.add(uiText(" + " + config.weeklyTaskBottleCaps + " Bottle Cap & " + config.weeklyTaskExpCandyXL + " Exp Candy XL", WHITE));
            } else {
                lore.add(uiText(" + " + fmtNum(config.dailyTaskDollars) + " CobbleDollars", YELLOW));
                lore.add(uiText(" + " + config.dailyTaskKobanCoins + " Koban Coin (Xu Gacha)", AQUA));
                lore.add(uiText(" + " + config.dailyTaskExpCandyL + " Exp Candy L & " + config.dailyTaskUltraBalls + " Ultra Ball", WHITE));
            }
            lore.add(uiText(" ", GRAY));
            lore.add(claimed ? uiText("✔ Bạn đã nhận thưởng nhiệm vụ này.", DARK_GREEN)
                : (done ? uiText("▶ CLICK ĐỂ NHẬN THƯỞNG NGAY!", GREEN, BOLD) : uiText("Hãy hoàn thành mục tiêu để mở khóa.", GRAY)));

            menu.setSlot(QUEST_GRID_SLOTS[i], makeIcon(iconId, 1, name, lore, done && !claimed), (p, s, b, a) -> {
                if (weeklyTab) claimWeeklyTask(p, idx); else claimDailyTask(p, idx);
                openQuestsMenu(p, weeklyTab);
            });
        }

        // Row 4: 3 Milestones — Mốc 5 (x1), Mốc 10 (x2), Mốc 15 (x4)!
        int doneCount = weeklyTab ? weeklyDone : dailyDone;
        boolean[] mClaimed = weeklyTab ? pq.weeklyMilestonesClaimed : pq.dailyMilestonesClaimed;
        String[] chestIcons = weeklyTab
            ? new String[]{"minecraft:purple_shulker_box", "minecraft:magenta_shulker_box", "minecraft:nether_star"}
            : new String[]{"minecraft:ender_chest", "minecraft:yellow_shulker_box", "minecraft:beacon"};
        for (int tier = 0; tier < 3; tier++) {
            final int fTier = tier;
            int threshold = config.questMilestoneThresholds[tier];
            int mult = config.questMilestoneMultipliers[tier];
            boolean unlocked = doneCount >= threshold;
            boolean claimed = mClaimed[tier];
            boolean ready = unlocked && !claimed;

            String multTag = (tier == 0) ? "×1" : (tier == 1 ? "×2 Gấp Đôi" : "×4 Gấp Đôi Nữa!");
            String iconId = claimed ? "minecraft:lime_shulker_box" : chestIcons[tier];
            class_5250 mName = claimed
                ? uiText("✔ ĐÃ NHẬN MỐC " + threshold + "/15 (" + multTag + ")", GREEN)
                : (ready
                    ? uiText((tier == 2 ? "👑 " : "🎁 ") + "BẤM NHẬN MỐC " + threshold + "/15 (" + multTag + ")!", GOLD, BOLD)
                    : uiText((tier == 2 ? "👑 " : "🎁 ") + "MỐC " + threshold + "/15 (" + multTag + ") [" + doneCount + "/" + threshold + "]", weeklyTab ? LIGHT_PURPLE : YELLOW));

            List<class_2561> mLore = new ArrayList<>();
            mLore.add(uiText("Phần thưởng Mốc " + threshold + " (" + multTag + "):", GOLD));
            if (weeklyTab) {
                mLore.add(uiText(" + " + fmtNum(config.weeklyAllBonusDollars * mult) + " CobbleDollars", YELLOW));
                mLore.add(uiText(" + " + (config.weeklyAllBonusKobanCoins * mult) + " Koban Coin", AQUA));
                mLore.add(uiText(" + " + (config.weeklyAllBonusLocatorChips * mult) + " Locator Chip & " + (config.weeklyAllBonusMasterBalls * mult) + " Master Ball", DARK_PURPLE, BOLD));
                mLore.add(uiText(" + " + (config.weeklyAllBonusGoldBottleCaps * mult) + " Gold Bottle Cap & " + (config.weeklyAllBonusAbilityPatches * mult) + " Ability Patch", GOLD, BOLD));
            } else {
                int chips = dailyMilestoneChips(tier);
                int masters = dailyMilestoneMasters(tier);
                mLore.add(uiText(" + " + fmtNum(config.dailyAllBonusDollars * mult) + " CobbleDollars", YELLOW));
                mLore.add(uiText(" + " + (config.dailyAllBonusKobanCoins * mult) + " Koban Coin", AQUA));
                if (chips > 0) mLore.add(uiText(" + " + chips + " Locator Chip", LIGHT_PURPLE, BOLD));
                if (masters > 0) mLore.add(uiText(" + " + masters + " Master Ball", DARK_PURPLE, BOLD));
                mLore.add(uiText(" + " + (config.dailyAllBonusBottleCaps * mult) + " Bottle Cap & " + (config.dailyAllBonusRareCandies * mult) + " Rare Candy", WHITE));
            }
            mLore.add(uiText(" ", GRAY));
            mLore.add(claimed ? uiText("✔ Bạn đã nhận mốc này!", DARK_GREEN)
                : (ready ? uiText("▶ CLICK ĐỂ NHẬN NGAY!", GREEN, BOLD) : uiText("Hoàn thành đủ " + threshold + " nhiệm vụ để mở khóa.", GRAY)));

            menu.setSlot(QUEST_MILESTONE_SLOTS[tier], makeIcon(iconId, Math.max(1, mult), mName, mLore, ready), (p, s, b, a) -> {
                if (weeklyTab) claimWeeklyMilestone(p, fTier); else claimDailyMilestone(p, fTier);
                openQuestsMenu(p, weeklyTab);
            });
        }

        addNavigationBar(menu, 0);
        menu.open(player);
    }

    private int countDoneTasks(List<ActivitiesState.QuestDef> list, int[] progress) {
        int done = 0;
        for (int i = 0; i < list.size() && i < progress.length; i++) {
            if (progress[i] >= list.get(i).goal) done++;
        }
        return done;
    }

    private int countReadyClaims(List<ActivitiesState.QuestDef> list, int[] progress, boolean[] claimed, boolean[] mClaimed, int done) {
        int ready = 0;
        for (int i = 0; i < list.size() && i < progress.length; i++) {
            if (progress[i] >= list.get(i).goal && !claimed[i]) ready++;
        }
        for (int t = 0; t < 3; t++) {
            if (done >= config.questMilestoneThresholds[t] && !mClaimed[t]) ready++;
        }
        return ready;
    }

    private int claimAllReadyOnTab(class_3222 player, boolean weeklyTab) {
        int totalClaimed = 0;
        List<ActivitiesState.QuestDef> list = weeklyTab ? state.weeklyQuests : state.dailyQuests;
        for (int i = 0; i < list.size(); i++) {
            if (weeklyTab ? claimWeeklyTask(player, i) : claimDailyTask(player, i)) totalClaimed++;
        }
        for (int t = 0; t < 3; t++) {
            if (weeklyTab ? claimWeeklyMilestone(player, t) : claimDailyMilestone(player, t)) totalClaimed++;
        }
        if (totalClaimed == 0) {
            player.method_43496(txt("ℹ Hiện chưa có nhiệm vụ hay mốc nào hoàn thành để nhận!", GRAY));
        }
        return totalClaimed;
    }

    private String iconForQuest(ActivitiesState.QuestDef q) {
        if (q != null && q.iconId != null && !q.iconId.isBlank()) return q.iconId;
        if (q == null || q.action == null) return ITEM_ULTRA_BALL;
        return switch (q.action) {
            case DEFEAT_ANY, DEFEAT_TYPE, DEFEAT_MIN_LEVEL, DEFEAT_DIMENSION, DEFEAT_TYPE_GROUP -> "minecraft:diamond_sword";
            case HATCH_EGG -> "minecraft:sniffer_egg";
            case EVOLVE_POKEMON -> ITEM_RARE_CANDY;
            default -> ITEM_ULTRA_BALL;
        };
    }

    public boolean claimDailyTask(class_3222 player, int idx) {
        if (idx < 0 || idx >= state.dailyQuests.size()) return false;
        ActivitiesState.PlayerQuestData pq = ensurePlayerQuestData(player.method_5667().toString());
        ActivitiesState.QuestDef q = state.dailyQuests.get(idx);
        if (pq.dailyClaimed[idx] || pq.dailyProgress[idx] < q.goal) {
            player.method_17356(class_3417.field_15008, class_3419.field_15248, 0.8f, 0.9f);
            return false;
        }
        pq.dailyClaimed[idx] = true;
        addBalance(player, config.dailyTaskDollars);
        Map<String, Integer> items = new LinkedHashMap<>();
        items.put(ITEM_KOBAN, config.dailyTaskKobanCoins);
        items.put(ITEM_EXP_L, config.dailyTaskExpCandyL);
        items.put(ITEM_ULTRA_BALL, config.dailyTaskUltraBalls);
        giveItemsSafeToInventoryOrMailbox(player, items);
        state.save(statePath);

        player.method_43496(txt("🎁 [NHIỆM VỤ NGÀY] ", GOLD, BOLD)
            .method_10852(txt("Nhận thưởng thành công: +" + fmtNum(config.dailyTaskDollars) + " CobbleDollars + "
                + config.dailyTaskKobanCoins + " Koban Coin + " + config.dailyTaskExpCandyL + " Exp Candy L + " + config.dailyTaskUltraBalls + " Ultra Ball!", GREEN)));
        player.method_17356(class_3417.field_14709, class_3419.field_15248, 1.0f, 1.15f);
        return true;
    }

    private int dailyMilestoneChips(int tier) {
        if (tier < 0 || tier >= 3 || config.dailyMilestoneLocatorChips == null) return 0;
        return Math.max(0, config.dailyMilestoneLocatorChips[tier]);
    }

    private int dailyMilestoneMasters(int tier) {
        if (tier < 0 || tier >= 3 || config.dailyMilestoneMasterBalls == null) return 0;
        return Math.max(0, config.dailyMilestoneMasterBalls[tier]);
    }

    public boolean claimDailyMilestone(class_3222 player, int tier) {
        if (tier < 0 || tier >= 3) return false;
        ActivitiesState.PlayerQuestData pq = ensurePlayerQuestData(player.method_5667().toString());
        int threshold = config.questMilestoneThresholds[tier];
        int mult = config.questMilestoneMultipliers[tier];
        int done = countDoneTasks(state.dailyQuests, pq.dailyProgress);
        if (pq.dailyMilestonesClaimed[tier] || done < threshold) {
            player.method_17356(class_3417.field_15008, class_3419.field_15248, 0.8f, 0.9f);
            return false;
        }
        pq.dailyMilestonesClaimed[tier] = true;
        long dollars = config.dailyAllBonusDollars * mult;
        int koban = config.dailyAllBonusKobanCoins * mult;
        int chips = dailyMilestoneChips(tier);
        int masters = dailyMilestoneMasters(tier);
        int caps = config.dailyAllBonusBottleCaps * mult;
        int candies = config.dailyAllBonusRareCandies * mult;

        addBalance(player, dollars);
        Map<String, Integer> items = new LinkedHashMap<>();
        items.put(ITEM_KOBAN, koban);
        if (chips > 0) items.put(ITEM_LOCATOR_CHIP, chips);
        if (masters > 0) items.put(ITEM_MASTER_BALL, masters);
        items.put(ITEM_BOTTLE_CAP, caps);
        items.put(ITEM_RARE_CANDY, candies);
        giveItemsSafeToInventoryOrMailbox(player, items);
        state.save(statePath);

        StringBuilder rewardStr = new StringBuilder();
        if (chips > 0) rewardStr.append(chips).append(" Locator Chip + ");
        if (masters > 0) rewardStr.append(masters).append(" Master Ball + ");
        rewardStr.append(koban).append(" Koban + ").append(caps).append(" Bottle Cap + ")
            .append(candies).append(" Rare Candy + ").append(fmtNum(dollars)).append(" CD!");

        broadcast(txt("☀ [MỐC " + threshold + "/15 NGÀY ×" + mult + "] ", GOLD, BOLD)
            .method_10852(txt(player.method_5477().getString(), AQUA, BOLD))
            .method_10852(txt(" đã chinh phục mốc " + threshold + " Nhiệm Vụ Ngày và hốt ", YELLOW))
            .method_10852(txt(rewardStr.toString(), GREEN, BOLD)));
        player.method_17356(class_3417.field_15195, class_3419.field_15248, 1.0f, 1.0f);
        return true;
    }

    public boolean claimWeeklyTask(class_3222 player, int idx) {
        if (idx < 0 || idx >= state.weeklyQuests.size()) return false;
        ActivitiesState.PlayerQuestData pq = ensurePlayerQuestData(player.method_5667().toString());
        ActivitiesState.QuestDef q = state.weeklyQuests.get(idx);
        if (pq.weeklyClaimed[idx] || pq.weeklyProgress[idx] < q.goal) {
            player.method_17356(class_3417.field_15008, class_3419.field_15248, 0.8f, 0.9f);
            return false;
        }
        pq.weeklyClaimed[idx] = true;
        addBalance(player, config.weeklyTaskDollars);
        Map<String, Integer> items = new LinkedHashMap<>();
        items.put(ITEM_KOBAN, config.weeklyTaskKobanCoins);
        items.put(ITEM_LOCATOR_CHIP, config.weeklyTaskLocatorChips);
        items.put(ITEM_MASTER_BALL, config.weeklyTaskMasterBalls);
        items.put(ITEM_BOTTLE_CAP, config.weeklyTaskBottleCaps);
        items.put(ITEM_EXP_XL, config.weeklyTaskExpCandyXL);
        giveItemsSafeToInventoryOrMailbox(player, items);
        state.save(statePath);

        player.method_43496(txt("★ [NHIỆM VỤ TUẦN] ", LIGHT_PURPLE, BOLD)
            .method_10852(txt("Nhận thưởng thành công: +" + fmtNum(config.weeklyTaskDollars) + " CobbleDollars + "
                + config.weeklyTaskKobanCoins + " Koban Coin + ", GREEN))
            .method_10852(txt(config.weeklyTaskLocatorChips + " Locator Chip + " + config.weeklyTaskMasterBalls + " Master Ball", AQUA, BOLD))
            .method_10852(txt(" + " + config.weeklyTaskBottleCaps + " Bottle Cap + " + config.weeklyTaskExpCandyXL + " Exp Candy XL!", GREEN)));
        player.method_17356(class_3417.field_15195, class_3419.field_15248, 1.0f, 1.05f);
        return true;
    }

    public boolean claimWeeklyMilestone(class_3222 player, int tier) {
        if (tier < 0 || tier >= 3) return false;
        ActivitiesState.PlayerQuestData pq = ensurePlayerQuestData(player.method_5667().toString());
        int threshold = config.questMilestoneThresholds[tier];
        int mult = config.questMilestoneMultipliers[tier];
        int done = countDoneTasks(state.weeklyQuests, pq.weeklyProgress);
        if (pq.weeklyMilestonesClaimed[tier] || done < threshold) {
            player.method_17356(class_3417.field_15008, class_3419.field_15248, 0.8f, 0.9f);
            return false;
        }
        pq.weeklyMilestonesClaimed[tier] = true;
        long dollars = config.weeklyAllBonusDollars * mult;
        int koban = config.weeklyAllBonusKobanCoins * mult;
        int chips = config.weeklyAllBonusLocatorChips * mult;
        int masters = config.weeklyAllBonusMasterBalls * mult;
        int goldCaps = config.weeklyAllBonusGoldBottleCaps * mult;
        int patches = config.weeklyAllBonusAbilityPatches * mult;

        addBalance(player, dollars);
        Map<String, Integer> items = new LinkedHashMap<>();
        items.put(ITEM_KOBAN, koban);
        items.put(ITEM_LOCATOR_CHIP, chips);
        items.put(ITEM_MASTER_BALL, masters);
        items.put(ITEM_GOLD_BOTTLE_CAP, goldCaps);
        items.put(ITEM_ABILITY_PATCH, patches);
        giveItemsSafeToInventoryOrMailbox(player, items);
        state.save(statePath);

        broadcast(txt("👑 [MỐC " + threshold + "/15 TUẦN ×" + mult + "] ", LIGHT_PURPLE, BOLD)
            .method_10852(txt(player.method_5477().getString(), AQUA, BOLD))
            .method_10852(txt(" đã chinh phục mốc " + threshold + " Nhiệm Vụ Tuần và hốt trọn ", YELLOW))
            .method_10852(txt(fmtNum(dollars) + " CD + " + koban + " Koban + " + masters + " Master Ball + " + chips + " Locator Chip + " + goldCaps + " Gold Cap + " + patches + " Ability Patch!", GOLD, BOLD)));
        player.method_17356(class_3417.field_15195, class_3419.field_15248, 1.0f, 0.95f);
        return true;
    }

    // ==================== 2. SHARED 5x5 POKEMON BINGO ====================

    private void ensureBingoUpToDate(boolean announce) {
        long now = System.currentTimeMillis();
        if (state.bingo.speciesIds.size() != 25 || state.bingo.expiresAtMs <= now) {
            regenerateBingoBoard(announce);
        }
    }

    /**
     * Returns the exact set of non-legendary, wild-spawnable Species actively present in Cobblemon's WORLD_SPAWN_POOL
     * (including all COBBLEVERSE region datapacks), so unspawnable / gift-only / evolution-only Pokemon NEVER appear on Bingo!
     */
    private List<Species> collectWildSpawnableBingoCandidates(boolean allowUltraRare) {
        Map<String, Species> byCanonical = new LinkedHashMap<>();
        try {
            var pool = CobblemonSpawnPools.WORLD_SPAWN_POOL;
            if (pool != null && pool.getDetails() != null) {
                for (SpawnDetail detail : pool.getDetails()) {
                    if (!(detail instanceof PokemonSpawnDetail psd)) continue;
                    if (!psd.isValid() || psd.getWeight() <= 0.0f) continue;
                    String bucket = psd.getBucket();
                    if (!allowUltraRare && "ultra-rare".equalsIgnoreCase(bucket)) continue;
                    if (psd.getPokemon() == null) continue;
                    String rawSpecies = psd.getPokemon().getSpecies();
                    if (rawSpecies == null || rawSpecies.isBlank()) continue;
                    // Skip spawn entries whose biome set resolved to empty when biome conditions exist
                    if (psd.getConditions() != null && !psd.getConditions().isEmpty()
                        && psd.getValidBiomes() != null && psd.getValidBiomes().isEmpty()) {
                        continue;
                    }
                    Species sp = resolveSpecies(rawSpecies);
                    if (sp == null || !sp.getImplemented()) continue;
                    Set<String> labels = sp.getLabels();
                    if (labels.contains("legendary") || labels.contains("mythical")
                        || labels.contains("ultra_beast") || labels.contains("paradox")
                        || labels.contains("fossil")) {
                        continue;
                    }
                    if (computeBst(sp) > 540) continue;
                    byCanonical.putIfAbsent(sp.getResourceIdentifier().toString(), sp);
                }
            }
        } catch (Throwable t) {
            LOGGER.warn("[CobbleverseActivities] Failed reading CobblemonSpawnPools.WORLD_SPAWN_POOL: {}", t.getMessage());
        }
        return new ArrayList<>(byCanonical.values());
    }

    public void regenerateBingoBoard(boolean announce) {
        List<Species> candidates = collectWildSpawnableBingoCandidates(false);
        if (candidates.size() < 25) {
            candidates = collectWildSpawnableBingoCandidates(true);
        }
        if (candidates.size() < 25) {
            // Ultimate fallback if spawn pool isn't populated yet
            candidates = new ArrayList<>();
            for (Species sp : PokemonSpecies.getImplemented()) {
                Set<String> labels = sp.getLabels();
                if (labels.contains("legendary") || labels.contains("mythical")
                    || labels.contains("ultra_beast") || labels.contains("paradox")
                    || labels.contains("fossil")) {
                    continue;
                }
                if (computeBst(sp) > 540) continue;
                candidates.add(sp);
            }
        }
        LOGGER.info("[CobbleverseActivities] Bingo wild-spawnable pool size: {}", candidates.size());
        Collections.shuffle(candidates, rng);

        ActivitiesState.BingoBoard b = new ActivitiesState.BingoBoard();
        b.boardId = UUID.randomUUID().toString();
        b.createdAtMs = System.currentTimeMillis();
        b.expiresAtMs = b.createdAtMs + config.bingoResetDays * 86_400_000L;

        int limit = Math.min(25, candidates.size());
        for (int i = 0; i < limit; i++) {
            Species sp = candidates.get(i);
            b.speciesIds.add(sp.getResourceIdentifier().toString());
            String dn = sp.getTranslatedName().getString();
            b.speciesNames.add((dn == null || dn.isEmpty()) ? sp.getName() : dn);
        }
        state.bingo = b;
        state.save(statePath);

        if (announce && server != null) {
            broadcast(txt("🎯 [BINGO 5×5 MỚI] ", AQUA, BOLD)
                .method_10852(txt("Bảng Bingo chung 25 loài Pokémon (100% spawn tự nhiên, " + config.bingoResetDays + " ngày) vừa mở! Gõ ", YELLOW))
                .method_10852(txt("/bingo", GREEN, BOLD))
                .method_10852(txt(" hoặc ", WHITE))
                .method_10852(txt("/menu", AQUA, BOLD))
                .method_10852(txt(" để săn thưởng ngay!", WHITE)));
        }
    }

    public void checkBingoCapture(class_3222 player, Pokemon mon) {
        ensureBingoUpToDate(false);
        String caughtResId = mon.getSpecies().getResourceIdentifier().toString();
        String caughtName = mon.getSpecies().getName().toLowerCase(Locale.ROOT);
        int cellIdx = -1;
        for (int i = 0; i < state.bingo.speciesIds.size(); i++) {
            String cid = state.bingo.speciesIds.get(i);
            if (cid.equalsIgnoreCase(caughtResId) || cid.equalsIgnoreCase(caughtName)) {
                cellIdx = i;
                break;
            }
        }
        if (cellIdx < 0) return;

        String pid = player.method_5667().toString();
        String pName = player.method_5477().getString();
        state.bingo.playerNames.put(pid, pName);
        ActivitiesState.PlayerBingoProgress prog = state.bingo.players.computeIfAbsent(pid, k -> new ActivitiesState.PlayerBingoProgress());
        if (!prog.caughtCells.add(cellIdx)) {
            return;
        }

        String spName = state.bingo.speciesNames.get(cellIdx);
        // Immediate reward for catching 1 Bingo Pokemon: 8 Exp Candy XL + 8,000 CobbleDollars!
        if (config.bingoCellDollars > 0L) {
            addBalance(player, config.bingoCellDollars);
        }
        if (config.bingoCellExpCandyXL > 0) {
            Map<String, Integer> cellItems = new LinkedHashMap<>();
            cellItems.put(ITEM_EXP_XL, config.bingoCellExpCandyXL);
            giveItemsSafeToInventoryOrMailbox(player, cellItems);
        }
        player.method_43496(txt("🎯 [BINGO] ", AQUA, BOLD)
            .method_10852(txt("Bạn vừa đánh dấu ô ", WHITE))
            .method_10852(txt(spName, GREEN, BOLD))
            .method_10852(txt(" (" + prog.caughtCells.size() + "/25) — Thưởng ngay: ", GRAY))
            .method_10852(txt("+" + config.bingoCellExpCandyXL + " Exp Candy XL + " + fmtNum(config.bingoCellDollars) + " CD!", YELLOW, BOLD)));
        player.method_17356(class_3417.field_14709, class_3419.field_15248, 0.9f, 1.3f);
        advanceQuests(player, ActivitiesState.QuestAction.BINGO_CELL, 1);

        for (int lineIdx = 0; lineIdx < BINGO_LINES.length; lineIdx++) {
            if (prog.claimedLines.contains(lineIdx)) continue;
            boolean complete = true;
            for (int c : BINGO_LINES[lineIdx]) {
                if (!prog.caughtCells.contains(c)) {
                    complete = false;
                    break;
                }
            }
            if (complete) {
                prog.claimedLines.add(lineIdx);
                advanceQuests(player, ActivitiesState.QuestAction.BINGO_LINE, 1);
                boolean firstBlood = !state.bingo.lineFirstBloodBy.containsKey(lineIdx);
                Map<String, Integer> lineItems = new LinkedHashMap<>();
                lineItems.put(ITEM_NOTCH_APPLE, config.bingoLineEnchantedGoldenApples);
                lineItems.put(ITEM_MASTER_BALL, config.bingoLineMasterBalls);

                if (firstBlood) {
                    state.bingo.lineFirstBloodBy.put(lineIdx, pName);
                    addBalance(player, config.bingoLineFirstBloodDollars);
                    giveItemsSafeToInventoryOrMailbox(player, lineItems);

                    broadcast(txt("🔥 [BINGO FIRST-BLOOD!] ", GOLD, BOLD)
                        .method_10852(txt(pName, AQUA, BOLD))
                        .method_10852(txt(" là người ĐẦU TIÊN nối xong " + lineLabel(lineIdx) + " và ăn trọn ", YELLOW))
                        .method_10852(txt(config.bingoLineEnchantedGoldenApples + " Táo Vàng Phù Phép + "
                            + config.bingoLineMasterBalls + " Master Ball + "
                            + fmtNum(config.bingoLineFirstBloodDollars) + " CobbleDollars!", GREEN, BOLD)));
                    player.method_17356(class_3417.field_15195, class_3419.field_15248, 1.0f, 1.0f);
                } else {
                    addBalance(player, config.bingoLineNormalDollars);
                    giveItemsSafeToInventoryOrMailbox(player, lineItems);

                    player.method_43496(txt("✦ [BINGO LINE] ", GREEN, BOLD)
                        .method_10852(txt("Bạn đã nối xong " + lineLabel(lineIdx) + "! Thưởng: ", WHITE))
                        .method_10852(txt(config.bingoLineEnchantedGoldenApples + " Táo Vàng Phù Phép + "
                            + config.bingoLineMasterBalls + " Master Ball + "
                            + fmtNum(config.bingoLineNormalDollars) + " CobbleDollars!", YELLOW, BOLD)));
                    player.method_17356(class_3417.field_14709, class_3419.field_15248, 1.0f, 1.1f);
                }
            }
        }

        if (prog.caughtCells.size() >= 25 && !prog.blackoutClaimed) {
            prog.blackoutClaimed = true;
            if (state.bingo.blackoutFirstBy == null) {
                state.bingo.blackoutFirstBy = pName;
            }
            addBalance(player, config.bingoBlackoutDollars);
            Map<String, Integer> items = new LinkedHashMap<>();
            items.put(ITEM_EXP_XL, config.bingoBlackoutExpCandyXL);
            items.put(ITEM_NOTCH_APPLE, config.bingoBlackoutEnchantedGoldenApples);
            giveItemsSafeToInventoryOrMailbox(player, items);

            broadcast(txt("👑 [BINGO FULL 25/25 BLACKOUT!] ", LIGHT_PURPLE, BOLD)
                .method_10852(txt(pName, AQUA, BOLD))
                .method_10852(txt(" đã càn quét sạch cả 25 ô Bingo và hốt giải ĐẶC BIỆT: ", YELLOW))
                .method_10852(txt(config.bingoBlackoutExpCandyXL + " Exp Candy XL + "
                    + config.bingoBlackoutEnchantedGoldenApples + " Táo Vàng Phù Phép + "
                    + fmtNum(config.bingoBlackoutDollars) + " CobbleDollars!", GOLD, BOLD)));
            player.method_17356(class_3417.field_15195, class_3419.field_15248, 1.0f, 0.9f);
        }

        state.save(statePath);
    }

    private String lineLabel(int idx) {
        if (idx < 5) return "Hàng ngang #" + (idx + 1);
        if (idx < 10) return "Cột dọc #" + (idx - 4);
        return (idx == 10) ? "Đường chéo chính (↘)" : "Đường chéo phụ (↙)";
    }

    private List<String> getOtherCatchersForCell(int cellIdx, String viewerPid) {
        List<String> names = new ArrayList<>();
        for (Map.Entry<String, ActivitiesState.PlayerBingoProgress> e : state.bingo.players.entrySet()) {
            if (e.getKey().equals(viewerPid)) continue;
            ActivitiesState.PlayerBingoProgress p = e.getValue();
            if (p != null && p.caughtCells != null && p.caughtCells.contains(cellIdx)) {
                String n = state.bingo.playerNames.getOrDefault(e.getKey(), "Trainer");
                names.add(n);
            }
        }
        return names;
    }

    public void openBingoMenu(class_3222 player) {
        ensureBingoUpToDate(false);
        String pid = player.method_5667().toString();
        state.bingo.playerNames.put(pid, player.method_5477().getString());
        ActivitiesState.PlayerBingoProgress prog = state.bingo.players.computeIfAbsent(pid, k -> new ActivitiesState.PlayerBingoProgress());
        long remainSec = Math.max(0L, (state.bingo.expiresAtMs - System.currentTimeMillis()) / 1000L);

        ServerChestMenu menu = new ServerChestMenu(uiText("🎯 BẢNG BINGO SĂN POKÉMON (5×5)", AQUA, BOLD), "bingo");
        menu.fillBackground(makeIcon("minecraft:black_stained_glass_pane", 1, uiText(" ", GRAY), null, false));

        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 5; col++) {
                int cell = row * 5 + col;
                int guiSlot = row * 9 + (col + 2);
                if (cell >= state.bingo.speciesIds.size()) continue;

                String spId = state.bingo.speciesIds.get(cell);
                String spName = state.bingo.speciesNames.get(cell);
                boolean selfCaught = prog.caughtCells.contains(cell);
                List<String> othersCaught = getOtherCatchersForCell(cell, pid);

                if (selfCaught) {
                    List<class_2561> lore = new ArrayList<>();
                    lore.add(uiText("Trạng thái: BẠN ĐÃ BẮT! (Ô Xanh)", GREEN, BOLD));
                    if (!othersCaught.isEmpty()) {
                        lore.add(uiText("Đồng đội cũng đã bắt: " + String.join(", ", othersCaught), YELLOW));
                    }
                    lore.add(uiText("Ô #" + (cell + 1) + " (Hàng " + (row + 1) + ", Cột " + (col + 1) + ")", GRAY));
                    menu.setSlot(guiSlot, makeIcon("minecraft:lime_stained_glass_pane", 1,
                        uiText("✔ " + spName, GREEN, BOLD), lore, true), null);
                } else {
                    boolean svCaught = !othersCaught.isEmpty();
                    List<class_2561> lore = new ArrayList<>();
                    if (svCaught) {
                        lore.add(uiText("★ Trạng thái SV: Đã có người bắt!", YELLOW, BOLD));
                        lore.add(uiText("Người đã bắt: " + String.join(", ", othersCaught), AQUA));
                        lore.add(uiText("Bạn chưa bắt — hãy bắt " + spName + " để tô XANH ô này!", WHITE));
                    } else {
                        lore.add(uiText("○ Trạng thái SV: Chưa ai bắt", GRAY));
                        lore.add(uiText("Hãy đi săn và bắt " + spName + "!", WHITE));
                    }
                    lore.add(uiText("Thưởng ô: +" + config.bingoCellExpCandyXL + " Exp Candy XL + " + fmtNum(config.bingoCellDollars) + " CD", GOLD));
                    lore.add(uiText("Ô #" + (cell + 1) + " (Hàng " + (row + 1) + ", Cột " + (col + 1) + ")", GRAY));

                    class_5250 itemTitle = svCaught
                        ? uiText("★ [SV ĐÃ BẮT] " + spName, YELLOW, BOLD)
                        : uiText("? " + spName, WHITE, BOLD);

                    Species sp = resolveSpecies(spId);
                    class_1799 stack;
                    if (sp != null) {
                        stack = PokemonItem.from(sp);
                        decorate(stack, itemTitle, lore, svCaught);
                    } else {
                        stack = makeIcon(ITEM_ULTRA_BALL, 1, itemTitle, lore, svCaught);
                    }
                    menu.setSlot(guiSlot, stack, null);
                }
            }
        }

        menu.setSlot(0, makeIcon("minecraft:clock", 1, uiText("⏱ THỜI GIAN & CHÚ THÍCH", GOLD, BOLD), List.of(
            uiText("Còn lại: " + fmtTime(remainSec), AQUA),
            uiText("Đã bắt: " + prog.caughtCells.size() + " / 25 ô", GREEN),
            uiText("Đã nối: " + prog.claimedLines.size() + " / 12 đường", YELLOW),
            uiText(" ", GRAY),
            uiText("■ Kính Xanh lá: Bạn đã bắt", GREEN),
            uiText("★ Hình 3D (Tên Vàng): SV đã có người bắt", YELLOW),
            uiText("○ Hình 3D (Tên Trắng): Chưa ai trong SV bắt", WHITE)
        ), false), null);

        menu.setSlot(9, makeIcon(ITEM_NOTCH_APPLE, 1, uiText("🔥 THƯỞNG MỖI Ô & MỖI HÀNG", GOLD, BOLD), List.of(
            uiText("Mỗi lần bắt trúng 1 ô (1 con):", AQUA),
            uiText(" + " + config.bingoCellExpCandyXL + " Exp Candy XL + " + fmtNum(config.bingoCellDollars) + " CD!", GREEN, BOLD),
            uiText(" ", GRAY),
            uiText("Nối xong 1 hàng (5 ô ngang/dọc/chéo):", YELLOW),
            uiText(" + " + config.bingoLineEnchantedGoldenApples + " Táo Vàng Phù Phép", GOLD, BOLD),
            uiText(" + " + config.bingoLineMasterBalls + " Master Ball", DARK_PURPLE, BOLD),
            uiText(" + " + fmtNum(config.bingoLineFirstBloodDollars) + " CD (First-Blood) / " + fmtNum(config.bingoLineNormalDollars) + " CD", YELLOW)
        ), true), null);

        List<class_2561> fbLore = new ArrayList<>();
        fbLore.add(uiText("Các đường đã có người phá đảo:", GOLD));
        if (state.bingo.lineFirstBloodBy.isEmpty()) {
            fbLore.add(uiText(" Chưa có ai — cơ hội ăn trọn First-Blood!", GREEN));
        } else {
            int shown = 0;
            for (Map.Entry<Integer, String> e : state.bingo.lineFirstBloodBy.entrySet()) {
                fbLore.add(uiText(" • " + lineLabel(e.getKey()) + ": " + e.getValue(), AQUA));
                if (++shown >= 10) break;
            }
        }
        menu.setSlot(8, makeIcon("minecraft:writable_book", 1, uiText("🏆 BẢNG VÀNG FIRST-BLOOD", YELLOW, BOLD), fbLore, false), null);

        menu.setSlot(17, makeIcon("minecraft:nether_star", 1, uiText("👑 GIẢI FULL 25/25 (FULL VÒNG)", LIGHT_PURPLE, BOLD), List.of(
            uiText(" + " + config.bingoBlackoutExpCandyXL + " Exp Candy XL", AQUA, BOLD),
            uiText(" + " + config.bingoBlackoutEnchantedGoldenApples + " Táo Vàng Phù Phép", GOLD, BOLD),
            uiText(" + " + fmtNum(config.bingoBlackoutDollars) + " CobbleDollars", YELLOW),
            uiText(" ", GRAY),
            state.bingo.blackoutFirstBy != null
                ? uiText("Người đầu tiên Full 25/25: " + state.bingo.blackoutFirstBy, GREEN)
                : uiText("Chưa có ai đạt Full 25/25!", WHITE)
        ), true), null);

        addNavigationBar(menu, 1);
        menu.open(player);
    }

    // ==================== 3. 1-HOUR ROTATING POKEMON MARKET (10x PRICES, ATOMIC!) ====================

    private void ensureMarketUpToDate(boolean announce) {
        long now = System.currentTimeMillis();
        int targetSlots = Math.min(config.marketSlotCount, MARKET_GUI_SLOTS.length);
        if (state.market.listings.size() != targetSlots || now >= state.market.nextRefreshAtMs) {
            refreshMarket(announce);
        }
    }

    public void refreshMarket(boolean announce) {
        synchronized (marketLock) {
            List<Species> normalPool = new ArrayList<>();
            List<Species> rarePool = new ArrayList<>();
            List<Species> legendPool = new ArrayList<>();

            for (Species sp : PokemonSpecies.getImplemented()) {
                Set<String> labels = sp.getLabels();
                if (labels.contains("legendary") || labels.contains("mythical")) {
                    legendPool.add(sp);
                } else if (!labels.contains("ultra_beast") && !labels.contains("paradox")) {
                    int bst = computeBst(sp);
                    if (POPULAR_RARE_NAMES.contains(sp.getName().toLowerCase(Locale.ROOT)) || bst >= 500) {
                        rarePool.add(sp);
                    } else {
                        normalPool.add(sp);
                    }
                }
            }
            if (normalPool.isEmpty()) normalPool.addAll(PokemonSpecies.getImplemented());
            if (rarePool.isEmpty()) rarePool.addAll(normalPool);

            List<Nature> allNatures = new ArrayList<>(Natures.all());
            ActivitiesState.MarketData md = new ActivitiesState.MarketData();
            md.rotationId = state.market.rotationId + 1L;
            md.nextRefreshAtMs = System.currentTimeMillis() + config.marketRefreshMinutes * 60_000L;

            int count = Math.min(config.marketSlotCount, MARKET_GUI_SLOTS.length);
            boolean hasLegendSlot = !legendPool.isEmpty() && rng.nextDouble() < config.marketLegendaryChancePerRotation;
            int legendSlotIdx = hasLegendSlot ? rng.nextInt(count) : -1;

            List<String> hypeAnnouncements = new ArrayList<>();
            Set<String> usedMarketSpecies = new HashSet<>();

            for (int i = 0; i < count; i++) {
                ActivitiesState.MarketListing item = new ActivitiesState.MarketListing();
                item.slotIndex = i;

                Species chosen;
                if (i == legendSlotIdx) {
                    chosen = legendPool.get(rng.nextInt(legendPool.size()));
                    item.legendary = true;
                    item.rare = true;
                    item.level = randomInt(config.marketLegendaryMinLevel, config.marketLegendaryMaxLevel);
                    item.shiny = rng.nextDouble() < (config.marketShinyChancePerSlot * 0.5);
                } else {
                    boolean pickRare = rng.nextDouble() < 0.35;
                    List<Species> src = pickRare ? rarePool : normalPool;
                    chosen = src.get(rng.nextInt(src.size()));
                    for (int retry = 0; retry < 12 && usedMarketSpecies.contains(chosen.getResourceIdentifier().toString()); retry++) {
                        chosen = src.get(rng.nextInt(src.size()));
                    }
                    item.legendary = false;
                    item.rare = pickRare;
                    item.level = randomInt(config.marketNormalMinLevel, config.marketNormalMaxLevel);
                    item.shiny = rng.nextDouble() < config.marketShinyChancePerSlot;
                }

                item.speciesId = chosen.getResourceIdentifier().toString();
                usedMarketSpecies.add(item.speciesId);
                String dn = chosen.getTranslatedName().getString();
                item.displayName = (dn == null || dn.isEmpty()) ? chosen.getName() : dn;

                Pokemon preview = chosen.create(item.level);
                Nature nat = allNatures.isEmpty() ? preview.getNature() : allNatures.get(rng.nextInt(allNatures.size()));
                item.natureId = nat.getName().toString();
                item.natureName = prettifyId(nat.getName().method_12832());
                item.abilityId = preview.getAbility().getName();
                item.abilityName = prettifyId(item.abilityId);

                int[] ivs = new int[6];
                for (int k = 0; k < 6; k++) ivs[k] = rng.nextInt(32);
                int perfectCount = item.legendary ? 3 : (item.shiny ? 3 : (item.rare ? (1 + rng.nextInt(3)) : (rng.nextDouble() < 0.35 ? 1 + rng.nextInt(2) : 0)));
                List<Integer> idxList = new ArrayList<>(Arrays.asList(0, 1, 2, 3, 4, 5));
                Collections.shuffle(idxList, rng);
                for (int k = 0; k < perfectCount; k++) ivs[idxList.get(k)] = 31;

                item.ivHp = ivs[0];
                item.ivAtk = ivs[1];
                item.ivDef = ivs[2];
                item.ivSpa = ivs[3];
                item.ivSpd = ivs[4];
                item.ivSpe = ivs[5];

                int perfectTotal = 0;
                for (int v : ivs) if (v == 31) perfectTotal++;

                long rawPrice;
                if (item.legendary) {
                    rawPrice = randomLong(config.marketLegendaryMinPrice, config.marketLegendaryMaxPrice);
                    if (item.shiny) rawPrice = Math.round(rawPrice * 1.35);
                    item.price = Math.max(50_000L, (rawPrice / 5_000L) * 5_000L);
                } else if (item.shiny) {
                    rawPrice = randomLong(config.marketShinyMinPrice, config.marketShinyMaxPrice);
                    item.price = Math.max(50_000L, (rawPrice / 5_000L) * 5_000L);
                } else if (item.rare) {
                    rawPrice = randomLong(config.marketRareMinPrice, config.marketRareMaxPrice) + perfectTotal * 3_000L;
                    item.price = Math.max(1_000L, (rawPrice / 500L) * 500L);
                } else {
                    rawPrice = randomLong(config.marketNormalMinPrice, config.marketNormalMaxPrice) + perfectTotal * 2_000L;
                    item.price = Math.max(1_000L, (rawPrice / 500L) * 500L);
                }
                item.sold = false;
                item.boughtByName = null;

                md.listings.add(item);

                if (item.legendary) {
                    hypeAnnouncements.add("👑 HUYỀN THOẠI " + item.displayName + (item.shiny ? " ✨SHINY" : "") + " (" + fmtNum(item.price) + " CD)");
                } else if (item.shiny) {
                    hypeAnnouncements.add("✨ SHINY " + item.displayName + " (" + fmtNum(item.price) + " CD)");
                }
            }

            state.market = md;
            pendingMarketConfirm.clear();
        shopBulkPickerMode.clear();
            state.save(statePath);

            if (announce && server != null) {
                broadcast(txt("🏪 [CHỢ TRỜI POKÉMON] ", GOLD, BOLD)
                    .method_10852(txt("Đã về lô " + md.listings.size() + " Pokémon mới (reset sau " + config.marketRefreshMinutes + " phút)! Gõ ", YELLOW))
                    .method_10852(txt("/chotroi", AQUA, BOLD))
                    .method_10852(txt(" để săn hàng ngay!", WHITE)));
                if (!hypeAnnouncements.isEmpty()) {
                    broadcast(txt("🔥 [HÀNG HIẾM LÊN KỆ!] ", RED, BOLD)
                        .method_10852(txt(String.join(" | ", hypeAnnouncements), LIGHT_PURPLE, BOLD))
                        .method_10852(txt(" — Ai giàu & nhanh tay múc trước!", YELLOW)));
                }
            }
        }
    }

    public void openMarketMenu(class_3222 player) {
        ensureMarketUpToDate(false);
        long remainSec = Math.max(0L, (state.market.nextRefreshAtMs - System.currentTimeMillis()) / 1000L);
        BigInteger bal = getBalance(player);

        ServerChestMenu menu = new ServerChestMenu(uiText("🏪 CHỢ TRỜI POKÉMON (30 SLOT)", GOLD, BOLD), "market");
        menu.fillBackground(makeIcon("minecraft:black_stained_glass_pane", 1, uiText(" ", GRAY), null, false));
        // Golden symmetric center divider separating 15 left + 15 right listings
        class_1799 goldPane = makeIcon("minecraft:yellow_stained_glass_pane", 1, uiText("✦ CHỢ TRỜI 30 SLOT ✦", GOLD), null, false);
        for (int div : new int[]{13, 22, 31, 40}) {
            menu.setSlot(div, goldPane.method_7972(), null);
        }

        menu.setSlot(4, makeIcon("minecraft:emerald", 1, uiText("💰 CHỢ TRỜI POKÉMON (" + state.market.listings.size() + " SLOT)", GOLD, BOLD), List.of(
            uiText("Ví hiện tại: " + fmtNum(bal) + " CobbleDollars", YELLOW, BOLD),
            uiText("Reset hàng mới sau: " + fmtTime(remainSec), AQUA),
            uiText(" ", GRAY),
            uiText("• Mỗi slot chỉ 1 người mua nhanh nhất!", RED),
            uiText("• Click 2 lần (trong 5s) để XÁC NHẬN MUA!", GREEN),
            uiText("• Giao dịch an toàn: lỗi/đầy PC tự hoàn tiền 100%!", WHITE)
        ), true), null);

        PendingPurchase pending = pendingMarketConfirm.get(player.method_5667());
        long now = System.currentTimeMillis();

        for (int i = 0; i < state.market.listings.size() && i < MARKET_GUI_SLOTS.length; i++) {
            final int slotIdx = i;
            int guiSlot = MARKET_GUI_SLOTS[i];
            ActivitiesState.MarketListing listing = state.market.listings.get(i);

            if (listing.sold) {
                menu.setSlot(guiSlot, makeIcon("minecraft:barrier", 1,
                    uiText("✖ ĐÃ BÁN — " + listing.displayName, RED),
                    List.of(
                        uiText("Người mua: " + (listing.boughtByName == null ? "Trainer" : listing.boughtByName), GRAY),
                        uiText("Giá đã chốt: " + fmtNum(listing.price) + " CobbleDollars", YELLOW),
                        uiText("Chờ phiên chợ sau để săn hàng mới!", DARK_GRAY)
                    ), false), null);
                continue;
            }

            boolean isConfirming = pending != null
                && pending.rotationId() == state.market.rotationId
                && pending.slotIndex() == slotIdx
                && now < pending.expiresAtMs();

            boolean canAfford = bal.compareTo(BigInteger.valueOf(listing.price)) >= 0;
            String tierTag = listing.legendary ? "👑 HUYỀN THOẠI " : (listing.shiny ? "✨ SHINY " : (listing.rare ? "★ HIẾM " : ""));
            class_124 titleColor = listing.legendary ? LIGHT_PURPLE : (listing.shiny ? YELLOW : (listing.rare ? AQUA : WHITE));
            class_5250 itemName = isConfirming
                ? uiText("⚠ CLICK LẦN NỮA ĐỂ MUA " + listing.displayName + "!", GREEN, BOLD)
                : uiText(tierTag + listing.displayName + " Lv." + listing.level, titleColor, BOLD);

            int ivTotal = listing.ivHp + listing.ivAtk + listing.ivDef + listing.ivSpa + listing.ivSpd + listing.ivSpe;
            int ivPct = (int) Math.round(ivTotal * 100.0 / 186.0);

            List<class_2561> lore = new ArrayList<>();
            lore.add(uiText("Giá bán: " + fmtNum(listing.price) + " CobbleDollars", canAfford ? GOLD : RED, BOLD));
            lore.add(uiText(" ", GRAY));
            lore.add(uiText("Tính cách (Nature): " + listing.natureName, WHITE));
            lore.add(uiText("Đặc tính (Ability): " + listing.abilityName, WHITE));
            lore.add(uiText("Shiny: " + (listing.shiny ? "CÓ ✨" : "Không"), listing.shiny ? YELLOW : GRAY));
            lore.add(uiText("Chỉ số IV (" + ivPct + "%):", AQUA));
            lore.add(uiText(" HP:" + fmtIv(listing.ivHp) + " | Atk:" + fmtIv(listing.ivAtk) + " | Def:" + fmtIv(listing.ivDef), GRAY));
            lore.add(uiText(" SpA:" + fmtIv(listing.ivSpa) + " | SpD:" + fmtIv(listing.ivSpd) + " | Spe:" + fmtIv(listing.ivSpe), GRAY));
            lore.add(uiText(" ", GRAY));
            if (isConfirming) {
                lore.add(uiText("▶ BẤM LẦN NỮA NGAY ĐỂ XÁC NHẬN MUA!", GREEN, BOLD));
            } else if (canAfford) {
                lore.add(uiText("▶ Click để chọn mua (xác nhận 2 bước)", GREEN));
            } else {
                lore.add(uiText("✖ Chưa đủ CobbleDollars!", RED));
            }

            Species sp = resolveSpecies(listing.speciesId);
            class_1799 stack;
            if (sp != null) {
                stack = listing.shiny ? PokemonItem.from(sp, "shiny") : PokemonItem.from(sp);
                decorate(stack, itemName, lore, isConfirming || listing.shiny || listing.legendary);
            } else {
                stack = makeIcon(ITEM_ULTRA_BALL, 1, itemName, lore, isConfirming);
            }

            menu.setSlot(guiSlot, stack, (p, s, b, a) -> {
                handleMarketClick(p, slotIdx, false);
                openMarketMenu(p);
            });
        }

        addNavigationBar(menu, 2);
        menu.open(player);
    }

    private String fmtIv(int iv) {
        return iv == 31 ? "31★" : String.valueOf(iv);
    }

    /**
     * Atomic, verified Market purchase:
     * - Synchronized lock prevents 2 players double-buying the exact same slot.
     * - Strictly verifies balance BEFORE & AFTER deduction (impossible to get free Pokémon without paying!).
     * - Automatically refunds 100% if Party+PC are completely full or delivery fails (impossible to lose money without getting Pokémon!).
     */
    public boolean handleMarketClick(class_3222 player, int slotIdx, boolean simulateDeliveryFailure) {
        synchronized (marketLock) {
            ensureMarketUpToDate(false);
            if (slotIdx < 0 || slotIdx >= state.market.listings.size()) return false;
            ActivitiesState.MarketListing listing = state.market.listings.get(slotIdx);

            if (listing.sold) {
                player.method_43496(txt("✖ [CHỢ TRỜI] ", RED, BOLD)
                    .method_10852(txt("Rất tiếc! " + listing.displayName + " vừa bị " + listing.boughtByName + " hốt mất rồi!", YELLOW)));
                player.method_17356(class_3417.field_15008, class_3419.field_15248, 0.9f, 0.9f);
                return false;
            }

            BigInteger bal = getBalance(player);
            BigInteger priceBig = BigInteger.valueOf(listing.price);
            if (bal.compareTo(priceBig) < 0) {
                BigInteger need = priceBig.subtract(bal);
                player.method_43496(txt("✖ [CHỢ TRỜI] ", RED, BOLD)
                    .method_10852(txt("Bạn chưa đủ tiền! Cần thêm ", WHITE))
                    .method_10852(txt(fmtNum(need) + " CobbleDollars", YELLOW, BOLD))
                    .method_10852(txt(" để mua " + listing.displayName + ".", WHITE)));
                player.method_17356(class_3417.field_15008, class_3419.field_15248, 0.9f, 0.9f);
                return false;
            }

            UUID pid = player.method_5667();
            long now = System.currentTimeMillis();
            PendingPurchase prev = pendingMarketConfirm.get(pid);
            if (prev == null || prev.rotationId() != state.market.rotationId || prev.slotIndex() != slotIdx || now >= prev.expiresAtMs()) {
                pendingMarketConfirm.put(pid, new PendingPurchase(state.market.rotationId, slotIdx, now + 5_000L));
                player.method_43496(txt("⚠ [XÁC NHẬN] ", YELLOW, BOLD)
                    .method_10852(txt("Bấm vào ", WHITE))
                    .method_10852(txt(listing.displayName, AQUA, BOLD))
                    .method_10852(txt(" LẦN NỮA trong 5 giây để thanh toán ", WHITE))
                    .method_10852(txt(fmtNum(listing.price) + " CobbleDollars!", GOLD, BOLD)));
                return false;
            }

            pendingMarketConfirm.remove(pid);

            // Step 1: Pre-build Pokémon BEFORE touching money
            Pokemon mon = buildPokemonFromListing(listing);
            if (mon == null) {
                player.method_43496(txt("✖ [CHỢ TRỜI] Lỗi khởi tạo Pokémon — giao dịch đã hủy, KHÔNG trừ tiền!", RED));
                return false;
            }

            // Step 2: Verified money deduction (strict before/after check!)
            if (!tryDeductBalanceVerified(player, listing.price)) {
                player.method_43496(txt("✖ [CHỢ TRỜI] Không thể xác minh trừ tiền CobbleDollars — giao dịch đã hủy an toàn!", RED));
                return false;
            }

            // Step 3: Deliver Pokémon to Party or PC — on ANY failure, IMMEDIATELY REFUND 100%!
            boolean delivered = false;
            boolean inParty = false;
            try {
                if (!simulateDeliveryFailure) {
                    PlayerPartyStore party = PlayerExtensionsKt.party(player);
                    if (party.add(mon)) {
                        delivered = true;
                        inParty = true;
                    } else {
                        PCStore pc = PlayerExtensionsKt.pc(player);
                        if (pc.add(mon)) {
                            delivered = true;
                        }
                    }
                }
            } catch (Throwable t) {
                LOGGER.error("[CobbleverseActivities] Error delivering market Pokemon to {}: {}", player.method_5477().getString(), t.getMessage());
                delivered = false;
            }

            if (!delivered) {
                boolean refunded = addBalance(player, listing.price);
                LOGGER.warn("[CobbleverseActivities] Market delivery failed for {} ({}). Refunded={} ({} CD)",
                    player.method_5477().getString(), listing.displayName, refunded, listing.price);
                player.method_43496(txt("✖ [CHỢ TRỜI — ĐÃ HOÀN TIỀN 100%] ", RED, BOLD)
                    .method_10852(txt("Cả Party lẫn PC đều đã đầy (hoặc lỗi gửi Pokémon)! Đã hoàn nguyên ", YELLOW))
                    .method_10852(txt(fmtNum(listing.price) + " CobbleDollars", GOLD, BOLD))
                    .method_10852(txt(" về ví của bạn!", YELLOW)));
                player.method_17356(class_3417.field_15008, class_3419.field_15248, 1.0f, 0.8f);
                return false;
            }

            // Step 4: Mark sold & persist
            listing.sold = true;
            listing.boughtByName = player.method_5477().getString();
            state.save(statePath);
            advanceQuests(player, ActivitiesState.QuestAction.BUY_MARKET, 1);

            player.method_43496(txt("✔ [CHỢ TRỜI] ", GREEN, BOLD)
                .method_10852(txt("Chúc mừng! Bạn đã mua thành công ", WHITE))
                .method_10852(txt((listing.shiny ? "✨ " : "") + listing.displayName + " Lv." + listing.level, AQUA, BOLD))
                .method_10852(txt(" với giá " + fmtNum(listing.price) + " CobbleDollars (" + (inParty ? "đã vào Party" : "đã gửi vào PC") + ")!", YELLOW)));
            player.method_17356(class_3417.field_15195, class_3419.field_15248, 1.0f, 1.1f);

            if (listing.legendary || listing.shiny) {
                broadcast(txt("💰 [CHỐT ĐƠN KHỦNG!] ", GOLD, BOLD)
                    .method_10852(txt(listing.boughtByName, AQUA, BOLD))
                    .method_10852(txt(" vừa chi ", YELLOW))
                    .method_10852(txt(fmtNum(listing.price) + " CobbleDollars", GOLD, BOLD))
                    .method_10852(txt(" múc trọn ", YELLOW))
                    .method_10852(txt((listing.legendary ? "👑 " : "✨ ") + listing.displayName + " Lv." + listing.level, LIGHT_PURPLE, BOLD))
                    .method_10852(txt(" trên Chợ Trời!", YELLOW)));
            }
            return true;
        }
    }

    private Pokemon buildPokemonFromListing(ActivitiesState.MarketListing listing) {
        try {
            Species sp = resolveSpecies(listing.speciesId);
            if (sp == null) return null;
            Pokemon mon = sp.create(listing.level);
            mon.setShiny(listing.shiny);
            try {
                Nature nat = Natures.getNature(listing.natureId);
                if (nat != null) mon.setNature(nat);
            } catch (Throwable ignored) {}
            try {
                String rawAb = (listing.abilityId != null && !listing.abilityId.isEmpty())
                    ? listing.abilityId
                    : listing.abilityName.toLowerCase(Locale.ROOT).replace(" ", "");
                AbilityTemplate tpl = Abilities.get(rawAb);
                if (tpl != null) mon.updateAbility(tpl.create(false, Priority.LOWEST));
            } catch (Throwable ignored) {}
            mon.setIV(Stats.HP, listing.ivHp);
            mon.setIV(Stats.ATTACK, listing.ivAtk);
            mon.setIV(Stats.DEFENCE, listing.ivDef);
            mon.setIV(Stats.SPECIAL_ATTACK, listing.ivSpa);
            mon.setIV(Stats.SPECIAL_DEFENCE, listing.ivSpd);
            mon.setIV(Stats.SPEED, listing.ivSpe);
            mon.setNickname(null);
            return mon;
        } catch (Throwable t) {
            LOGGER.error("[CobbleverseActivities] buildPokemonFromListing failed: {}", t.getMessage());
            return null;
        }
    }

    // ==================== 4. SUPPLY AIRDROP (HOM THINH — HOLOGRAM + 40-BLOCK SKY BEAM!) ====================

    private void scheduleNextAirdrop(long nowMs) {
        int mins = randomInt(config.airdropMinIntervalMinutes, config.airdropMaxIntervalMinutes);
        state.nextAirdropAtMs = nowMs + mins * 60_000L;
    }

    private void tickAirdrop(MinecraftServer srv, long now) {
        if (state.activeAirdrop != null) {
            ActivitiesState.ActiveAirdrop d = state.activeAirdrop;
            long remainMs = d.expiresAtMs - now;
            if (remainMs <= 0L) {
                removeAirdropBlocksAndClear(true);
                scheduleNextAirdrop(now);
                state.save(statePath);
                return;
            }
            if (!d.reminded5m && remainMs <= 5 * 60_000L) {
                d.reminded5m = true;
                broadcast(txt("⏰ [HÒM THÍNH] ", GOLD, BOLD)
                    .method_10852(txt("Chỉ còn 5 phút trước khi Hòm Thính tại ", YELLOW))
                    .method_10852(txt("(" + d.x + ", " + d.y + ", " + d.z + ")", AQUA, BOLD))
                    .method_10852(txt(" tự thu hồi!", YELLOW)));
            }
            updateAirdropBossBar();

            // Forced crimson-red vertical laser dust pillar every 2s for players within 256 blocks (reinforces the real Red Beacon beam!)
            if (tickCounter % 40 == 0) {
                class_3218 overworld = srv.method_30002();
                for (class_3222 p : srv.method_3760().method_14571()) {
                    if (p.method_37908() == overworld && p.method_5649(d.x + 0.5, d.y + 0.5, d.z + 0.5) <= 256.0 * 256.0) {
                        for (int dy = 1; dy <= 65; dy += 2) {
                            overworld.method_14166(p, RED_AIRDROP_DUST, true, d.x + 0.5, d.y + 0.5 + dy, d.z + 0.5, 3, 0.14, 0.45, 0.14, 0.0);
                        }
                        overworld.method_14166(p, class_2398.field_11248, true, d.x + 0.5, d.y + 2.0, d.z + 0.5, 5, 0.25, 1.5, 0.25, 0.06);
                    }
                }
            }
            return;
        }

        if (now >= state.nextAirdropAtMs) {
            List<class_3222> online = srv.method_3760().method_14571();
            if (online.size() >= config.airdropMinPlayersOnline) {
                spawnAirdrop(null, null);
            } else {
                state.nextAirdropAtMs = now + 60_000L;
            }
        }
    }

    public ActivitiesState.ActiveAirdrop spawnAirdrop(class_3222 anchorPlayer, SafeAirdropSpotFinder.Spot overrideSpot) {
        if (server == null) return null;
        if (state.activeAirdrop != null) {
            removeAirdropBlocksAndClear(false);
        }

        class_3218 overworld = server.method_30002();
        SafeAirdropSpotFinder.Spot spot = overrideSpot;
        if (spot == null) {
            int cx = 0;
            int cz = 0;
            class_3222 chosen = anchorPlayer;
            if (chosen == null) {
                List<class_3222> overworldPlayers = new ArrayList<>();
                for (class_3222 p : server.method_3760().method_14571()) {
                    if (p.method_37908() == overworld) overworldPlayers.add(p);
                }
                if (!overworldPlayers.isEmpty()) {
                    chosen = overworldPlayers.get(rng.nextInt(overworldPlayers.size()));
                }
            }
            if (chosen != null) {
                cx = (int) Math.floor(chosen.method_23317());
                cz = (int) Math.floor(chosen.method_23321());
            }
            spot = SafeAirdropSpotFinder.findAround(overworld, cx, cz, config.airdropMinRadiusBlocks, config.airdropMaxRadiusBlocks, rng);
        }

        ActivitiesState.ActiveAirdrop drop = new ActivitiesState.ActiveAirdrop();
        drop.dropId = UUID.randomUUID().toString();
        drop.x = spot.x();
        drop.y = spot.y();
        drop.z = spot.z();
        drop.biomeName = spot.biomeName();
        drop.spawnedAtMs = System.currentTimeMillis();
        drop.expiresAtMs = drop.spawnedAtMs + config.airdropDurationMinutes * 60_000L;

        int chunkX = drop.x >> 4;
        int chunkZ = drop.z >> 4;
        boolean forcedByUs = false;
        try {
            forcedByUs = overworld.method_17988(chunkX, chunkZ, true);
            class_2338 chestPos = new class_2338(drop.x, drop.y, drop.z);
            class_2338 glassPos = chestPos.method_10074();       // y - 1: red_stained_glass (tints Beacon beam RED!)
            class_2338 beaconPos = glassPos.method_10074();     // y - 2: beacon (shoots beam through glass & ender chest to Y=320!)

            drop.originalChestBlockId = getBlockId(overworld.method_8320(chestPos).method_26204());
            drop.originalBaseBlockId = getBlockId(overworld.method_8320(glassPos).method_26204());
            drop.savedBlocks.clear();

            // Save ALL 12 original blocks BEFORE placing our indestructible Red Beacon Airdrop structure!
            drop.savedBlocks.add(new ActivitiesState.SavedBlock(chestPos.method_10263(), chestPos.method_10264(), chestPos.method_10260(),
                getBlockId(overworld.method_8320(chestPos).method_26204())));
            drop.savedBlocks.add(new ActivitiesState.SavedBlock(glassPos.method_10263(), glassPos.method_10264(), glassPos.method_10260(),
                getBlockId(overworld.method_8320(glassPos).method_26204())));
            drop.savedBlocks.add(new ActivitiesState.SavedBlock(beaconPos.method_10263(), beaconPos.method_10264(), beaconPos.method_10260(),
                getBlockId(overworld.method_8320(beaconPos).method_26204())));
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    class_2338 bp = new class_2338(drop.x + dx, drop.y - 3, drop.z + dz);
                    drop.savedBlocks.add(new ActivitiesState.SavedBlock(bp.method_10263(), bp.method_10264(), bp.method_10260(),
                        getBlockId(overworld.method_8320(bp).method_26204())));
                }
            }

            class_2248 goldBlock = resolveBlock("minecraft:gold_block", "minecraft:iron_block");
            class_2248 beaconBlock = resolveBlock("minecraft:beacon", "minecraft:gold_block");
            class_2248 redGlass = resolveBlock("minecraft:red_stained_glass", "minecraft:gold_block");
            class_2248 enderChest = resolveBlock("minecraft:ender_chest", "minecraft:chest");

            // Place 3x3 gold pyramid base (y-3) -> beacon (y-2) -> red_stained_glass (y-1) -> ender_chest (y)
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    overworld.method_8652(new class_2338(drop.x + dx, drop.y - 3, drop.z + dz), goldBlock.method_9564(), 3);
                }
            }
            overworld.method_8652(beaconPos, beaconBlock.method_9564(), 3);
            overworld.method_8652(glassPos, redGlass.method_9564(), 3);
            overworld.method_8652(chestPos, enderChest.method_9564(), 3);

            // Spawn invisible 0-hitbox Marker ArmorStand floating label above the chest (BUG-04 rule: set state BEFORE addFreshEntity!)
            class_1531 holo = new class_1531(overworld, drop.x + 0.5, drop.y + 1.25, drop.z + 0.5);
            holo.method_5648(true); // invisible
            holo.method_5684(true); // invulnerable
            holo.method_5875(true); // noGravity
            holo.method_5803(true); // silent
            holo.method_6907(true); // noBasePlate
            if (ARMOR_STAND_SET_MARKER != null) {
                try { ARMOR_STAND_SET_MARKER.invoke(holo, true); } catch (Throwable ignored) {}
            }
            holo.method_5665(txt("📦 HÒM THÍNH — BẤM CHUỘT PHẢI NHẬN QUÀ!", GOLD, BOLD));
            holo.method_5880(true); // customNameVisible
            holo.method_5780(AIRDROP_HOLOGRAM_TAG);

            drop.hologramUuid = holo.method_5667().toString();
            state.activeAirdrop = drop; // assign BEFORE spawn so ENTITY_LOAD never flags it stale!
            overworld.method_8649(holo);

            overworld.method_14199(class_2398.field_11248, drop.x + 0.5, drop.y + 1.5, drop.z + 0.5, 30, 0.5, 3.0, 0.5, 0.15);
        } finally {
            if (forcedByUs) {
                overworld.method_17988(chunkX, chunkZ, false);
            }
        }

        scheduleNextAirdrop(drop.expiresAtMs);
        ensureAirdropBossBar();
        updateAirdropBossBar();
        state.save(statePath);

        broadcast(txt("════════════════════════════════════", GOLD));
        broadcast(txt("📦 HÒM THÍNH ĐÃ RƠI XUỐNG OVERWORLD! 📦", GOLD, BOLD));
        broadcast(txt("▶ Tọa độ: ", GRAY)
            .method_10852(txt("(" + drop.x + ", " + drop.y + ", " + drop.z + ")", AQUA, BOLD))
            .method_10852(txt(" [" + drop.biomeName + "]", GREEN)));
        broadcast(txt("▶ Ngoại hình: ", GRAY)
            .method_10852(txt("Rương Ender + CỘT TIA ĐỎ BEACON bắn thẳng lên trời + Biển chữ nổi!", RED, BOLD)));
        broadcast(txt("▶ Thời gian: ", GRAY)
            .method_10852(txt(config.airdropDurationMinutes + " phút", YELLOW, BOLD))
            .method_10852(txt(" — Bấm chuột phải nhận quà riêng (Người ĐẦU TIÊN ăn thêm Gói Tốc Độ)!", WHITE)));
        broadcast(txt("════════════════════════════════════", GOLD));

        for (class_3222 p : server.method_3760().method_14571()) {
            p.method_17356(class_3417.field_14702, class_3419.field_15248, 0.9f, 1.0f);
        }

        LOGGER.info("[CobbleverseActivities] Spawned Airdrop at ({}, {}, {}) [{}] holo={} duration={}m",
            drop.x, drop.y, drop.z, drop.biomeName, drop.hologramUuid, config.airdropDurationMinutes);
        return drop;
    }

    public boolean isAirdropBlock(class_3218 world, class_2338 pos) {
        if (state.activeAirdrop == null || server == null) return false;
        if (world != server.method_30002()) return false;
        ActivitiesState.ActiveAirdrop d = state.activeAirdrop;
        int px = pos.method_10263();
        int py = pos.method_10264();
        int pz = pos.method_10260();
        if (px == d.x && pz == d.z && (py == d.y || py == d.y - 1 || py == d.y - 2)) {
            return true;
        }
        return py == d.y - 3 && Math.abs(px - d.x) <= 1 && Math.abs(pz - d.z) <= 1;
    }

    private boolean isAirdropLootTarget(class_3218 world, class_2338 pos) {
        if (state.activeAirdrop == null || server == null) return false;
        if (world != server.method_30002()) return false;
        ActivitiesState.ActiveAirdrop d = state.activeAirdrop;
        return pos.method_10263() == d.x && pos.method_10260() == d.z
            && (pos.method_10264() == d.y || pos.method_10264() == d.y - 1);
    }

    public class_1269 onUseBlock(class_3222 player, class_3218 world, class_1268 hand, class_2338 pos) {
        if (hand != class_1268.field_5808) return class_1269.field_5811;

        // Track Gacha spins (D50/W73) and Healing Machine visits (D40/W57) passively without interfering
        if (!isAirdropBlock(world, pos)) {
            try {
                String bid = getBlockId(world.method_8320(pos).method_26204()).toLowerCase(Locale.ROOT);
                if (bid.startsWith("cobbledgacha:gacha_machine")) {
                    class_1799 main = player.method_6047();
                    class_1799 off = player.method_6079();
                    String mainId = main.method_7960() ? "" : class_7923.field_41178.method_10221(main.method_7909()).toString().toLowerCase(Locale.ROOT);
                    String offId = off.method_7960() ? "" : class_7923.field_41178.method_10221(off.method_7909()).toString().toLowerCase(Locale.ROOT);
                    if ((mainId.startsWith("cobbledgacha:") && mainId.contains("coin"))
                        || (offId.startsWith("cobbledgacha:") && offId.contains("coin"))) {
                        long now = System.currentTimeMillis();
                        UUID uid = player.method_5667();
                        Long last = lastGachaCreditMs.get(uid);
                        if (last == null || (now - last) >= 450L) {
                            lastGachaCreditMs.put(uid, now);
                            advanceQuests(player, ActivitiesState.QuestAction.SPIN_GACHA, 1);
                        }
                    }
                } else if (bid.equals("cobblemon:healing_machine")) {
                    creditHealMachineWithCooldown(player);
                }
            } catch (Throwable ignored) {}
            return class_1269.field_5811;
        }
        if (!isAirdropLootTarget(world, pos)) {
            // Block opening buried Beacon GUI cleanly
            return class_1269.field_5812;
        }

        ActivitiesState.ActiveAirdrop d = state.activeAirdrop;
        String pid = player.method_5667().toString();
        String pName = player.method_5477().getString();
        if (d.claimedPlayers.contains(pid)) {
            player.method_43496(txt("✔ [HÒM THÍNH] ", YELLOW, BOLD)
                .method_10852(txt("Bạn đã nhặt quà từ đợt Hòm Thính này rồi! Chờ đợt tiếp theo nhé.", GRAY)));
            player.method_17356(class_3417.field_15008, class_3419.field_15248, 0.8f, 1.0f);
            return class_1269.field_5812;
        }

        d.claimedPlayers.add(pid);
        boolean isFirst = (d.firstLooterName == null);
        if (isFirst) {
            d.firstLooterName = pName;
        }

        long dollars = randomLong(config.airdropBaseMinDollars, config.airdropBaseMaxDollars);
        dollars = (dollars / 1000L) * 1000L;
        int koban = randomInt(config.airdropBaseMinKobanCoins, config.airdropBaseMaxKobanCoins);
        String ballId = switch (rng.nextInt(4)) {
            case 0 -> ITEM_ULTRA_BALL;
            case 1 -> ITEM_BEAST_BALL;
            case 2 -> ITEM_QUICK_BALL;
            default -> ITEM_DREAM_BALL;
        };
        String mintId = GOOD_MINTS[rng.nextInt(GOOD_MINTS.length)];

        long totalDollars = dollars;
        Map<String, Integer> items = new LinkedHashMap<>();
        items.put(ITEM_KOBAN, koban);
        items.put(ballId, 6);
        items.put(ITEM_EXP_XL, 4);
        items.put(ITEM_RARE_CANDY, 3);
        items.put(ITEM_BOTTLE_CAP, 1);
        items.put(mintId, 1);

        List<String> bonusTags = new ArrayList<>();
        if (rng.nextDouble() < config.airdropMasterBallChance) {
            items.merge(ITEM_MASTER_BALL, 1, Integer::sum);
            bonusTags.add("1 Master Ball");
        }
        if (rng.nextDouble() < config.airdropLocatorChipChance) {
            items.merge(ITEM_LOCATOR_CHIP, 1, Integer::sum);
            bonusTags.add("1 Locator Chip");
        }
        if (rng.nextDouble() < config.airdropNotchAppleChance) {
            items.merge(ITEM_NOTCH_APPLE, 1, Integer::sum);
            bonusTags.add("1 Táo Vàng Phù Phép");
        }

        if (isFirst) {
            totalDollars += config.airdropFirstLooterBonusDollars;
            items.merge(ITEM_KOBAN, config.airdropFirstLooterBonusKobanCoins, Integer::sum);
            bonusTags.add("+" + fmtNum(config.airdropFirstLooterBonusDollars) + " CD & +" + config.airdropFirstLooterBonusKobanCoins + " Koban Tốc Độ");
            if (rng.nextDouble() < config.airdropFirstLooterMasterBallChance) {
                items.merge(ITEM_MASTER_BALL, 1, Integer::sum);
                bonusTags.add("1 Master Ball Tốc Độ");
            }
            if (rng.nextDouble() < config.airdropFirstLooterGoldBottleCapChance) {
                items.merge(ITEM_GOLD_BOTTLE_CAP, 1, Integer::sum);
                bonusTags.add("1 Gold Bottle Cap");
            }

            broadcast(txt("⚡ [CHẠM THÍNH ĐẦU TIÊN!] ", GOLD, BOLD)
                .method_10852(txt(pName, AQUA, BOLD))
                .method_10852(txt(" đã tới Hòm Thính đầu tiên và hốt Gói Thưởng Tốc Độ! ", YELLOW))
                .method_10852(txt("Mọi người khác vẫn còn thời gian tới mở nhận quà riêng!", WHITE)));
        }

        addBalance(player, totalDollars);
        giveItemsSafeToInventoryOrMailbox(player, items);

        player.method_43496(txt("🎁 [MỞ HÒM THÍNH THÀNH CÔNG!] ", GREEN, BOLD)
            .method_10852(txt("Nhận: +" + fmtNum(totalDollars) + " CobbleDollars + " + items.getOrDefault(ITEM_KOBAN, 0) + " Koban Coin + 6 Ball + 4 Exp XL + 3 Rare Candy + 1 Bottle Cap + 1 Mint", YELLOW))
            .method_10852(bonusTags.isEmpty() ? txt("", WHITE) : txt(" | BONUS: " + String.join(", ", bonusTags), LIGHT_PURPLE, BOLD)));

        world.method_14199(class_2398.field_11220, d.x + 0.5, d.y + 1.2, d.z + 0.5, 20, 0.5, 0.5, 0.5, 0.2);
        player.method_17356(class_3417.field_14982, class_3419.field_15248, 0.9f, 1.0f);
        player.method_17356(class_3417.field_15195, class_3419.field_15248, 0.8f, 1.15f);

        state.save(statePath);
        advanceQuests(player, ActivitiesState.QuestAction.LOOT_AIRDROP, 1);
        updateAirdropBossBar();

        // If ALL currently online players have looted this Airdrop, auto-reclaim & unload chunks after 10s!
        List<class_3222> online = server.method_3760().method_14571();
        if (!online.isEmpty() && autoReclaimAirdropAtTick < 0L) {
            boolean allClaimed = true;
            for (class_3222 op : online) {
                if (!d.claimedPlayers.contains(op.method_5667().toString())) {
                    allClaimed = false;
                    break;
                }
            }
            if (allClaimed) {
                autoReclaimAirdropAtTick = tickCounter + 200L; // 10 seconds grace
                broadcast(txt("✔ [HÒM THÍNH] ", GREEN, BOLD)
                    .method_10852(txt("Toàn bộ người chơi online đã nhận xong quà! Tự thu hồi hòm & xả chunk sau 10 giây!", YELLOW)));
            }
        }
        return class_1269.field_5812;
    }

    public boolean removeAirdropBlocksAndClear(boolean announceExpired) {
        if (state.activeAirdrop == null || server == null) return false;
        ActivitiesState.ActiveAirdrop d = state.activeAirdrop;
        class_3218 overworld = server.method_30002();

        int chunkX = d.x >> 4;
        int chunkZ = d.z >> 4;
        boolean forcedByUs = false;
        try {
            forcedByUs = overworld.method_17988(chunkX, chunkZ, true);
            if (d.savedBlocks != null && !d.savedBlocks.isEmpty()) {
                for (ActivitiesState.SavedBlock sb : d.savedBlocks) {
                    class_2338 bp = new class_2338(sb.x, sb.y, sb.z);
                    class_2248 orig = resolveBlock(sb.blockId, (sb.y == d.y) ? "minecraft:air" : "minecraft:dirt");
                    overworld.method_8652(bp, orig.method_9564(), 3);
                }
            } else {
                class_2338 chestPos = new class_2338(d.x, d.y, d.z);
                class_2338 basePos = chestPos.method_10074();
                class_2248 origChest = resolveBlock(d.originalChestBlockId, "minecraft:air");
                class_2248 origBase = resolveBlock(d.originalBaseBlockId, "minecraft:grass_block");
                overworld.method_8652(chestPos, origChest.method_9564(), 3);
                overworld.method_8652(basePos, origBase.method_9564(), 3);
            }

            // Clean up hologram ArmorStand
            if (d.hologramUuid != null) {
                try {
                    class_1297 holo = overworld.method_14190(UUID.fromString(d.hologramUuid));
                    if (holo != null && !holo.method_31481()) holo.method_31472();
                } catch (Throwable ignored) {}
            }
            for (class_1297 e : overworld.method_27909()) {
                if (e != null && e.method_5752().contains(AIRDROP_HOLOGRAM_TAG) && !e.method_31481()) {
                    e.method_31472();
                }
            }
        } catch (Throwable t) {
            LOGGER.warn("[CobbleverseActivities] Error restoring Airdrop blocks: {}", t.getMessage());
        } finally {
            if (forcedByUs) {
                overworld.method_17988(chunkX, chunkZ, false);
            }
        }

        int totalLooted = d.claimedPlayers.size();
        state.activeAirdrop = null;
        autoReclaimAirdropAtTick = -1L;
        if (airdropBossBar != null) {
            airdropBossBar.method_14094();
        }
        state.save(statePath);

        // Immediately unload unused chunks from the Airdrop region + follow-up passes at +5s & +30s once players leave!
        ChunkRamCleaner.unloadWorldUnusedChunks(overworld, true);
        scheduledChunkCleanupTicks.add(tickCounter + 100L);
        scheduledChunkCleanupTicks.add(tickCounter + 600L);

        if (announceExpired) {
            broadcast(txt("📦 [HÒM THÍNH] ", GRAY, BOLD)
                .method_10852(txt("Hòm Thính đã được thu hồi & xả chunk (tổng " + totalLooted + " người đã nhặt quà).", GRAY)));
        }
        return true;
    }

    private void ensureAirdropBossBar() {
        if (airdropBossBar == null) {
            airdropBossBar = new class_3213(
                txt("HÒM THÍNH", GOLD, BOLD),
                class_1259.class_1260.field_5783,
                class_1259.class_1261.field_5790
            );
        }
    }

    private void updateAirdropBossBar() {
        if (server == null || state.activeAirdrop == null) return;
        ensureAirdropBossBar();
        ActivitiesState.ActiveAirdrop d = state.activeAirdrop;
        long totalMs = Math.max(1L, config.airdropDurationMinutes * 60_000L);
        long remainMs = Math.max(0L, d.expiresAtMs - System.currentTimeMillis());
        float progress = Math.max(0.0f, Math.min(1.0f, (float) remainMs / (float) totalMs));

        airdropBossBar.method_5408(progress);
        String firstTag = (d.firstLooterName == null) ? " | ⚡ Chưa ai chạm!" : (" | Đã nhặt: " + d.claimedPlayers.size());
        airdropBossBar.method_5413(txt("📦 HÒM THÍNH ", GOLD, BOLD)
            .method_10852(txt("(" + d.x + ", " + d.y + ", " + d.z + ")", AQUA, BOLD))
            .method_10852(txt(" [" + d.biomeName + "]" + firstTag + " | " + fmtTime(remainMs / 1000L), WHITE)));

        Set<class_3222> online = new HashSet<>(server.method_3760().method_14571());
        for (class_3222 p : new ArrayList<>(airdropBossBar.method_14092())) {
            if (!online.contains(p)) airdropBossBar.method_14089(p);
        }
        for (class_3222 p : online) {
            if (!airdropBossBar.method_14092().contains(p)) airdropBossBar.method_14088(p);
        }
    }

    // ==================== AUTOMATED IN-SERVER EDGE-CASE SELF-TEST (/activities selftest) ====================

    public String runLiveEdgeCaseSelfTest() {
        if (server == null) return "ERR_NO_SERVER";
        class_3218 overworld = server.method_30002();
        UUID botUuid = UUID.nameUUIDFromBytes("CVA_SelfTest_Bot_v110".getBytes());
        FakePlayer bot = FakePlayer.get(overworld, new GameProfile(botUuid, "CVATestBot"));
        String botId = bot.method_5667().toString();

        // Snapshot/clean bot state before testing
        state.playerQuests.remove(botId);
        state.playerMailboxes.remove(botId);
        state.bingo.players.remove(botId);
        bot.method_31548().method_5448(); // clear inventory
        if (bot instanceof fr.harmex.cobbledollars.common.utils.CobbleDollarsPlayer cdp) {
            cdp.cobbleDollars$setCobbleDollars(BigInteger.ZERO);
        }

        boolean t1UnclaimedReset = false;
        boolean t2FullInvSafeMailbox = false;
        boolean t3AirdropFlow = false;
        boolean t4MarketAtomicAndRefund = false;
        boolean t5BingoFirstBlood = false;
        boolean t6NonOpMarketAccess = false;
        boolean t7RamChunkCleanup = false;
        boolean t8QuestPoolAndMilestones = false;
        boolean t9AnvilColorRename = false;
        boolean t10FossilNbtCrashFix = false;
        boolean t11ShopAndBingoMigration = false;

        try {
            // --- TEST 1: Finish 15/15 Daily WITHOUT claiming -> Trigger Reset -> Verify Mailbox saved 15 tasks + Mốc 5 (x1) + Mốc 10 (x2) + Mốc 15 (x4) = 7x! ---
            ensureQuestsUpToDate(false);
            ActivitiesState.PlayerQuestData pq = ensurePlayerQuestData(botId);
            for (int i = 0; i < state.dailyQuests.size(); i++) {
                pq.dailyProgress[i] = state.dailyQuests.get(i).goal;
                pq.dailyClaimed[i] = false;
            }
            Arrays.fill(pq.dailyMilestonesClaimed, false);
            regenerateDailyQuests(false); // simulate 04:00 reset!
            ZoneId rz = getResetZone();
            ZonedDateTime beforeCutoff = ZonedDateTime.of(2026, 12, 29, config.dailyResetHour, 0, 0, 0, rz).minusSeconds(1);
            ZonedDateTime atCutoff = ZonedDateTime.of(2026, 12, 29, config.dailyResetHour, 0, 0, 0, rz);
            long secNext = secondsUntilNextDay();
            boolean okCutoff = "2026-12-28".equals(dayKeyAt(beforeCutoff))
                && "2026-12-29".equals(dayKeyAt(atCutoff))
                && secNext > 0 && secNext <= 86400;
            ActivitiesState.PlayerMailbox m1 = state.playerMailboxes.get(botId);
            // Total milestone multiplier = 1 + 2 + 4 = 7x! Daily Chip/Master per tier = 0 / 1 / 1 (total 2 each)
            int totalMult = config.questMilestoneMultipliers[0] + config.questMilestoneMultipliers[1] + config.questMilestoneMultipliers[2];
            long expectedDailyTotalDollars = config.dailyTaskDollars * 15L + config.dailyAllBonusDollars * totalMult; // 75k + 175k = 250k
            int expectedChips = dailyMilestoneChips(0) + dailyMilestoneChips(1) + dailyMilestoneChips(2); // 0 + 1 + 1 = 2
            int expectedMasters = dailyMilestoneMasters(0) + dailyMilestoneMasters(1) + dailyMilestoneMasters(2); // 0 + 1 + 1 = 2
            int expectedKobans = config.dailyTaskKobanCoins * 15 + config.dailyAllBonusKobanCoins * totalMult; // 75 + 105 = 180
            t1UnclaimedReset = okCutoff
                && (m1 != null)
                && (state.dailyQuests.size() == 15)
                && (state.weeklyQuests.size() == 15)
                && (m1.pendingDollars == expectedDailyTotalDollars)
                && (m1.pendingItems.getOrDefault(ITEM_LOCATOR_CHIP, 0) == expectedChips)
                && (m1.pendingItems.getOrDefault(ITEM_MASTER_BALL, 0) == expectedMasters)
                && (m1.pendingItems.getOrDefault(ITEM_KOBAN, 0) == expectedKobans);

            // Claim that mailbox into empty inventory -> verify wallet & exact items landed!
            claimMailbox(bot);
            boolean m1ClaimedClean = (state.playerMailboxes.get(botId) == null)
                && getBalance(bot).equals(BigInteger.valueOf(expectedDailyTotalDollars))
                && countItemInInv(bot, ITEM_LOCATOR_CHIP) == expectedChips
                && countItemInInv(bot, ITEM_MASTER_BALL) == expectedMasters;
            t1UnclaimedReset = t1UnclaimedReset && m1ClaimedClean;

            // --- TEST 2: 36/36 FULL Inventory -> Claim Weekly Task -> Dollars given, ALL items saved safely to Mailbox, then withdrawn cleanly! ---
            bot.method_31548().method_5448();
            class_1799 dirt64 = new class_1799(resolveItem("minecraft:dirt", "minecraft:stone"), 64);
            for (int s = 0; s < 36; s++) {
                bot.method_31548().method_5447(s, dirt64.method_7972());
            }
            BigInteger balBeforeW = getBalance(bot);
            ActivitiesState.PlayerQuestData pqW = ensurePlayerQuestData(botId);
            pqW.weeklyProgress[0] = state.weeklyQuests.get(0).goal;
            pqW.weeklyClaimed[0] = false;
            boolean claimedW = claimWeeklyTask(bot, 0);
            BigInteger balAfterW = getBalance(bot);
            ActivitiesState.PlayerMailbox m2 = state.playerMailboxes.get(botId);
            boolean overflowProtected = claimedW
                && balAfterW.equals(balBeforeW.add(BigInteger.valueOf(config.weeklyTaskDollars)))
                && m2 != null
                && m2.pendingItems.getOrDefault(ITEM_LOCATOR_CHIP, 0) == 1
                && m2.pendingItems.getOrDefault(ITEM_MASTER_BALL, 0) == 1
                && m2.pendingItems.getOrDefault(ITEM_KOBAN, 0) == config.weeklyTaskKobanCoins
                && m2.pendingItems.getOrDefault(ITEM_BOTTLE_CAP, 0) == config.weeklyTaskBottleCaps
                && m2.pendingItems.getOrDefault(ITEM_EXP_XL, 0) == config.weeklyTaskExpCandyXL;

            // Empty inventory & withdraw mailbox -> verify exact items delivered!
            bot.method_31548().method_5448();
            boolean withdrewM2 = claimMailbox(bot);
            t2FullInvSafeMailbox = overflowProtected && withdrewM2
                && (state.playerMailboxes.get(botId) == null)
                && countItemInInv(bot, ITEM_LOCATOR_CHIP) == 1
                && countItemInInv(bot, ITEM_MASTER_BALL) == 1
                && countItemInInv(bot, ITEM_KOBAN) == config.weeklyTaskKobanCoins;

            // --- TEST 3: Airdrop spawn + Red Beacon pillar (12 saved blocks) + hologram + anti-break + right-click claim + clean restore ---
            bot.method_31548().method_5448();
            ActivitiesState.ActiveAirdrop drop = spawnAirdrop(null, null);
            class_2338 chestPos = new class_2338(drop.x, drop.y, drop.z);
            class_2338 glassPos = chestPos.method_10074();
            class_2338 beaconPos = glassPos.method_10074();
            class_2338 baseCorner = new class_2338(drop.x + 1, drop.y - 3, drop.z - 1);
            boolean redBeaconPlaced = "minecraft:ender_chest".equals(getBlockId(overworld.method_8320(chestPos).method_26204()))
                && "minecraft:red_stained_glass".equals(getBlockId(overworld.method_8320(glassPos).method_26204()))
                && "minecraft:beacon".equals(getBlockId(overworld.method_8320(beaconPos).method_26204()))
                && "minecraft:gold_block".equals(getBlockId(overworld.method_8320(baseCorner).method_26204()))
                && drop.savedBlocks.size() == 12;
            boolean blocksProtected = isAirdropBlock(overworld, chestPos)
                && isAirdropBlock(overworld, glassPos)
                && isAirdropBlock(overworld, beaconPos)
                && isAirdropBlock(overworld, baseCorner);
            BigInteger balBeforeDrop = getBalance(bot);
            class_1269 r1 = onUseBlock(bot, overworld, class_1268.field_5808, chestPos);
            BigInteger balAfterDrop1 = getBalance(bot);
            class_1269 r2 = onUseBlock(bot, overworld, class_1268.field_5808, chestPos); // 2nd click MUST NOT pay again!
            BigInteger balAfterDrop2 = getBalance(bot);
            boolean clearedDrop = removeAirdropBlocksAndClear(false);
            boolean beaconRestored = !"minecraft:beacon".equals(getBlockId(overworld.method_8320(beaconPos).method_26204()));
            t3AirdropFlow = redBeaconPlaced && blocksProtected && beaconRestored
                && drop.hologramUuid != null
                && r1 == class_1269.field_5812
                && balAfterDrop1.compareTo(balBeforeDrop.add(BigInteger.valueOf(config.airdropFirstLooterBonusDollars))) >= 0
                && r2 == class_1269.field_5812
                && balAfterDrop2.equals(balAfterDrop1)
                && clearedDrop
                && state.activeAirdrop == null;

            // --- TEST 4: Market 30-slot atomic payment, exact deduction, exact Pokemon delivery, double-buy block, AND rollback refund on delivery failure! ---
            refreshMarket(false);
            boolean ok30Slots = (state.market.listings.size() == 30);
            ActivitiesState.MarketListing slot0 = state.market.listings.get(0);
            ActivitiesState.MarketListing slot1 = state.market.listings.get(1);

            // 4a. Insufficient balance MUST fail & NOT deduct
            long poorBal = Math.max(0L, slot0.price - 1_000L);
            if (bot instanceof fr.harmex.cobbledollars.common.utils.CobbleDollarsPlayer cdp) {
                cdp.cobbleDollars$setCobbleDollars(BigInteger.valueOf(poorBal));
            }
            boolean buyPoor = handleMarketClick(bot, 0, false);
            boolean ok4a = !buyPoor && !slot0.sold && getBalance(bot).equals(BigInteger.valueOf(poorBal));

            // 4b. Sufficient balance: click 1 = confirm only (0 deducted), click 2 = exact deduct + exact Pokemon + sold!
            long startBal = 10_000_000L;
            if (bot instanceof fr.harmex.cobbledollars.common.utils.CobbleDollarsPlayer cdp) {
                cdp.cobbleDollars$setCobbleDollars(BigInteger.valueOf(startBal));
            }
            int monsBefore = countPlayerMons(bot);
            boolean click1 = handleMarketClick(bot, 0, false);
            boolean okClick1 = !click1 && !slot0.sold && getBalance(bot).equals(BigInteger.valueOf(startBal));
            boolean click2 = handleMarketClick(bot, 0, false);
            int monsAfter = countPlayerMons(bot);
            BigInteger expectedAfterBuy = BigInteger.valueOf(startBal - slot0.price);
            boolean okClick2 = click2 && slot0.sold
                && getBalance(bot).equals(expectedAfterBuy)
                && (monsAfter == monsBefore + 1);

            // 4c. Clicking sold slot again MUST block & NOT deduct
            boolean clickSoldAgain = handleMarketClick(bot, 0, false);
            boolean okSoldBlock = !clickSoldAgain && getBalance(bot).equals(expectedAfterBuy) && countPlayerMons(bot) == monsAfter;

            // 4d. Simulated delivery failure (full Party + full PC): MUST REFUND 100% & keep slot1 UNSOLD!
            BigInteger beforeFail = getBalance(bot);
            handleMarketClick(bot, 1, false); // confirm step 1
            boolean buyFail = handleMarketClick(bot, 1, true); // force delivery failure on step 2
            boolean okRefund = !buyFail && !slot1.sold && getBalance(bot).equals(beforeFail);

            t4MarketAtomicAndRefund = ok30Slots && ok4a && okClick1 && okClick2 && okSoldBlock && okRefund;

            // --- TEST 5: Bingo 5x5 wild-spawnable pool + per-cell (+8 Exp XL + 8k CD) + 1-line (+2 Notch + 2 Master + 43k CD) + Yellow/Green color state + Full 25/25! ---
            regenerateBingoBoard(false);
            Set<String> wildSet = new HashSet<>();
            for (Species wsp : collectWildSpawnableBingoCandidates(true)) {
                wildSet.add(wsp.getResourceIdentifier().toString());
            }
            boolean allSpawnable = !wildSet.isEmpty() && state.bingo.speciesIds.size() == 25;
            for (String bid : state.bingo.speciesIds) {
                if (!wildSet.contains(bid)) { allSpawnable = false; break; }
            }

            bot.method_31548().method_5448();
            BigInteger balBeforeBingo = getBalance(bot);
            for (int c = 0; c < 5; c++) {
                Species sp = resolveSpecies(state.bingo.speciesIds.get(c));
                if (sp != null) {
                    checkBingoCapture(bot, sp.create(10));
                }
            }
            BigInteger balAfterRow1 = getBalance(bot);
            long expectedRow1Dollars = 5L * config.bingoCellDollars + config.bingoLineFirstBloodDollars; // 40k + 43k = 83k!
            List<String> yellowViewerOthers = getOtherCatchersForCell(0, "other-player-uuid-check");
            boolean okYellowGreen = yellowViewerOthers.contains("CVATestBot") && getOtherCatchersForCell(0, botId).isEmpty();
            boolean okRow1 = allSpawnable && okYellowGreen
                && balAfterRow1.equals(balBeforeBingo.add(BigInteger.valueOf(expectedRow1Dollars)))
                && "CVATestBot".equals(state.bingo.lineFirstBloodBy.get(0))
                && countItemInInv(bot, ITEM_EXP_XL) == (5 * config.bingoCellExpCandyXL)
                && countItemInInv(bot, ITEM_NOTCH_APPLE) == config.bingoLineEnchantedGoldenApples
                && countItemInInv(bot, ITEM_MASTER_BALL) == config.bingoLineMasterBalls;

            // Complete remaining 20 cells -> verify Full 25/25 Blackout awards exact items & dollars!
            bot.method_31548().method_5448();
            for (int c = 5; c < 25; c++) {
                Species sp = resolveSpecies(state.bingo.speciesIds.get(c));
                if (sp != null) {
                    checkBingoCapture(bot, sp.create(10));
                }
            }
            int expectedRemainingExpXL = 20 * config.bingoCellExpCandyXL + config.bingoBlackoutExpCandyXL; // 160 + 64 = 224
            int expectedRemainingNotch = 11 * config.bingoLineEnchantedGoldenApples + config.bingoBlackoutEnchantedGoldenApples; // 22 + 12 = 34
            int expectedRemainingMaster = 11 * config.bingoLineMasterBalls; // 22
            boolean okBlackout = "CVATestBot".equals(state.bingo.blackoutFirstBy)
                && countItemInInv(bot, ITEM_EXP_XL) == expectedRemainingExpXL
                && countItemInInv(bot, ITEM_NOTCH_APPLE) == expectedRemainingNotch
                && countItemInInv(bot, ITEM_MASTER_BALL) == expectedRemainingMaster;
            t5BingoFirstBlood = okRow1 && okBlackout;

            // --- TEST 6: NON-OP (permissionLevel = 0) player MUST see & execute /menu, /hub, /chucnang, /chotroi, /market, /ct, /shop, /nv, /bingo, /thinh! ---
            net.minecraft.class_2168 nonOpSrc = bot.method_5671().method_9230(0); // explicit perm level 0!
            var dispatcher = server.method_3734().method_9235();
            boolean allCanUse = true;
            for (String cmd : new String[]{"menu", "hub", "chucnang", "chotroi", "market", "ct", "cho", "shop", "cuahang", "nv", "bingo", "thinh"}) {
                var node = dispatcher.getRoot().getChild(cmd);
                if (node == null || !node.canUse(nonOpSrc)) {
                    LOGGER.error("[CobbleverseActivities] Non-OP CANNOT use /{} (node={})", cmd, node);
                    allCanUse = false;
                }
            }
            // Verify OP-only commands ARE still blocked for perm level 0
            boolean opStillBlocked = !dispatcher.getRoot().getChild("xaram").canUse(nonOpSrc)
                && !dispatcher.getRoot().getChild("activities").canUse(nonOpSrc);
            // Execute /menu, /chotroi AND /shop directly through real Brigadier dispatcher as non-OP!
            int execMenu = dispatcher.execute("menu", nonOpSrc);
            int execCode = dispatcher.execute("chotroi", nonOpSrc);
            int execShop = dispatcher.execute("shop", nonOpSrc);
            t6NonOpMarketAccess = allCanUse && opStillBlocked && (execMenu == 1) && (execCode == 1) && (execShop == 1);

            // --- TEST 7: RAM Report & Chunk Unload Cleaner ---
            List<class_5250> ramLines = ChunkRamCleaner.buildRamReport(server);
            ChunkRamCleaner.CleanupReport cleanRep = ChunkRamCleaner.runFullCleanup(server, true, false);
            t7RamChunkCleanup = !ramLines.isEmpty() && cleanRep.chunksAfter() >= 0 && cleanRep.heapMaxMb() > 0 && cleanRep.heapUsedAfterMb() > 0;

            // --- TEST 8: 50 Daily + 75 Weekly Catalog (ZERO vanilla mob & ZERO Pokedex quests!), 7-Pillar Balanced 15-Task Pick, Live 5/10/15 x1/x2/x4 Milestone Claims & Tabbed /nv GUI ---
            boolean okPoolSizes = (QuestCatalog.DAILY_POOL.size() == 50) && (QuestCatalog.WEEKLY_POOL.size() == 75);
            boolean noBlockedQuests = true;
            for (QuestCatalog.QuestTemplate t : QuestCatalog.DAILY_POOL) {
                if (t.action() == ActivitiesState.QuestAction.KILL_HOSTILE_MOB
                    || t.action() == ActivitiesState.QuestAction.KILL_SPECIFIC_MOB
                    || t.action() == ActivitiesState.QuestAction.KILL_SURVIVAL_BOSS
                    || t.action() == ActivitiesState.QuestAction.SCAN_POKEMON
                    || t.action() == ActivitiesState.QuestAction.REGISTER_POKEDEX
                    || t.action() == ActivitiesState.QuestAction.BINGO_CELL
                    || t.action() == ActivitiesState.QuestAction.BINGO_LINE) noBlockedQuests = false;
            }
            for (QuestCatalog.QuestTemplate t : QuestCatalog.WEEKLY_POOL) {
                if (t.action() == ActivitiesState.QuestAction.KILL_HOSTILE_MOB
                    || t.action() == ActivitiesState.QuestAction.KILL_SPECIFIC_MOB
                    || t.action() == ActivitiesState.QuestAction.KILL_SURVIVAL_BOSS
                    || t.action() == ActivitiesState.QuestAction.SCAN_POKEMON
                    || t.action() == ActivitiesState.QuestAction.REGISTER_POKEDEX
                    || t.action() == ActivitiesState.QuestAction.BINGO_CELL
                    || t.action() == ActivitiesState.QuestAction.BINGO_LINE) noBlockedQuests = false;
            }
            Set<String> dailyPillars = new HashSet<>();
            Set<String> dailyIds = new HashSet<>();
            for (ActivitiesState.QuestDef q : state.dailyQuests) {
                dailyPillars.add(q.pillar);
                dailyIds.add(q.id);
            }
            Set<String> weeklyPillars = new HashSet<>();
            Set<String> weeklyIds = new HashSet<>();
            for (ActivitiesState.QuestDef q : state.weeklyQuests) {
                weeklyPillars.add(q.pillar);
                weeklyIds.add(q.id);
            }
            boolean okBalanced = dailyIds.size() == 15 && weeklyIds.size() == 15
                && dailyPillars.size() == 7 && weeklyPillars.size() == 7;

            // Verify exact doubled rewards when claiming Weekly Mốc 5 (x1), Mốc 10 (x2), Mốc 15 (x4)
            bot.method_31548().method_5448();
            ActivitiesState.PlayerQuestData pqM = ensurePlayerQuestData(botId);
            Arrays.fill(pqM.weeklyMilestonesClaimed, false);
            for (int i = 0; i < 15; i++) pqM.weeklyProgress[i] = state.weeklyQuests.get(i).goal;
            BigInteger b0 = getBalance(bot);
            boolean cm0 = claimWeeklyMilestone(bot, 0); // +100k, +2 master
            BigInteger b1 = getBalance(bot);
            boolean cm1 = claimWeeklyMilestone(bot, 1); // +200k, +4 master
            BigInteger b2 = getBalance(bot);
            boolean cm2 = claimWeeklyMilestone(bot, 2); // +400k, +8 master
            BigInteger b3 = getBalance(bot);
            boolean okDouble = cm0 && cm1 && cm2
                && b1.subtract(b0).longValue() == config.weeklyAllBonusDollars
                && b2.subtract(b1).longValue() == config.weeklyAllBonusDollars * 2L
                && b3.subtract(b2).longValue() == config.weeklyAllBonusDollars * 4L
                && countItemInInv(bot, ITEM_MASTER_BALL) == config.weeklyAllBonusMasterBalls * 7
                && countItemInInv(bot, ITEM_LOCATOR_CHIP) == config.weeklyAllBonusLocatorChips * 7;

            // Verify exact per-tier Daily Milestones: Mốc 5 = 0 Chip & 0 Master, Mốc 10 = 1 Chip & 1 Master, Mốc 15 = 1 Chip & 1 Master!
            bot.method_31548().method_5448();
            Arrays.fill(pqM.dailyMilestonesClaimed, false);
            for (int i = 0; i < 15; i++) pqM.dailyProgress[i] = state.dailyQuests.get(i).goal;
            boolean dm0 = claimDailyMilestone(bot, 0);
            boolean okDm5 = dm0 && countItemInInv(bot, ITEM_LOCATOR_CHIP) == 0 && countItemInInv(bot, ITEM_MASTER_BALL) == 0;
            boolean dm1 = claimDailyMilestone(bot, 1);
            boolean okDm10 = dm1 && countItemInInv(bot, ITEM_LOCATOR_CHIP) == 1 && countItemInInv(bot, ITEM_MASTER_BALL) == 1;
            boolean dm2 = claimDailyMilestone(bot, 2);
            boolean okDm15 = dm2 && countItemInInv(bot, ITEM_LOCATOR_CHIP) == 2 && countItemInInv(bot, ITEM_MASTER_BALL) == 2;
            okDouble = okDouble && okDm5 && okDm10 && okDm15;

            int execNvDaily = dispatcher.execute("nv", nonOpSrc);
            int execNvWeekly = dispatcher.execute("nv tuan", nonOpSrc);
            t8QuestPoolAndMilestones = okPoolSizes && noBlockedQuests && okBalanced && okDouble && (execNvDaily == 1) && (execNvWeekly == 1);

            // --- TEST 9: Colored Vanilla Anvil Mixin (&, &#RRGGBB, gradients) + Non-OP /doiten & /doiten reset ---
            class_5250 pLegacy = ColorTextParser.parse("&6&lKiếm Rồng");
            class_5250 pHex = ColorTextParser.parse("&#FF66CCTrượng Tiên");
            class_5250 pGrad = ColorTextParser.parse("<#FF0000:#00FFFF>&lCầu Vồng</g>");
            boolean okParser = "Kiếm Rồng".equals(pLegacy.getString())
                && "Trượng Tiên".equals(pHex.getString())
                && "Cầu Vồng".equals(pGrad.getString())
                && ColorTextParser.hasFormatCodes("&6&lKiếm")
                && ColorTextParser.hasFormatCodes("&#FF66CCHi")
                && ColorTextParser.hasFormatCodes("<#FF0000:#00FFFF>Hi</g>")
                && !ColorTextParser.hasFormatCodes("Diamond Sword")
                && !ColorTextParser.hasFormatCodes("Tom & Jerry");

            // Real Vanilla AnvilMenu (class_1706) Mixin test!
            net.minecraft.class_1706 anvil = new net.minecraft.class_1706(0, bot.method_31548(), net.minecraft.class_3914.field_17304);
            class_1799 sword = new class_1799(resolveItem("minecraft:diamond_sword", "minecraft:iron_sword"), 1);
            anvil.method_7611(0).method_53512(sword);
            anvil.method_7625("&6&lKiếm Rồng");
            class_1799 anvilOut = anvil.method_7611(2).method_7677();
            class_2561 anvilName = anvilOut.method_57824(net.minecraft.class_9334.field_49631);
            boolean okAnvilColored = !anvilOut.method_7960()
                && anvilName != null
                && "Kiếm Rồng".equals(anvilName.getString())
                && !anvilName.method_10855().isEmpty()
                && anvilName.method_10855().get(0).method_10866().method_10973() != null
                && anvilName.method_10855().get(0).method_10866().method_10973().method_27716() == 0xFFAA00
                && anvilName.method_10855().get(0).method_10866().method_10984()
                && !anvilName.method_10855().get(0).method_10866().method_10966();

            // Also test 16M Hex &#FF66CC AND unclosed gradient shorthand inside Vanilla Anvil (fits 50-char limit!)
            anvil.method_7625("&#FF66CC&lTrượng");
            class_2561 anvilHexName = anvil.method_7611(2).method_7677().method_57824(net.minecraft.class_9334.field_49631);
            boolean okAnvilHex = anvilHexName != null && "Trượng".equals(anvilHexName.getString())
                && !anvilHexName.method_10855().isEmpty()
                && anvilHexName.method_10855().get(0).method_10866().method_10973().method_27716() == 0xFF66CC;
            anvil.method_7625("<#FF0000:#00FFFF>Kiếm");
            class_2561 anvilGradName = anvil.method_7611(2).method_7677().method_57824(net.minecraft.class_9334.field_49631);
            boolean okAnvilGrad = anvilGradName != null && "Kiếm".equals(anvilGradName.getString())
                && anvilGradName.method_10855().size() == 4
                && anvilGradName.method_10855().get(0).method_10866().method_10973().method_27716() == 0xFF0000
                && anvilGradName.method_10855().get(3).method_10866().method_10973().method_27716() == 0x00FFFF;
            okAnvilColored = okAnvilColored && okAnvilHex && okAnvilGrad;

            // Non-OP /doiten & /doiten reset via real Brigadier dispatcher!
            boolean canUseDoiten = dispatcher.getRoot().getChild("doiten") != null
                && dispatcher.getRoot().getChild("doiten").canUse(nonOpSrc)
                && dispatcher.getRoot().getChild("rename") != null
                && dispatcher.getRoot().getChild("rename").canUse(nonOpSrc);
            bot.method_6122(class_1268.field_5808, new class_1799(resolveItem("minecraft:diamond_sword", "minecraft:iron_sword"), 1));
            int execRename = dispatcher.execute("doiten <#FF0000:#00FFFF>&lKiếm VIP</g>", nonOpSrc);
            class_2561 renamed = bot.method_6047().method_57824(net.minecraft.class_9334.field_49631);
            boolean okDoitenApply = (execRename == 1) && renamed != null && "Kiếm VIP".equals(renamed.getString())
                && renamed.method_10855().size() == 8
                && renamed.method_10855().get(0).method_10866().method_10973().method_27716() == 0xFF0000
                && renamed.method_10855().get(7).method_10866().method_10973().method_27716() == 0x00FFFF;
            int execReset = dispatcher.execute("doiten reset", nonOpSrc);
            boolean okDoitenReset = (execReset == 1) && !bot.method_6047().method_57826(net.minecraft.class_9334.field_49631);
            bot.method_6122(class_1268.field_5808, class_1799.field_8037);

            t9AnvilColorRename = okParser && okAnvilColored && canUseDoiten && okDoitenApply && okDoitenReset;

            // --- TEST 10: Cobblemon 1.8.4 FossilMultiblockStructure empty ItemStack NBT crash fix ---
            com.cobblemon.mod.common.block.multiblock.FossilMultiblockStructure fossilStruct =
                new com.cobblemon.mod.common.block.multiblock.FossilMultiblockStructure(
                    new class_2338(0, 64, 0), new class_2338(1, 64, 0), new class_2338(2, 64, 0), -1, 0.0f
                );
            boolean emptyInsertBlocked = !fossilStruct.insertFossil(class_1799.field_8037, overworld)
                && fossilStruct.getFossilInventory().isEmpty();
            // Deliberately corrupt fossilInventory with ItemStack.EMPTY + 0-count stack + 1 real stack!
            class_1799 zeroCount = new class_1799(resolveItem("minecraft:bone", "minecraft:stick"), 1);
            zeroCount.method_7939(0);
            fossilStruct.getFossilInventory().add(class_1799.field_8037);
            fossilStruct.getFossilInventory().add(zeroCount);
            fossilStruct.getFossilInventory().add(new class_1799(resolveItem("minecraft:bone", "minecraft:stick"), 1));
            net.minecraft.class_2487 fossilNbt = fossilStruct.writeToNbt(server.method_30611());
            t10FossilNbtCrashFix = emptyInsertBlocked
                && fossilNbt != null
                && fossilStruct.getFossilInventory().size() == 1
                && !fossilStruct.getFossilInventory().get(0).method_7960();

            // --- TEST 11: 6-Category EconomyShopGUI-Style /shop v2.0 (218 items, Bulk Buy x576, Galar Particle ON, NO Diamond/Netherite/Debris) + Surgical ZERO-Reset Bingo Quest Migration + In-Place GUI ---
            boolean okShopRegistry = true;
            boolean okNoForbiddenOres = true;
            boolean okHasGalar = false;
            ServerShopCatalog.ShopItem galarShopItem = null;
            ServerShopCatalog.ShopItem stoneShopItem = null;
            for (ServerShopCatalog.ShopCategory cat : ServerShopCatalog.CATEGORIES) {
                for (ServerShopCatalog.ShopPage pg : cat.pages()) {
                    for (ServerShopCatalog.ShopItem si : pg.items()) {
                        class_2960 rid = class_2960.method_12829(si.itemId());
                        if (rid == null || !class_7923.field_41178.method_10250(rid)) {
                            LOGGER.error("[CobbleverseActivities] Invalid Shop item ID: {}", si.itemId());
                            okShopRegistry = false;
                        }
                        if (si.itemId().equals("minecraft:diamond")
                            || si.itemId().equals("minecraft:netherite_ingot")
                            || si.itemId().equals("minecraft:ancient_debris")
                            || si.itemId().equals("minecraft:netherite_scrap")) {
                            okNoForbiddenOres = false;
                        }
                        if (si.itemId().equals("legendarymonuments:galar_particle") && si.unitPrice() == 3_500L) {
                            okHasGalar = true;
                            galarShopItem = si;
                        }
                        if (si.itemId().equals("minecraft:stone")) {
                            stoneShopItem = si;
                        }
                        if (si.itemId().equals("minecraft:emerald") && si.unitPrice() <= 400L) {
                            okNoForbiddenOres = false; // anti-bank exploit guard
                        }
                    }
                }
            }

            // Live purchase verification (poor reject + x1 + x16 + x64 + bulk x576 exact deduction!)
            bot.method_31548().method_5448();
            state.playerMailboxes.remove(botId);
            if (bot instanceof fr.harmex.cobbledollars.common.utils.CobbleDollarsPlayer cdp) {
                cdp.cobbleDollars$setCobbleDollars(BigInteger.valueOf(1_000L));
            }
            boolean okShopPoorReject = galarShopItem != null
                && !handleShopBuy(bot, galarShopItem, 1)
                && getBalance(bot).equals(BigInteger.valueOf(1_000L));
            if (bot instanceof fr.harmex.cobbledollars.common.utils.CobbleDollarsPlayer cdp) {
                cdp.cobbleDollars$setCobbleDollars(BigInteger.valueOf(500_000L));
            }
            boolean bought1 = galarShopItem != null && handleShopBuy(bot, galarShopItem, 1);
            boolean bought16 = galarShopItem != null && handleShopBuy(bot, galarShopItem, 16);
            boolean bought64 = galarShopItem != null && handleShopBuy(bot, galarShopItem, 64);
            boolean bought576 = stoneShopItem != null && handleShopBuy(bot, stoneShopItem, 576);
            long expectedShopBal = 500_000L - (81L * 3_500L) - (576L * stoneShopItem.unitPrice());
            boolean okShopBuyExact = bought1 && bought16 && bought64 && bought576
                && getBalance(bot).equals(BigInteger.valueOf(expectedShopBal))
                && countItemInInv(bot, "legendarymonuments:galar_particle") == 81
                && countItemInInv(bot, "minecraft:stone") == 576;

            // Surgical in-place Bingo quest replacement test (MUST preserve ALL other tasks & player progress!)
            String keepDailyId0 = state.dailyQuests.get(0).id;
            String keepWeeklyId0 = state.weeklyQuests.get(0).id;
            String keepWeeklyId1 = state.weeklyQuests.get(1).id;
            ActivitiesState.QuestDef fakeDailyBingo = new ActivitiesState.QuestDef();
            fakeDailyBingo.id = "D47";
            fakeDailyBingo.pillar = QuestCatalog.PILLAR_SERVER;
            fakeDailyBingo.action = ActivitiesState.QuestAction.BINGO_CELL;
            fakeDailyBingo.title = "Fake Daily Bingo";
            fakeDailyBingo.goal = 1;
            ActivitiesState.QuestDef fakeWeeklyBingo = new ActivitiesState.QuestDef();
            fakeWeeklyBingo.id = "W68";
            fakeWeeklyBingo.pillar = QuestCatalog.PILLAR_SERVER;
            fakeWeeklyBingo.action = ActivitiesState.QuestAction.BINGO_LINE;
            fakeWeeklyBingo.title = "Fake Weekly Bingo";
            fakeWeeklyBingo.goal = 1;
            state.dailyQuests.set(2, fakeDailyBingo);
            state.weeklyQuests.set(4, fakeWeeklyBingo);
            ActivitiesState.PlayerQuestData pqMig = ensurePlayerQuestData(botId);
            pqMig.dailyProgress[0] = 99;
            pqMig.dailyClaimed[0] = true;
            pqMig.dailyProgress[2] = 0;
            pqMig.dailyClaimed[2] = false;
            pqMig.weeklyProgress[0] = 99;
            pqMig.weeklyClaimed[0] = true;
            pqMig.weeklyProgress[1] = 7;
            pqMig.weeklyClaimed[1] = false;
            pqMig.weeklyProgress[4] = 1; // already completed Bingo before migration -> keep credit!
            pqMig.weeklyClaimed[4] = true;

            boolean migrated = replaceBingoQuestsInPlace();
            boolean okSurgical = migrated
                && keepDailyId0.equals(state.dailyQuests.get(0).id)
                && keepWeeklyId0.equals(state.weeklyQuests.get(0).id)
                && keepWeeklyId1.equals(state.weeklyQuests.get(1).id)
                && state.dailyQuests.get(2).action != ActivitiesState.QuestAction.BINGO_CELL
                && state.weeklyQuests.get(4).action != ActivitiesState.QuestAction.BINGO_LINE
                && pqMig.dailyProgress[0] == 99 && pqMig.dailyClaimed[0]
                && pqMig.weeklyProgress[0] == 99 && pqMig.weeklyClaimed[0]
                && pqMig.weeklyProgress[1] == 7 && !pqMig.weeklyClaimed[1]
                && pqMig.weeklyClaimed[4] && pqMig.weeklyProgress[4] == state.weeklyQuests.get(4).goal;

            // Verify IN-PLACE GUI refresh across Shop Hub -> Category -> Page 2 -> Bulk Picker -> Buy (ZERO cursor snap!)
            net.minecraft.class_1703 origMenu = bot.field_7512;
            boolean okInPlaceGui = false;
            try {
                ServerChestMenu seedShop = new ServerChestMenu(uiText("Shop", GOLD), "shop");
                net.minecraft.class_1707 shopH = seedShop.createHandlerForTest(1, bot.method_31548());
                bot.field_7512 = shopH;
                openShopHub(bot);
                boolean okHub = (bot.field_7512 == shopH)
                    && shopH.method_7611(20).method_7677().method_7909() == resolveItem("legendarymonuments:galar_particle", null);
                openShopCategory(bot, 4, 0); // Glass page 1 -> slot 10 = minecraft:glass
                boolean okCatPage0 = (bot.field_7512 == shopH)
                    && shopH.method_7611(10).method_7677().method_7909() == resolveItem("minecraft:glass", null);
                openShopCategory(bot, 4, 1); // Wool page 2 -> slot 10 = minecraft:white_wool
                boolean okCatPage1 = (bot.field_7512 == shopH)
                    && shopH.method_7611(10).method_7677().method_7909() == resolveItem("minecraft:white_wool", null);
                // Click slot 10 directly through ReadOnlyHandler -> buys 1x White Wool & keeps SAME handler!
                int woolBefore = countItemInInv(bot, "minecraft:white_wool");
                // Accidental 1px drag (QUICK_CRAFT) & hotbar SWAP MUST be ignored (0 buys, 0 hitch)!
                shopH.method_7593(10, 0, net.minecraft.class_1713.field_7789, bot);
                shopH.method_7593(10, 0, net.minecraft.class_1713.field_7791, bot);
                boolean okDragIgnored = (bot.field_7512 == shopH)
                    && countItemInInv(bot, "minecraft:white_wool") == woolBefore;
                // Real click (PICKUP) + rapid double-click (PICKUP_ALL) MUST both buy cleanly with empty cursor!
                shopH.method_7593(10, 0, net.minecraft.class_1713.field_7790, bot);
                shopH.method_7593(10, 0, net.minecraft.class_1713.field_7793, bot);
                boolean okClickBuyInPlace = okDragIgnored
                    && (bot.field_7512 == shopH)
                    && shopH.method_34255().method_7960()
                    && countItemInInv(bot, "minecraft:white_wool") == woolBefore + 2;
                // Open Bulk Picker in-place & click +8 button (slot 20)
                openShopBulkPicker(bot, 4, 1, ServerShopCatalog.CATEGORIES.get(4).pages().get(1).items().get(0));
                shopH.method_7593(20, 0, net.minecraft.class_1713.field_7790, bot);
                boolean okBulkInPlace = (bot.field_7512 == shopH)
                    && countItemInInv(bot, "minecraft:white_wool") == woolBefore + 10;

                // Cross-menu silent swap (shop -> quests via method_14247 without CloseScreenS2CPacket) must never throw!
                openQuestsMenu(bot, false);

                // Same in-place check for Quests (Daily -> Weekly)
                ServerChestMenu seedQ = new ServerChestMenu(uiText("Quests", GOLD), "quests");
                net.minecraft.class_1707 questH = seedQ.createHandlerForTest(2, bot.method_31548());
                bot.field_7512 = questH;
                openQuestsMenu(bot, false);
                openQuestsMenu(bot, true);
                boolean okQuestInPlace = (bot.field_7512 == questH)
                    && questH.method_7611(1).method_7677().method_7909() == resolveItem("minecraft:nether_star", null);

                okInPlaceGui = okHub && okCatPage0 && okCatPage1 && okClickBuyInPlace && okBulkInPlace && okQuestInPlace;
            } finally {
                bot.field_7512 = origMenu;
            }

            t11ShopAndBingoMigration = okShopRegistry && okNoForbiddenOres && okHasGalar
                && okShopPoorReject && okShopBuyExact && okSurgical && okInPlaceGui;

        } catch (Throwable t) {
            LOGGER.error("[CobbleverseActivities] Self-test threw exception!", t);
        } finally {
            // Clean up all bot test artifacts so real world state is spotless!
            state.playerQuests.remove(botId);
            state.playerMailboxes.remove(botId);
            state.bingo.players.remove(botId);
            state.bingo.lineFirstBloodBy.clear();
            refreshMarket(false);
            regenerateBingoBoard(false);
            regenerateDailyQuests(false);
            regenerateWeeklyQuests(false);
            state.save(statePath);
        }

        boolean allPass = t1UnclaimedReset && t2FullInvSafeMailbox && t3AirdropFlow
            && t4MarketAtomicAndRefund && t5BingoFirstBlood && t6NonOpMarketAccess
            && t7RamChunkCleanup && t8QuestPoolAndMilestones && t9AnvilColorRename
            && t10FossilNbtCrashFix && t11ShopAndBingoMigration;
        String summary = String.format(
            "SELFTEST_RESULT T1_UNCLAIMED_RESET=%s T2_FULL_INV_MAILBOX=%s T3_AIRDROP=%s T4_MARKET_ATOMIC_REFUND=%s T5_BINGO_FIRSTBLOOD=%s T6_NONOP_CHOTROI=%s T7_RAM_CLEAN=%s T8_POOL50_75_MILESTONES=%s T9_ANVIL_COLOR_RENAME=%s T10_FOSSIL_NBT_FIX=%s T11_SHOP_BINGO_MIG=%s ALL_PASS=%s",
            t1UnclaimedReset, t2FullInvSafeMailbox, t3AirdropFlow, t4MarketAtomicAndRefund,
            t5BingoFirstBlood, t6NonOpMarketAccess, t7RamChunkCleanup, t8QuestPoolAndMilestones,
            t9AnvilColorRename, t10FossilNbtCrashFix, t11ShopAndBingoMigration, allPass
        );
        LOGGER.info("[CobbleverseActivities] {}", summary);
        return summary;
    }

    private int countItemInInv(class_3222 player, String itemId) {
        net.minecraft.class_1792 target = resolveItem(itemId, null);
        int total = 0;
        for (int i = 0; i < 36; i++) {
            class_1799 st = player.method_31548().method_5438(i);
            if (!st.method_7960() && st.method_7909() == target) {
                total += st.method_7947();
            }
        }
        return total;
    }

    private Map<net.minecraft.class_1792, Integer> buildInventoryCounts(class_3222 player) {
        Map<net.minecraft.class_1792, Integer> counts = new HashMap<>();
        for (int i = 0; i < 36; i++) {
            class_1799 st = player.method_31548().method_5438(i);
            if (!st.method_7960()) {
                counts.merge(st.method_7909(), st.method_7947(), Integer::sum);
            }
        }
        return counts;
    }

    private int countPlayerMons(class_3222 player) {
        int count = 0;
        for (Pokemon ignored : PlayerExtensionsKt.party(player)) count++;
        for (Pokemon ignored : PlayerExtensionsKt.pc(player)) count++;
        return count;
    }

    // ==================== ECONOMYSHOPGUI / SHOPGUI+ STYLE /shop v2.0 (6-CAT HUB + MULTI-PAGE + BULK x576) ====================

    private static final int[] SHOP_HUB_SLOTS = new int[]{20, 22, 24, 29, 31, 33};
    private static final int[] SHOP_BULK_QTYS = new int[]{1, 8, 16, 32, 64, 320, 576};
    private static final String[] SHOP_BULK_PANES = new String[]{
        "minecraft:lime_stained_glass_pane",
        "minecraft:lime_stained_glass_pane",
        "minecraft:light_blue_stained_glass_pane",
        "minecraft:light_blue_stained_glass_pane",
        "minecraft:yellow_stained_glass_pane",
        "minecraft:orange_stained_glass_pane",
        "minecraft:magenta_stained_glass_pane"
    };
    private static final String SHOP_DIVIDER = "▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬▬";

    public void openShopHub(class_3222 player) {
        String pid = player.method_5667().toString();
        BigInteger bal = getBalance(player);
        boolean bulkMode = shopBulkPickerMode.contains(player.method_5667());

        ServerChestMenu menu = new ServerChestMenu(uiText("🛒 CỬA HÀNG COBBLEVERSE — QUẶNG & XÂY DỰNG", GOLD, BOLD), "shop");
        menu.fillBackground(makeIcon("minecraft:gray_stained_glass_pane", 1, uiText(" ", GRAY), null, false));
        for (int s = 0; s < 9; s++) {
            menu.setSlot(s, makeIcon("minecraft:black_stained_glass_pane", 1, uiText(" ", GRAY), null, false), null);
        }
        for (int row = 1; row <= 4; row++) {
            menu.setSlot(row * 9, makeIcon("minecraft:black_stained_glass_pane", 1, uiText(" ", GRAY), null, false), null);
            menu.setSlot(row * 9 + 8, makeIcon("minecraft:black_stained_glass_pane", 1, uiText(" ", GRAY), null, false), null);
        }
        // Subtle cyan accents on the 4 inner corners
        for (int corner : new int[]{10, 16, 37, 43}) {
            menu.setSlot(corner, makeIcon("minecraft:cyan_stained_glass_pane", 1, uiText("✦", AQUA), null, false), null);
        }

        // Row 0: Center Shop Overview + Mode Toggle + Mailbox
        menu.setSlot(4, makeIcon(ITEM_KOBAN, 1, uiText("✦ SẢNH CỬA HÀNG COBBLEVERSE ✦", GOLD, BOLD), List.of(
            uiText(SHOP_DIVIDER, DARK_GRAY),
            uiText("Ví hiện có: ", GRAY).method_10852(uiText(fmtNum(bal) + " CobbleDollars", YELLOW, BOLD)),
            uiText("Kho hàng: ", GRAY).method_10852(uiText(ServerShopCatalog.totalItemCount() + " vật phẩm • " + ServerShopCatalog.CATEGORIES.size() + " danh mục", AQUA)),
            uiText("Chế độ mua: ", GRAY).method_10852(bulkMode ? uiText("🧮 Chọn SLL (×1 → ×576)", LIGHT_PURPLE, BOLD) : uiText("⚡ Mua Nhanh (×1 / ×16 / ×64)", GREEN, BOLD)),
            uiText(SHOP_DIVIDER, DARK_GRAY),
            uiText("✔ Cập nhật tại chỗ — KHÔNG giật chuột!", GREEN),
            uiText("✔ Túi đầy tự cất an toàn vào Hòm Thư!", WHITE)
        ), true), null);

        putShopModeToggleAndMailbox(menu, player, pid, () -> openShopHub(player));

        // 6 Symmetrical Category Cards (Row 2: 20, 22, 24 | Row 3: 29, 31, 33)
        for (int i = 0; i < ServerShopCatalog.CATEGORIES.size() && i < SHOP_HUB_SLOTS.length; i++) {
            final int catIdx = i;
            ServerShopCatalog.ShopCategory c = ServerShopCatalog.CATEGORIES.get(i);
            List<class_2561> lore = new ArrayList<>();
            lore.add(uiText(SHOP_DIVIDER, DARK_GRAY));
            for (String line : c.summaryLines()) {
                lore.add(uiText("• " + line, WHITE));
            }
            lore.add(uiText(SHOP_DIVIDER, DARK_GRAY));
            lore.add(uiText("Số lượng: ", GRAY).method_10852(uiText(c.itemCount() + " vật phẩm (" + c.pages().size() + " trang)", AQUA, BOLD)));
            lore.add(uiText("Tầm giá: ", GRAY).method_10852(uiText(c.priceRangeLabel(), YELLOW, BOLD)));
            lore.add(uiText(" ", GRAY));
            lore.add(uiText("▶ CLICK ĐỂ MỞ DANH MỤC", GREEN, BOLD));

            menu.setSlot(SHOP_HUB_SLOTS[i], makeIcon(c.iconId(), 1, uiText(c.displayName(), GOLD, BOLD), lore, c.glowingIcon()),
                (p, s, b, a) -> openShopCategory(p, catIdx, 0));
        }

        addNavigationBar(menu, 3);
        menu.open(player);
    }

    public void openShopCategory(class_3222 player, int catIndex, int pageIndex) {
        int safeCat = Math.max(0, Math.min(ServerShopCatalog.CATEGORIES.size() - 1, catIndex));
        ServerShopCatalog.ShopCategory cat = ServerShopCatalog.CATEGORIES.get(safeCat);
        int totalPages = cat.pages().size();
        int safePage = Math.max(0, Math.min(totalPages - 1, pageIndex));
        ServerShopCatalog.ShopPage page = cat.pages().get(safePage);

        String pid = player.method_5667().toString();
        BigInteger bal = getBalance(player);
        boolean bulkMode = shopBulkPickerMode.contains(player.method_5667());

        ServerChestMenu menu = new ServerChestMenu(uiText("🛒 CỬA HÀNG COBBLEVERSE — QUẶNG & XÂY DỰNG", GOLD, BOLD), "shop");
        menu.fillBackground(makeIcon("minecraft:gray_stained_glass_pane", 1, uiText(" ", GRAY), null, false));
        for (int s = 0; s < 9; s++) {
            menu.setSlot(s, makeIcon("minecraft:black_stained_glass_pane", 1, uiText(" ", GRAY), null, false), null);
        }
        // Category-themed colored side frame (col 0 & col 8 on rows 1..4)
        for (int row = 1; row <= 4; row++) {
            menu.setSlot(row * 9, makeIcon(cat.borderPaneId(), 1, uiText(" ", GRAY), null, false), null);
            menu.setSlot(row * 9 + 8, makeIcon(cat.borderPaneId(), 1, uiText(" ", GRAY), null, false), null);
        }

        // Row 0: Back to Hub (0) | Prev Page (2) | Category & Page Header (4) | Next Page (6) | Mode Toggle (7) | Mailbox (8)
        menu.setSlot(0, makeIcon("minecraft:arrow", 1, uiText("⬅ VỀ SẢNH DANH MỤC", YELLOW, BOLD), List.of(
            uiText("Quay lại 6 danh mục chính của Cửa Hàng.", GRAY),
            uiText("▶ CLICK ĐỂ QUAY LẠI", GREEN)
        ), false), (p, s, b, a) -> openShopHub(p));

        if (safePage > 0) {
            final int prevP = safePage - 1;
            menu.setSlot(2, makeIcon("minecraft:spectral_arrow", 1, uiText("◀ TRANG TRƯỚC (" + (prevP + 1) + "/" + totalPages + ")", AQUA, BOLD), List.of(
                uiText(cat.pages().get(prevP).pageTitle(), WHITE),
                uiText("▶ CLICK ĐỂ LÙI TRANG", GREEN)
            ), true), (p, s, b, a) -> openShopCategory(p, safeCat, prevP));
        }

        menu.setSlot(4, makeIcon(cat.iconId(), Math.max(1, safePage + 1),
            uiText(cat.displayName() + " [" + (safePage + 1) + "/" + totalPages + "]", GOLD, BOLD),
            List.of(
                uiText(page.pageTitle(), AQUA),
                uiText(SHOP_DIVIDER, DARK_GRAY),
                uiText("Ví hiện có: ", GRAY).method_10852(uiText(fmtNum(bal) + " CobbleDollars", YELLOW, BOLD)),
                uiText("Chế độ: ", GRAY).method_10852(bulkMode ? uiText("🧮 Chọn SLL (×1 → ×576)", LIGHT_PURPLE, BOLD) : uiText("⚡ Mua Nhanh (×1 / ×16 / ×64)", GREEN, BOLD)),
                uiText(SHOP_DIVIDER, DARK_GRAY),
                uiText("Mẹo: Nhấn phím Q hoặc nút giữa chuột trên", DARK_GRAY),
                uiText("bất kỳ vật phẩm nào để mở nhanh bảng Mua SLL!", GRAY)
            ), true), null);

        if (safePage < totalPages - 1) {
            final int nextP = safePage + 1;
            menu.setSlot(6, makeIcon("minecraft:spectral_arrow", 1, uiText("TRANG SAU (" + (nextP + 1) + "/" + totalPages + ") ▶", AQUA, BOLD), List.of(
                uiText(cat.pages().get(nextP).pageTitle(), WHITE),
                uiText("▶ CLICK ĐỂ SANG TRANG", GREEN)
            ), true), (p, s, b, a) -> openShopCategory(p, safeCat, nextP));
        }

        putShopModeToggleAndMailbox(menu, player, pid, () -> openShopCategory(player, safeCat, safePage));

        // Rows 1..4: Clean 4x7 framed showcase (28 slots: 10..16, 19..25, 28..34, 37..43)
        // Single 36-slot pre-scan instead of 28x36 = 1,008 scans per click!
        Map<net.minecraft.class_1792, Integer> invCounts = buildInventoryCounts(player);
        List<ServerShopCatalog.ShopItem> items = page.items();
        for (int i = 0; i < items.size() && i < 28; i++) {
            int row = 1 + (i / 7);
            int col = 1 + (i % 7);
            ServerShopCatalog.ShopItem si = items.get(i);
            int owned = invCounts.getOrDefault(resolveItem(si.itemId(), null), 0);
            putShopItemSlotV2(menu, row * 9 + col, si, bal, owned, safeCat, safePage, bulkMode);
        }

        addNavigationBar(menu, 3);
        menu.open(player);
    }

    private void putShopItemSlotV2(
        ServerChestMenu menu,
        int slot,
        ServerShopCatalog.ShopItem si,
        BigInteger bal,
        int owned,
        int catIdx,
        int pageIdx,
        boolean bulkMode
    ) {
        long p1 = si.unitPrice();
        long p16 = p1 * 16L;
        long p64 = p1 * 64L;
        boolean can1 = bal.compareTo(BigInteger.valueOf(p1)) >= 0;
        boolean can16 = bal.compareTo(BigInteger.valueOf(p16)) >= 0;
        boolean can64 = bal.compareTo(BigInteger.valueOf(p64)) >= 0;

        List<class_2561> lore = new ArrayList<>();
        if (si.note() != null && !si.note().isEmpty()) {
            lore.add(uiText(si.note(), GRAY));
        }
        lore.add(uiText(SHOP_DIVIDER, DARK_GRAY));
        lore.add(uiText("• Giá lẻ (×1): ", GRAY).method_10852(uiText(fmtNum(p1) + " CD", can1 ? GREEN : RED, BOLD)));
        lore.add(uiText("• 1 Stack (×64): ", GRAY).method_10852(uiText(fmtNum(p64) + " CD", can64 ? GOLD : RED, BOLD)));
        lore.add(uiText("• Trong túi hiện có: ", GRAY).method_10852(uiText(fmtNum(owned) + " cái", WHITE)));
        lore.add(uiText(SHOP_DIVIDER, DARK_GRAY));
        if (bulkMode) {
            lore.add(uiText("▸ CLICK BẤT KỲ: Mở bảng Chọn SLL (×1 → ×576)!", LIGHT_PURPLE, BOLD));
        } else {
            lore.add(uiText("▸ Click Trái: ", GREEN).method_10852(uiText("Mua ×1 (" + fmtNum(p1) + " CD)", can1 ? WHITE : RED)));
            lore.add(uiText("▸ Shift + Trái: ", AQUA).method_10852(uiText("Mua ×16 (" + fmtNum(p16) + " CD)", can16 ? WHITE : RED)));
            lore.add(uiText("▸ Click Phải: ", GOLD).method_10852(uiText("Mua ×64 (" + fmtNum(p64) + " CD)", can64 ? WHITE : RED)));
            lore.add(uiText("▸ Phím Q / Nút Giữa: ", LIGHT_PURPLE).method_10852(uiText("Mua SLL tới 9 Stack!", WHITE)));
        }

        menu.setSlot(slot, makeIcon(si.itemId(), 1, uiText("✦ " + si.displayName(), AQUA, BOLD), lore, false),
            (p, s, btn, actionType) -> {
                boolean openBulk = bulkMode
                    || actionType == net.minecraft.class_1713.field_7795 // THROW (Q)
                    || actionType == net.minecraft.class_1713.field_7796; // CLONE (Middle Click)
                if (openBulk) {
                    openShopBulkPicker(p, catIdx, pageIdx, si);
                    return;
                }
                int qty = (actionType == net.minecraft.class_1713.field_7794) ? 16 : (btn == 1 ? 64 : 1);
                handleShopBuy(p, si, qty);
                openShopCategory(p, catIdx, pageIdx);
            });
    }

    public void openShopBulkPicker(class_3222 player, int catIndex, int pageIndex, ServerShopCatalog.ShopItem si) {
        String pid = player.method_5667().toString();
        BigInteger bal = getBalance(player);
        int owned = countItemInInv(player, si.itemId());
        ServerShopCatalog.ShopCategory cat = ServerShopCatalog.CATEGORIES.get(
            Math.max(0, Math.min(ServerShopCatalog.CATEGORIES.size() - 1, catIndex))
        );

        ServerChestMenu menu = new ServerChestMenu(uiText("🛒 CỬA HÀNG COBBLEVERSE — QUẶNG & XÂY DỰNG", GOLD, BOLD), "shop");
        menu.fillBackground(makeIcon("minecraft:gray_stained_glass_pane", 1, uiText(" ", GRAY), null, false));
        for (int s = 0; s < 9; s++) {
            menu.setSlot(s, makeIcon("minecraft:black_stained_glass_pane", 1, uiText(" ", GRAY), null, false), null);
        }
        for (int row = 1; row <= 4; row++) {
            menu.setSlot(row * 9, makeIcon(cat.borderPaneId(), 1, uiText(" ", GRAY), null, false), null);
            menu.setSlot(row * 9 + 8, makeIcon(cat.borderPaneId(), 1, uiText(" ", GRAY), null, false), null);
        }

        menu.setSlot(0, makeIcon("minecraft:arrow", 1, uiText("⬅ QUAY LẠI DANH MỤC", YELLOW, BOLD), List.of(
            uiText("Quay lại " + cat.displayName(), GRAY),
            uiText("▶ CLICK ĐỂ QUAY LẠI", GREEN)
        ), false), (p, s, b, a) -> openShopCategory(p, catIndex, pageIndex));

        menu.setSlot(4, makeIcon(ITEM_KOBAN, 1, uiText("🧮 BẢNG MUA SỐ LƯỢNG LỚN (SLL)", LIGHT_PURPLE, BOLD), List.of(
            uiText("Ví hiện có: ", GRAY).method_10852(uiText(fmtNum(bal) + " CobbleDollars", YELLOW, BOLD)),
            uiText("Bấm chọn gói số lượng bên dưới — KHÔNG giật chuột!", GREEN)
        ), true), null);

        putShopModeToggleAndMailbox(menu, player, pid, () -> openShopBulkPicker(player, catIndex, pageIndex, si));

        // Center Featured Item (slot 13)
        menu.setSlot(13, makeIcon(si.itemId(), 1, uiText("✦ " + si.displayName(), GOLD, BOLD), List.of(
            uiText(si.note() == null ? "" : si.note(), GRAY),
            uiText(SHOP_DIVIDER, DARK_GRAY),
            uiText("• Giá đơn vị: ", GRAY).method_10852(uiText(fmtNum(si.unitPrice()) + " CD / 1 cái", YELLOW, BOLD)),
            uiText("• Đang có trong túi: ", GRAY).method_10852(uiText(fmtNum(owned) + " cái", AQUA, BOLD)),
            uiText("• Ví hiện tại: ", GRAY).method_10852(uiText(fmtNum(bal) + " CD", GREEN, BOLD))
        ), true), null);

        // Row 3 (slots 28..34): 7 Bulk Buy Buttons (x1, x8, x16, x32, x64, x320, x576!) — also put at Row 2 (19..25) for instant reach!
        for (int i = 0; i < SHOP_BULK_QTYS.length; i++) {
            final int qty = SHOP_BULK_QTYS[i];
            long cost = si.unitPrice() * (long) qty;
            boolean canAfford = bal.compareTo(BigInteger.valueOf(cost)) >= 0;
            String label = qty >= 64
                ? ("MUA ×" + qty + " (" + (qty / 64) + " STACK)")
                : ("MUA ×" + qty + " CÁI");
            String pane = canAfford ? SHOP_BULK_PANES[i] : "minecraft:red_stained_glass_pane";
            int iconCount = qty <= 64 ? qty : (qty / 64);

            List<class_2561> bLore = new ArrayList<>();
            bLore.add(uiText(SHOP_DIVIDER, DARK_GRAY));
            bLore.add(uiText("• Vật phẩm: ", GRAY).method_10852(uiText(qty + "× " + si.displayName(), WHITE)));
            bLore.add(uiText("• Tổng tiền: ", GRAY).method_10852(uiText(fmtNum(cost) + " CD", canAfford ? GOLD : RED, BOLD)));
            if (canAfford) {
                BigInteger after = bal.subtract(BigInteger.valueOf(cost));
                bLore.add(uiText("• Số dư còn lại: ", GRAY).method_10852(uiText(fmtNum(after) + " CD", GREEN)));
                bLore.add(uiText(SHOP_DIVIDER, DARK_GRAY));
                bLore.add(uiText("▶ CLICK ĐỂ MUA NGAY!", GREEN, BOLD));
            } else {
                bLore.add(uiText(SHOP_DIVIDER, DARK_GRAY));
                bLore.add(uiText("✖ Không đủ CobbleDollars!", RED, BOLD));
            }

            menu.setSlot(19 + i, makeIcon(pane, Math.max(1, Math.min(64, iconCount)),
                uiText((qty >= 320 ? "★ " : "+ ") + label, canAfford ? (qty >= 320 ? GOLD : GREEN) : RED, BOLD),
                bLore, canAfford && qty >= 320),
                (p, s, b, a) -> {
                    handleShopBuy(p, si, qty);
                    openShopBulkPicker(p, catIndex, pageIndex, si);
                });
        }

        // Bottom back shortcut at slot 40
        menu.setSlot(40, makeIcon("minecraft:barrier", 1, uiText("⬅ Đóng & Quay Lại " + cat.displayName(), RED, BOLD), List.of(
            uiText("Trở về danh sách vật phẩm đang xem.", GRAY)
        ), false), (p, s, b, a) -> openShopCategory(p, catIndex, pageIndex));

        addNavigationBar(menu, 3);
        menu.open(player);
    }

    private void putShopModeToggleAndMailbox(ServerChestMenu menu, class_3222 player, String pid, Runnable reopen) {
        boolean bulkMode = shopBulkPickerMode.contains(player.method_5667());
        menu.setSlot(7, makeIcon(bulkMode ? "minecraft:crafting_table" : "minecraft:lightning_rod", 1,
            bulkMode ? uiText("🧮 CHẾ ĐỘ: CHỌN SLL (×1→×576)", LIGHT_PURPLE, BOLD) : uiText("⚡ CHẾ ĐỘ: MUA NHANH", GREEN, BOLD),
            List.of(
                uiText(SHOP_DIVIDER, DARK_GRAY),
                bulkMode
                    ? uiText("Đang bật: Click món đồ mở bảng Chọn SLL!", AQUA)
                    : uiText("Đang bật: Trái ×1 | Shift ×16 | Phải ×64", YELLOW),
                uiText(" ", GRAY),
                uiText("▶ CLICK ĐỂ ĐỔI CHẾ ĐỘ MUA", WHITE, BOLD)
            ), bulkMode), (p, s, b, a) -> {
            if (!shopBulkPickerMode.remove(p.method_5667())) {
                shopBulkPickerMode.add(p.method_5667());
            }
            p.method_17356(class_3417.field_14709, class_3419.field_15248, 0.7f, 1.4f);
            reopen.run();
        });

        ActivitiesState.PlayerMailbox mail = state.playerMailboxes.get(pid);
        boolean hasMail = (mail != null && !mail.isEmpty());
        menu.setSlot(8, makeIcon(hasMail ? "minecraft:chest_minecart" : "minecraft:chest", 1,
            hasMail ? uiText("📬 HÒM THƯ QUÀ (CÓ ĐỒ!)", GREEN, BOLD) : uiText("📬 HÒM THƯ QUÀ (Trống)", GRAY),
            List.of(
                hasMail ? uiText("Đang có " + mail.totalItemStacks() + " vật phẩm chờ rút!", YELLOW)
                    : uiText("Đồ mua dư khi đầy túi sẽ cất an toàn tại đây.", GRAY),
                uiText("▶ CLICK ĐỂ RÚT ĐỒ VỀ TÚI", AQUA)
            ), hasMail), (p, s, b, a) -> {
            claimMailbox(p);
            reopen.run();
        });
    }

    public boolean handleShopBuy(class_3222 player, ServerShopCatalog.ShopItem si, int qty) {
        if (player == null || si == null || qty <= 0 || qty > 576) return false;
        long totalCost = si.unitPrice() * (long) qty;
        BigInteger bal = getBalance(player);
        if (bal.compareTo(BigInteger.valueOf(totalCost)) < 0) {
            player.method_43496(txt("✖ [CỬA HÀNG] ", RED, BOLD)
                .method_10852(txt("Không đủ tiền! Cần ", WHITE))
                .method_10852(txt(fmtNum(totalCost) + " CD", YELLOW, BOLD))
                .method_10852(txt(" để mua " + qty + "× " + si.displayName() + " (Ví: " + fmtNum(bal) + " CD).", GRAY)));
            player.method_17356(class_3417.field_15008, class_3419.field_15248, 0.8f, 0.9f);
            return false;
        }
        if (!tryDeductBalanceVerified(player, totalCost)) {
            player.method_43496(txt("✖ Giao dịch không thể trừ tiền CobbleDollars. Vui lòng thử lại!", RED));
            return false;
        }

        Map<String, Integer> items = new LinkedHashMap<>();
        items.put(si.itemId(), qty);
        giveItemsSafeToInventoryOrMailbox(player, items);
        advanceQuests(player, ActivitiesState.QuestAction.BUY_SHOP, 1);

        player.method_43496(txt("✔ [CỬA HÀNG] ", GREEN, BOLD)
            .method_10852(txt("Đã mua ", WHITE))
            .method_10852(txt(qty + "× " + si.displayName(), AQUA, BOLD))
            .method_10852(txt(" với giá ", WHITE))
            .method_10852(txt(fmtNum(totalCost) + " CD", GOLD, BOLD))
            .method_10852(txt("!", WHITE)));
        player.method_17356(class_3417.field_14709, class_3419.field_15248, 0.85f, 1.25f);
        return true;
    }

    // ==================== CENTRAL SERVER FEATURE HUB (/menu, /hub, /chucnang) ====================

    public void openHubMenu(class_3222 player) {
        ensureQuestsUpToDate(false);
        ensureBingoUpToDate(false);
        ensureMarketUpToDate(false);

        String pid = player.method_5667().toString();
        BigInteger bal = getBalance(player);
        ActivitiesState.PlayerQuestData pq = ensurePlayerQuestData(pid);
        ActivitiesState.PlayerMailbox mail = state.playerMailboxes.get(pid);
        boolean hasMail = (mail != null && !mail.isEmpty());
        ActivitiesState.PlayerBingoProgress bprog = state.bingo.players.computeIfAbsent(pid, k -> new ActivitiesState.PlayerBingoProgress());

        int dailyDone = 0;
        for (int i = 0; i < state.dailyQuests.size(); i++) {
            if (pq.dailyProgress[i] >= state.dailyQuests.get(i).goal) dailyDone++;
        }
        int weeklyDone = 0;
        for (int i = 0; i < state.weeklyQuests.size(); i++) {
            if (pq.weeklyProgress[i] >= state.weeklyQuests.get(i).goal) weeklyDone++;
        }
        int marketAvailable = 0;
        for (ActivitiesState.MarketListing l : state.market.listings) {
            if (!l.sold) marketAvailable++;
        }
        long marketSec = Math.max(0L, (state.market.nextRefreshAtMs - System.currentTimeMillis()) / 1000L);
        long bingoSec = Math.max(0L, (state.bingo.expiresAtMs - System.currentTimeMillis()) / 1000L);

        ServerChestMenu menu = new ServerChestMenu(uiText("★ MENU CHỨC NĂNG SERVER COBBLEVERSE ★", GOLD, BOLD), "hub");
        menu.fillBackground(makeIcon("minecraft:gray_stained_glass_pane", 1, uiText(" ", GRAY), null, false));
        for (int s = 0; s < 9; s++) {
            menu.setSlot(s, makeIcon("minecraft:black_stained_glass_pane", 1, uiText(" ", GRAY), null, false), null);
        }
        for (int s = 45; s < 54; s++) {
            menu.setSlot(s, makeIcon("minecraft:black_stained_glass_pane", 1, uiText(" ", GRAY), null, false), null);
        }

        // Row 0: Player overview
        menu.setSlot(4, makeIcon(ITEM_KOBAN, 1, uiText("✦ " + player.method_5477().getString() + " — BẢNG ĐIỀU KHIỂN", GOLD, BOLD), List.of(
            uiText("Ví hiện có: " + fmtNum(bal) + " CobbleDollars", YELLOW, BOLD),
            hasMail
                ? uiText("📬 Hòm Thư: ĐANG CÓ QUÀ CHƯA RÚT!", GREEN, BOLD)
                : uiText("📬 Hòm Thư: Trống (tự cất quà khi đầy túi/quên nhận)", GRAY),
            uiText(" ", GRAY),
            uiText("Bấm vào từng biểu tượng bên dưới — không cần nhớ lệnh!", AQUA)
        ), true), null);

        // Row 2: 4 Core Activities (/nv, /bingo, /chotroi, /shop)
        menu.setSlot(19, makeIcon("minecraft:writable_book", 1, uiText("📜 NHIỆM VỤ NGÀY & TUẦN", GOLD, BOLD), List.of(
            uiText("Ngày: " + dailyDone + "/" + state.dailyQuests.size() + " (kho 50 nv, reset " + String.format("%02d:00", config.dailyResetHour) + " sáng VN)", YELLOW),
            uiText("Tuần: " + weeklyDone + "/" + state.weeklyQuests.size() + " (kho 75 nv, mỗi task có Chip + Master Ball)", AQUA),
            uiText("Mốc 5 / 10 / 15: Quà NHÂN ĐÔI mỗi bậc (×1 → ×2 → ×4)!", GOLD),
            uiText("Reset Ngày sau: " + fmtTime(secondsUntilNextDay()), GRAY),
            uiText(" ", GRAY),
            uiText("▶ CLICK ĐỂ MỞ BẢNG NHIỆM VỤ (/nv)", GREEN, BOLD)
        ), dailyDone > 0 || weeklyDone > 0), (p, s, b, a) -> openQuestsMenu(p, false));

        menu.setSlot(21, makeIcon("minecraft:filled_map", 1, uiText("🎯 BẢNG BINGO POKÉMON 5×5", AQUA, BOLD), List.of(
            uiText("Tiến độ của bạn: " + bprog.caughtCells.size() + "/25 ô | " + bprog.claimedLines.size() + "/12 đường", GREEN),
            uiText("Mỗi ô: +" + config.bingoCellExpCandyXL + " Kẹo XL + " + fmtNum(config.bingoCellDollars) + " CD", YELLOW),
            uiText("1 hàng: 2 Táo Vàng Phù Phép + 2 Master Ball + CD", GOLD),
            uiText("Hiển thị: Xanh = Bạn bắt | ★ Tên Vàng = SV đã có người bắt", WHITE),
            uiText("Làm mới sau: " + fmtTime(bingoSec), GRAY),
            uiText(" ", GRAY),
            uiText("▶ CLICK ĐỂ MỞ BẢNG BINGO (/bingo)", GREEN, BOLD)
        ), false), (p, s, b, a) -> openBingoMenu(p));

        menu.setSlot(23, makeIcon("minecraft:emerald", 1, uiText("🏪 CHỢ TRỜI POKÉMON", GREEN, BOLD), List.of(
            uiText("Đang bày bán: " + marketAvailable + "/" + state.market.listings.size() + " Pokémon", YELLOW),
            uiText("Làm mới sau: " + fmtTime(marketSec), AQUA),
            uiText("Thường 8k–24k | Hiếm 22k–45k | Shiny & Huyền Thoại", GRAY),
            uiText(" ", GRAY),
            uiText("▶ CLICK ĐỂ VÀO CHỢ TRỜI (/chotroi)", GREEN, BOLD)
        ), marketAvailable > 0), (p, s, b, a) -> openMarketMenu(p));

        menu.setSlot(25, makeIcon("legendarymonuments:galar_particle", 1, uiText("🛒 CỬA HÀNG QUẶNG & XÂY DỰNG", AQUA, BOLD), List.of(
            uiText("Mua bằng CobbleDollars (" + ServerShopCatalog.totalItemCount() + " vật phẩm, 6 mục)!", YELLOW),
            uiText("• Quặng (Galar Particle), Gỗ, Đá 1.21, Đồng Sáp", WHITE),
            uiText("• Full 16 màu Bê Tông, Đất Nung, Kính, Len, Dye & Đèn", WHITE),
            uiText("Hỗ trợ Mua Nhanh & Bảng Chọn SLL tới 9 Stack!", GRAY),
            uiText(" ", GRAY),
            uiText("▶ CLICK ĐỂ MỞ SẢNH CỬA HÀNG (/shop)", GREEN, BOLD)
        ), true), (p, s, b, a) -> openShopHub(p));

        // Row 3: Airdrop + World Boss + Mailbox + Quick Server Guide (4 balanced slots: 28, 30, 32, 34)
        List<class_2561> dropLore = new ArrayList<>();
        if (state.activeAirdrop != null) {
            ActivitiesState.ActiveAirdrop d = state.activeAirdrop;
            long sec = Math.max(0L, (d.expiresAtMs - System.currentTimeMillis()) / 1000L);
            boolean claimed = d.claimedPlayers.contains(pid);
            dropLore.add(uiText("🔴 ĐANG RƠI TẠI: (" + d.x + ", " + d.y + ", " + d.z + ")", RED, BOLD));
            dropLore.add(uiText("Biome: " + d.biomeName + " | Còn: " + fmtTime(sec), YELLOW));
            dropLore.add(uiText("Nhìn CỘT TIA ĐỎ BEACON bắn thẳng lên trời!", AQUA));
            dropLore.add(uiText(claimed ? "✔ Bạn đã nhặt đợt này!" : "▶ CLICK ĐỂ XEM TỌA ĐỘ TRONG CHAT!", claimed ? GREEN : GOLD, BOLD));
        } else {
            long sec = Math.max(0L, (state.nextAirdropAtMs - System.currentTimeMillis()) / 1000L);
            dropLore.add(uiText("Hiện chưa có Hòm Thính.", GRAY));
            dropLore.add(uiText("Đợt kế tiếp rơi sau: " + fmtTime(sec), YELLOW));
            dropLore.add(uiText("Mỗi 2–3h rơi 1 hòm có Cột Tia Đỏ siêu dễ thấy!", WHITE));
        }
        menu.setSlot(28, makeIcon("minecraft:beacon", 1, uiText("📦 HÒM THÍNH (CỘT TIA ĐỎ)", RED, BOLD), dropLore, state.activeAirdrop != null), (p, s, b, a) -> {
            p.method_7346();
            sendAirdropInfo(p);
        });

        menu.setSlot(30, makeIcon("minecraft:dragon_head", 1, uiText("🐉 WORLD BOSS HUYỀN THOẠI", DARK_PURPLE, BOLD), List.of(
            uiText("Boss Huyền Thoại / Ảo Ảnh Lv.70–100 đánh hội đồng!", YELLOW),
            uiText("Hạ xong có 10 phút bắt (tối đa 1 con/người).", WHITE),
            uiText(" ", GRAY),
            uiText("▶ CLICK TRÁI: Xem trạng thái & tọa độ Boss (/wb)", GREEN, BOLD),
            uiText("▶ CLICK PHẢI: Xông vào đánh hội đồng (/wb fight)", AQUA, BOLD)
        ), true), (p, s, btn, a) -> {
            p.method_7346();
            if (server != null) {
                String cmd = (btn == 1) ? "wb fight" : "wb status";
                server.method_3734().method_44252(p.method_5671(), cmd);
            }
        });

        List<class_2561> mailLore = new ArrayList<>();
        if (hasMail) {
            mailLore.add(uiText("Quà đang chờ bạn rút về túi:", GOLD));
            if (mail.pendingDollars > 0) mailLore.add(uiText(" + " + fmtNum(mail.pendingDollars) + " CobbleDollars", YELLOW));
            mailLore.add(uiText(" + " + mail.totalItemStacks() + " vật phẩm đang cất an toàn", AQUA));
            mailLore.add(uiText(" ", GRAY));
            mailLore.add(uiText("▶ CLICK ĐỂ RÚT TOÀN BỘ QUÀ NGAY!", GREEN, BOLD));
        } else {
            mailLore.add(uiText("Hòm Thư đang trống.", GRAY));
            mailLore.add(uiText("Quà nhiệm vụ quên nhận hoặc dư khi đầy túi", WHITE));
            mailLore.add(uiText("sẽ tự động lưu an toàn tại đây!", WHITE));
        }
        menu.setSlot(32, makeIcon(hasMail ? "minecraft:chest_minecart" : "minecraft:chest", 1,
            hasMail ? uiText("📬 HÒM THƯ QUÀ (CÓ QUÀ!)", GREEN, BOLD) : uiText("📬 HÒM THƯ QUÀ AN TOÀN", YELLOW),
            mailLore, hasMail), (p, s, b, a) -> {
            claimMailbox(p);
            openHubMenu(p);
        });

        menu.setSlot(34, makeIcon("minecraft:compass", 1, uiText("📖 MẸO & TIỆN ÍCH SERVER", AQUA, BOLD), List.of(
            uiText("• Đánh Boss: Bấm R hoặc /wb fight (Shift+R thả thú cưỡi)", WHITE),
            uiText("• Cửa Hàng Quặng & Block: /shop (hoặc /cuahang)", YELLOW),
            uiText("• Táo Vàng Phù Phép: 8 Khối Vàng + 1 Táo", GOLD),
            uiText("• Waystones: Đặt xong tự chia sẻ toàn server", AQUA),
            uiText("• Đổi Skin: /skin set <tên_nick>", GREEN),
            uiText("• Đổi Tên Đồ Có Màu: gõ & / &#RRGGBB trong Đe hoặc /doiten", LIGHT_PURPLE),
            uiText("• La bàn tìm Công trình / Biome: Explorer's & Nature's", AQUA)
        ), false), null);

        // Row 5: Admin Quick Controls (ONLY visible to OP level >= 2!)
        if (player.method_5687(2)) {
            menu.setSlot(46, makeIcon("minecraft:redstone", 1, uiText("⚙ [ADMIN] Soi RAM & Tải Server", RED, BOLD), List.of(
                uiText("Xem Heap, Chunks, Top Entity & người chơi (/ram)", GRAY),
                uiText("▶ CLICK ĐỂ CHẠY", YELLOW)
            ), false), (p, s, b, a) -> {
                p.method_7346();
                if (server != null) server.method_3734().method_44252(p.method_5671(), "ram");
            });

            menu.setSlot(48, makeIcon("minecraft:brush", 1, uiText("🧹 [ADMIN] Xả Chunk & RAM Ngay", GOLD, BOLD), List.of(
                uiText("Xả chunk rảnh toàn bộ 8 Dimension + GC (/xaram)", GRAY),
                uiText("▶ CLICK ĐỂ CHẠY", YELLOW)
            ), false), (p, s, b, a) -> {
                p.method_7346();
                if (server != null) server.method_3734().method_44252(p.method_5671(), "xaram");
            });

            menu.setSlot(50, makeIcon("minecraft:clock", 1, uiText("🔄 [ADMIN] Làm Mới Chợ Trời", AQUA, BOLD), List.of(
                uiText("Sinh ngay lô 30 Pokémon mới (/activities refresh)", GRAY),
                uiText("▶ CLICK ĐỂ CHẠY", YELLOW)
            ), false), (p, s, b, a) -> {
                p.method_7346();
                if (server != null) server.method_3734().method_44252(p.method_5671(), "activities refresh");
            });

            menu.setSlot(52, makeIcon("minecraft:firework_rocket", 1, uiText("📦 [ADMIN] Thả Hòm Thính Ngay", LIGHT_PURPLE, BOLD), List.of(
                uiText("Thả Hòm Thính cột Đỏ ngẫu nhiên (/thinh spawn)", GRAY),
                uiText("▶ CLICK ĐỂ CHẠY", YELLOW)
            ), false), (p, s, b, a) -> {
                p.method_7346();
                if (server != null) server.method_3734().method_44252(p.method_5671(), "thinh spawn");
            });
        }

        menu.open(player);
    }

    // ==================== SHARED MENU NAVIGATION BAR (ROW 6) ====================

    private void addNavigationBar(ServerChestMenu menu, int activeTab) {
        menu.setSlot(45, makeIcon("minecraft:nether_star", 1,
            uiText("🏠 MENU CHÍNH (/menu)", LIGHT_PURPLE, BOLD),
            List.of(uiText("Xem toàn bộ chức năng server!", GRAY), uiText("Click để quay lại!", WHITE)),
            false), (p, s, b, a) -> openHubMenu(p));

        menu.setSlot(47, makeIcon("minecraft:book", 1,
            uiText((activeTab == 0 ? "▶ " : "") + "📜 NHIỆM VỤ (/nv)", activeTab == 0 ? GREEN : GOLD, BOLD),
            List.of(uiText("15 Task Ngày + 15 Task Tuần (Mốc 5/10/15)", GRAY), uiText("Click để mở!", WHITE)),
            activeTab == 0), (p, s, b, a) -> openQuestsMenu(p, false));

        menu.setSlot(48, makeIcon("minecraft:filled_map", 1,
            uiText((activeTab == 1 ? "▶ " : "") + "🎯 BINGO 5×5 (/bingo)", activeTab == 1 ? GREEN : AQUA, BOLD),
            List.of(uiText("Bảng chung 25 loài spawn tự nhiên", GRAY), uiText("Click để mở!", WHITE)),
            activeTab == 1), (p, s, b, a) -> openBingoMenu(p));

        menu.setSlot(50, makeIcon("minecraft:emerald", 1,
            uiText((activeTab == 2 ? "▶ " : "") + "🏪 CHỢ TRỜI (/chotroi)", activeTab == 2 ? GREEN : YELLOW, BOLD),
            List.of(uiText("30 Pokémon reset mỗi 1 tiếng", GRAY), uiText("Click để mở!", WHITE)),
            activeTab == 2), (p, s, b, a) -> openMarketMenu(p));

        menu.setSlot(51, makeIcon("legendarymonuments:galar_particle", 1,
            uiText((activeTab == 3 ? "▶ " : "") + "🛒 CỬA HÀNG (/shop)", activeTab == 3 ? GREEN : AQUA, BOLD),
            List.of(uiText("6 danh mục • " + ServerShopCatalog.totalItemCount() + " vật phẩm (Mua SLL tới 9 Stack)", GRAY), uiText("Click để mở!", WHITE)),
            activeTab == 3), (p, s, b, a) -> openShopHub(p));

        List<class_2561> dropLore = new ArrayList<>();
        if (state.activeAirdrop != null) {
            ActivitiesState.ActiveAirdrop d = state.activeAirdrop;
            long sec = Math.max(0L, (d.expiresAtMs - System.currentTimeMillis()) / 1000L);
            dropLore.add(uiText("🔴 ĐANG RƠI TẠI: (" + d.x + ", " + d.y + ", " + d.z + ")", RED, BOLD));
            dropLore.add(uiText("Biome: " + d.biomeName + " | Còn: " + fmtTime(sec), YELLOW));
            dropLore.add(uiText("Click để in tọa độ ra chat!", GREEN));
        } else {
            long sec = Math.max(0L, (state.nextAirdropAtMs - System.currentTimeMillis()) / 1000L);
            dropLore.add(uiText("Chưa có Hòm Thính đang rơi.", GRAY));
            dropLore.add(uiText("Đợt tiếp theo sau: " + fmtTime(sec), YELLOW));
        }
        menu.setSlot(53, makeIcon("minecraft:beacon", 1,
            uiText("📦 HÒM THÍNH (/thinh)", RED, BOLD),
            dropLore, state.activeAirdrop != null), (p, s, b, a) -> {
            p.method_7346();
            sendAirdropInfo(p);
        });
    }

    public void sendAirdropInfo(class_3222 player) {
        if (state.activeAirdrop != null) {
            ActivitiesState.ActiveAirdrop d = state.activeAirdrop;
            long sec = Math.max(0L, (d.expiresAtMs - System.currentTimeMillis()) / 1000L);
            boolean claimed = d.claimedPlayers.contains(player.method_5667().toString());
            player.method_43496(txt("📦 [HÒM THÍNH ĐANG RƠI] ", RED, BOLD)
                .method_10852(txt("(" + d.x + ", " + d.y + ", " + d.z + ")", AQUA, BOLD))
                .method_10852(txt(" [" + d.biomeName + "] | Còn: " + fmtTime(sec)
                    + " | " + (claimed ? "Bạn ĐÃ nhặt" : "CHƯA nhặt — nhìn CỘT TIA ĐỎ BEACON chạy tới bấm chuột phải!"), claimed ? GREEN : YELLOW)));
        } else {
            long sec = Math.max(0L, (state.nextAirdropAtMs - System.currentTimeMillis()) / 1000L);
            player.method_43496(txt("📦 [HÒM THÍNH] ", GOLD, BOLD)
                .method_10852(txt("Hiện chưa có Hòm Thính. Đợt kế tiếp sẽ rơi sau ", WHITE))
                .method_10852(txt(fmtTime(sec), AQUA, BOLD))
                .method_10852(txt("!", WHITE)));
        }
    }

    // ==================== HELPERS ====================

    private Species resolveSpecies(String id) {
        if (id == null) return null;
        String trimmed = id.trim();
        if (trimmed.isEmpty()) return null;
        try {
            if (trimmed.contains(":")) {
                net.minecraft.class_2960 rid = net.minecraft.class_2960.method_12829(trimmed.toLowerCase(Locale.ROOT));
                if (rid != null) {
                    Species byId = PokemonSpecies.getByIdentifier(rid);
                    if (byId != null) return byId;
                }
            }
            String sanitized = trimmed.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "");
            if (!sanitized.isEmpty()) {
                net.minecraft.class_2960 rid = net.minecraft.class_2960.method_12829("cobblemon:" + sanitized);
                if (rid != null) {
                    Species byId = PokemonSpecies.getByIdentifier(rid);
                    if (byId != null) return byId;
                }
            }
            for (Species sp : PokemonSpecies.getImplemented()) {
                String spName = sp.getName();
                if (spName != null && (spName.equalsIgnoreCase(trimmed)
                    || (!sanitized.isEmpty() && spName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "").equals(sanitized)))) {
                    return sp;
                }
                if (sp.getResourceIdentifier() != null && sp.getResourceIdentifier().method_12832().equalsIgnoreCase(sanitized)) {
                    return sp;
                }
            }
        } catch (Throwable t) {
            LOGGER.warn("[CobbleverseActivities] Failed resolving species '{}': {}", id, t.getMessage());
        }
        return null;
    }

    private int computeBst(Species sp) {
        try {
            int sum = 0;
            for (Integer v : sp.getBaseStats().values()) {
                if (v != null) sum += v;
            }
            return sum;
        } catch (Throwable ignored) {
            return 400;
        }
    }

    private String prettifyId(String raw) {
        if (raw == null || raw.isEmpty()) return "Unknown";
        String[] parts = raw.replace('-', '_').split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(p.charAt(0)));
            if (p.length() > 1) sb.append(p.substring(1).toLowerCase(Locale.ROOT));
        }
        return sb.toString();
    }

    private int randomInt(int min, int max) {
        if (max <= min) return min;
        return min + rng.nextInt(max - min + 1);
    }

    private long randomLong(long min, long max) {
        if (max <= min) return min;
        return min + (long) (rng.nextDouble() * (max - min + 1));
    }

    public void broadcast(class_5250 message) {
        if (server == null) return;
        server.method_3760().method_43514(message, false);
    }
}
