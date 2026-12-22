package io.github.ningmeng123.modernite.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.ningmeng123.mite.crafting.SmithingTableTier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The server and JEI share the vibranium workbench's fixed 25-tick period. @author NingMeng123 */
@Mixin(value = SmithingTableTier.class, remap = false)
public abstract class VibraniumSmithingTableMixin {
    @ModifyReturnValue(method = "duration", at = @At("RETURN"))
    private int modernite$vibraniumDuration(int original) {
        return (Object) this == SmithingTableTier.VIBRANIUM ? 25 : original;
    }

    // JEI shows a fractional speed bonus only for tables with a nonzero divisor.
    @ModifyReturnValue(method = "timeReductionDivisor", at = @At("RETURN"))
    private int modernite$vibraniumReductionDivisor(int original) {
        return (Object) this == SmithingTableTier.VIBRANIUM ? 0 : original;
    }
}
