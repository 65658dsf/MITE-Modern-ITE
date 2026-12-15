package io.github.ningmeng123.modernite.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.ningmeng123.mite.enchantment.R196EnchantmentCatalog;
import io.github.ningmeng123.mite.progression.GearModifier;
import io.github.ningmeng123.mite.progression.GearProgression;
import io.github.ningmeng123.mite.rules.EquipmentDurabilityRules.ToolFamily;
import io.github.ningmeng123.modernite.content.ExtremeContent;
import io.github.ningmeng123.modernite.gear.ArmorThorns;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Apply the ITE and LH growth rules only while this addon is loaded. @author NingMeng123 */
@Mixin(value = GearModifier.class, remap = false)
public abstract class GearModifierMixin {
    @ModifyReturnValue(method = "isWeapon", at = @At("RETURN"))
    private static boolean modernite$metalClubs(boolean original, ItemStack stack) {
        return original || stack.is(ExtremeContent.METAL_CLUBS);
    }

    @ModifyReturnValue(method = "applies", at = @At("RETURN"))
    private boolean modernite$hammerGeology(boolean original, ItemStack stack) {
        return original || (Object)this == GearModifier.TOOL_GEOLOGY
                && R196EnchantmentCatalog.family(stack) == ToolFamily.WAR_HAMMER && GearProgression.maxLevel(stack) > 0;
    }

    // The base pool checks both directions against the in-progress ranks after every roll.
    @ModifyReturnValue(method = "protection", at = @At("RETURN"))
    private boolean modernite$thornsProtection(boolean original) {
        return original || (Object)this == ArmorThorns.THORNS.getValue();
    }
}
