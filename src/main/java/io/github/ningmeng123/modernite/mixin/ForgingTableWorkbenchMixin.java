package io.github.ningmeng123.modernite.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.ningmeng123.mite.crafting.WorkbenchRules;
import io.github.ningmeng123.mite.registry.MiteWorkbenches;
import io.github.ningmeng123.modernite.gear.ExtremeGear;
import io.github.ningmeng123.modernite.gear.GearStationBlock;
import io.github.ningmeng123.modernite.item.MaterialFlintAndSteelItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The same physical workbench check governs preview, timed extraction and JEI. @author NingMeng123 */
@Mixin(value = WorkbenchRules.class, remap = false)
public abstract class ForgingTableWorkbenchMixin {
    @ModifyReturnValue(method = "required", at = @At("RETURN"))
    private static float modernite$flintAndSteelCapacity(float original, ItemStack result) {
        return result.getItem() instanceof MaterialFlintAndSteelItem tool
                ? WorkbenchRules.materialCapacity(tool.material) : original;
    }

    @ModifyReturnValue(method = "requiredWorkbench", at = @At("RETURN"))
    private static Block modernite$forgeWorkbench(Block original, ItemStack result) {
        if (result.getItem() instanceof BlockItem item && item.getBlock() instanceof GearStationBlock station
                && station.tier >= 0) {
            return MiteWorkbenches.TABLES.get(ExtremeGear.FORGE_MATERIALS.get(station.tier)).get();
        }
        return original;
    }
}
