package io.github.ningmeng123.modernite.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.ningmeng123.mite.integration.jei.WorkbenchJeiRecipes;
import io.github.ningmeng123.mite.phantom.PhantomBladeRecipe;
import net.minecraft.world.item.crafting.CraftingRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Include phantom blade rings in the material workbench recipe index. @author NingMeng123 */
@Mixin(value = WorkbenchJeiRecipes.class, remap = false)
public abstract class PhantomBladeWorkbenchJeiMixin {
    @ModifyReturnValue(method = "supports", at = @At("RETURN"))
    private static boolean modernite$includeBladeRings(boolean supported, CraftingRecipe recipe) {
        return supported || recipe instanceof PhantomBladeRecipe;
    }
}
