package io.github.ningmeng123.modernite.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.ningmeng123.mite.entity.MonsterHunting;
import io.github.ningmeng123.mite.progression.GearProgressionEvents;
import io.github.ningmeng123.modernite.gear.WeaponKillGrowth;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GearProgressionEvents.class, remap = false)
public abstract class WeaponKillGrowthMixin {
    // The native reward has already checked the death, shooter, original weapon and duplicate credit.
    @WrapOperation(method = "killed", at = @At(value = "INVOKE", target =
            "Lio/github/ningmeng123/mite/progression/GearProgression;award(Lnet/minecraft/world/item/ItemStack;JLnet/minecraft/server/level/ServerPlayer;)V"))
    private static void modernite$countMonster(ItemStack weapon, long xp, ServerPlayer player, Operation<Void> original, LivingDeathEvent event) {
        WeaponKillGrowth.creditExperience(event.getEntity(), player, weapon);
        if (event.getEntity() instanceof Mob mob && MonsterHunting.monster(mob)) WeaponKillGrowth.record(weapon);
        original.call(weapon, xp, player);
    }

    @Inject(method = "projectile", at = @At("RETURN"))
    private static void modernite$snapshotDamage(Projectile projectile, ItemStack weapon, CallbackInfo ci) {
        WeaponKillGrowth.fired(projectile, weapon);
    }
}
