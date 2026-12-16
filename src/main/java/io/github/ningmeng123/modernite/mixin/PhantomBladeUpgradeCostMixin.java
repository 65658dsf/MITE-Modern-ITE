package io.github.ningmeng123.modernite.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.ningmeng123.mite.crafting.MaterialUpgradeRequirements;
import io.github.ningmeng123.mite.crafting.SmithingRecipeIngredients;
import io.github.ningmeng123.mite.phantom.PhantomBladeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Matching, timed payment and the recipe viewer all consult this count. @author NingMeng123 */
@Mixin(value = MaterialUpgradeRequirements.class, remap = false)
public abstract class PhantomBladeUpgradeCostMixin {
    @ModifyReturnValue(method = "additionCount", at = @At("RETURN"))
    private static int modernite$bladeUpgradeAdditionCount(int original, SmithingRecipe recipe, ItemStack result) {
        if (result.getItem() instanceof PhantomBladeItem && recipe instanceof SmithingRecipeIngredients ingredients) {
            for (ItemStack base : ingredients.mite$baseIngredient().getItems()) {
                if (base.getItem() instanceof PhantomBladeItem) return 2;
            }
        }
        return original;
    }
}
