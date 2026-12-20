package io.github.ningmeng123.modernite.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.ningmeng123.mite.campfire.CampfireInteraction;
import io.github.ningmeng123.modernite.item.MaterialFlintAndSteelItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Keep the base campfire's fuel cap, wet-weather checks and durability payment. @author NingMeng123 */
@Mixin(value = CampfireInteraction.class, remap = false)
public abstract class CampfireIgnitionMixin {
    @ModifyExpressionValue(method = "useOn", at = @At(value = "FIELD",
            target = "Lnet/minecraft/world/item/Items;FLINT_AND_STEEL:Lnet/minecraft/world/item/Item;"))
    private static Item modernite$campfireIgniter(Item iron, UseOnContext context) {
        Item held = context.getItemInHand().getItem();
        return held instanceof MaterialFlintAndSteelItem ? held : iron;
    }
}
