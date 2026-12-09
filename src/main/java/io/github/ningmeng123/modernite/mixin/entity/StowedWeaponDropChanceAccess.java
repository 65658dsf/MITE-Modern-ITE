package io.github.ningmeng123.modernite.mixin.entity;

import io.github.ningmeng123.mite.entity.R196Skeleton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The guardian saves the pickup guarantee alongside its stowed weapon. @author NingMeng123 */
@Mixin(value = R196Skeleton.class, remap = false)
public interface StowedWeaponDropChanceAccess {
    @Accessor("stowedDropChance") float modernite$stowedDropChance();
}
