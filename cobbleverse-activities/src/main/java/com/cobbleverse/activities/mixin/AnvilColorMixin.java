package com.cobbleverse.activities.mixin;

import com.cobbleverse.activities.ColorTextParser;
import net.minecraft.class_1661;
import net.minecraft.class_1706;
import net.minecraft.class_1799;
import net.minecraft.class_3914;
import net.minecraft.class_3917;
import net.minecraft.class_4861;
import net.minecraft.class_5250;
import net.minecraft.class_9334;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 100% Server-side Mixin for Vanilla AnvilMenu (class_1706).
 * Lets ANY player type '&' color/format codes, '&#RRGGBB' Hex colors, or '<#RRGGBB:#RRGGBB>text</g>'
 * gradients directly inside a Vanilla Anvil rename box — zero client mod needed!
 */
@Mixin(value = class_1706.class, remap = false)
public abstract class AnvilColorMixin extends class_4861 {

    @Shadow(remap = false)
    private String field_7774;

    protected AnvilColorMixin(class_3917<?> type, int syncId, class_1661 playerInventory, class_3914 access) {
        super(type, syncId, playerInventory, access);
    }

    @Inject(method = "method_24928()V", at = @At("TAIL"), remap = false)
    private void cva$applyColoredAnvilName(CallbackInfo ci) {
        if (this.field_7774 == null || this.field_7774.isEmpty()) return;
        if (!ColorTextParser.hasFormatCodes(this.field_7774)) return;

        class_1799 output = this.field_22479.method_5438(0);
        if (output == null || output.method_7960()) return;

        class_5250 formatted = ColorTextParser.parse(this.field_7774);
        if (formatted.getString().isEmpty()) return;

        output.method_57379(class_9334.field_49631, formatted);
        this.method_7623();
    }
}
