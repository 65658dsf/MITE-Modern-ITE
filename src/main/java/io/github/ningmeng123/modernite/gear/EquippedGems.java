package io.github.ningmeng123.modernite.gear;

import java.util.List;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

/** Shared socket rules for the chest medal and its server-side unlock. @author NingMeng123 */
public final class EquippedGems {
    public static final int FULL_SET = 25;
    public static final List<EquipmentSlot> ARMOR = List.of(
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
    public static final List<EquipmentSlot> SOURCES = List.of(
            EquipmentSlot.CHEST, EquipmentSlot.HEAD, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND);

    private EquippedGems() {}

    public static boolean supported(ItemStack stack) {
        return !stack.isEmpty() && !(stack.getItem() instanceof AnimalArmorItem)
                && (stack.getItem() instanceof ArmorItem || ExtremeGear.socketable(stack));
    }

    public static boolean contributes(ItemStack stack, EquipmentSlot slot) {
        if (stack.getItem() instanceof ArmorItem armor)
            return ARMOR.contains(slot) && armor.getEquipmentSlot() == slot && supported(stack);
        return slot == EquipmentSlot.MAINHAND && supported(stack);
    }

    public static boolean full(LivingEntity wearer) {
        int count = 0;
        for (EquipmentSlot slot : SOURCES) {
            ItemStack stack = wearer.getItemBySlot(slot);
            if (!stack.has(ExtremeGear.SOCKETS.get()) || !contributes(stack, slot)) continue;
            for (int code : ExtremeGear.sockets(stack).values())
                if (code != 0 && ++count >= FULL_SET) return true;
        }
        return false;
    }
}
