package io.github.ningmeng123.modernite.mixin.entity;

import io.github.ningmeng123.mite.entity.BloodMoonEquipment;
import io.github.ningmeng123.modernite.entity.ExtremeKind;
import io.github.ningmeng123.modernite.entity.ExtremeMob;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A death mimic gets its equipment from the player at every world age. @author NingMeng123 */
@Mixin(value = BloodMoonEquipment.class, remap = false)
public abstract class PlayerMimicEquipmentMixin {
    @Inject(method = "handles", at = @At("HEAD"), cancellable = true)
    private static void modernIte$excludePlayerMimic(Mob mob, CallbackInfoReturnable<Boolean> result) {
        if (mob instanceof ExtremeMob state && state.extremeKind() == ExtremeKind.MIMIC_ZOMBIE)
            result.setReturnValue(false);
    }
}
