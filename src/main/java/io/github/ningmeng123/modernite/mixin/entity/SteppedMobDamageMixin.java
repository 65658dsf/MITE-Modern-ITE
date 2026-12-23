package io.github.ningmeng123.modernite.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.ningmeng123.modernite.entity.SteppedMobDamage;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Count only after all incoming event listeners have had a chance to cancel. @author NingMeng123 */
@Mixin(LivingEntity.class)
public abstract class SteppedMobDamageMixin {
    @WrapOperation(method = "hurt", at = @At(value = "INVOKE", target =
            "Lnet/neoforged/neoforge/common/CommonHooks;onEntityIncomingDamage(Lnet/minecraft/world/entity/LivingEntity;Lnet/neoforged/neoforge/common/damagesource/DamageContainer;)Z"))
    private boolean modernIte$countBeforeDefense(LivingEntity target, DamageContainer hit, Operation<Boolean> original) {
        boolean canceled = original.call(target, hit);
        if (!canceled && hit.getNewDamage() > 0F && target instanceof Player player && hit.getSource().getEntity() instanceof Mob mob)
            SteppedMobDamage.record(player, mob);
        return canceled;
    }
}
