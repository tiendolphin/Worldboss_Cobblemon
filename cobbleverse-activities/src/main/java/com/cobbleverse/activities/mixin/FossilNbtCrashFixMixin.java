package com.cobbleverse.activities.mixin;

import com.cobblemon.mod.common.block.multiblock.FossilMultiblockStructure;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_2350;
import net.minecraft.class_2487;
import net.minecraft.class_7225;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * 100% Server-side crash fix for Cobblemon 1.8.4 FossilMultiblockStructure:
 * 1. Prevents `IllegalStateException: Value must be within range [1;99]: 0; Item must not be minecraft:air`
 *    inside `FossilMultiblockStructure.writeToNbt` (line 636) whenever an empty/air ItemStack ends up in `fossilInventory`.
 * 2. Prevents `NullPointerException` inside `writeToNbt` (line 638) if `tankConnectorDirection` is null.
 */
@Mixin(value = FossilMultiblockStructure.class, remap = false)
public class FossilNbtCrashFixMixin {

    @Shadow(remap = false)
    private List<class_1799> fossilInventory;

    @Shadow(remap = false)
    private class_2350 tankConnectorDirection;

    @Inject(
        method = "writeToNbt(Lnet/minecraft/class_7225$class_7874;)Lnet/minecraft/class_2487;",
        at = @At("HEAD"),
        remap = false
    )
    private void cva$sanitizeFossilInventoryBeforeNbt(
        class_7225.class_7874 registryLookup,
        CallbackInfoReturnable<class_2487> cir
    ) {
        if (this.fossilInventory != null && !this.fossilInventory.isEmpty()) {
            this.fossilInventory.removeIf(st -> st == null || st.method_7960());
        }
        if (this.tankConnectorDirection == null) {
            this.tankConnectorDirection = class_2350.field_11043; // NORTH safe fallback
        }
    }

    @Inject(
        method = "updateFossilType(Lnet/minecraft/class_1937;)V",
        at = @At("HEAD"),
        remap = false
    )
    private void cva$sanitizeFossilInventoryBeforeTypeCheck(
        class_1937 world,
        CallbackInfo ci
    ) {
        if (this.fossilInventory != null && !this.fossilInventory.isEmpty()) {
            this.fossilInventory.removeIf(st -> st == null || st.method_7960());
        }
    }

    @Inject(
        method = "insertFossil(Lnet/minecraft/class_1799;Lnet/minecraft/class_1937;)Z",
        at = @At("HEAD"),
        cancellable = true,
        remap = false
    )
    private void cva$blockEmptyFossilInsert(
        class_1799 stack,
        class_1937 world,
        CallbackInfoReturnable<Boolean> cir
    ) {
        if (stack == null || stack.method_7960()) {
            cir.setReturnValue(false);
        }
    }
}
