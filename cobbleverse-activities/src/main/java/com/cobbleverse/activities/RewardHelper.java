package com.cobbleverse.activities;

import fr.harmex.cobbledollars.common.utils.CobbleDollarsPlayer;
import net.minecraft.class_124;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_2248;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3222;
import net.minecraft.class_5250;
import net.minecraft.class_7923;
import net.minecraft.class_9290;
import net.minecraft.class_9334;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigInteger;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class RewardHelper {
    private static final Logger LOGGER = LoggerFactory.getLogger("CobbleverseActivities");

    public static final class_124 GOLD = class_124.method_533("gold");
    public static final class_124 YELLOW = class_124.method_533("yellow");
    public static final class_124 RED = class_124.method_533("red");
    public static final class_124 DARK_RED = class_124.method_533("dark_red");
    public static final class_124 GREEN = class_124.method_533("green");
    public static final class_124 DARK_GREEN = class_124.method_533("dark_green");
    public static final class_124 AQUA = class_124.method_533("aqua");
    public static final class_124 DARK_AQUA = class_124.method_533("dark_aqua");
    public static final class_124 LIGHT_PURPLE = class_124.method_533("light_purple");
    public static final class_124 DARK_PURPLE = class_124.method_533("dark_purple");
    public static final class_124 GRAY = class_124.method_533("gray");
    public static final class_124 DARK_GRAY = class_124.method_533("dark_gray");
    public static final class_124 WHITE = class_124.method_533("white");
    public static final class_124 BOLD = class_124.method_533("bold");

    private RewardHelper() {}

    public static class_5250 txt(String s, class_124... formats) {
        class_5250 t = class_2561.method_43470(s);
        if (formats != null && formats.length > 0) {
            t = t.method_27695(formats);
        }
        return t;
    }

    public static class_5250 uiText(String s, class_124... formats) {
        class_5250 t = txt(s, formats);
        return t.method_27694(style -> style.method_10978(false));
    }

    public static String fmtNum(long n) {
        return NumberFormat.getNumberInstance(Locale.US).format(n);
    }

    public static String fmtNum(BigInteger n) {
        if (n == null) return "0";
        return NumberFormat.getNumberInstance(Locale.US).format(n);
    }

    public static String fmtTime(long totalSec) {
        if (totalSec < 0) totalSec = 0;
        long d = totalSec / 86400;
        long h = (totalSec % 86400) / 3600;
        long m = (totalSec % 3600) / 60;
        long s = totalSec % 60;
        if (d > 0) return String.format("%dd %02dh %02dm", d, h, m);
        if (h > 0) return String.format("%02d:%02d:%02d", h, m, s);
        return String.format("%02d:%02d", m, s);
    }

    // ==================== COBBLEDOLLARS BRIDGE (VERIFIED ATOMIC) ====================

    public static BigInteger getBalance(class_3222 player) {
        try {
            if (player instanceof CobbleDollarsPlayer cdp) {
                BigInteger bal = cdp.cobbleDollars$getCobbleDollars();
                return bal == null ? BigInteger.ZERO : bal;
            }
        } catch (Throwable t) {
            LOGGER.warn("[CobbleverseActivities] Could not read CobbleDollars balance: {}", t.getMessage());
        }
        return BigInteger.ZERO;
    }

    public static boolean addBalance(class_3222 player, long amount) {
        if (amount <= 0) return true;
        try {
            if (player instanceof CobbleDollarsPlayer cdp) {
                BigInteger before = cdp.cobbleDollars$getCobbleDollars();
                if (before == null) before = BigInteger.ZERO;
                BigInteger expected = before.add(BigInteger.valueOf(amount));
                cdp.cobbleDollars$setCobbleDollars(expected);
                BigInteger after = cdp.cobbleDollars$getCobbleDollars();
                return expected.equals(after);
            }
        } catch (Throwable t) {
            LOGGER.error("[CobbleverseActivities] Failed to add CobbleDollars: {}", t.getMessage());
        }
        return false;
    }

    /**
     * Strictly verifies balance BEFORE and AFTER deduction so a purchase can NEVER succeed without deducting money!
     */
    public static boolean tryDeductBalanceVerified(class_3222 player, long cost) {
        if (cost <= 0) return true;
        try {
            if (!(player instanceof CobbleDollarsPlayer cdp)) {
                LOGGER.error("[CobbleverseActivities] Player {} does not implement CobbleDollarsPlayer!", player.method_5477().getString());
                return false;
            }
            BigInteger before = cdp.cobbleDollars$getCobbleDollars();
            if (before == null) before = BigInteger.ZERO;
            BigInteger price = BigInteger.valueOf(cost);
            if (before.compareTo(price) < 0) return false;

            BigInteger expected = before.subtract(price);
            cdp.cobbleDollars$setCobbleDollars(expected);

            BigInteger after = cdp.cobbleDollars$getCobbleDollars();
            if (!expected.equals(after)) {
                LOGGER.error("[CobbleverseActivities] Deduction verification mismatch! before={}, price={}, after={}", before, price, after);
                return false;
            }
            return true;
        } catch (Throwable t) {
            LOGGER.error("[CobbleverseActivities] Failed to deduct CobbleDollars: {}", t.getMessage());
            return false;
        }
    }

    // ==================== ITEM & BLOCK REGISTRY ====================

    public static class_1792 resolveItem(String itemId, String fallbackId) {
        class_2960 id = class_2960.method_12829(itemId);
        if (id != null && class_7923.field_41178.method_10250(id)) {
            return class_7923.field_41178.method_10223(id);
        }
        if (fallbackId != null) {
            class_2960 fb = class_2960.method_12829(fallbackId);
            if (fb != null && class_7923.field_41178.method_10250(fb)) {
                return class_7923.field_41178.method_10223(fb);
            }
        }
        return class_7923.field_41178.method_10223(class_2960.method_12829("minecraft:paper"));
    }

    public static class_2248 resolveBlock(String blockId, String fallbackId) {
        class_2960 id = class_2960.method_12829(blockId);
        if (id != null && class_7923.field_41175.method_10250(id)) {
            return class_7923.field_41175.method_10223(id);
        }
        class_2960 fb = class_2960.method_12829(fallbackId != null ? fallbackId : "minecraft:air");
        return class_7923.field_41175.method_10223(fb);
    }

    public static String getBlockId(class_2248 block) {
        class_2960 id = class_7923.field_41175.method_10221(block);
        return id == null ? "minecraft:air" : id.toString();
    }

    public static String getItemDisplayName(String itemId) {
        class_2960 id = class_2960.method_12829(itemId);
        if (id != null && class_7923.field_41178.method_10250(id)) {
            class_1792 item = class_7923.field_41178.method_10223(id);
            String s = new class_1799(item, 1).method_7964().getString();
            if (s != null && !s.isEmpty()) return s;
        }
        return itemId;
    }

    public static class_1799 makeIcon(String itemId, int count, class_2561 name, List<class_2561> lore, boolean glint) {
        class_1792 item = resolveItem(itemId, "minecraft:paper");
        class_1799 stack = new class_1799(item, Math.max(1, Math.min(64, count)));
        decorate(stack, name, lore, glint);
        return stack;
    }

    public static class_1799 decorate(class_1799 stack, class_2561 name, List<class_2561> lore, boolean glint) {
        if (name != null) {
            stack.method_57379(class_9334.field_49631, name);
        }
        if (lore != null && !lore.isEmpty()) {
            List<class_2561> clean = new ArrayList<>(lore.size());
            for (class_2561 line : lore) {
                if (line instanceof class_5250 m) {
                    clean.add(m.method_27694(st -> st.method_10978(false)));
                } else {
                    clean.add(line);
                }
            }
            stack.method_57379(class_9334.field_49632, new class_9290(clean));
        }
        if (glint) {
            stack.method_57379(class_9334.field_49641, Boolean.TRUE);
        }
        return stack;
    }

    /**
     * Safely inserts items into player inventory WITHOUT dropping overflow on the ground!
     * Returns exact leftover count that didn't fit (so caller stores it safely in the player's Mailbox).
     */
    public static int giveItemReturnLeftover(class_3222 player, String itemId, int count) {
        if (count <= 0) return 0;
        class_2960 id = class_2960.method_12829(itemId);
        if (id == null || !class_7923.field_41178.method_10250(id)) {
            LOGGER.warn("[CobbleverseActivities] Unknown reward item ID: {}", itemId);
            return 0;
        }
        class_1792 item = class_7923.field_41178.method_10223(id);
        int maxStack = Math.max(1, item.method_7882());
        int remaining = count;
        int leftoverTotal = 0;

        while (remaining > 0) {
            int batch = Math.min(remaining, maxStack);
            class_1799 stack = new class_1799(item, batch);
            player.method_7270(stack);
            if (!stack.method_7960()) {
                leftoverTotal += stack.method_7947();
            }
            remaining -= batch;
        }
        return leftoverTotal;
    }
}
