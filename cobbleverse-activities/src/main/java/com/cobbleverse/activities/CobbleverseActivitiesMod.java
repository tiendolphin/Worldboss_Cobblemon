package com.cobbleverse.activities;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import kotlin.Unit;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1269;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CobbleverseActivitiesMod implements ModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("CobbleverseActivities");
    private static ActivitiesManager manager;

    @Override
    public void onInitialize() {
        manager = new ActivitiesManager(FabricLoader.getInstance().getConfigDir());

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            ActivitiesCommands.register(dispatcher, manager)
        );

        ServerLifecycleEvents.SERVER_STARTED.register(srv -> manager.onServerStarted(srv));
        ServerLifecycleEvents.SERVER_STOPPING.register(srv -> manager.onServerStopping());
        ServerTickEvents.END_SERVER_TICK.register(srv -> manager.onServerTick(srv));
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> manager.onEntityLoaded(entity, world));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, srv) ->
            manager.onPlayerJoin(handler.field_14140)
        );

        // Right-click & Anti-break protection for Supply Airdrop Chest
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!world.method_8608() && player instanceof class_3222 sp && world instanceof class_3218 sw) {
                return manager.onUseBlock(sp, sw, hand, hitResult.method_17777());
            }
            return class_1269.field_5811; // PASS
        });

        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            if (!world.method_8608() && world instanceof class_3218 sw && manager.isAirdropBlock(sw, pos)) {
                if (player instanceof class_3222 sp) {
                    sp.method_43496(RewardHelper.txt("✖ Không thể phá Hòm Thính! Hãy bấm chuột phải vào rương để nhận quà.", RewardHelper.RED));
                }
                return false;
            }
            return true;
        });

        // Cobblemon progression events
        CobblemonEvents.POKEMON_CAPTURED.subscribe(Priority.NORMAL, event -> {
            manager.onPokemonCaptured(event);
            return Unit.INSTANCE;
        });

        CobblemonEvents.BATTLE_FAINTED.subscribe(Priority.NORMAL, event -> {
            manager.onBattleFainted(event);
            return Unit.INSTANCE;
        });

        CobblemonEvents.HATCH_EGG_POST.subscribe(Priority.NORMAL, event -> {
            manager.onEggHatched(event);
            return Unit.INSTANCE;
        });

        CobblemonEvents.EVOLUTION_COMPLETE.subscribe(Priority.NORMAL, event -> {
            manager.onEvolutionComplete(event);
            return Unit.INSTANCE;
        });

        LOGGER.info("[CobbleverseActivities] Initialized 100% server-side Quests + Bingo + 1h Market + Airdrop mod!");
    }
}
