package com.cobbleverse.worldboss;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class WorldBossConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("LegendaryWorldBoss");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    public boolean enabled = true;
    public int fixedSpawnIntervalMinutes = 360;
    public int randomCheckIntervalMinutes = 60;
    public double randomSpawnChance = 0.15;
    public int minPlayersOnline = 1;

    public int minCoord = -25000;
    public int maxCoord = 25000;

    public int minLevel = 70;
    public int maxLevel = 100;
    public int minHpMultiplier = 20;
    public int maxHpMultiplier = 50;
    public float minBossScale = 4.0f;
    public float maxBossScale = 10.0f;
    public float largePokemonSizeThreshold = 2.2f;
    public float minLargeBossScale = 2.5f;
    public float maxLargeBossScale = 5.0f;
    public float catchPhaseScale = 1.4f;
    public boolean bossFullStatsEV252All = true;

    public int battleDurationMinutes = 60;
    public int highHpThresholdMultiplier = 30;
    public int highHpBattleDurationMinutes = 90;
    public int catchPhaseDurationMinutes = 10;

    public boolean includeLegendary = true;
    public boolean includeMythical = true;
    public boolean includeUltraBeast = false;
    public boolean includeParadox = false;
    public List<String> blacklistSpecies = new ArrayList<>();

    public boolean requireParticipationToCatch = false;
    public double minDamagePercentToCatch = 0.0;
    // 0 = unlimited ball throws during catchPhaseDurationMinutes (each player can still catch max 1 Boss per raid)
    public int maxThrowsPerPlayer = 0;
    public boolean masterBallAlwaysGuaranteed = true;
    public float nonMasterCatchRateMultiplier = 0.5f;

    public int catchLevelPenalty = 30;
    // Weighted probabilities for [1IV, 2IV, 3IV, 4IV, 5IV, 6IV] perfect (31) IVs on capture
    public List<Integer> rewardIvWeights = new ArrayList<>(Arrays.asList(28, 30, 22, 12, 6, 2));
    public double rewardShinyChance = 0.05;

    public int bossBarRangeBlocks = 192;
    public boolean announceReminders = true;

    public static WorldBossConfig load(Path configPath) {
        WorldBossConfig cfg = new WorldBossConfig();
        if (Files.exists(configPath)) {
            try {
                String json = Files.readString(configPath, StandardCharsets.UTF_8);
                WorldBossConfig loaded = GSON.fromJson(json, WorldBossConfig.class);
                if (loaded != null) {
                    cfg = loaded;
                }
            } catch (Exception e) {
                LOGGER.error("Failed to read {}, falling back to defaults: {}", configPath, e.getMessage());
            }
        }
        cfg.sanitize();
        cfg.save(configPath);
        return cfg;
    }

    public void sanitize() {
        if (fixedSpawnIntervalMinutes < 5) fixedSpawnIntervalMinutes = 5;
        if (randomCheckIntervalMinutes < 5) randomCheckIntervalMinutes = 5;
        if (randomSpawnChance < 0.0) randomSpawnChance = 0.0;
        if (randomSpawnChance > 1.0) randomSpawnChance = 1.0;
        if (minPlayersOnline < 0) minPlayersOnline = 0;
        if (minCoord > maxCoord) {
            int tmp = minCoord;
            minCoord = maxCoord;
            maxCoord = tmp;
        }
        if (minLevel < 1) minLevel = 1;
        if (maxLevel > 100) maxLevel = 100;
        if (minLevel > maxLevel) maxLevel = minLevel;

        if (minHpMultiplier < 1) minHpMultiplier = 1;
        if (maxHpMultiplier > 100) maxHpMultiplier = 100;
        if (minHpMultiplier > maxHpMultiplier) maxHpMultiplier = minHpMultiplier;

        if (minBossScale < 1.0f) minBossScale = 1.0f;
        if (maxBossScale > 30.0f) maxBossScale = 30.0f;
        if (minBossScale > maxBossScale) maxBossScale = minBossScale;

        if (largePokemonSizeThreshold < 0.5f) largePokemonSizeThreshold = 0.5f;
        if (minLargeBossScale < 1.0f) minLargeBossScale = 1.0f;
        if (maxLargeBossScale > 25.0f) maxLargeBossScale = 25.0f;
        if (minLargeBossScale > maxLargeBossScale) maxLargeBossScale = minLargeBossScale;

        if (catchPhaseScale < 0.8f) catchPhaseScale = 0.8f;
        if (catchPhaseScale > 4.0f) catchPhaseScale = 4.0f;

        if (battleDurationMinutes < 1) battleDurationMinutes = 1;
        if (highHpThresholdMultiplier < 1) highHpThresholdMultiplier = 1;
        if (highHpBattleDurationMinutes < battleDurationMinutes) highHpBattleDurationMinutes = battleDurationMinutes;
        if (catchPhaseDurationMinutes < 1) catchPhaseDurationMinutes = 1;

        if (maxThrowsPerPlayer < 0) maxThrowsPerPlayer = 0;
        if (nonMasterCatchRateMultiplier < 0.01f) nonMasterCatchRateMultiplier = 0.01f;

        if (catchLevelPenalty < 0) catchLevelPenalty = 0;
        if (catchLevelPenalty > 99) catchLevelPenalty = 99;

        if (rewardIvWeights == null || rewardIvWeights.size() != 6) {
            rewardIvWeights = new ArrayList<>(Arrays.asList(28, 30, 22, 12, 6, 2));
        } else {
            int sum = 0;
            for (int i = 0; i < 6; i++) {
                Integer w = rewardIvWeights.get(i);
                int clean = (w == null || w < 0) ? 0 : w;
                rewardIvWeights.set(i, clean);
                sum += clean;
            }
            if (sum <= 0) {
                rewardIvWeights = new ArrayList<>(Arrays.asList(28, 30, 22, 12, 6, 2));
            }
        }

        if (rewardShinyChance < 0.0) rewardShinyChance = 0.0;
        if (rewardShinyChance > 1.0) rewardShinyChance = 1.0;
        if (bossBarRangeBlocks < 16) bossBarRangeBlocks = 16;
        if (blacklistSpecies == null) blacklistSpecies = new ArrayList<>();
    }

    public void save(Path configPath) {
        try {
            Files.createDirectories(configPath.getParent());
            Files.writeString(configPath, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.error("Failed to save {}: {}", configPath, e.getMessage());
        }
    }
}
