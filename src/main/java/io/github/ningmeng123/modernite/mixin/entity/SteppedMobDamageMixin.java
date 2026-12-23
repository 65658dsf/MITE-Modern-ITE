package io.github.ningmeng123.modernite.mixin.entity;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import io.github.ningmeng123.modernite.entity.SteppedMobDamage;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Scope the counter and defense to this hurt invocation, including nested attacks. @author NingMeng123 */
@Mixin(LivingEntity.class)
public abstract class SteppedMobDamageMixin {
    @Shadow protected float lastHurt;

    @WrapOperation(method = "hurt", at = @At(value = "INVOKE", target =
            "Lnet/neoforged/neoforge/common/CommonHooks;onEntityIncomingDamage(Lnet/minecraft/world/entity/LivingEntity;Lnet/neoforged/neoforge/common/damagesource/DamageContainer;)Z"))
    private boolean modernIte$countBeforeDefense(LivingEntity target, DamageContainer hit, Operation<Boolean> original,
            @Share("modernIte$step") LocalRef<SteppedMobDamage> step) {
        if (original.call(target, hit)) return true;
        if (target instanceof Player player) step.set(SteppedMobDamage.begin(player, hit));
        return false;
    }

    @WrapOperation(method = "hurt", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/entity/LivingEntity;actuallyHurt(Lnet/minecraft/world/damagesource/DamageSource;F)V"))
    private void modernIte$defendAfterCooldown(LivingEntity target, DamageSource source, float amount, Operation<Void> original,
            @Share("modernIte$step") LocalRef<SteppedMobDamage> step) {
        if (step.get() == null || step.get().prepareDefense()) original.call(target, source, amount);
    }

    @Inject(method = "hurt", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/damagesource/DamageSource;getEntity()Lnet/minecraft/world/entity/Entity;", ordinal = 0))
    private void modernIte$clearBlockedHit(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir,
            @Share("modernIte$step") LocalRef<SteppedMobDamage> step) {
        // Both cooldown branches have now stored lastHurt. A full R196 block clears that comparison amount.
        if (step.get() != null && step.get().fullyBlocked()) lastHurt = 0F;
    }
}
