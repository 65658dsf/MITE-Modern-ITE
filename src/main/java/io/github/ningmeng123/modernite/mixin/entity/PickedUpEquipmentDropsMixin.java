package io.github.ningmeng123.modernite.mixin.entity;

import io.github.ningmeng123.mite.entity.R196Skeleton;
import io.github.ningmeng123.mite.mixin.SourceMobDropChanceAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Return any guaranteed pickup left behind by the native equipment drop pass. @author NingMeng123 */
@Mixin(LivingEntity.class)
public abstract class PickedUpEquipmentDropsMixin {
    @Inject(method = "dropAllDeathLoot", at = @At(value = "INVOKE", shift = At.Shift.AFTER, target =
            "Lnet/minecraft/world/entity/LivingEntity;dropCustomDeathLoot(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;Z)V"))
    private void modernite$returnPickups(ServerLevel level, DamageSource source, CallbackInfo ci) {
        if (!((Object) this instanceof Mob mob) || mob.getType().getCategory() != MobCategory.MONSTER) return;
        // Successful native drops have already emptied their slots. Keep the same cancellable loot transaction.
        for (var slot : EquipmentSlot.values()) {
            ItemStack stack = mob.getItemBySlot(slot);
            if (stack.isEmpty() || ((SourceMobDropChanceAccess) mob).mite$equipmentDropChance(slot) <= 1F) continue;
            mob.spawnAtLocation(stack);
            mob.setItemSlot(slot, ItemStack.EMPTY);
        }
        if (mob instanceof R196Skeleton skeleton && !skeleton.stowedItem().isEmpty()
                && ((StowedWeaponDropChanceAccess) mob).modernite$stowedDropChance() > 1F) {
            skeleton.spawnAtLocation(skeleton.stowedItem());
            skeleton.clearStowedItem();
        }
    }
}
