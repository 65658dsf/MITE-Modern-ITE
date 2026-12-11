package io.github.ningmeng123.modernite.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.ningmeng123.mite.phantom.PhantomBladeItem;
import io.github.ningmeng123.mite.progression.GearProgression;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Passive blades use the normal weapon identity for kill credit, independently of affix levels. @author NingMeng123 */
@Mixin(value = GearProgression.class, remap = false)
public abstract class PhantomBladeProgressionMixin {
    @ModifyReturnValue(method = "canKill", at = @At("RETURN"))
    private static boolean modernite$bladeCanEarnKills(boolean eligible, ItemStack weapon) {
        return eligible || weapon.getItem() instanceof PhantomBladeItem;
    }

    @ModifyExpressionValue(method = "ensureId", at = @At(value = "INVOKE",
            target = "Lio/github/ningmeng123/mite/progression/GearProgression;maxLevel(Lnet/minecraft/world/item/ItemStack;)I"))
    private static int modernite$allowBladeIdentity(int level, ItemStack weapon) {
        return weapon.getItem() instanceof PhantomBladeItem ? 1 : level;
    }
}
