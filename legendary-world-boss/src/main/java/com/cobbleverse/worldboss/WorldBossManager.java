package com.cobbleverse.worldboss;

import com.cobblemon.mod.common.CobblemonEntities;
import com.cobblemon.mod.common.api.battles.model.PokemonBattle;
import com.cobblemon.mod.common.api.battles.model.actor.BattleActor;
import com.cobblemon.mod.common.api.entity.Despawner;
import com.cobblemon.mod.common.api.events.battles.BattleEndedEvent;
import com.cobblemon.mod.common.api.events.battles.BattleStartedEvent;
import com.cobblemon.mod.common.api.events.battles.BattleVictoryEvent;
import com.cobblemon.mod.common.api.events.pokeball.PokeBallCaptureCalculatedEvent;
import com.cobblemon.mod.common.api.events.pokeball.PokemonCatchRateEvent;
import com.cobblemon.mod.common.api.events.pokeball.ThrownPokeballHitEvent;
import com.cobblemon.mod.common.api.events.pokemon.PokemonCapturedEvent;
import com.cobblemon.mod.common.api.pokemon.PokemonSpecies;
import com.cobblemon.mod.common.api.pokemon.stats.Stat;
import com.cobblemon.mod.common.api.pokemon.stats.Stats;
import com.cobblemon.mod.common.api.storage.party.PlayerPartyStore;
import com.cobblemon.mod.common.battles.ActiveBattlePokemon;
import com.cobblemon.mod.common.battles.BattleFormat;
import com.cobblemon.mod.common.battles.BattleRegistry;
import com.cobblemon.mod.common.battles.BattleSide;
import com.cobblemon.mod.common.battles.BattleStartResult;
import com.cobblemon.mod.common.battles.actor.PlayerBattleActor;
import com.cobblemon.mod.common.battles.actor.PokemonBattleActor;
import com.cobblemon.mod.common.battles.ai.StrongBattleAI;
import com.cobblemon.mod.common.battles.pokemon.BattlePokemon;
import com.cobblemon.mod.common.entity.pokeball.EmptyPokeBallEntity;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.net.messages.client.battle.BattleHealthChangePacket;
import com.cobblemon.mod.common.pokemon.FormData;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.cobblemon.mod.common.pokemon.PokemonStats;
import com.cobblemon.mod.common.pokemon.Species;
import com.cobblemon.mod.common.pokemon.properties.UncatchableProperty;
import com.cobblemon.mod.common.util.PlayerExtensionsKt;
import com.mojang.authlib.GameProfile;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.class_124;
import net.minecraft.class_1259;
import net.minecraft.class_1297;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2487;
import net.minecraft.class_2561;
import net.minecraft.class_268;
import net.minecraft.class_2960;
import net.minecraft.class_2995;
import net.minecraft.class_3213;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3419;
import net.minecraft.class_3966;
import net.minecraft.class_4048;
import net.minecraft.class_5250;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.*;

public class WorldBossManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("LegendaryWorldBoss");
    private static final String NBT_BOSS_ID = "lwb_boss_id";
    private static final String NBT_BOSS_PHASE = "lwb_boss_phase";

    private static final class_124 GOLD = class_124.method_533("gold");
    private static final class_124 YELLOW = class_124.method_533("yellow");
    private static final class_124 RED = class_124.method_533("red");
    private static final class_124 DARK_RED = class_124.method_533("dark_red");
    private static final class_124 GREEN = class_124.method_533("green");
    private static final class_124 AQUA = class_124.method_533("aqua");
    private static final class_124 LIGHT_PURPLE = class_124.method_533("light_purple");
    private static final class_124 DARK_PURPLE = class_124.method_533("dark_purple");
    private static final class_124 GRAY = class_124.method_533("gray");
    private static final class_124 WHITE = class_124.method_533("white");
    private static final class_124 BOLD = class_124.method_533("bold");

    private static final String TEAM_RED_AURA = "lwb_aura_red";
    private static final String TEAM_DARK_RED_AURA = "lwb_aura_darkred";
    private static final String TEAM_GREEN_AURA = "lwb_aura_green";

    private static final Despawner<PokemonEntity> NEVER_DESPAWN = new Despawner<>() {
        @Override
        public void beginTracking(PokemonEntity entity) {}

        @Override
        public boolean shouldDespawn(PokemonEntity entity) {
            return false;
        }
    };

    private static final Stats[] PERMANENT_STATS = new Stats[]{
        Stats.HP, Stats.ATTACK, Stats.DEFENCE, Stats.SPECIAL_ATTACK, Stats.SPECIAL_DEFENCE, Stats.SPEED
    };

    private static final Function1<PokemonEntity, Unit> NOOP_ENTITY_POST_OP = pe -> Unit.INSTANCE;

    private record ActiveCoopBattle(PokemonBattle battle, UUID playerUuid, String playerName) {}

    private static Method POKEBALL_ON_HIT_ENTITY;
    private static Field POKEMON_STATS_MAP_FIELD;
    static {
        try {
            POKEBALL_ON_HIT_ENTITY = EmptyPokeBallEntity.class.getDeclaredMethod("method_7454", class_3966.class);
            POKEBALL_ON_HIT_ENTITY.setAccessible(true);
        } catch (Throwable t) {
            LOGGER.warn("[LegendaryWorldBoss] Could not reflect EmptyPokeBallEntity.onHitEntity: {}", t.getMessage());
        }
        try {
            POKEMON_STATS_MAP_FIELD = PokemonStats.class.getDeclaredField("stats");
            POKEMON_STATS_MAP_FIELD.setAccessible(true);
        } catch (Throwable t) {
            LOGGER.warn("[LegendaryWorldBoss] Could not reflect PokemonStats.stats: {}", t.getMessage());
        }
    }

    private final Path configPath;
    private final Path statePath;
    private final Random rng = new Random();

    private WorldBossConfig config;
    private BossState state;
    private MinecraftServer server;

    private class_3213 bossBar;
    private long tickCounter = 0L;

    // Concurrent Co-op battle tracking: ALL players can fight the same Boss simultaneously!
    private final Map<UUID, ActiveCoopBattle> activeBossBattles = new LinkedHashMap<>();

    // Catch phase single-throw lock (prevents 2 simultaneous throws colliding)
    private UUID captureInProgressBy = null;
    private long captureLockUntilTick = 0L;
    private boolean pendingFailedBreakoutNotice = false;
    private UUID failedCatcherUuid = null;
    private long failedCatcherNotifyTick = 0L;

    // Deferred discards & battle stops so we NEVER mutate ServerEntityManager or Showdown/BattleRegistry mid-callback!
    private final List<PokemonEntity> pendingDiscards = new ArrayList<>();
    private final List<PokemonBattle> pendingBattlesToStop = new ArrayList<>();
    private boolean pendingStunnedRespawn = false;
    private long stunnedRespawnAtTick = -1L;
    private final Queue<Long> scheduledChunkUnloadTicks = new ArrayDeque<>();

    public WorldBossManager(Path configDir) {
        this.configPath = configDir.resolve("legendary_world_boss.json");
        this.statePath = configDir.resolve("legendary_world_boss_state.json");
        this.config = WorldBossConfig.load(configPath);
        this.state = BossState.load(statePath);
    }

    public WorldBossConfig getConfig() {
        return config;
    }

    public BossState getState() {
        return state;
    }

    public int getActiveFighterCount() {
        return activeBossBattles.size();
    }

    public void reloadConfig() {
        this.config = WorldBossConfig.load(configPath);
        LOGGER.info("[LegendaryWorldBoss] Reloaded configuration.");
    }

    public void onServerStarted(MinecraftServer srv) {
        this.server = srv;
        this.config = WorldBossConfig.load(configPath);
        this.state = BossState.load(statePath);

        long now = System.currentTimeMillis();
        if (state.nextFixedSpawnAtMs <= 0L) {
            state.nextFixedSpawnAtMs = now + config.fixedSpawnIntervalMinutes * 60_000L;
        }
        if (state.nextRandomCheckAtMs <= 0L) {
            state.nextRandomCheckAtMs = now + config.randomCheckIntervalMinutes * 60_000L;
        }

        // If saved active boss already expired while server was offline, mark expired & clear
        if (state.activeBoss != null && now >= state.activeBoss.expiresAtMs) {
            state.expiredBossIds.add(state.activeBoss.bossId);
            state.activeBoss = null;
        }

        if (state.activeBoss != null) {
            // Auto-migrate legacy non-canonical speciesId (e.g. "tapu lele" -> "cobblemon:tapulele") to prevent ResourceLocationException
            Species migrated = resolveSpecies(state.activeBoss.speciesId);
            if (migrated != null) {
                state.activeBoss.speciesId = migrated.getResourceIdentifier().toString();
            }
            ensureBossBar();
            updateBossBarContent();
        }
        state.save(statePath);

        // Install Showdown Co-op Boss HP hook once Showdown is booted
        ShowdownBossBridge.ensureInstalled();
        LOGGER.info("[LegendaryWorldBoss] Ready (v2.2.9 Co-op Raid)! Pool size (Legendary/Mythical): {}", getEligibleSpecies().size());
    }

    public void onServerStopping() {
        if (bossBar != null) {
            bossBar.method_14094();
        }
        activeBossBattles.clear();
        pendingBattlesToStop.clear();
        pendingStunnedRespawn = false;
        stunnedRespawnAtTick = -1L;
        ShowdownBossBridge.clearActiveBossTarget();
        state.save(statePath);
        this.server = null;
    }

    public boolean isActiveWorldBossEntity(PokemonEntity pe) {
        if (pe == null || state.activeBoss == null) return false;
        String bossId = readBossId(pe);
        return bossId != null && bossId.equals(state.activeBoss.bossId);
    }

    public void onEntityLoaded(class_1297 entity, class_3218 level) {
        if (!(entity instanceof PokemonEntity pe)) return;
        String bossId = readBossId(pe);
        if (bossId == null) return;

        // Clean up stale/expired or superseded boss entities left in unloaded chunks
        if (state.activeBoss == null
            || !bossId.equals(state.activeBoss.bossId)
            || (state.activeBoss.entityUuid != null && !state.activeBoss.entityUuid.equals(pe.method_5667().toString()))) {
            pendingDiscards.add(pe);
            return;
        }

        // Re-assert boss properties after chunk reload (Despawner is not serialized to NBT)
        reassertBossEntityFlags(pe, state.activeBoss);
    }

    public void onPlayerJoin(class_3222 player) {
        if (state.activeBoss == null) return;
        BossState.ActiveBoss b = state.activeBoss;
        long remainSec = Math.max(0L, (b.expiresAtMs - System.currentTimeMillis()) / 1000L);
        if (b.phase == BossState.Phase.BATTLE) {
            player.method_43496(literal("★ [WORLD BOSS] ", GOLD, BOLD)
                .method_10852(literal(b.displayName + " Lv." + b.level, b.isMythical ? LIGHT_PURPLE : GOLD, BOLD))
                .method_10852(literal(" đang xuất hiện tại ", YELLOW))
                .method_10852(literal("(" + b.spawnX + ", " + b.spawnY + ", " + b.spawnZ + ")", AQUA, BOLD))
                .method_10852(literal(" [" + b.biomeName + "] | HP: " + b.currentHp + "/" + b.maxHp + " | Còn " + formatTime(remainSec), GRAY)));
        } else {
            player.method_43496(literal("✦ [WORLD BOSS - BẮT NGAY!] ", GREEN, BOLD)
                .method_10852(literal(b.displayName + " Lv." + b.level, LIGHT_PURPLE, BOLD))
                .method_10852(literal(" đang CHOÁNG tại ", YELLOW))
                .method_10852(literal("(" + b.spawnX + ", " + b.spawnY + ", " + b.spawnZ + ")", AQUA, BOLD))
                .method_10852(literal(" — Ném bóng bắt (tối đa 1 con/người, còn " + formatTime(remainSec) + ")!", GREEN)));
        }
    }

    public void onServerTick(MinecraftServer srv) {
        this.server = srv;
        tickCounter++;

        // Safely drain any stale boss entities queued during chunk/entity load
        if (!pendingDiscards.isEmpty()) {
            List<PokemonEntity> copy = new ArrayList<>(pendingDiscards);
            pendingDiscards.clear();
            for (PokemonEntity pe : copy) {
                try {
                    if (!pe.method_31481()) {
                        removeEntityFromAuraTeam(pe.method_5820());
                        pe.method_31472();
                    }
                } catch (Throwable t) {
                    LOGGER.warn("[LegendaryWorldBoss] Pending discard warning: {}", t.getMessage());
                }
            }
        }

        // Safely close deferred Co-op teammate battles OUTSIDE BattleEnded/BattleVictory/Showdown callbacks!
        drainPendingBattleStops();

        // Unload unused chunks after Boss finishes / is cleared (+5s and +30s once players warp home)
        while (!scheduledChunkUnloadTicks.isEmpty() && tickCounter >= scheduledChunkUnloadTicks.peek()) {
            scheduledChunkUnloadTicks.poll();
            unloadUnusedChunksAfterBoss(srv);
        }

        // Safely spawn/refresh stunned catchable boss after all co-op battles have closed cleanly
        if (pendingStunnedRespawn && tickCounter >= stunnedRespawnAtTick) {
            pendingStunnedRespawn = false;
            stunnedRespawnAtTick = -1L;
            if (state.activeBoss != null && state.activeBoss.phase == BossState.Phase.CATCHABLE) {
                try {
                    spawnOrRefreshStunnedBossEntity(state.activeBoss);
                } catch (Throwable t) {
                    LOGGER.error("[LegendaryWorldBoss] Failed spawning stunned Boss entity (server protected from crash!)", t);
                }
            }
        }

        if (!config.enabled) return;

        // Periodically check Showdown hook installation if Showdown booted late
        if (tickCounter == 40) {
            ShowdownBossBridge.ensureInstalled();
        }

        // Every tick: guarantee Poké Balls thrown from INSIDE a giant Boss hitbox still register cleanly!
        if (state.activeBoss != null) {
            try {
                checkInsideHitboxPokeBalls(srv, state.activeBoss);
            } catch (Throwable t) {
                LOGGER.warn("[LegendaryWorldBoss] Inside-hitbox PokéBall check warning: {}", t.getMessage());
            }
        }

        // Every 10 ticks (0.5s): pull real-time shared Boss HP across ALL concurrent Co-op player battles
        if (tickCounter % 10 == 0 && state.activeBoss != null && state.activeBoss.phase == BossState.Phase.BATTLE && !activeBossBattles.isEmpty()) {
            try {
                syncBattleProgressFromShowdown(null);
            } catch (Throwable t) {
                LOGGER.warn("[LegendaryWorldBoss] Sync battle progress warning: {}", t.getMessage());
            }
        }

        // Handle delayed failed-throw notification & release capture lock
        if (pendingFailedBreakoutNotice && tickCounter >= failedCatcherNotifyTick) {
            pendingFailedBreakoutNotice = false;
            if (failedCatcherUuid != null) {
                class_3222 p = srv.method_3760().method_14602(failedCatcherUuid);
                if (p != null && state.activeBoss != null) {
                    if (config.maxThrowsPerPlayer > 0) {
                        p.method_43496(literal("💔 ", RED, BOLD)
                            .method_10852(literal(state.activeBoss.displayName + " đã thoát khỏi bóng! ", RED))
                            .method_10852(literal("Bạn đã dùng hết lượt ném bóng cho đợt Boss này.", GRAY)));
                    } else {
                        p.method_43496(literal("💨 ", YELLOW, BOLD)
                            .method_10852(literal(state.activeBoss.displayName + " đã thoát khỏi bóng! ", YELLOW))
                            .method_10852(literal("Bạn vẫn có thể ném bóng tiếp trong thời gian CHOÁNG!", WHITE)));
                    }
                    p.method_17356(class_3417.field_15008, class_3419.field_15248, 1.0f, 0.85f);
                }
            }
            failedCatcherUuid = null;
            captureInProgressBy = null;
        }
        if (captureInProgressBy != null && tickCounter >= captureLockUntilTick) {
            captureInProgressBy = null;
        }

        // Once per second (20 ticks): scheduler, timers, boss bar, entity sync
        if (tickCounter % 20 == 0) {
            try {
                tickOncePerSecond(srv);
            } catch (Throwable t) {
                LOGGER.error("[LegendaryWorldBoss] Error in tickOncePerSecond (server protected from crash!)", t);
            }
        }
    }

    private void drainPendingBattleStops() {
        if (pendingBattlesToStop.isEmpty()) return;
        List<PokemonBattle> copy = new ArrayList<>(pendingBattlesToStop);
        pendingBattlesToStop.clear();
        for (PokemonBattle battle : copy) {
            try {
                if (battle != null && !battle.getEnded() && BattleRegistry.getBattle(battle.getBattleId()) != null) {
                    battle.stop();
                }
            } catch (Throwable t) {
                LOGGER.warn("[LegendaryWorldBoss] Deferred battle.stop() warning: {}", t.getMessage());
            }
        }
    }

    private void tickOncePerSecond(MinecraftServer srv) {
        long now = System.currentTimeMillis();
        int onlineCount = srv.method_3760().method_14571().size();

        if (state.activeBoss != null) {
            BossState.ActiveBoss b = state.activeBoss;
            long remainMs = b.expiresAtMs - now;

            // Prune any ended battles defensively
            activeBossBattles.entrySet().removeIf(e -> e.getValue().battle().getEnded());

            // Expiration check
            if (remainMs <= 0L) {
                if (b.phase == BossState.Phase.BATTLE) {
                    expireBattleBoss(b);
                } else {
                    finishCatchPhase(b);
                }
                return;
            }

            // Reminders
            if (config.announceReminders) {
                if (b.phase == BossState.Phase.BATTLE) {
                    if (!b.reminded15m && remainMs <= 15 * 60_000L && remainMs > 5 * 60_000L) {
                        b.reminded15m = true;
                        broadcast(literal("⏰ [WORLD BOSS] ", GOLD, BOLD)
                            .method_10852(literal(b.displayName + " Lv." + b.level, YELLOW, BOLD))
                            .method_10852(literal(" chỉ còn ", WHITE))
                            .method_10852(literal("15 phút", RED, BOLD))
                            .method_10852(literal(" tại (" + b.spawnX + ", " + b.spawnY + ", " + b.spawnZ + ")! HP còn: " + b.currentHp + "/" + b.maxHp, GRAY)));
                    } else if (!b.reminded5m && remainMs <= 5 * 60_000L) {
                        b.reminded5m = true;
                        broadcast(literal("⏰ [WORLD BOSS] ", RED, BOLD)
                            .method_10852(literal(b.displayName + " Lv." + b.level, GOLD, BOLD))
                            .method_10852(literal(" sắp biến mất sau ", WHITE))
                            .method_10852(literal("5 phút", RED, BOLD))
                            .method_10852(literal(" tại (" + b.spawnX + ", " + b.spawnY + ", " + b.spawnZ + ")!", GRAY)));
                    }
                } else {
                    if (!b.reminded1mCatch && remainMs <= 60_000L) {
                        b.reminded1mCatch = true;
                        broadcast(literal("⏰ [WORLD BOSS] ", GREEN, BOLD)
                            .method_10852(literal("Chỉ còn 1 phút để ném bóng bắt " + b.displayName + " tại (" + b.spawnX + ", " + b.spawnY + ", " + b.spawnZ + ")!", YELLOW)));
                    }
                }
            }

            // Re-assert flags, tether flying Bosses near ground, & sync ground anchor if chunk is loaded
            class_3218 overworld = srv.method_30002();
            PokemonEntity pe = findActiveBossEntity(overworld, b);
            if (pe != null) {
                reassertBossEntityFlags(pe, b);
                if (b.phase == BossState.Phase.BATTLE) {
                    b.spawnX = (int) Math.floor(pe.method_23317());
                    b.spawnZ = (int) Math.floor(pe.method_23321());
                    // Only update ground anchor Y when standing on solid ground so flying bosses never drag spawnY into the sky
                    if (pe.method_24828()) {
                        b.spawnY = (int) Math.floor(pe.method_23318());
                    } else if (pe.method_23318() > b.spawnY + 14.0) {
                        // Tether high-flying Legendaries (Rayquaza, Lugia, Ho-Oh...) back near player reach
                        pe.method_5808(pe.method_23317(), b.spawnY + 2.0, pe.method_23321(), pe.method_36454(), 0f);
                        pe.method_18800(0.0, -0.1, 0.0);
                    } else if (pe.method_23318() > b.spawnY + 8.0) {
                        class_243 vel = pe.method_18798();
                        pe.method_18800(vel.field_1352, Math.min(vel.field_1351, -0.35), vel.field_1350);
                    }
                }
            }

            // Update Boss Bar for players in range
            updateBossBarPlayers(srv, b);
            updateBossBarContent();
            return;
        }

        // No active Boss: check Fixed 6h schedule and Random 1h check
        if (now >= state.nextFixedSpawnAtMs) {
            if (onlineCount >= config.minPlayersOnline) {
                state.nextFixedSpawnAtMs = now + config.fixedSpawnIntervalMinutes * 60_000L;
                spawnWorldBoss(null, null, null, null, null, false);
                return;
            } else {
                state.nextFixedSpawnAtMs = now + 60_000L;
                state.save(statePath);
            }
        }

        if (now >= state.nextRandomCheckAtMs) {
            state.nextRandomCheckAtMs = now + config.randomCheckIntervalMinutes * 60_000L;
            if (onlineCount >= config.minPlayersOnline && rng.nextDouble() < config.randomSpawnChance) {
                spawnWorldBoss(null, null, null, null, null, true);
                return;
            }
            state.save(statePath);
        }
    }

    // ==================== SIMULTANEOUS CO-OP CHALLENGE ====================

    /**
     * Entry point for `/wb fight` (no OP needed) — lets any nearby player rush straight into the Co-op Boss fight!
     */
    public boolean joinActiveBossBattle(class_3222 player) {
        if (server == null || player == null || state.activeBoss == null) {
            if (player != null) {
                player.method_43496(literal("Hiện không có World Boss nào đang hoạt động.", RED));
            }
            return false;
        }
        BossState.ActiveBoss b = state.activeBoss;
        if (b.phase == BossState.Phase.CATCHABLE) {
            player.method_43496(literal("✦ World Boss đã bị hạ và đang CHOÁNG! ", GREEN, BOLD)
                .method_10852(literal("Hãy ném Poké Ball để bắt trong " + config.catchPhaseDurationMinutes + " phút (mỗi người bắt tối đa 1 con)!", YELLOW)));
            return false;
        }
        class_3218 overworld = server.method_30002();
        if (player.method_37908() != overworld) {
            player.method_43496(literal("✖ World Boss đang ở Overworld tại (" + b.spawnX + ", " + b.spawnY + ", " + b.spawnZ + ")!", RED));
            return false;
        }
        double distSq = player.method_5649(b.spawnX + 0.5, b.spawnY + 0.5, b.spawnZ + 0.5);
        if (distSq > 96.0 * 96.0) {
            int dist = (int) Math.round(Math.sqrt(distSq));
            player.method_43496(literal("✖ Bạn đang cách World Boss " + dist + " block! Hãy lại gần trong phạm vi 96 block tại ("
                + b.spawnX + ", " + b.spawnY + ", " + b.spawnZ + ") rồi bấm R hoặc gõ /wb fight.", RED));
            return false;
        }
        PokemonEntity pe = findActiveBossEntity(overworld, b);
        if (pe == null || !pe.method_5805() || pe.method_31481()) {
            player.method_43496(literal("✖ Đang tải khu vực World Boss, hãy tiến lại gần thêm vài bước rồi thử lại!", YELLOW));
            return false;
        }
        handleBossBattleChallenge(player, pe, null);
        return true;
    }

    /**
     * Handles simultaneous Co-op battle entry for ANY number of players pressing R at the World Boss
     * (intercepted via ChallengeHandlerMixin) or calling /wb fight — ZERO waiting in line!
     */
    public void handleBossBattleChallenge(class_3222 player, PokemonEntity bossEntity, UUID selectedPokemonUuid) {
        if (server == null || player == null || bossEntity == null || state.activeBoss == null) return;
        BossState.ActiveBoss b = state.activeBoss;

        // Verify entity matches active Boss
        if (!b.bossId.equals(readBossId(bossEntity))) return;

        // Block fighting during Catchable Stunned phase!
        if (b.phase == BossState.Phase.CATCHABLE) {
            player.method_43496(literal("✦ World Boss đã bị hạ và đang CHOÁNG! ", GREEN, BOLD)
                .method_10852(literal("Hãy ném Poké Ball để bắt trong " + config.catchPhaseDurationMinutes + " phút (mỗi người bắt tối đa 1 con)!", YELLOW)));
            player.method_17356(class_3417.field_15008, class_3419.field_15248, 0.8f, 1.1f);
            return;
        }

        // Generous 72-block reach measured to the OUTER SURFACE of the Boss's giant AABB (works from underneath & afar!)
        double surfaceDistSq = bossEntity.method_5829().method_49271(player.method_33571());
        if (surfaceDistSq > 72.0 * 72.0) {
            player.method_43496(literal("✖ Bạn đang đứng quá xa World Boss! Hãy lại gần hơn một chút rồi bấm R hoặc /wb fight.", YELLOW));
            return;
        }

        // Player already in a battle
        if (BattleRegistry.getBattleByParticipatingPlayer(player) != null) {
            player.method_43496(literal("⚔ [WORLD BOSS] Bạn đang trong trận đấu rồi!", YELLOW));
            return;
        }

        // Build player's battle team (auto-select first conscious Pokémon if selected slot is null/fainted)
        PlayerPartyStore party = PlayerExtensionsKt.party(player);
        UUID leadUuid = resolveConsciousLeadUuid(party, selectedPokemonUuid);
        if (leadUuid == null) {
            player.method_43496(literal("✖ [WORLD BOSS] Toàn bộ Pokémon trong đội hình của bạn đã kiệt sức! Hãy hồi máu trước khi vào đánh tiếp.", RED));
            return;
        }

        List<BattlePokemon> playerTeam = new ArrayList<>(party.toBattleTeam(false, false, leadUuid));
        playerTeam.removeIf(bp -> bp.getHealth() <= 0);
        if (playerTeam.isEmpty()) {
            player.method_43496(literal("✖ [WORLD BOSS] Bạn không có Pokémon nào có thể chiến đấu!", RED));
            return;
        }

        for (BattlePokemon bp : playerTeam) {
            if (bp.getEntity() != null && bp.getEntity().isBusy()) {
                player.method_43496(literal("⏳ [WORLD BOSS] Pokémon của bạn đang bận, hãy thử lại sau 1 giây!", YELLOW));
                return;
            }
        }

        PlayerBattleActor playerActor = new PlayerBattleActor(player.method_5667(), playerTeam);

        // Concurrent-safe Boss Actor (proven Cobblemon pattern: empty postBattlePokemonOps & no-op postBattleEntityOps
        // so one player fleeing/wiping NEVER despawns or breaks the Boss for teammates still fighting!)
        Pokemon bossMon = bossEntity.getPokemon();
        BattlePokemon battleBoss = new BattlePokemon(
            bossMon,
            bossMon,
            Collections.emptyList(),
            Collections.singletonList(NOOP_ENTITY_POST_OP)
        );
        PokemonBattleActor bossActor = new PokemonBattleActor(
            UUID.randomUUID(),
            battleBoss,
            64.0f,
            new StrongBattleAI(5)
        );

        BattleStartResult result = BattleRegistry.startBattle(
            BattleFormat.Companion.getGEN_9_SINGLES(),
            new BattleSide(playerActor),
            new BattleSide(bossActor),
            true
        );

        result.ifErrored(err -> {
            player.method_43496(literal("✖ [WORLD BOSS] Không thể vào trận lúc này, hãy thử lại sau 1 giây!", RED));
            LOGGER.warn("[LegendaryWorldBoss] Co-op battle start errored for {}: {}", player.method_5477().getString(), err);
            return Unit.INSTANCE;
        });
    }

    /**
     * Called by SendOutPokemonHandlerMixin when a player presses R and the client raycast missed
     * (e.g., player is standing directly UNDERNEATH / INSIDE a giant x5..x25 Boss's AABB, or >16 blocks away looking up at it).
     * Holding Shift + R bypasses this so players can still send out a normal/rideable Pokémon underneath the Boss.
     */
    public boolean tryInterceptSendOutForBoss(class_3222 player, int slot) {
        if (server == null || player == null || state.activeBoss == null) return false;
        BossState.ActiveBoss b = state.activeBoss;
        if (b.phase != BossState.Phase.BATTLE) return false;
        if (player.method_5715()) return false; // Shift + R = normal send out
        if (BattleRegistry.getBattleByParticipatingPlayer(player) != null) return false;

        class_3218 overworld = server.method_30002();
        if (player.method_37908() != overworld) return false;

        PokemonEntity pe = findActiveBossEntity(overworld, b);
        if (pe == null || !pe.method_5805() || pe.method_31481()) return false;

        class_243 eyePos = player.method_33571();
        class_238 bb = pe.method_5829();

        // Fast outer-surface range gate (72 blocks from the Boss's scaled bounding box)
        if (bb.method_49271(eyePos) > 72.0 * 72.0) return false;

        // 1. Standing INSIDE or directly UNDERNEATH the giant Boss looking ahead/up (pitch <= 35 deg)
        class_238 underAndInside = new class_238(
            bb.field_1323 - 4.0, Math.min(bb.field_1322, b.spawnY) - 6.0, bb.field_1321 - 4.0,
            bb.field_1320 + 4.0, bb.field_1325 + 4.0, bb.field_1324 + 4.0
        );
        boolean insideOrUnder = underAndInside.method_1006(eyePos) && player.method_36455() <= 35.0f;

        // 2. Standing OUTSIDE looking up/at any part of the giant Boss from up to 72 blocks away
        class_243 look = player.method_5720();
        class_243 rayEnd = eyePos.method_1031(look.field_1352 * 72.0, look.field_1351 * 72.0, look.field_1350 * 72.0);
        boolean lookingAtBoss = bb.method_1014(3.0).method_992(eyePos, rayEnd).isPresent();

        if (!insideOrUnder && !lookingAtBoss) return false;

        UUID selectedUuid = null;
        if (slot >= 0 && slot < 6) {
            Pokemon chosen = PlayerExtensionsKt.party(player).get(slot);
            if (chosen != null) selectedUuid = chosen.getUuid();
        }
        handleBossBattleChallenge(player, pe, selectedUuid);
        return true;
    }

    private UUID resolveConsciousLeadUuid(PlayerPartyStore party, UUID requested) {
        if (requested != null) {
            Pokemon sel = party.get(requested);
            if (sel != null && sel.getCurrentHealth() > 0 && !sel.isFainted()) {
                return sel.getUuid();
            }
        }
        for (int i = 0; i < 6; i++) {
            Pokemon p = party.get(i);
            if (p != null && p.getCurrentHealth() > 0 && !p.isFainted()) {
                return p.getUuid();
            }
        }
        return null;
    }

    // ==================== SPAWNING ====================

    public List<Species> getEligibleSpecies() {
        List<Species> list = new ArrayList<>();
        Set<String> blacklist = new HashSet<>();
        for (String s : config.blacklistSpecies) {
            if (s != null) blacklist.add(s.toLowerCase(Locale.ROOT).trim());
        }
        for (Species sp : PokemonSpecies.getImplemented()) {
            String keyName = sp.getName().toLowerCase(Locale.ROOT);
            String keyPath = sp.getResourceIdentifier().method_12832().toLowerCase(Locale.ROOT);
            String keyFull = sp.getResourceIdentifier().toString().toLowerCase(Locale.ROOT);
            if (blacklist.contains(keyName) || blacklist.contains(keyPath) || blacklist.contains(keyFull)) continue;
            Set<String> labels = sp.getLabels();
            boolean match = (config.includeLegendary && labels.contains("legendary"))
                || (config.includeMythical && labels.contains("mythical"))
                || (config.includeUltraBeast && labels.contains("ultra_beast"))
                || (config.includeParadox && labels.contains("paradox"));
            if (match) {
                list.add(sp);
            }
        }
        return list;
    }

    public boolean isAlreadyLargeSpecies(Species species) {
        if (species == null) return false;
        try {
            FormData form = species.getStandardForm();
            class_4048 hb = form.getHitbox();
            float nativeMax = Math.max(hb.comp_2185(), hb.comp_2186()) * form.getBaseScale();
            return nativeMax >= config.largePokemonSizeThreshold;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public float computeScaleForHpMultiplier(Species species, int hpMult) {
        boolean large = isAlreadyLargeSpecies(species);
        float minS = large ? config.minLargeBossScale : config.minBossScale;
        float maxS = large ? config.maxLargeBossScale : config.maxBossScale;
        if (config.maxHpMultiplier <= config.minHpMultiplier) {
            return minS;
        }
        double ratio = (double) (hpMult - config.minHpMultiplier) / (double) (config.maxHpMultiplier - config.minHpMultiplier);
        ratio = Math.max(0.0, Math.min(1.0, ratio));
        float raw = (float) (minS + ratio * (maxS - minS));
        return Math.round(raw * 10.0f) / 10.0f;
    }

    public BossState.ActiveBoss spawnWorldBoss(
        String requestedSpeciesName,
        Integer requestedLevel,
        Integer requestedHpMult,
        Float requestedScale,
        SafeLocationFinder.SpawnSpot overrideSpot,
        boolean isRandomSpawn
    ) {
        if (server == null) return null;
        if (state.activeBoss != null) {
            clearActiveBoss(false);
        }

        Species species;
        if (requestedSpeciesName != null && !requestedSpeciesName.isEmpty()) {
            species = resolveSpecies(requestedSpeciesName);
            if (species == null) {
                return null;
            }
        } else {
            List<Species> pool = getEligibleSpecies();
            if (pool.isEmpty()) {
                LOGGER.warn("[LegendaryWorldBoss] No eligible Legendary/Mythical species implemented!");
                return null;
            }
            species = pool.get(rng.nextInt(pool.size()));
        }

        int level = (requestedLevel != null)
            ? Math.max(1, Math.min(100, requestedLevel))
            : config.minLevel + rng.nextInt(Math.max(1, config.maxLevel - config.minLevel + 1));

        // Roll HP multiplier in [minHpMultiplier, maxHpMultiplier] (20..50)
        int hpMult = (requestedHpMult != null)
            ? Math.max(1, Math.min(100, requestedHpMult))
            : config.minHpMultiplier + rng.nextInt(Math.max(1, config.maxHpMultiplier - config.minHpMultiplier + 1));

        // Smart proportional scale: already-large Legendaries cap at x2.5..x5, smaller species scale x4..x10!
        float rolledScale = (requestedScale != null)
            ? Math.max(1.0f, Math.min(30.0f, requestedScale))
            : computeScaleForHpMultiplier(species, hpMult);

        int durationMins = (hpMult >= config.highHpThresholdMultiplier)
            ? config.highHpBattleDurationMinutes
            : config.battleDurationMinutes;

        class_3218 overworld = server.method_30002();
        SafeLocationFinder.SpawnSpot spot = (overrideSpot != null)
            ? overrideSpot
            : SafeLocationFinder.findSafeOverworldSpot(overworld, config.minCoord, config.maxCoord, rng);

        BossState.ActiveBoss boss = new BossState.ActiveBoss();
        boss.bossId = UUID.randomUUID().toString();
        boss.speciesId = species.getResourceIdentifier().toString();
        boss.displayName = species.getTranslatedName().getString();
        if (boss.displayName == null || boss.displayName.isEmpty()) {
            boss.displayName = species.getName();
        }
        boss.formName = species.getStandardForm().getName();
        boss.level = level;
        boss.isMythical = species.getLabels().contains("mythical");
        boss.bossShiny = rng.nextDouble() < config.rewardShinyChance;
        boss.isRandomSpawn = isRandomSpawn;
        boss.spawnX = spot.x();
        boss.spawnY = spot.y();
        boss.spawnZ = spot.z();
        boss.biomeName = spot.biomeName();
        boss.phase = BossState.Phase.BATTLE;
        boss.hpMultiplier = hpMult;
        boss.bossScale = rolledScale;
        boss.battleDurationMinutes = durationMins;
        boss.spawnedAtMs = System.currentTimeMillis();
        boss.expiresAtMs = boss.spawnedAtMs + durationMins * 60_000L;

        int verifiedBattleEvTotal = 0;
        int verifiedSavedEvTotal = 0;

        int cx = spot.x() >> 4;
        int cz = spot.z() >> 4;
        boolean forcedByUs = false;
        try {
            forcedByUs = overworld.method_17988(cx, cz, true);
            PokemonEntity entity = createBossEntity(overworld, species, boss, true);

            if (config.bossFullStatsEV252All) {
                verifiedBattleEvTotal = applyFullBossEVs252All(entity.getPokemon());
                restoreLegalBossEVs(entity.getPokemon());
                verifiedSavedEvTotal = entity.getPokemon().getEvs().total();
            } else {
                verifiedBattleEvTotal = entity.getPokemon().getEvs().total();
                verifiedSavedEvTotal = verifiedBattleEvTotal;
            }

            boss.entityUuid = entity.method_5667().toString();
            boss.pokemonUuid = entity.getPokemon().getUuid().toString();
            boss.baseMaxHp = Math.max(1, entity.getPokemon().getMaxHealth());
            boss.maxHp = boss.baseMaxHp * boss.hpMultiplier;
            boss.currentHp = boss.maxHp;
            // CRITICAL: set state.activeBoss BEFORE addFreshEntity so ServerEntityEvents.ENTITY_LOAD recognizes it!
            state.activeBoss = boss;
            reassertBossEntityFlags(entity, boss);
            overworld.method_8649(entity);
        } finally {
            if (forcedByUs) {
                overworld.method_17988(cx, cz, false);
            }
        }

        activeBossBattles.clear();
        captureInProgressBy = null;
        state.save(statePath);

        ensureBossBar();
        updateBossBarContent();
        updateBossBarPlayers(server, boss);
        announceBossSpawn(boss);

        LOGGER.info("[LegendaryWorldBoss] Spawned {} Lv.{} ({} HP, x{}, scale x{}, duration {}m, battleEV={}, savedEV={}) at ({}, {}, {}) [{}]",
            boss.displayName, boss.level, boss.maxHp, boss.hpMultiplier, formatScale(boss.bossScale),
            boss.battleDurationMinutes, verifiedBattleEvTotal, verifiedSavedEvTotal,
            boss.spawnX, boss.spawnY, boss.spawnZ, boss.biomeName);
        return boss;
    }

    private PokemonEntity createBossEntity(class_3218 overworld, Species species, BossState.ActiveBoss boss, boolean battlePhase) {
        Pokemon pokemon = species.create(boss.level);
        pokemon.setNickname(null);
        pokemon.setShiny(boss.bossShiny);
        pokemon.setScaleModifier(battlePhase ? boss.bossScale : config.catchPhaseScale);

        if (battlePhase) {
            for (Stats st : PERMANENT_STATS) {
                pokemon.setIV(st, 31);
            }
            restoreLegalBossEVs(pokemon);
        } else {
            clearAllEVs(pokemon);
        }
        pokemon.heal();

        UncatchableProperty.INSTANCE.catchable().apply(pokemon);

        class_2487 tag = pokemon.getPersistentData();
        tag.method_10582(NBT_BOSS_ID, boss.bossId);
        tag.method_10582(NBT_BOSS_PHASE, battlePhase ? "BATTLE" : "CATCHABLE");

        PokemonEntity entity = new PokemonEntity(overworld, pokemon, CobblemonEntities.POKEMON);
        entity.method_5808(boss.spawnX + 0.5, boss.spawnY + 0.1, boss.spawnZ + 0.5, 0f, 0f);
        entity.method_18382();
        reassertBossEntityFlags(entity, boss);
        return entity;
    }

    @SuppressWarnings("unchecked")
    private int applyFullBossEVs252All(Pokemon pokemon) {
        if (pokemon == null) return 0;
        if (POKEMON_STATS_MAP_FIELD != null) {
            try {
                Map<Stat, Integer> map = (Map<Stat, Integer>) POKEMON_STATS_MAP_FIELD.get(pokemon.getEvs());
                if (map != null) {
                    for (Stats st : PERMANENT_STATS) {
                        map.put(st, 252);
                    }
                    return pokemon.getEvs().total();
                }
            } catch (Throwable t) {
                LOGGER.warn("[LegendaryWorldBoss] Reflection EV252x6 failed, falling back to 510 EVs: {}", t.getMessage());
            }
        }
        pokemon.setEV(Stats.HP, 252);
        pokemon.setEV(Stats.ATTACK, 252);
        pokemon.setEV(Stats.SPEED, 6);
        return pokemon.getEvs().total();
    }

    @SuppressWarnings("unchecked")
    private void restoreLegalBossEVs(Pokemon pokemon) {
        if (pokemon == null) return;
        if (POKEMON_STATS_MAP_FIELD != null) {
            try {
                Map<Stat, Integer> map = (Map<Stat, Integer>) POKEMON_STATS_MAP_FIELD.get(pokemon.getEvs());
                if (map != null) {
                    for (Stats st : PERMANENT_STATS) {
                        map.put(st, st == Stats.HP ? 252 : 0);
                    }
                    return;
                }
            } catch (Throwable ignored) {}
        }
        for (Stats st : PERMANENT_STATS) {
            pokemon.setEV(st, 0);
        }
        pokemon.setEV(Stats.HP, 252);
    }

    @SuppressWarnings("unchecked")
    private void clearAllEVs(Pokemon pokemon) {
        if (pokemon == null) return;
        if (POKEMON_STATS_MAP_FIELD != null) {
            try {
                Map<Stat, Integer> map = (Map<Stat, Integer>) POKEMON_STATS_MAP_FIELD.get(pokemon.getEvs());
                if (map != null) {
                    for (Stats st : PERMANENT_STATS) {
                        map.put(st, 0);
                    }
                    return;
                }
            } catch (Throwable ignored) {}
        }
        for (Stats st : PERMANENT_STATS) {
            pokemon.setEV(st, 0);
        }
    }

    private void checkInsideHitboxPokeBalls(MinecraftServer srv, BossState.ActiveBoss b) {
        if (POKEBALL_ON_HIT_ENTITY == null) return;
        class_3218 overworld = srv.method_30002();
        PokemonEntity pe = findActiveBossEntity(overworld, b);
        if (pe == null || !pe.method_5805() || pe.method_31481()) return;

        class_238 box = pe.method_5829().method_1014(0.6);
        List<class_1297> hits = overworld.method_8333(pe, box, e ->
            e instanceof EmptyPokeBallEntity ball
            && !ball.method_31481()
            && ball.getCaptureState() == EmptyPokeBallEntity.CaptureState.NOT
        );
        for (class_1297 e : hits) {
            EmptyPokeBallEntity ball = (EmptyPokeBallEntity) e;
            if (ball.getCaptureState() != EmptyPokeBallEntity.CaptureState.NOT || ball.method_31481()) continue;
            try {
                POKEBALL_ON_HIT_ENTITY.invoke(ball, new class_3966(pe, ball.method_19538()));
            } catch (Throwable t) {
                LOGGER.warn("[LegendaryWorldBoss] Error invoking inside-hitbox PokéBall hit: {}", t.getMessage());
            }
        }
    }

    private void reassertBossEntityFlags(PokemonEntity entity, BossState.ActiveBoss boss) {
        entity.setDespawner(NEVER_DESPAWN);
        entity.method_5971(); // setPersistenceRequired
        entity.method_5684(true); // setInvulnerable
        entity.method_5834(true); // setGlowingTag
        assignAuraGlowTeam(entity, boss);

        // NEVER call entity.method_5665() (setCustomName) on ANY Boss entity (Battle or Catchable),
        // because Cobblemon's PokemonEntity.setCustomName() directly overwrites pokemon.nickname!
        // All Boss name / HP / countdown info is displayed cleanly on the Boss Bar at top of screen.
        entity.method_5880(false);
        if (entity.getPokemon() != null && entity.getPokemon().getNickname() != null) {
            entity.getPokemon().setNickname(null);
        }

        if (boss.phase == BossState.Phase.BATTLE) {
            entity.method_5977(false);
        } else {
            entity.method_5977(true);
        }
    }

    private void assignAuraGlowTeam(PokemonEntity entity, BossState.ActiveBoss boss) {
        if (server == null) return;
        try {
            class_2995 sb = server.method_3845();
            String teamName;
            class_124 teamColor;
            if (boss.phase == BossState.Phase.CATCHABLE) {
                teamName = TEAM_GREEN_AURA;
                teamColor = GREEN;
            } else if (boss.hpMultiplier >= config.highHpThresholdMultiplier) {
                teamName = TEAM_DARK_RED_AURA;
                teamColor = DARK_RED;
            } else {
                teamName = TEAM_RED_AURA;
                teamColor = RED;
            }
            class_268 team = sb.method_1153(teamName);
            if (team == null) {
                team = sb.method_1171(teamName);
            }
            team.method_1141(teamColor);
            sb.method_1172(entity.method_5820(), team);
        } catch (Throwable ignored) {}
    }

    private void removeEntityFromAuraTeam(String entityUuidStr) {
        if (server == null || entityUuidStr == null) return;
        try {
            server.method_3845().method_1195(entityUuidStr);
        } catch (Throwable ignored) {}
    }

    public static String formatScale(float scale) {
        if (Math.abs(scale - Math.round(scale)) < 0.05f) {
            return String.valueOf(Math.round(scale));
        }
        return String.format(Locale.ROOT, "%.1f", scale);
    }

    // ==================== CO-OP BATTLE EVENTS (SHARED LIVE 20x-50x HP) ====================

    public void onBattleStartedPre(BattleStartedEvent.Pre event) {
        if (state.activeBoss == null) return;
        BossState.ActiveBoss b = state.activeBoss;
        PokemonBattle battle = event.getBattle();

        BattlePokemon bossBattleMon = findBossInBattle(battle, b);
        if (bossBattleMon == null) return;

        // Block fighting during Catchable Stunned phase!
        if (b.phase == BossState.Phase.CATCHABLE) {
            event.cancel();
            class_3222 player = findPlayerInBattle(battle);
            if (player != null) {
                player.method_43496(literal("✦ World Boss đã bị hạ và đang CHOÁNG! ", GREEN, BOLD)
                    .method_10852(literal("Hãy ném Poké Ball để bắt trong " + config.catchPhaseDurationMinutes + " phút (mỗi người bắt tối đa 1 con)!", YELLOW)));
                player.method_17356(class_3417.field_15008, class_3419.field_15248, 0.8f, 1.1f);
            }
            return;
        }

        // Inject full 252 EVs on ALL 6 permanent stats right before BattleRegistry.startShowdown() packs the team!
        if (config.bossFullStatsEV252All) {
            applyFullBossEVs252All(bossBattleMon.getEffectedPokemon());
            if (bossBattleMon.getOriginalPokemon() != bossBattleMon.getEffectedPokemon()) {
                applyFullBossEVs252All(bossBattleMon.getOriginalPokemon());
            }
        }

        // Prepare Boss's visible starting HP proportional to LIVE shared Boss HP pool
        int baseMax = Math.max(1, bossBattleMon.getOriginalPokemon().getMaxHealth());
        int shownHp = (b.currentHp <= 0) ? 1 : Math.max(1, Math.min(baseMax, (int) Math.ceil((double) b.currentHp * baseMax / b.maxHp)));
        bossBattleMon.getOriginalPokemon().setCurrentHealth(shownHp);
        bossBattleMon.getEffectedPokemon().setCurrentHealth(shownHp);

        // Register/merge Boss UUIDs into shared live Showdown HP pool WITHOUT wiping teammates' live HP!
        List<String> uuids = new ArrayList<>();
        uuids.add(b.pokemonUuid);
        if (bossBattleMon.getUuid() != null) uuids.add(bossBattleMon.getUuid().toString());
        if (bossBattleMon.getOriginalPokemon().getUuid() != null) uuids.add(bossBattleMon.getOriginalPokemon().getUuid().toString());
        if (bossBattleMon.getEffectedPokemon().getUuid() != null) uuids.add(bossBattleMon.getEffectedPokemon().getUuid().toString());

        ShowdownBossBridge.registerBossTarget(b.bossId, uuids, b.currentHp, b.maxHp);

        PlayerBattleActor playerActor = findPlayerActorInBattle(battle);
        if (playerActor != null) {
            class_3222 challenger = playerActor.getEntity();
            UUID pUuid = (challenger != null) ? challenger.method_5667() : playerActor.getUuid();
            String pName = (challenger != null) ? challenger.method_5477().getString() : playerActor.getName().getString();
            activeBossBattles.put(battle.getBattleId(), new ActiveCoopBattle(battle, pUuid, pName));
            b.playerNames.put(pUuid.toString(), pName);

            int fighters = activeBossBattles.size();
            if (challenger != null) {
                challenger.method_43496(literal("⚔ [WORLD BOSS] ", GOLD, BOLD)
                    .method_10852(literal("Bạn đã xông vào đánh ", WHITE))
                    .method_10852(literal(b.displayName + " Lv." + b.level, YELLOW, BOLD))
                    .method_10852(literal(" — HP chung: ", WHITE))
                    .method_10852(literal(b.currentHp + " / " + b.maxHp + " HP", RED, BOLD))
                    .method_10852(literal(fighters > 1 ? " | Đang hội đồng: " + fighters + " người!" : " [Full 6×31 IV • Full 252 EV]!", GOLD)));
            }

            if (fighters >= 2) {
                // Let teammates know a friend just joined the simultaneous assault!
                for (ActiveCoopBattle ab : activeBossBattles.values()) {
                    if (!ab.playerUuid().equals(pUuid) && server != null) {
                        class_3222 mate = server.method_3760().method_14602(ab.playerUuid());
                        if (mate != null) {
                            mate.method_43496(literal("⚔ [HỘI ĐỒNG] ", GREEN, BOLD)
                                .method_10852(literal(pName, AQUA, BOLD))
                                .method_10852(literal(" vừa xông vào đánh " + b.displayName + " cùng bạn (" + fighters + " người đang đánh)!", YELLOW)));
                        }
                    }
                }
            }
            updateBossBarContent();
        }
    }

    public void onBattleStartedPost(BattleStartedEvent.Post event) {
        if (state.activeBoss == null) return;
        PokemonBattle battle = event.getBattle();
        BattlePokemon bossBattleMon = findBossInBattle(battle, state.activeBoss);
        if (bossBattleMon == null) return;

        // Showdown already packed 252x6 EVs -> immediately restore legal 252 HP EV on world entity for chunk NBT safety!
        restoreLegalBossEVs(bossBattleMon.getOriginalPokemon());
    }

    public void onBattleVictory(BattleVictoryEvent event) {
        if (state.activeBoss == null || state.activeBoss.phase != BossState.Phase.BATTLE) return;
        PokemonBattle battle = event.getBattle();
        if (!isTrackedBossBattle(battle)) return;

        syncBattleProgressFromShowdown(battle.getBattleId());
        if (state.activeBoss == null || state.activeBoss.phase != BossState.Phase.BATTLE) return;

        boolean playerWon = false;
        for (BattleActor winner : event.getWinners()) {
            if (winner instanceof PlayerBattleActor) {
                playerWon = true;
                break;
            }
        }
        if (playerWon) {
            state.activeBoss.currentHp = 0;
            transitionToCatchablePhase(state.activeBoss, battle.getBattleId());
        }
    }

    public void onBattleEnded(BattleEndedEvent event) {
        if (state.activeBoss == null) return;
        PokemonBattle battle = event.getBattle();
        ActiveCoopBattle endedEntry = activeBossBattles.remove(battle.getBattleId());
        if (endedEntry == null && !isTrackedBossBattle(battle)) return;

        BossState.ActiveBoss b = state.activeBoss;
        if (b.phase == BossState.Phase.BATTLE) {
            syncBattleProgressFromShowdown(battle.getBattleId());
            if (state.activeBoss != b || b.phase != BossState.Phase.BATTLE) return;

            if (b.currentHp <= 0) {
                transitionToCatchablePhase(b, battle.getBattleId());
                return;
            }

            // Player fled or got wiped: Boss stays alive for everyone else & keeps its shared remaining HP!
            if (endedEntry != null && server != null) {
                class_3222 p = server.method_3760().method_14602(endedEntry.playerUuid());
                if (p != null) {
                    int dealt = b.damageByPlayer.getOrDefault(endedEntry.playerUuid().toString(), 0);
                    int others = activeBossBattles.size();
                    String tail = (others > 0)
                        ? " (Vẫn còn " + others + " đồng đội đang đánh! Hồi máu xong bấm R xông vào tiếp!)"
                        : " (Hãy hồi phục hoặc gọi đồng đội cùng xông vào đánh tiếp!)";
                    p.method_43496(literal("⚔ [WORLD BOSS] ", GOLD, BOLD)
                        .method_10852(literal(b.displayName + " vẫn còn ", YELLOW))
                        .method_10852(literal(b.currentHp + " / " + b.maxHp + " HP", RED, BOLD))
                        .method_10852(literal(" | Sát thương bạn đã gây: " + dealt + tail, GRAY)));
                }
            }

            // Only touch world entity's health/flags when no teammates are actively mid-battle
            if (activeBossBattles.isEmpty() && server != null) {
                class_3218 overworld = server.method_30002();
                PokemonEntity pe = findActiveBossEntity(overworld, b);
                if (pe != null) {
                    restoreLegalBossEVs(pe.getPokemon());
                    int baseMax = Math.max(1, pe.getPokemon().getMaxHealth());
                    int shownHp = Math.max(1, Math.min(baseMax, (int) Math.ceil((double) b.currentHp * baseMax / b.maxHp)));
                    pe.getPokemon().setCurrentHealth(shownHp);
                    reassertBossEntityFlags(pe, b);
                }
            }

            updateBossBarContent();
            state.save(statePath);
        }
    }

    private void syncBattleProgressFromShowdown(UUID triggerBattleId) {
        BossState.ActiveBoss b = state.activeBoss;
        if (b == null || b.phase != BossState.Phase.BATTLE) return;
        ShowdownBossBridge.ProgressSnapshot snap = ShowdownBossBridge.pullProgress();
        if (snap == null) return;

        int prevHp = b.currentHp;
        b.currentHp = Math.max(0, Math.min(b.maxHp, snap.remainingHp()));

        for (Map.Entry<String, Integer> e : snap.dealtByPlayer().entrySet()) {
            String key = e.getKey();
            int dmg = e.getValue();
            if (dmg <= 0 || key == null || key.isEmpty() || "unknown".equals(key)) continue;
            b.damageByPlayer.put(key, b.damageByPlayer.getOrDefault(key, 0) + dmg);
            if (!b.playerNames.containsKey(key) && server != null) {
                try {
                    class_3222 sp = server.method_3760().method_14602(UUID.fromString(key));
                    if (sp != null) b.playerNames.put(key, sp.method_5477().getString());
                } catch (IllegalArgumentException ignored) {}
            }
        }

        if (b.currentHp <= 0) {
            transitionToCatchablePhase(b, triggerBattleId);
            return;
        }

        if (b.currentHp != prevHp) {
            broadcastLiveHpToActiveBattles(b);
            updateBossBarContent();
        }
    }

    /**
     * Pushes live shared Boss HP bar updates to EVERY player currently fighting the Boss simultaneously
     * so everyone sees the Boss's HP melt in real-time as teammates land attacks!
     */
    private void broadcastLiveHpToActiveBattles(BossState.ActiveBoss b) {
        if (activeBossBattles.isEmpty()) return;
        float hpRatio = Math.max(0.001f, Math.min(1.0f, (float) b.currentHp / Math.max(1, b.maxHp)));
        float shownHp = Math.max(1.0f, (float) Math.ceil((double) b.currentHp * Math.max(1, b.baseMaxHp) / Math.max(1, b.maxHp)));

        for (ActiveCoopBattle ab : new ArrayList<>(activeBossBattles.values())) {
            PokemonBattle battle = ab.battle();
            if (battle == null || battle.getEnded()) continue;
            try {
                List<ActiveBattlePokemon> side2Active = battle.getSide2().getActivePokemon();
                if (side2Active == null || side2Active.isEmpty()) continue;
                ActiveBattlePokemon bossSlot = side2Active.get(0);
                String pnx = bossSlot.getPNX();
                BattleActor bossActor = bossSlot.getActor();
                if (pnx == null || bossActor == null) continue;

                battle.sendSidedUpdate(
                    bossActor,
                    new BattleHealthChangePacket(pnx, shownHp, null),
                    new BattleHealthChangePacket(pnx, hpRatio, null),
                    false
                );
            } catch (Throwable ignored) {}
        }
    }

    // ==================== CATCHABLE (STUNNED) PHASE ====================

    public boolean forceEnterCatchPhase() {
        if (state.activeBoss == null || state.activeBoss.phase != BossState.Phase.BATTLE) return false;
        state.activeBoss.currentHp = 0;
        transitionToCatchablePhase(state.activeBoss, null);
        return true;
    }

    private void transitionToCatchablePhase(BossState.ActiveBoss b, UUID winningBattleId) {
        if (b.phase == BossState.Phase.CATCHABLE) return;

        b.phase = BossState.Phase.CATCHABLE;
        b.currentHp = 0;
        b.expiresAtMs = System.currentTimeMillis() + config.catchPhaseDurationMinutes * 60_000L;
        b.reminded1mCatch = false;
        captureInProgressBy = null;
        ShowdownBossBridge.clearActiveBossTarget();

        // Defer closing ALL other concurrent Co-op battles to next server tick (OUTSIDE BattleEnded/Showdown callbacks!)
        // so 3+ simultaneous players exit battle cleanly without re-entrant Showdown/BattleRegistry conflicts!
        List<ActiveCoopBattle> toClose = new ArrayList<>(activeBossBattles.values());
        activeBossBattles.clear();
        for (ActiveCoopBattle ab : toClose) {
            PokemonBattle battle = ab.battle();
            if (battle == null || battle.getEnded()) continue;
            if (winningBattleId != null && winningBattleId.equals(battle.getBattleId())) continue;
            pendingBattlesToStop.add(battle);
        }

        // Spawn stunned catchable Boss 2 ticks later (1 tick AFTER all deferred teammate battles finish stopping cleanly!)
        pendingStunnedRespawn = true;
        stunnedRespawnAtTick = tickCounter + 2L;

        int rewardLv = Math.max(1, b.level - config.catchLevelPenalty);

        broadcast(literal("══════════════════════════════════════", GOLD, BOLD));
        broadcast(literal("★ WORLD BOSS ĐÃ BỊ ĐÁNH BẠI! ★", GREEN, BOLD));
        broadcast(literal("▶ ", GOLD)
            .method_10852(literal(b.displayName + " Lv." + b.level, b.isMythical ? LIGHT_PURPLE : GOLD, BOLD))
            .method_10852(literal(" đang trong trạng thái ", WHITE))
            .method_10852(literal("CHOÁNG (CÓ THỂ BẮT)", GREEN, BOLD))
            .method_10852(literal(" trong ", WHITE))
            .method_10852(literal(config.catchPhaseDurationMinutes + " phút!", YELLOW, BOLD)));
        broadcast(literal("▶ Tọa độ: ", GRAY)
            .method_10852(literal("(" + b.spawnX + ", " + b.spawnY + ", " + b.spawnZ + ")", AQUA, BOLD))
            .method_10852(literal(" [" + b.biomeName + "]", GRAY)));
        class_5250 ruleLine = (config.maxThrowsPerPlayer > 0)
            ? literal("▶ Quy tắc: ", YELLOW, BOLD)
                .method_10852(literal("Mỗi người có ", WHITE))
                .method_10852(literal(config.maxThrowsPerPlayer + " lượt ném bóng! ", RED, BOLD))
                .method_10852(literal("(Khi bắt về: Lv." + rewardLv + ", random 1–6 IV max)", GRAY))
            : literal("▶ Quy tắc: ", YELLOW, BOLD)
                .method_10852(literal("Cả nhóm có ", WHITE))
                .method_10852(literal(config.catchPhaseDurationMinutes + " phút ném bóng tự do ", GREEN, BOLD))
                .method_10852(literal("— mỗi người bắt tối đa ", WHITE))
                .method_10852(literal("1 con duy nhất", RED, BOLD))
                .method_10852(literal(" (Master Ball 100% | Về tay: Lv." + rewardLv + ", random 1–6 IV max)!", GRAY));
        broadcast(ruleLine);

        List<Map.Entry<String, Integer>> top = getSortedDamageLeaderboard(b);
        if (!top.isEmpty()) {
            broadcast(literal("▶ Bảng Top Sát Thương:", GOLD, BOLD));
            int rank = 1;
            for (Map.Entry<String, Integer> entry : top) {
                if (rank > 5) break;
                String name = b.playerNames.getOrDefault(entry.getKey(), "Trainer");
                int pct = (int) Math.round(entry.getValue() * 100.0 / Math.max(1, b.maxHp));
                broadcast(literal("  #" + rank + " " + name + ": ", YELLOW)
                    .method_10852(literal(entry.getValue() + " HP (" + pct + "%)", WHITE)));
                rank++;
            }
        }
        broadcast(literal("══════════════════════════════════════", GOLD, BOLD));
        playGlobalSound(class_3417.field_15195, 0.9f, 1.0f);

        ensureBossBar();
        updateBossBarContent();
        state.save(statePath);
    }

    private void spawnOrRefreshStunnedBossEntity(BossState.ActiveBoss b) {
        if (server == null || state.activeBoss != b || b.phase != BossState.Phase.CATCHABLE) return;
        class_3218 overworld = server.method_30002();
        Species sp = resolveSpecies(b.speciesId);
        if (sp == null) {
            LOGGER.error("[LegendaryWorldBoss] Could not resolve species '{}' for stunned Boss respawn!", b.speciesId);
            return;
        }
        b.speciesId = sp.getResourceIdentifier().toString();

        int cx = b.spawnX >> 4;
        int cz = b.spawnZ >> 4;
        boolean forcedByUs = false;
        try {
            forcedByUs = overworld.method_17988(cx, cz, true);
            removeEntityFromAuraTeam(b.entityUuid);
            PokemonEntity old = findActiveBossEntity(overworld, b);
            if (old != null && !old.method_31481()) {
                old.method_31472();
            }
            class_238 sweep = new class_238(b.spawnX - 64, b.spawnY - 64, b.spawnZ - 64, b.spawnX + 64, b.spawnY + 64, b.spawnZ + 64);
            for (class_1297 e : overworld.method_8333(null, sweep, ent -> ent instanceof PokemonEntity)) {
                PokemonEntity pe = (PokemonEntity) e;
                if (b.bossId.equals(readBossId(pe)) && !pe.method_31481()) {
                    removeEntityFromAuraTeam(pe.method_5820());
                    pe.method_31472();
                }
            }

            PokemonEntity stunned = createBossEntity(overworld, sp, b, false);
            b.entityUuid = stunned.method_5667().toString();
            b.pokemonUuid = stunned.getPokemon().getUuid().toString();
            overworld.method_8649(stunned);

            LOGGER.info("[LegendaryWorldBoss] Stunned Boss spawned: {} uuid={} isCatchable={} isAlive={} nickname={} evTotal={}",
                b.displayName, b.entityUuid, UncatchableProperty.INSTANCE.isCatchable(stunned),
                stunned.method_5805(), stunned.getPokemon().getNickname(), stunned.getPokemon().getEvs().total());
        } finally {
            if (forcedByUs) {
                overworld.method_17988(cx, cz, false);
            }
        }
        state.save(statePath);
    }

    // ==================== POKEBALL & CAPTURE EVENTS ====================

    public void onThrownPokeballHit(ThrownPokeballHitEvent event) {
        PokemonEntity target = event.getPokemon();
        String bossId = readBossId(target);
        if (bossId == null) return;

        EmptyPokeBallEntity ballEntity = event.getPokeBall();
        class_1297 owner = ballEntity.method_24921();
        class_3222 player = (owner instanceof class_3222 sp) ? sp : null;

        if (state.activeBoss == null || !bossId.equals(state.activeBoss.bossId)) {
            event.cancel();
            target.method_31472();
            return;
        }

        BossState.ActiveBoss b = state.activeBoss;

        if (b.phase == BossState.Phase.BATTLE) {
            event.cancel();
            if (player != null) {
                player.method_43496(literal("✖ [WORLD BOSS] ", RED, BOLD)
                    .method_10852(literal("Không thể bắt bằng bóng khi Boss chưa bị hạ! ", RED))
                    .method_10852(literal("Hãy bấm R (hoặc /wb fight) đánh hội đồng hạ gục nó trước (HP còn: " + b.currentHp + "/" + b.maxHp + ").", YELLOW)));
                player.method_17356(class_3417.field_15008, class_3419.field_15248, 0.9f, 0.9f);
            }
            return;
        }

        if (player == null) {
            event.cancel();
            return;
        }

        String playerUuidStr = player.method_5667().toString();

        // Already caught this Boss: cannot catch a second one! (Ball auto-drops safely)
        if (b.caughtPlayers.contains(playerUuidStr)) {
            event.cancel();
            player.method_43496(literal("✔ [WORLD BOSS] ", GREEN, BOLD)
                .method_10852(literal("Bạn đã thu phục thành công " + b.displayName + " ở đợt này rồi — không thể bắt thêm nữa!", YELLOW)));
            player.method_17356(class_3417.field_15008, class_3419.field_15248, 0.9f, 0.9f);
            return;
        }

        // Optional throw-limit gate (0 = unlimited throws during the 10-minute Catch Phase!)
        if (config.maxThrowsPerPlayer > 0 && b.attemptedCatchers.contains(playerUuidStr)) {
            event.cancel();
            player.method_43496(literal("✖ [WORLD BOSS] ", RED, BOLD)
                .method_10852(literal("Bạn đã dùng hết " + config.maxThrowsPerPlayer + " lượt ném bóng cho đợt Boss này rồi!", RED)));
            player.method_17356(class_3417.field_15008, class_3419.field_15248, 0.9f, 0.9f);
            return;
        }

        if (config.requireParticipationToCatch) {
            int dealt = b.damageByPlayer.getOrDefault(playerUuidStr, 0);
            double pct = (dealt * 100.0) / Math.max(1, b.maxHp);
            if (dealt <= 0 || pct < config.minDamagePercentToCatch) {
                event.cancel();
                player.method_43496(literal("✖ [WORLD BOSS] ", RED, BOLD)
                    .method_10852(literal("Bạn cần tham gia đánh Boss trước khi bắt!", RED)));
                return;
            }
        }

        // Prevent simultaneous ball collisions while a Poké Ball is already mid-shake (auto-drops extra ball safely)
        if (captureInProgressBy != null) {
            event.cancel();
            if (captureInProgressBy.equals(player.method_5667())) {
                player.method_43496(literal("⏳ [WORLD BOSS] ", YELLOW, BOLD)
                    .method_10852(literal("Bóng của bạn đang lắc, hãy đợi xong rồi ném tiếp!", WHITE)));
            } else {
                player.method_43496(literal("⏳ [WORLD BOSS] ", YELLOW, BOLD)
                    .method_10852(literal("Đang có người khác ném bóng, hãy đợi 2 giây rồi ném lại!", WHITE)));
            }
            return;
        }

        if (config.maxThrowsPerPlayer > 0) {
            b.attemptedCatchers.add(playerUuidStr);
        }
        captureInProgressBy = player.method_5667();
        captureLockUntilTick = tickCounter + 140;
        state.save(statePath);
    }

    public void onPokemonCatchRate(PokemonCatchRateEvent event) {
        if (state.activeBoss == null) return;
        PokemonEntity pe = event.getPokemonEntity();
        String bossId = readBossId(pe);
        if (bossId == null || !bossId.equals(state.activeBoss.bossId)) return;

        if (!isMasterBall(event.getPokeBallEntity())) {
            event.setCatchRate(Math.max(0.1f, event.getCatchRate() * config.nonMasterCatchRateMultiplier));
        }
    }

    public void onCaptureCalculated(PokeBallCaptureCalculatedEvent event) {
        if (state.activeBoss == null || state.activeBoss.phase != BossState.Phase.CATCHABLE) return;
        PokemonEntity pe = event.getPokemonEntity();
        String bossId = readBossId(pe);
        if (bossId == null || !bossId.equals(state.activeBoss.bossId)) return;

        if (config.masterBallAlwaysGuaranteed && isMasterBall(event.getPokeBallEntity())) {
            if (!event.getCaptureResult().isSuccessfulCapture()) {
                event.setCaptureResult(new com.cobblemon.mod.common.api.pokeball.catching.CaptureContext(3, true, false));
            }
            return;
        }

        if (!event.getCaptureResult().isSuccessfulCapture()) {
            if (event.getThrower() instanceof class_3222 sp) {
                failedCatcherUuid = sp.method_5667();
                int shakes = Math.max(1, event.getCaptureResult().getNumberOfShakes());
                failedCatcherNotifyTick = tickCounter + (shakes * 22L) + 15L;
                pendingFailedBreakoutNotice = true;
            } else {
                captureInProgressBy = null;
            }
        }
    }

    public void onPokemonCaptured(PokemonCapturedEvent event) {
        Pokemon caught = event.getPokemon();
        class_2487 tag = caught.getPersistentData();
        if (!tag.method_10545(NBT_BOSS_ID)) return;

        String bossId = tag.method_10558(NBT_BOSS_ID);
        class_3222 player = event.getPlayer();

        caught.setNickname(null);
        caught.setScaleModifier(1.0f);
        UncatchableProperty.INSTANCE.catchable().apply(caught);
        clearAllEVs(caught);
        tag.method_10551(NBT_BOSS_ID);
        tag.method_10551(NBT_BOSS_PHASE);

        int reducedLevel = Math.max(1, caught.getLevel() - config.catchLevelPenalty);
        caught.setLevel(reducedLevel);

        int perfectCount = rollWeightedPerfectIvCount();
        List<Stats> statList = new ArrayList<>(Arrays.asList(PERMANENT_STATS));
        Collections.shuffle(statList, rng);
        for (int i = 0; i < statList.size(); i++) {
            int val = (i < perfectCount) ? 31 : rng.nextInt(32);
            caught.setIV(statList.get(i), val);
        }

        boolean shiny = caught.getShiny() || (rng.nextDouble() < config.rewardShinyChance);
        caught.setShiny(shiny);
        caught.heal();

        if (state.activeBoss != null && bossId.equals(state.activeBoss.bossId)) {
            BossState.ActiveBoss b = state.activeBoss;
            b.caughtPlayers.add(player.method_5667().toString());
            captureInProgressBy = null;
            pendingFailedBreakoutNotice = false;
            state.save(statePath);

            String ballName = formatBallName(event.getPokeBallEntity());
            class_5250 msg = literal("★ [WORLD BOSS] ", GOLD, BOLD)
                .method_10852(literal(player.method_5477().getString(), AQUA, BOLD))
                .method_10852(literal(" đã thu phục thành công ", GREEN))
                .method_10852(literal(b.displayName + " Lv." + reducedLevel, b.isMythical ? LIGHT_PURPLE : GOLD, BOLD))
                .method_10852(literal(" bằng " + ballName + " (" + perfectCount + " IV tối đa)", YELLOW));
            if (shiny) {
                msg.method_10852(literal(" ✨ SHINY!", YELLOW, BOLD));
            }
            broadcast(msg);
            player.method_17356(class_3417.field_14709, class_3419.field_15248, 1.0f, 1.1f);

            if (b.phase == BossState.Phase.CATCHABLE) {
                pendingStunnedRespawn = true;
                stunnedRespawnAtTick = tickCounter + 1L;
            }
            updateBossBarContent();
        }
    }

    private int rollWeightedPerfectIvCount() {
        int totalWeight = 0;
        for (int w : config.rewardIvWeights) {
            totalWeight += Math.max(0, w);
        }
        if (totalWeight <= 0) {
            return 1 + rng.nextInt(6);
        }
        int roll = rng.nextInt(totalWeight);
        int acc = 0;
        for (int i = 0; i < 6; i++) {
            acc += Math.max(0, config.rewardIvWeights.get(i));
            if (roll < acc) {
                return i + 1;
            }
        }
        return 1;
    }

    // ==================== CLEANUP & EXPIRATION ====================

    private void expireBattleBoss(BossState.ActiveBoss b) {
        int dur = b.battleDurationMinutes > 0 ? b.battleDurationMinutes : config.battleDurationMinutes;
        broadcast(literal("☁ [WORLD BOSS] ", GRAY, BOLD)
            .method_10852(literal(b.displayName + " Lv." + b.level, YELLOW))
            .method_10852(literal(" đã hết thời gian tồn tại (" + dur + " phút) và biến mất vào hư không!", GRAY)));
        clearActiveBoss(false);
    }

    private void finishCatchPhase(BossState.ActiveBoss b) {
        broadcast(literal("✦ [WORLD BOSS] ", GOLD, BOLD)
            .method_10852(literal(b.displayName + " đã rời đi! Tổng cộng ", YELLOW))
            .method_10852(literal(b.caughtPlayers.size() + " người chơi", GREEN, BOLD))
            .method_10852(literal(" đã thu phục thành công.", YELLOW)));
        clearActiveBoss(false);
    }

    public int clearActiveBoss(boolean announce) {
        BossState.ActiveBoss b = state.activeBoss;
        if (b != null) {
            state.expiredBossIds.add(b.bossId);
            state.activeBoss = null;
        }

        // Stop any active concurrent battles against the cleared boss
        List<ActiveCoopBattle> toClose = new ArrayList<>(activeBossBattles.values());
        activeBossBattles.clear();
        pendingBattlesToStop.clear();
        for (ActiveCoopBattle ab : toClose) {
            try {
                if (ab.battle() != null && !ab.battle().getEnded() && BattleRegistry.getBattle(ab.battle().getBattleId()) != null) {
                    ab.battle().stop();
                }
            } catch (Throwable ignored) {}
        }

        ShowdownBossBridge.clearActiveBossTarget();
        captureInProgressBy = null;
        pendingFailedBreakoutNotice = false;
        pendingStunnedRespawn = false;
        stunnedRespawnAtTick = -1L;

        if (bossBar != null) {
            bossBar.method_14094();
        }

        int removed = purgeAllLoadedBossEntities(b);

        if (announce && b != null) {
            broadcast(literal("✦ [WORLD BOSS] ", GRAY, BOLD)
                .method_10852(literal("Admin đã xóa World Boss " + b.displayName + ".", GRAY)));
        }

        state.save(statePath);

        // Immediately unload unused chunks from the Boss fight + follow-up passes at +5s & +30s
        if (server != null) {
            unloadUnusedChunksAfterBoss(server);
            scheduledChunkUnloadTicks.add(tickCounter + 100L);
            scheduledChunkUnloadTicks.add(tickCounter + 600L);
        }
        return (b != null) ? Math.max(1, removed) : removed;
    }

    private void unloadUnusedChunksAfterBoss(MinecraftServer srv) {
        if (srv == null) return;
        try {
            int before = 0;
            int after = 0;
            for (class_3218 lvl : srv.method_3738()) {
                before += lvl.method_14178().method_14151();
                lvl.method_14178().method_17298(false);
                lvl.method_14178().method_12127(() -> true, false);
                lvl.method_14178().method_12127(() -> true, false);
                after += lvl.method_14178().method_14151();
            }
            if (before > after) {
                LOGGER.info("[LegendaryWorldBoss] Auto post-Boss chunk unload: {} -> {} chunks (freed {})", before, after, before - after);
            }
        } catch (Throwable t) {
            LOGGER.warn("[LegendaryWorldBoss] Post-Boss chunk unload warning: {}", t.getMessage());
        }
    }

    public int purgeAllLoadedBossEntities(BossState.ActiveBoss knownBoss) {
        if (server == null) return 0;
        class_3218 overworld = server.method_30002();
        Set<PokemonEntity> toRemove = new LinkedHashSet<>();

        if (knownBoss != null) {
            removeEntityFromAuraTeam(knownBoss.entityUuid);
            int cx = knownBoss.spawnX >> 4;
            int cz = knownBoss.spawnZ >> 4;
            boolean forcedByUs = false;
            try {
                forcedByUs = overworld.method_17988(cx, cz, true);
                PokemonEntity pe = findActiveBossEntity(overworld, knownBoss);
                if (pe != null && !pe.method_31481()) toRemove.add(pe);

                class_238 area = new class_238(
                    knownBoss.spawnX - 96, knownBoss.spawnY - 96, knownBoss.spawnZ - 96,
                    knownBoss.spawnX + 96, knownBoss.spawnY + 96, knownBoss.spawnZ + 96
                );
                for (class_1297 e : overworld.method_8333(null, area, ent -> ent instanceof PokemonEntity)) {
                    PokemonEntity p = (PokemonEntity) e;
                    if (isAnyWorldBossEntity(p)) toRemove.add(p);
                }
            } finally {
                if (forcedByUs) {
                    overworld.method_17988(cx, cz, false);
                }
            }
        }

        for (class_1297 e : overworld.method_27909()) {
            if (e instanceof PokemonEntity p && !p.method_31481() && isAnyWorldBossEntity(p)) {
                toRemove.add(p);
            }
        }

        int count = 0;
        for (PokemonEntity p : toRemove) {
            if (!p.method_31481()) {
                removeEntityFromAuraTeam(p.method_5820());
                p.method_31472();
                count++;
            }
        }
        return count;
    }

    private boolean isAnyWorldBossEntity(PokemonEntity pe) {
        if (pe == null) return false;
        if (readBossId(pe) != null) return true;
        try {
            class_2561 cname = pe.method_5477();
            if (cname != null) {
                String s = cname.getString();
                if (s.contains("[WORLD BOSS]") || s.contains("[CHOÁNG - NÉM BÓNG!]")
                    || s.contains("[BOSS KHỔNG LỒ]") || s.contains("[BOSS ĐẠI KHỔNG LỒ]")
                    || s.contains("[BOSS THẦN THÚ]") || s.contains("[BOSS HỦY DIỆT]") || s.contains("[BOSS CUỒNG NỘ]")) {
                    return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    // ==================== ANNOUNCEMENTS & BOSS BAR ====================

    private void announceBossSpawn(BossState.ActiveBoss b) {
        String tag = b.isRandomSpawn ? "ĐỘT XUẤT (BẤT NGỜ!)" : "ĐỊNH KỲ 6 GIỜ";
        String tierLabel = b.isMythical ? "ẢO ẢNH (MYTHICAL)" : "HUYỀN THOẠI (LEGENDARY)";
        class_124 nameColor = b.isMythical ? LIGHT_PURPLE : GOLD;
        int dur = b.battleDurationMinutes > 0 ? b.battleDurationMinutes : config.battleDurationMinutes;

        broadcast(literal("══════════════════════════════════════", GOLD, BOLD));
        broadcast(literal("★ WORLD BOSS " + tag + " ĐÃ XUẤT HIỆN! ★", RED, BOLD));
        broadcast(literal("▶ Boss: ", GRAY)
            .method_10852(literal(b.displayName, nameColor, BOLD))
            .method_10852(literal(" [" + tierLabel + "] ", b.isMythical ? DARK_PURPLE : YELLOW))
            .method_10852(literal("Lv." + b.level, AQUA, BOLD))
            .method_10852(b.bossShiny ? literal(" ✨ SHINY!", YELLOW, BOLD) : literal("", WHITE)));
        broadcast(literal("▶ Máu Boss: ", GRAY)
            .method_10852(literal(b.maxHp + " HP", RED, BOLD))
            .method_10852(literal(" | Thời gian: ", GRAY))
            .method_10852(literal(dur + " phút", YELLOW, BOLD)));
        broadcast(literal("▶ Vị trí: ", GRAY)
            .method_10852(literal("(" + b.spawnX + ", " + b.spawnY + ", " + b.spawnZ + ")", AQUA, BOLD))
            .method_10852(literal(" — Biome: ", GRAY))
            .method_10852(literal(b.biomeName, GREEN, BOLD)));
        broadcast(literal("▶ Đánh hội đồng: ", GREEN, BOLD)
            .method_10852(literal("Cả nhóm cùng bấm ", WHITE))
            .method_10852(literal("R", AQUA, BOLD))
            .method_10852(literal(" vào Boss (hoặc gõ ", WHITE))
            .method_10852(literal("/wb fight", AQUA, BOLD))
            .method_10852(literal(") để xông lên đánh CÙNG LÚC — hạ xong có ", WHITE))
            .method_10852(literal(config.catchPhaseDurationMinutes + " phút bắt", YELLOW, BOLD))
            .method_10852(literal(" (tối đa 1 con/người)!", WHITE)));
        broadcast(literal("══════════════════════════════════════", GOLD, BOLD));

        playGlobalSound(class_3417.field_14792, 0.85f, 0.85f);
    }

    private void ensureBossBar() {
        if (bossBar == null) {
            bossBar = new class_3213(
                literal("★ WORLD BOSS", GOLD, BOLD),
                class_1259.class_1260.field_5784, // RED
                class_1259.class_1261.field_5791  // NOTCHED_10
            );
        }
    }

    private void updateBossBarContent() {
        if (bossBar == null || state.activeBoss == null) return;
        BossState.ActiveBoss b = state.activeBoss;
        long remainSec = Math.max(0L, (b.expiresAtMs - System.currentTimeMillis()) / 1000L);

        if (b.phase == BossState.Phase.BATTLE) {
            float progress = Math.max(0.0f, Math.min(1.0f, (float) b.currentHp / Math.max(1, b.maxHp)));
            bossBar.method_5416(class_1259.class_1260.field_5784);
            bossBar.method_5409(b.hpMultiplier >= config.highHpThresholdMultiplier
                ? class_1259.class_1261.field_5790
                : class_1259.class_1261.field_5791);
            bossBar.method_5408(progress);
            int fighters = activeBossBattles.size();
            String fighterTag = (fighters > 0) ? (" | ⚔ " + fighters + " người") : "";
            bossBar.method_5413(literal("★ [WORLD BOSS] ", RED, BOLD)
                .method_10852(literal(b.displayName + " Lv." + b.level, YELLOW, BOLD))
                .method_10852(literal(" | " + b.currentHp + "/" + b.maxHp + " HP" + fighterTag + " | " + formatTime(remainSec), WHITE)));
        } else {
            long totalSec = Math.max(1L, config.catchPhaseDurationMinutes * 60L);
            float progress = Math.max(0.0f, Math.min(1.0f, (float) remainSec / totalSec));
            bossBar.method_5416(class_1259.class_1260.field_5785);
            bossBar.method_5409(class_1259.class_1261.field_5795);
            bossBar.method_5408(progress);
            bossBar.method_5413(literal("✦ [BẮT NGAY!] ", GREEN, BOLD)
                .method_10852(literal(b.displayName + " Lv." + b.level, AQUA, BOLD))
                .method_10852(literal(" | Tối đa 1 con/người | Còn " + formatTime(remainSec) + " | Đã bắt: " + b.caughtPlayers.size(), YELLOW)));
        }
    }

    private void updateBossBarPlayers(MinecraftServer srv, BossState.ActiveBoss b) {
        if (bossBar == null) return;
        double rangeSq = (double) config.bossBarRangeBlocks * config.bossBarRangeBlocks;
        class_3218 overworld = srv.method_30002();
        Set<class_3222> shouldSee = new HashSet<>();

        for (class_3222 p : srv.method_3760().method_14571()) {
            if (p.method_37908() == overworld) {
                double distSq = p.method_5649(b.spawnX + 0.5, b.spawnY + 0.5, b.spawnZ + 0.5);
                if (distSq <= rangeSq) {
                    shouldSee.add(p);
                }
            }
        }

        List<class_3222> current = new ArrayList<>(bossBar.method_14092());
        for (class_3222 p : current) {
            if (!shouldSee.contains(p)) {
                bossBar.method_14089(p);
            }
        }
        for (class_3222 p : shouldSee) {
            if (!current.contains(p)) {
                bossBar.method_14088(p);
            }
        }
    }

    // ==================== HELPERS & LIVE SELF-TEST ====================

    /**
     * Crash-proof Species lookup supporting canonical ResourceLocations ("cobblemon:tapulele"),
     * legacy space/hyphen/colon names ("tapu lele", "ho-oh", "chien-pao", "type: null"),
     * and display names — NEVER calls PokemonSpecies.getByName() which throws ResourceLocationException!
     */
    public static Species resolveSpecies(String rawId) {
        if (rawId == null) return null;
        String trimmed = rawId.trim();
        if (trimmed.isEmpty()) return null;
        try {
            if (trimmed.contains(":")) {
                class_2960 rid = class_2960.method_12829(trimmed.toLowerCase(Locale.ROOT));
                if (rid != null) {
                    Species byId = PokemonSpecies.getByIdentifier(rid);
                    if (byId != null) return byId;
                }
            }
            String sanitized = trimmed.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "");
            if (!sanitized.isEmpty()) {
                class_2960 rid = class_2960.method_12829("cobblemon:" + sanitized);
                if (rid != null) {
                    Species byId = PokemonSpecies.getByIdentifier(rid);
                    if (byId != null) return byId;
                }
            }
            for (Species sp : PokemonSpecies.getImplemented()) {
                String spName = sp.getName();
                if (spName != null && spName.equalsIgnoreCase(trimmed)) {
                    return sp;
                }
                if (spName != null && !sanitized.isEmpty()
                    && spName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "").equals(sanitized)) {
                    return sp;
                }
                if (sp.getResourceIdentifier() != null
                    && sp.getResourceIdentifier().method_12832().equalsIgnoreCase(sanitized)) {
                    return sp;
                }
            }
        } catch (Throwable t) {
            LOGGER.warn("[LegendaryWorldBoss] Failed resolving species '{}': {}", rawId, t.getMessage());
        }
        return null;
    }

    /**
     * Live server self-test (/wb selftest) validating BUG-16 (all special-name Legendaries including Tapu Lele)
     * AND 4-player simultaneous Co-op battle start -> defeat -> deferred close -> Stunned Catchable respawn!
     */
    public String runLiveSelfTest() {
        if (server == null) return "WB_SELFTEST_ERR no_server";
        boolean t1AllSpecies = true;
        int checkedPool = 0;
        int specialNameCount = 0;
        String failedSpecies = "none";

        try {
            List<Species> pool = getEligibleSpecies();
            for (Species sp : pool) {
                checkedPool++;
                String canon = sp.getResourceIdentifier().toString();
                String legacy = sp.getName().toLowerCase(Locale.ROOT);
                if (!legacy.matches("[a-z0-9_]+")) specialNameCount++;
                Species r1 = resolveSpecies(canon);
                Species r2 = resolveSpecies(legacy);
                if (r1 == null || r2 == null) {
                    t1AllSpecies = false;
                    failedSpecies = sp.getName();
                    break;
                }
            }
            for (String probe : new String[]{"tapu lele", "Tapu Koko", "ho-oh", "chien-pao", "ting-lu", "wo-chien", "chi-yu", "cobblemon:tapulele"}) {
                if (resolveSpecies(probe) == null) {
                    t1AllSpecies = false;
                    failedSpecies = probe;
                    break;
                }
            }
        } catch (Throwable t) {
            t1AllSpecies = false;
            failedSpecies = t.getClass().getSimpleName() + ":" + t.getMessage();
        }

        boolean t2LegacyTapuLeleStun = false;
        boolean t3Coop4PlayersDefeat = false;
        int coopJoined = 0;
        int coopClosed = 0;
        try {
            class_3218 overworld = server.method_30002();
            SafeLocationFinder.SpawnSpot testSpot = new SafeLocationFinder.SpawnSpot(0, 80, 0, "Test Plains");

            // T2: Spawn Tapu Lele, simulate exact legacy crash state ("tapu lele"), force catch & respawn stunned!
            BossState.ActiveBoss b2 = spawnWorldBoss("tapu lele", 85, 25, 5.0f, testSpot, false);
            if (b2 != null) {
                b2.speciesId = "tapu lele"; // Simulate pre-v2.2.9 state file!
                forceEnterCatchPhase();
                drainPendingBattleStops();
                spawnOrRefreshStunnedBossEntity(b2);
                PokemonEntity stunned = findActiveBossEntity(overworld, b2);
                t2LegacyTapuLeleStun = stunned != null
                    && stunned.method_5805()
                    && UncatchableProperty.INSTANCE.isCatchable(stunned)
                    && stunned.getPokemon().getNickname() == null
                    && stunned.getPokemon().getEvs().total() == 0
                    && "cobblemon:tapulele".equals(b2.speciesId);
                clearActiveBoss(false);
            }

            // T3: 4 FakePlayers simultaneously challenge Tapu Lele -> defeat -> deferred stop -> clean stunned respawn!
            BossState.ActiveBoss b3 = spawnWorldBoss("tapu lele", 85, 25, 5.0f, testSpot, false);
            if (b3 != null) {
                PokemonEntity bossEnt = findActiveBossEntity(overworld, b3);
                Species fighterSp = resolveSpecies("mewtwo");
                List<PokemonBattle> startedBattles = new ArrayList<>();
                if (bossEnt != null && fighterSp != null) {
                    for (int i = 1; i <= 4; i++) {
                        FakePlayer fp = FakePlayer.get(overworld, new GameProfile(
                            UUID.nameUUIDFromBytes(("lwb_coop_bot_" + i).getBytes()),
                            "CoopBot" + i
                        ));
                        fp.method_5808(testSpot.x() + 4.0 + i, testSpot.y(), testSpot.z() + 4.0, 0f, 0f);
                        PlayerPartyStore party = PlayerExtensionsKt.party(fp);
                        if (party.get(0) == null) {
                            Pokemon mon = fighterSp.create(100);
                            mon.heal();
                            party.add(mon);
                        } else {
                            party.heal();
                        }
                        handleBossBattleChallenge(fp, bossEnt, null);
                        PokemonBattle pb = BattleRegistry.getBattleByParticipatingPlayer(fp);
                        if (pb != null && !pb.getEnded()) {
                            startedBattles.add(pb);
                        }
                    }
                    coopJoined = startedBattles.size();

                    // Simulate defeat while all 4 players are actively fighting!
                    forceEnterCatchPhase();
                    drainPendingBattleStops();
                    spawnOrRefreshStunnedBossEntity(b3);

                    for (PokemonBattle pb : startedBattles) {
                        if (pb.getEnded()) coopClosed++;
                    }
                    PokemonEntity stunned3 = findActiveBossEntity(overworld, b3);
                    t3Coop4PlayersDefeat = (coopJoined == 4)
                        && (coopClosed == 4)
                        && activeBossBattles.isEmpty()
                        && pendingBattlesToStop.isEmpty()
                        && stunned3 != null
                        && stunned3.method_5805()
                        && UncatchableProperty.INSTANCE.isCatchable(stunned3)
                        && stunned3.getPokemon().getNickname() == null;
                }
                clearActiveBoss(false);
            }
        } catch (Throwable t) {
            LOGGER.error("[LegendaryWorldBoss] Self-test exception", t);
        }

        boolean allPass = t1AllSpecies && t2LegacyTapuLeleStun && t3Coop4PlayersDefeat;
        String summary = "WB_SELFTEST_RESULT T1_ALL_SPECIES=" + t1AllSpecies
            + " (pool=" + checkedPool + ",special=" + specialNameCount + ",fail=" + failedSpecies + ")"
            + " T2_LEGACY_TAPU_LELE_STUN=" + t2LegacyTapuLeleStun
            + " T3_COOP_4PLAYERS_DEFEAT=" + t3Coop4PlayersDefeat
            + " (joined=" + coopJoined + ",closed=" + coopClosed + ")"
            + " ALL_PASS=" + allPass;
        LOGGER.info("[LegendaryWorldBoss] {}", summary);
        return summary;
    }

    public boolean teleportToBoss(class_3222 player) {
        if (state.activeBoss == null || server == null) return false;
        BossState.ActiveBoss b = state.activeBoss;
        class_3218 overworld = server.method_30002();
        double offset = (b.phase == BossState.Phase.BATTLE) ? Math.min(30.0, 6.0 + b.bossScale * 1.1) : 4.0;
        player.method_14251(overworld, b.spawnX + offset, b.spawnY + 1.5, b.spawnZ + offset, 135f, -15f);
        return true;
    }

    private PokemonEntity findActiveBossEntity(class_3218 overworld, BossState.ActiveBoss b) {
        UUID u = b.getEntityUuidObj();
        if (u == null) return null;
        class_1297 e = overworld.method_14190(u);
        return (e instanceof PokemonEntity pe) ? pe : null;
    }

    private String readBossId(PokemonEntity pe) {
        if (pe == null || pe.getPokemon() == null) return null;
        class_2487 tag = pe.getPokemon().getPersistentData();
        if (tag != null && tag.method_10545(NBT_BOSS_ID)) {
            return tag.method_10558(NBT_BOSS_ID);
        }
        return null;
    }

    private BattlePokemon findBossInBattle(PokemonBattle battle, BossState.ActiveBoss b) {
        for (BattleSide side : battle.getSides()) {
            for (BattleActor actor : side.getActors()) {
                for (BattlePokemon bp : actor.getPokemonList()) {
                    Pokemon orig = bp.getOriginalPokemon();
                    if (orig != null && orig.getPersistentData().method_10545(NBT_BOSS_ID)) {
                        if (b.bossId.equals(orig.getPersistentData().method_10558(NBT_BOSS_ID))) {
                            return bp;
                        }
                    }
                }
            }
        }
        return null;
    }

    private PlayerBattleActor findPlayerActorInBattle(PokemonBattle battle) {
        for (BattleSide side : battle.getSides()) {
            for (BattleActor actor : side.getActors()) {
                if (actor instanceof PlayerBattleActor pba) {
                    return pba;
                }
            }
        }
        return null;
    }

    private class_3222 findPlayerInBattle(PokemonBattle battle) {
        PlayerBattleActor pba = findPlayerActorInBattle(battle);
        return pba != null ? pba.getEntity() : null;
    }

    private boolean isTrackedBossBattle(PokemonBattle battle) {
        if (battle == null) return false;
        if (activeBossBattles.containsKey(battle.getBattleId())) return true;
        return state.activeBoss != null && findBossInBattle(battle, state.activeBoss) != null;
    }

    private boolean isMasterBall(EmptyPokeBallEntity ballEntity) {
        if (ballEntity == null || ballEntity.getPokeBall() == null || ballEntity.getPokeBall().getName() == null) {
            return false;
        }
        String path = ballEntity.getPokeBall().getName().method_12832();
        return "master_ball".equalsIgnoreCase(path);
    }

    private String formatBallName(EmptyPokeBallEntity ballEntity) {
        if (ballEntity == null || ballEntity.getPokeBall() == null || ballEntity.getPokeBall().getName() == null) {
            return "Poké Ball";
        }
        String path = ballEntity.getPokeBall().getName().method_12832();
        String[] parts = path.split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(p.charAt(0)));
            if (p.length() > 1) sb.append(p.substring(1));
        }
        return sb.toString();
    }

    public List<Map.Entry<String, Integer>> getSortedDamageLeaderboard(BossState.ActiveBoss b) {
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(b.damageByPlayer.entrySet());
        entries.sort((a, c) -> Integer.compare(c.getValue(), a.getValue()));
        return entries;
    }

    public void broadcast(class_2561 msg) {
        if (server != null) {
            server.method_3760().method_43514(msg, false);
        }
    }

    private void playGlobalSound(class_3414 sound, float vol, float pitch) {
        if (server == null) return;
        for (class_3222 p : server.method_3760().method_14571()) {
            p.method_17356(sound, class_3419.field_15248, vol, pitch);
        }
    }

    public static class_5250 literal(String text, class_124... styles) {
        class_5250 comp = class_2561.method_43470(text);
        if (styles != null && styles.length > 0) {
            comp.method_27695(styles);
        }
        return comp;
    }

    public static String formatTime(long totalSeconds) {
        if (totalSeconds < 0) totalSeconds = 0;
        long hours = totalSeconds / 3600;
        long mins = (totalSeconds % 3600) / 60;
        long secs = totalSeconds % 60;
        if (hours > 0) {
            return String.format("%dh %02dm %02ds", hours, mins, secs);
        }
        return String.format("%02d:%02d", mins, secs);
    }
}
