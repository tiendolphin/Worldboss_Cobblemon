package com.cobbleverse.worldboss.mixin;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.net.messages.server.BattleChallengePacket;
import com.cobblemon.mod.common.net.serverhandling.ChallengeHandler;
import com.cobbleverse.worldboss.LegendaryWorldBossMod;
import com.cobbleverse.worldboss.WorldBossManager;
import net.minecraft.class_1297;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 100% Server-side Mixin allowing ANY number of players to simultaneously challenge
 * the active World Boss by pressing R (sending out their Pokémon) without waiting in line!
 */
@Mixin(value = ChallengeHandler.class, remap = false)
public class ChallengeHandlerMixin {

    @Inject(
        method = "handle(Lcom/cobblemon/mod/common/net/messages/server/BattleChallengePacket;Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/class_3222;)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private void lwb$handleWorldBossChallenge(
        BattleChallengePacket packet,
        MinecraftServer server,
        class_3222 player,
        CallbackInfo ci
    ) {
        WorldBossManager manager = LegendaryWorldBossMod.getManager();
        if (manager == null || player == null || packet == null) return;

        class_1297 target = player.method_37908().method_8469(packet.getTargetedEntityId());
        if (target instanceof PokemonEntity pe && manager.isActiveWorldBossEntity(pe)) {
            ci.cancel();
            manager.handleBossBattleChallenge(player, pe, packet.getSelectedPokemonId());
        }
    }
}
