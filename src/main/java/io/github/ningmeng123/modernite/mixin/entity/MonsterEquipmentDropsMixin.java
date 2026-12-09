package io.github.ningmeng123.modernite.mixin.entity;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.ningmeng123.mite.crafting.MaterialAnvilRules;
import io.github.ningmeng123.mite.entity.MobEquipmentDrops;
import io.github.ningmeng123.mite.item.R196CarrotOnAStickItem;
import io.github.ningmeng123.mite.phantom.PhantomBladeItem;
import io.github.ningmeng123.modernite.content.ExtremeContent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Applies ITE's material limit at the shared natural monster equipment drop check. @author NingMeng123 */
@Mixin(value = MobEquipmentDrops.class, remap = false)
public abstract class MonsterEquipmentDropsMixin {
    @ModifyReturnValue(method = "blocksNaturalDrop", at = @At("RETURN"))
    private static boolean modernite$restrictNaturalEquipment(boolean blocked, ItemStack stack) {
        if (blocked || stack.isEmpty()) return blocked;

        // Anvil definitions distinguish rusted iron from the iron it yields when recycled.
        var material = MaterialAnvilRules.material(stack);
        if (material != null) return !modernite$allowedMaterial(material.name());
        return switch (stack.getItem()) {
            case R196CarrotOnAStickItem rod -> !modernite$allowedMaterial(rod.material().id);
            case PhantomBladeItem blade -> !modernite$allowedMaterial(blade.material());
            case ArmorItem armor -> !armor.getMaterial().equals(ArmorMaterials.LEATHER);
            case TieredItem tool -> tool.getTier() != Tiers.WOOD;
            default -> {
                if (stack.is(Items.BOW) || stack.is(Items.CROSSBOW) || stack.is(ExtremeContent.CROSSBOW.get())) yield false;
                // The thief uses an iron door as a shield. Ordinary carried resources can still drop.
                yield stack.is(Items.IRON_DOOR) || stack.getItem().components().has(DataComponents.MAX_DAMAGE);
            }
        };
    }

    @Unique
    private static boolean modernite$allowedMaterial(String material) {
        return switch (material) {
            case "rusted_iron", "leather", "wood", "flint" -> true;
            default -> false;
        };
    }
}
