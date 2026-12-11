package io.github.ningmeng123.modernite.mixin;

import io.github.ningmeng123.mite.crafting.MaterialEquipmentUpgrade;
import io.github.ningmeng123.mite.crafting.MaterialUpgradeRequirements;
import io.github.ningmeng123.mite.phantom.PhantomBladeItem;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Carry personal item components forward when reforging an existing blade. @author NingMeng123 */
@Mixin(SmithingTransformRecipe.class)
public abstract class PhantomBladeUpgradeMixin {
    @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/SmithingRecipeInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD"), cancellable = true)
    private void modernite$upgradeBlade(SmithingRecipeInput input, HolderLookup.Provider registries, CallbackInfoReturnable<ItemStack> cir) {
        if (!(input.base().getItem() instanceof PhantomBladeItem) || !MaterialUpgradeRequirements.usesTemplate(input.template())) return;
        ItemStack output = ((SmithingTransformRecipe)(Object)this).getResultItem(registries);
        if (output.getItem() instanceof PhantomBladeItem) {
            ItemStack upgraded = MaterialEquipmentUpgrade.assemble(input.base(), output.getItem());
            upgraded.applyComponents(output.getComponentsPatch());
            cir.setReturnValue(upgraded);
        }
    }
}
