package io.github.ningmeng123.modernite.item;

import io.github.ningmeng123.mite.crafting.WorkbenchRules;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Scale R196's 16 uses for iron (material durability 8) to the other metals. @author NingMeng123 */
public final class MaterialFlintAndSteelItem extends FlintAndSteelItem {
    public final String material;

    public MaterialFlintAndSteelItem(String material, Properties properties) {
        super(properties.durability(Math.round(2F * WorkbenchRules.materialCapacity(material))));
        this.material = material;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.mite.durability",
                Math.max(0, stack.getMaxDamage() - stack.getDamageValue()), stack.getMaxDamage())
                .withStyle(ChatFormatting.GRAY));
    }
}
