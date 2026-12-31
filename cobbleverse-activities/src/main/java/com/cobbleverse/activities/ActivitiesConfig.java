package com.cobbleverse.activities;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class ActivitiesConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("CobbleverseActivities");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    public boolean enabled = true;
    public int configVersion = 4;

    // ==================== 1. DAILY & WEEKLY QUESTS (50 DAILY / 75 WEEKLY POOL) ====================
    public String resetTimeZone = "Asia/Ho_Chi_Minh";
    public int dailyResetHour = 4; // 04:00 sáng giờ Việt Nam (UTC+7)
    public int dailyQuestCount = 15;
    public int weeklyQuestCount = 15;

    // 3 Milestone Tiers (5 / 10 / 15) — each tier DOUBLES the previous tier (x1 -> x2 -> x4)!
    public int[] questMilestoneThresholds = new int[]{5, 10, 15};
    public int[] questMilestoneMultipliers = new int[]{1, 2, 4};

    // Reward per Daily Quest
    public long dailyTaskDollars = 5_000L;
    public int dailyTaskKobanCoins = 5;
    public int dailyTaskExpCandyL = 4;
    public int dailyTaskUltraBalls = 4;

    // Base Milestone Reward for Daily Mốc 5 (x1); Mốc 10 = x2; Mốc 15 = x4!
    // Locator Chip & Master Ball per Daily Milestone tier: Mốc 5 = 0, Mốc 10 = 1, Mốc 15 = 1
    public long dailyAllBonusDollars = 25_000L;
    public int dailyAllBonusKobanCoins = 15;
    public int[] dailyMilestoneLocatorChips = new int[]{0, 1, 1};
    public int[] dailyMilestoneMasterBalls = new int[]{0, 1, 1};
    public int dailyAllBonusBottleCaps = 1;
    public int dailyAllBonusRareCandies = 3;

    // Reward per Weekly Quest (each completed Weekly Quest gives 1 Locator Chip + 1 Master Ball!)
    public long weeklyTaskDollars = 25_000L;
    public int weeklyTaskKobanCoins = 18;
    public int weeklyTaskLocatorChips = 1;
    public int weeklyTaskMasterBalls = 1;
    public int weeklyTaskBottleCaps = 2;
    public int weeklyTaskExpCandyXL = 5;

    // Base Milestone Reward for Weekly Mốc 5 (x1); Mốc 10 = x2; Mốc 15 = x4!
    public long weeklyAllBonusDollars = 100_000L;
    public int weeklyAllBonusKobanCoins = 40;
    public int weeklyAllBonusLocatorChips = 2;
    public int weeklyAllBonusMasterBalls = 2;
    public int weeklyAllBonusGoldBottleCaps = 1;
    public int weeklyAllBonusAbilityPatches = 1;

    // ==================== 2. SHARED 5x5 POKEMON BINGO ====================
    public int bingoResetDays = 3; // Shared 5x5 board resets every 3 days (configurable: 1 = daily, 3 = 3 days, 7 = weekly)
    public int bingoCellExpCandyXL = 8;
    public long bingoCellDollars = 8_000L;

    public int bingoLineEnchantedGoldenApples = 2;
    public int bingoLineMasterBalls = 2;
    public long bingoLineFirstBloodDollars = 43_000L;
    public long bingoLineNormalDollars = 23_000L;

    public int bingoBlackoutExpCandyXL = 64;
    public int bingoBlackoutEnchantedGoldenApples = 12;
    public long bingoBlackoutDollars = 200_000L;

    // ==================== 3. 1-HOUR ROTATING POKEMON MARKET ====================
    public int marketRefreshMinutes = 60;
    public int marketSlotCount = 30;
    public double marketShinyChancePerSlot = 0.06;
    public double marketLegendaryChancePerRotation = 0.05;
    public int marketNormalMinLevel = 15;
    public int marketNormalMaxLevel = 55;
    public int marketLegendaryMinLevel = 50;
    public int marketLegendaryMaxLevel = 70;

    // Prices in CobbleDollars (Normal/Rare at 1x, Shiny & Legendary kept at high 10x prestige tier!)
    public long marketNormalMinPrice = 8_000L;
    public long marketNormalMaxPrice = 24_000L;
    public long marketRareMinPrice = 22_000L;
    public long marketRareMaxPrice = 45_000L;
    public long marketShinyMinPrice = 1_200_000L;
    public long marketShinyMaxPrice = 2_500_000L;
    public long marketLegendaryMinPrice = 3_500_000L;
    public long marketLegendaryMaxPrice = 6_000_000L;

    // ==================== 4. SUPPLY AIRDROP (HOM THINH, 2-3 HOURS) ====================
    public int airdropMinIntervalMinutes = 120;
    public int airdropMaxIntervalMinutes = 180;
    public int airdropDurationMinutes = 20;
    public int airdropMinRadiusBlocks = 500;
    public int airdropMaxRadiusBlocks = 2500;
    public int airdropMinPlayersOnline = 1;

    public long airdropBaseMinDollars = 15_000L;
    public long airdropBaseMaxDollars = 30_000L;
    public int airdropBaseMinKobanCoins = 10;
    public int airdropBaseMaxKobanCoins = 18;
    public double airdropMasterBallChance = 0.15;
    public double airdropLocatorChipChance = 0.15;
    public double airdropNotchAppleChance = 0.20;

    public long airdropFirstLooterBonusDollars = 30_000L;
    public int airdropFirstLooterBonusKobanCoins = 12;
    public double airdropFirstLooterMasterBallChance = 0.30;
    public double airdropFirstLooterGoldBottleCapChance = 0.30;

    // ==================== 5. HUB /menu TIPS (HOT-RELOADABLE VIA /activities reload) ====================
    public List<String> menuTips = defaultMenuTips();

    public static List<String> defaultMenuTips() {
        return new ArrayList<>(List.of(
            "&f• Đánh Boss: Bấm R hoặc /wb fight (Shift+R thả thú cưỡi)",
            "&e• Cửa Hàng Quặng & Block: /shop (hoặc /cuahang)",
            "&6• Táo Vàng Phù Phép: 8 Khối Vàng + 1 Táo",
            "&b• Waystones: Đặt xong tự chia sẻ toàn server",
            "&a• Đổi Skin: /skin set <tên_nick>",
            "&d• Đổi Tên Đồ Có Màu: gõ && / &&#RRGGBB trong Đe hoặc /doiten"
        ));
    }

    public static ActivitiesConfig load(Path path) {
        ActivitiesConfig cfg = new ActivitiesConfig();
        if (Files.exists(path)) {
            try {
                String json = Files.readString(path, StandardCharsets.UTF_8);
                ActivitiesConfig loaded = GSON.fromJson(json, ActivitiesConfig.class);
                if (loaded != null) {
                    cfg = loaded;
                }
            } catch (Exception e) {
                LOGGER.error("[CobbleverseActivities] Failed to read {}, using defaults: {}", path, e.getMessage());
            }
        }
        cfg.sanitize();
        cfg.save(path);
        return cfg;
    }

    public void sanitize() {
        if (resetTimeZone == null || resetTimeZone.isBlank()) {
            resetTimeZone = "Asia/Ho_Chi_Minh";
        } else {
            try {
                ZoneId.of(resetTimeZone.trim());
                resetTimeZone = resetTimeZone.trim();
            } catch (Exception ignored) {
                resetTimeZone = "Asia/Ho_Chi_Minh";
            }
        }
        if (configVersion < 2) {
            if (dailyQuestCount == 5) dailyQuestCount = 15;
            if (weeklyQuestCount == 5) weeklyQuestCount = 15;
            questMilestoneThresholds = new int[]{5, 10, 15};
            questMilestoneMultipliers = new int[]{1, 2, 4};
            configVersion = 2;
        }
        if (configVersion < 3) {
            if (marketSlotCount == 12) marketSlotCount = 30;
            configVersion = 3;
        }
        if (configVersion < 4) {
            dailyMilestoneLocatorChips = new int[]{0, 1, 1};
            dailyMilestoneMasterBalls = new int[]{0, 1, 1};
            configVersion = 4;
        }
        if (dailyResetHour < 0) dailyResetHour = 0;
        if (dailyResetHour > 23) dailyResetHour = 23;
        if (dailyQuestCount < 1) dailyQuestCount = 1;
        if (dailyQuestCount > 15) dailyQuestCount = 15;
        if (weeklyQuestCount < 1) weeklyQuestCount = 1;
        if (weeklyQuestCount > 15) weeklyQuestCount = 15;
        if (questMilestoneThresholds == null || questMilestoneThresholds.length != 3) {
            questMilestoneThresholds = new int[]{5, 10, 15};
        }
        if (questMilestoneMultipliers == null || questMilestoneMultipliers.length != 3) {
            questMilestoneMultipliers = new int[]{1, 2, 4};
        }
        if (dailyMilestoneLocatorChips == null || dailyMilestoneLocatorChips.length != 3) {
            dailyMilestoneLocatorChips = new int[]{0, 1, 1};
        }
        if (dailyMilestoneMasterBalls == null || dailyMilestoneMasterBalls.length != 3) {
            dailyMilestoneMasterBalls = new int[]{0, 1, 1};
        }

        if (bingoResetDays < 1) bingoResetDays = 1;
        if (bingoResetDays > 30) bingoResetDays = 30;

        if (marketRefreshMinutes < 5) marketRefreshMinutes = 5;
        if (marketSlotCount < 4) marketSlotCount = 4;
        if (marketSlotCount > 30) marketSlotCount = 30;
        if (marketShinyChancePerSlot < 0.0) marketShinyChancePerSlot = 0.0;
        if (marketShinyChancePerSlot > 1.0) marketShinyChancePerSlot = 1.0;
        if (marketLegendaryChancePerRotation < 0.0) marketLegendaryChancePerRotation = 0.0;
        if (marketLegendaryChancePerRotation > 1.0) marketLegendaryChancePerRotation = 1.0;

        if (airdropMinIntervalMinutes < 5) airdropMinIntervalMinutes = 5;
        if (airdropMaxIntervalMinutes < airdropMinIntervalMinutes) airdropMaxIntervalMinutes = airdropMinIntervalMinutes;
        if (airdropDurationMinutes < 2) airdropDurationMinutes = 2;
        if (airdropMinRadiusBlocks < 50) airdropMinRadiusBlocks = 50;
        if (airdropMaxRadiusBlocks < airdropMinRadiusBlocks) airdropMaxRadiusBlocks = airdropMinRadiusBlocks;
        if (airdropMinPlayersOnline < 0) airdropMinPlayersOnline = 0;

        if (menuTips == null || menuTips.isEmpty()) {
            menuTips = defaultMenuTips();
        }
    }

    public void save(Path path) {
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.error("[CobbleverseActivities] Failed to save {}: {}", path, e.getMessage());
        }
    }
}
