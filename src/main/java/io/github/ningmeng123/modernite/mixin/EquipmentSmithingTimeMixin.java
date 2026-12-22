package io.github.ningmeng123.modernite.mixin;

import io.github.ningmeng123.mite.crafting.TimedSmithingController;
import io.github.ningmeng123.mite.rules.EquipmentDurabilityRules.Quality;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Use the base difficulty for smithing time while preserving the item's quality. @author NingMeng123 */
@Mixin(value = TimedSmithingController.class, remap = false)
public abstract class EquipmentSmithingTimeMixin {
    @ModifyArg(method = "period(Lnet/minecraft/server/level/ServerPlayer;Lio/github/ningmeng123/mite/crafting/TimedSmithingController$Prepared;)I",
            at = @At(value = "INVOKE", target = "Lio/github/ningmeng123/mite/rules/EquipmentQualityRules;adjustedDifficulty(FLio/github/ningmeng123/mite/rules/EquipmentDurabilityRules$Quality;)F"),
            index = 1)
    private static Quality modernite$ignoreInheritedQuality(Quality quality) {
        return Quality.AVERAGE;
    }
}
