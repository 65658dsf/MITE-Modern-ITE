package io.github.ningmeng123.modernite.gear;

import io.github.ningmeng123.mite.item.EquipmentDurability;
import io.github.ningmeng123.mite.progression.GearModifier;
import io.github.ningmeng123.mite.progression.GearProgression;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

/** LH armor growth is independent of the ordinary Thorns roll. @author NingMeng123 */
public final class ArmorThorns {
    public static final EnumProxy<GearModifier> THORNS = new EnumProxy<>(GearModifier.class,
            ResourceLocation.parse("modern_ite:armor/thorns"), 7, 5, 1F, (Predicate<ItemStack>) GearProgression::isArmor);
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final ThreadLocal<Reflection> PENDING = new ThreadLocal<>();
    private record Reflection(Entity attacker, LivingEntity defender, float damage) {}

    private ArmorThorns() {}

    // Merge the pieces and any successful enchantment roll into one hit so hurt cooldown cannot discard damage.
    public static void melee(Entity attacker, LivingEntity defender, Runnable ordinary) {
        float damage = 0;
        GearModifier thorns = THORNS.getValue();
        for (EquipmentSlot slot : SLOTS) {
            ItemStack armor = defender.getItemBySlot(slot);
            float amount = thorns.value(armor);
            if (amount <= 0 || !thorns.applies(armor)) continue;
            damage += amount;
            EquipmentDurability.hurt(armor, 3, defender, slot);
        }
        if (damage == 0) {
            ordinary.run();
            return;
        }
        Reflection previous = PENDING.get();
        PENDING.set(new Reflection(attacker, defender, damage));
        try {
            ordinary.run();
            float remaining = consumeReflection(attacker, defender);
            if (remaining > 0) attacker.hurt(defender.damageSources().thorns(defender), remaining);
        } finally {
            if (previous == null) PENDING.remove(); else PENDING.set(previous);
        }
    }

    public static float consumeReflection(Entity attacker, Entity defender) {
        Reflection current = PENDING.get();
        if (current == null || current.attacker != attacker || current.defender != defender) return 0;
        PENDING.remove();
        return current.damage;
    }
}
