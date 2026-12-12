package io.github.ningmeng123.modernite.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.ningmeng123.mite.mining.FunctionalBlockMining;
import io.github.ningmeng123.modernite.gear.GearStationBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Give both gear stations the base workbench's mining progress and drops. @author NingMeng123 */
@Mixin(value = FunctionalBlockMining.class, remap = false)
public abstract class GearStationMiningMixin {
    @ModifyReturnValue(method = "portableWithoutOwner", at = @At("RETURN"))
    private static boolean modernite$portableGearStations(boolean portable, BlockState state) {
        return portable || state.getBlock() instanceof GearStationBlock;
    }
}
