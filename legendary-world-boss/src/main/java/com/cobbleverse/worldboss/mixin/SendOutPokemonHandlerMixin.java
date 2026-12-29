package com.cobbleverse.worldboss.mixin;

import com.cobblemon.mod.common.net.messages.server.SendOutPokemonPacket;
import com.cobblemon.mod.common.net.serverhandling.storage.SendOutPokemonHandler;
import com.cobbleverse.worldboss.LegendaryWorldBossMod;
import com.cobbleverse.worldboss.WorldBossManager;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 100% Server-side Mixin fixing giant Kaiju (x5..x25) hitbox targeting from underneath or afar:
 * When a player stands INSIDE/UNDERNEATH a colossal Boss's AABB (or >16 blocks away looking up at it),
 * Cobblemon's client raycast returns empty and sends SendOutPokemonPacket instead of BattleChallengePacket.
 * This server-side hook intercepts that R-press and smoothly starts the Co-op World Boss battle!
 * (Holding Shift + R bypasses this hook so players can still send out mounts/normal Pokémon under the Boss.)
 */
@Mixin(value = SendOutPokemonHandler.class, remap = false)
public class SendOutPokemonHandlerMixin {

    @Inject(
        method = "handle(Lcom/cobblemon/mod/common/net/messages/server/SendOutPokemonPacket;Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/class_3222;)V",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private void lwb$interceptSendOutUnderBoss(
        SendOutPokemonPacket packet,
        MinecraftServer server,
        class_3222 player,
        CallbackInfo ci
    ) {
        WorldBossManager manager = LegendaryWorldBossMod.getManager();
        if (manager == null || player == null || packet == null) return;

        if (manager.tryInterceptSendOutForBoss(player, packet.getSlot())) {
            ci.cancel();
        }
    }
}
