package io.github.ningmeng123.modernite.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.ningmeng123.mite.integration.jei.WorkbenchJeiRecipes;
import io.github.ningmeng123.mite.phantom.PhantomBladeRecipe;
import io.github.ningmeng123.mite.registry.MiteWorkbenches;
import io.github.ningmeng123.modernite.gear.ExtremeGear;
import java.util.List;
import net.minecraft.world.item.crafting.CraftingRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Include blade rings and keep category-wide catalysts valid for forging tables. @author NingMeng123 */
@Mixin(value = WorkbenchJeiRecipes.class, remap = false)
public abstract class PhantomBladeWorkbenchJeiMixin {
    @ModifyReturnValue(method = "supports", at = @At("RETURN"))
    private static boolean modernite$includeBladeRings(boolean supported, CraftingRecipe recipe) {
        return supported || recipe instanceof PhantomBladeRecipe;
    }

    @ModifyReturnValue(method = "categoryCatalysts", at = @At("RETURN"))
    private static List<String> modernite$forgeCatalysts(List<String> original, String categoryId) {
        for (String material : ExtremeGear.FORGE_MATERIALS) {
            if (MiteWorkbenches.TABLES.get(material).getId().toString().equals(categoryId)) return List.of(categoryId);
        }
        return original;
    }
}
