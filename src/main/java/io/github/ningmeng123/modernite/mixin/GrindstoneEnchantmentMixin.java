package io.github.ningmeng123.modernite.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Only level-one non-curse enchantments are removable, including those stored on books. @author NingMeng123 */
@Mixin(GrindstoneMenu.class)
public abstract class GrindstoneEnchantmentMixin {
    @Shadow private int xp;

    @ModifyArg(method = "removeNonCursesFrom", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;updateEnchantments(Lnet/minecraft/world/item/ItemStack;Ljava/util/function/Consumer;)Lnet/minecraft/world/item/enchantment/ItemEnchantments;"), index = 1)
    private Consumer<ItemEnchantments.Mutable> modernite$removeLevelOne(Consumer<ItemEnchantments.Mutable> original) {
        return levels -> levels.removeIf(enchantment -> levels.getLevel(enchantment) == 1 && !enchantment.is(EnchantmentTags.CURSE));
    }

    @ModifyReturnValue(method = "computeResult", at = @At("RETURN"))
    private ItemStack modernite$priceDisenchanting(ItemStack result, ItemStack top, ItemStack bottom) {
        if (result.isEmpty()) return result;
        var remaining = EnchantmentHelper.getEnchantmentsForCrafting(result);
        long totalLevels = 0;
        int enchantmentCount = 0;
        boolean removed = false;
        for (ItemStack input : List.of(top, bottom)) {
            var enchantments = EnchantmentHelper.getEnchantmentsForCrafting(input);
            enchantmentCount += enchantments.size();
            for (var entry : enchantments.entrySet()) {
                totalLevels += entry.getIntValue();
                if (remaining.getLevel(entry.getKey()) == 0) removed = true;
            }
        }
        if (!removed && (top.isEmpty() || bottom.isEmpty())) return ItemStack.EMPTY;
        int cost = removed ? (int)Math.min(Integer.MAX_VALUE, totalLevels * enchantmentCount * 1000L) : 0;
        // MITE uses twice the cached native reward for both the synchronized quote and the final debit.
        xp = Math.ceilDiv(cost, 2);
        return result;
    }
}
