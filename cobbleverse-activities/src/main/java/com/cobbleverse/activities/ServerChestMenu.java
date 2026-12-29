package com.cobbleverse.activities;

import net.minecraft.class_1277;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1707;
import net.minecraft.class_1713;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_3222;
import net.minecraft.class_3917;
import net.minecraft.class_747;

import java.util.HashMap;
import java.util.Map;

/**
 * 100% Server-Side anti-steal 6-row Chest GUI (54 slots) using vanilla GenericContainerScreenHandler.
 * Players see real 3D Cobblemon Pokemon sprites & Vietnamese tooltips with ZERO client mods required!
 */
public final class ServerChestMenu {
    @FunctionalInterface
    public interface ClickHandler {
        void onClick(class_3222 player, int slot, int button, class_1713 actionType);
    }

    private final class_2561 title;
    private final class_1277 inv = new class_1277(54);
    private final Map<Integer, ClickHandler> handlers = new HashMap<>();

    public ServerChestMenu(class_2561 title) {
        this.title = title;
    }

    public void fillBackground(class_1799 filler) {
        for (int i = 0; i < 54; i++) {
            inv.method_5447(i, filler.method_7972());
        }
    }

    public void setSlot(int slot, class_1799 stack, ClickHandler onClick) {
        if (slot < 0 || slot >= 54) return;
        inv.method_5447(slot, stack);
        if (onClick != null) {
            handlers.put(slot, onClick);
        } else {
            handlers.remove(slot);
        }
    }

    public void open(class_3222 player) {
        player.method_17355(new class_747((syncId, playerInv, p) -> new ReadOnlyHandler(syncId, playerInv, inv, handlers), title));
    }

    private static final class ReadOnlyHandler extends class_1707 {
        private final Map<Integer, ClickHandler> handlers;

        ReadOnlyHandler(int syncId, class_1661 playerInv, class_1277 container, Map<Integer, ClickHandler> handlers) {
            super(class_3917.field_17327, syncId, playerInv, container, 6);
            this.handlers = handlers;
        }

        @Override
        public boolean method_7597(class_1657 player) {
            return true;
        }

        @Override
        public class_1799 method_7601(class_1657 player, int index) {
            return class_1799.field_8037;
        }

        @Override
        public void method_7593(int slotIndex, int button, class_1713 actionType, class_1657 player) {
            // Block ALL item pickup/movement — trigger server callback on menu slot clicks only
            if (player instanceof class_3222 sp && slotIndex >= 0 && slotIndex < 54) {
                ClickHandler cb = handlers.get(slotIndex);
                if (cb != null) {
                    cb.onClick(sp, slotIndex, button, actionType);
                }
                // Only resync if the player STILL has THIS exact menu open (avoid clobbering newly opened tab!)
                if (sp.field_7512 == this) {
                    this.method_34252();
                    this.method_37420();
                }
                return;
            }
            this.method_34252();
            this.method_37420();
        }
    }
}
