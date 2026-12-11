package io.github.ningmeng123.modernite.mixin;

import io.github.ningmeng123.mite.phantom.PhantomBladeItem;
import io.github.ningmeng123.mite.phantom.PhantomBladeProjectile;
import io.github.ningmeng123.mite.progression.GearProgressionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PhantomBladeProjectile.class, remap = false)
public abstract class PhantomBladeLaunchMixin {
    @Inject(method = "launch", at = @At("HEAD"))
    private void modernite$rememberFiringBlade(LivingEntity target, CallbackInfo ci) {
        var projectile = (PhantomBladeProjectile)(Object)this;
        if (!(projectile.getOwner() instanceof ServerPlayer owner)) return;
        for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
            ItemStack stack = owner.getInventory().getItem(slot);
            if (stack.getItem() instanceof PhantomBladeItem blade && blade.material().equals(projectile.material())) {
                GearProgressionEvents.projectile(projectile, stack);
                return;
            }
        }
    }
}
