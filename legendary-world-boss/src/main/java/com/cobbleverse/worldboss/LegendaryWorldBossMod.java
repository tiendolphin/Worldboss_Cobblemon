package com.cobbleverse.worldboss;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.battles.BattleEndedEvent;
import com.cobblemon.mod.common.api.events.battles.BattleStartedEvent;
import com.cobblemon.mod.common.api.events.battles.BattleVictoryEvent;
import com.cobblemon.mod.common.api.events.pokeball.PokeBallCaptureCalculatedEvent;
import com.cobblemon.mod.common.api.events.pokeball.PokemonCatchRateEvent;
import com.cobblemon.mod.common.api.events.pokeball.ThrownPokeballHitEvent;
import com.cobblemon.mod.common.api.events.pokemon.PokemonCapturedEvent;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Consumer;

public class LegendaryWorldBossMod implements ModInitializer {
    public static final String MOD_ID = "legendary_world_boss";
    private static final Logger LOGGER = LoggerFactory.getLogger("LegendaryWorldBoss");

    private static WorldBossManager manager;

    @Override
    public void onInitialize() {
        manager = new WorldBossManager(FabricLoader.getInstance().getConfigDir());

        // Fabric server lifecycle & tick hooks
        ServerLifecycleEvents.SERVER_STARTED.register(manager::onServerStarted);
        ServerLifecycleEvents.SERVER_STOPPING.register(srv -> manager.onServerStopping());
        ServerTickEvents.END_SERVER_TICK.register(manager::onServerTick);
        ServerEntityEvents.ENTITY_LOAD.register(manager::onEntityLoaded);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, srv) -> manager.onPlayerJoin(handler.field_14140));

        // Register /worldboss and /wb commands
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            WorldBossCommands.register(dispatcher, manager));

        // Cobblemon battle & capture hooks (100% server-side)
        CobblemonEvents.BATTLE_STARTED_PRE.subscribe(Priority.HIGH, (Consumer<BattleStartedEvent.Pre>) manager::onBattleStartedPre);
        CobblemonEvents.BATTLE_STARTED_POST.subscribe(Priority.HIGHEST, (Consumer<BattleStartedEvent.Post>) manager::onBattleStartedPost);
        CobblemonEvents.BATTLE_VICTORY.subscribe(Priority.NORMAL, (Consumer<BattleVictoryEvent>) manager::onBattleVictory);
        CobblemonEvents.BATTLE_ENDED.subscribe(Priority.NORMAL, (Consumer<BattleEndedEvent>) manager::onBattleEnded);

        CobblemonEvents.THROWN_POKEBALL_HIT.subscribe(Priority.HIGHEST, (Consumer<ThrownPokeballHitEvent>) manager::onThrownPokeballHit);
        CobblemonEvents.POKEMON_CATCH_RATE.subscribe(Priority.HIGH, (Consumer<PokemonCatchRateEvent>) manager::onPokemonCatchRate);
        CobblemonEvents.POKE_BALL_CAPTURE_CALCULATED.subscribe(Priority.HIGH, (Consumer<PokeBallCaptureCalculatedEvent>) manager::onCaptureCalculated);
        CobblemonEvents.POKEMON_CAPTURED.subscribe(Priority.HIGH, (Consumer<PokemonCapturedEvent>) manager::onPokemonCaptured);

        LOGGER.info("[LegendaryWorldBoss] Initialized 100% server-side Legendary & Mythical World Boss mod!");
    }

    public static WorldBossManager getManager() {
        return manager;
    }
}
