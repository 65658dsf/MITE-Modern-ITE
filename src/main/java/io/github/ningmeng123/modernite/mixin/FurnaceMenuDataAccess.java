package io.github.ningmeng123.modernite.mixin;

import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.ContainerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Exposes the synchronized cycle length even when a furnace is idle or renamed. @author NingMeng123 */
@Mixin(AbstractFurnaceMenu.class)
public interface FurnaceMenuDataAccess {
    @Accessor("data") ContainerData modernite$furnaceData();
}
