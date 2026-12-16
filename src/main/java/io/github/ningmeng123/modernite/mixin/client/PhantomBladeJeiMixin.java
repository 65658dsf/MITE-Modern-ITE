package io.github.ningmeng123.modernite.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.ningmeng123.mite.integration.jei.SmithingJeiCategory;
import io.github.ningmeng123.mite.integration.jei.SmithingJeiRecipe;
import io.github.ningmeng123.mite.phantom.PhantomBladeItem;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Read the upgrade material from the addition slot. @author NingMeng123 */
@Mixin(value = SmithingJeiCategory.class, remap = false)
public abstract class PhantomBladeJeiMixin {
    @ModifyExpressionValue(method = "draw(Lio/github/ningmeng123/mite/integration/jei/SmithingJeiRecipe;Lmezz/jei/api/gui/ingredient/IRecipeSlotsView;Lnet/minecraft/client/gui/GuiGraphics;DD)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getHoverName()Lnet/minecraft/network/chat/Component;"))
    private Component modernite$upgradeMaterialName(Component original, SmithingJeiRecipe recipe) {
        return recipe.bases().getFirst().getItem() instanceof PhantomBladeItem && !recipe.additions().isEmpty()
                ? recipe.additions().getFirst().getHoverName() : original;
    }
}
