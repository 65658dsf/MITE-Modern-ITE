package io.github.ningmeng123.modernite.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.ningmeng123.modernite.item.MaterialFlintAndSteelItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CandleCakeBlock;
import net.minecraft.world.level.block.TntBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Both blocks check the vanilla item directly, including TNT's damage vs. consume branch. @author NingMeng123 */
@Mixin({TntBlock.class, CandleCakeBlock.class})
public abstract class BlockIgnitionMixin {
    @ModifyExpressionValue(method = "useItemOn", at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/item/Items;FLINT_AND_STEEL:Lnet/minecraft/world/item/Item;"))
    private Item modernite$blockIgniter(Item iron, ItemStack stack) {
        return stack.getItem() instanceof MaterialFlintAndSteelItem ? stack.getItem() : iron;
    }
}
