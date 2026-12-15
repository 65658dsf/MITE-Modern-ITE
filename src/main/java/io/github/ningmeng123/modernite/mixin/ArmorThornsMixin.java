package io.github.ningmeng123.modernite.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.ningmeng123.mite.enchantment.SourceEnchantmentCombat;
import io.github.ningmeng123.modernite.gear.ArmorThorns;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Only the two successful melee branches can start a growth reflection. @author NingMeng123 */
@Mixin(value = SourceEnchantmentCombat.class, remap = false)
public abstract class ArmorThornsMixin {
    @WrapOperation(method = "melee", require = 2, at = @At(value = "INVOKE", target =
            "Lio/github/ningmeng123/mite/enchantment/SourceEnchantmentCombat;thorns(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/LivingEntity;)V"))
    private static void modernite$reflectMelee(Entity attacker, LivingEntity defender, Operation<Void> original) {
        ArmorThorns.melee(attacker, defender, () -> original.call(attacker, defender));
    }

    @WrapOperation(method = "thorns(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/util/RandomSource;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
    private static boolean modernite$mergeReflection(Entity attacker, DamageSource source, float damage, Operation<Boolean> original) {
        return original.call(attacker, source, damage + ArmorThorns.consumeReflection(attacker, source.getEntity()));
    }
}
