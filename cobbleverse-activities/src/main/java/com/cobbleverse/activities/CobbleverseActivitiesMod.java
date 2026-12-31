package com.cobbleverse.activities;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import kotlin.Unit;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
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

        // Right-click & Anti-break protection for Supply Airdrop + Gacha / Healing Machine quest tracking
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

        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (!world.method_8608() && player instanceof class_3222 sp) {
                manager.onBlockBroken(sp, state);
            }
        });

        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((world, entity, killedEntity) -> {
            if (entity instanceof class_3222 sp && killedEntity != null) {
                manager.onEntityKilledByPlayer(sp, killedEntity);
            }
        });

        // ==================== COBBLEMON 1.8.4 PROGRESSION HOOKS (ALL 7 PILLARS) ====================
        CobblemonEvents.POKEMON_CAPTURED.subscribe(Priority.NORMAL, event -> {
            manager.onPokemonCaptured(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.BATTLE_FAINTED.subscribe(Priority.NORMAL, event -> {
            manager.onBattleFainted(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.BATTLE_VICTORY.subscribe(Priority.NORMAL, event -> {
            manager.onBattleVictory(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.BATTLE_STARTED_POST.subscribe(Priority.NORMAL, event -> {
            manager.onBattleStartedPost(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.MEGA_EVOLUTION.subscribe(Priority.NORMAL, event -> {
            manager.onMegaEvolution(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.TERASTALLIZATION.subscribe(Priority.NORMAL, event -> {
            manager.onTerastallization(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.ZPOWER_USED.subscribe(Priority.NORMAL, event -> {
            manager.onZMoveUsed(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.HATCH_EGG_POST.subscribe(Priority.NORMAL, event -> {
            manager.onEggHatched(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.COLLECT_EGG.subscribe(Priority.NORMAL, event -> {
            manager.onEggCollected(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.EVOLUTION_COMPLETE.subscribe(Priority.NORMAL, event -> {
            manager.onEvolutionComplete(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.LEVEL_UP_EVENT.subscribe(Priority.NORMAL, event -> {
            manager.onPokemonLevelUp(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.EV_GAINED_EVENT_POST.subscribe(Priority.NORMAL, event -> {
            manager.onEvGained(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.HYPER_TRAINED_IV_POST.subscribe(Priority.NORMAL, event -> {
            manager.onHyperTrainedIv(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.EXPERIENCE_CANDY_USE_POST.subscribe(Priority.NORMAL, event -> {
            manager.onExpCandyUsed(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.HELD_ITEM_POST.subscribe(Priority.NORMAL, event -> {
            manager.onHeldItemChanged(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.FOSSIL_REVIVED.subscribe(Priority.NORMAL, event -> {
            manager.onFossilRevived(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.POKEMON_SCANNED.subscribe(Priority.NORMAL, event -> {
            manager.onPokemonScanned(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.POKEDEX_DATA_CHANGED_POST.subscribe(Priority.NORMAL, event -> {
            manager.onPokedexDataChanged(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.BOBBER_SPAWN_POKEMON_POST.subscribe(Priority.NORMAL, event -> {
            manager.onBobberSpawnPokemon(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.APRICORN_HARVESTED.subscribe(Priority.NORMAL, event -> {
            manager.onApricornHarvested(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.BERRY_HARVEST.subscribe(Priority.NORMAL, event -> {
            manager.onBerryHarvested(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.BERRY_MUTATION_RESULT.subscribe(Priority.NORMAL, event -> {
            manager.onBerryMutated(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.FRIENDSHIP_UPDATED.subscribe(Priority.NORMAL, event -> {
            manager.onFriendshipUpdated(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.POKEMON_HEALED.subscribe(Priority.NORMAL, event -> {
            manager.onPokemonHealed(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.POKEMON_NICKNAMED.subscribe(Priority.NORMAL, event -> {
            manager.onPokemonNicknamed(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.SHOULDER_MOUNT.subscribe(Priority.NORMAL, event -> {
            manager.onShoulderMount(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.FULLNESS_UPDATED.subscribe(Priority.NORMAL, event -> {
            manager.onFullnessUpdated(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.POKE_SNACK_SPAWN_POKEMON_POST.subscribe(Priority.NORMAL, event -> {
            manager.onPokeSnackSpawned(event);
            return Unit.INSTANCE;
        });
        CobblemonEvents.TRADE_EVENT_POST.subscribe(Priority.NORMAL, event -> {
            manager.onTradeCompleted(event);
            return Unit.INSTANCE;
        });

        LOGGER.info("[CobbleverseActivities] Initialized 100% server-side v1.7.2 (Shop v2.0 6-Cat Hub + Bulk Buy x576 + Zero-Hitch Delta In-Place GUI, Hot-Reload menuTips, 50 Daily + 75 Weekly Quests [No Bingo], Bingo, Market, Airdrop, /menu, Colored Anvil + /doiten, Fossil NBT CrashFix)!");
    }
}
