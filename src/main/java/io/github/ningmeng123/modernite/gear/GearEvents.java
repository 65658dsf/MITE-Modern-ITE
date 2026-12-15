package io.github.ningmeng123.modernite.gear;

import io.github.ningmeng123.mite.item.EquipmentDurability;
import io.github.ningmeng123.mite.progression.GearProgression;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Live socket and forging effects; neither system writes ordinary enchantments. @author NingMeng123 */
public final class GearEvents {
    private GearEvents() {}

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void weaponExperience(LivingExperienceDropEvent event) {
        WeaponKillGrowth.awardExperience(event);
    }

    @SubscribeEvent
    public static void tickStation(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player instanceof ServerPlayer server) GemAscension.hint(server);
        if (!player.level().isClientSide && player.containerMenu instanceof GearStationMenu menu) menu.tick(player);
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void attributes(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        if (ExtremeGear.socketable(stack)) socketAndForgeAttributes(event, stack);
        long kills = WeaponKillGrowth.kills(stack);
        if (kills > 0 && GearProgression.canKill(stack)) {
            event.addModifier(Attributes.ATTACK_DAMAGE, new AttributeModifier(ExtremeGear.id("weapon_kill_damage"),
                    WeaponKillGrowth.bonus(kills), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        }
    }

    private static void socketAndForgeAttributes(ItemAttributeModifierEvent event, ItemStack stack) {
        double factor = GearMath.enhanceFactor(ExtremeGear.grade(stack));
        double attack = ExtremeGear.activeRank(stack, GemType.DAMAGE);
        if (GearProgression.canKill(stack)) {
            double base = 1;
            for (var entry : event.getModifiers()) if (entry.attribute().equals(Attributes.ATTACK_DAMAGE)
                    && entry.modifier().operation() == AttributeModifier.Operation.ADD_VALUE) base += entry.modifier().amount();
            attack += Math.max(0, base) * factor;
        }
        if (EquipmentDurability.toolProfile(stack) != null && attack > 0) event.addModifier(Attributes.ATTACK_DAMAGE,
                new AttributeModifier(ExtremeGear.id("socket_damage"), attack, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        if (stack.getItem() instanceof ArmorItem armor) {
            EquipmentSlot slot = armor.getEquipmentSlot();
            double base = 0;
            for (var entry : List.copyOf(event.getModifiers())) if (entry.attribute().equals(Attributes.ARMOR)
                    && entry.modifier().operation() == AttributeModifier.Operation.ADD_VALUE) base += entry.modifier().amount();
            double protection = ExtremeGear.activeRank(stack, GemType.PROTECTION) * GemType.PROTECTION.rate
                    + (factor * base * .68 + ExtremeGear.grade(stack) / 3D) * .75;
            if (protection > 0) event.addModifier(Attributes.ARMOR, new AttributeModifier(ExtremeGear.id("socket_armor_" + slot.getName()), protection,
                    AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.bySlot(slot));
            double toughness = ExtremeGear.activeRank(stack, GemType.TOUGHNESS) * GemType.TOUGHNESS.rate;
            if (toughness > 0) event.addModifier(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(
                    ExtremeGear.id("socket_toughness_" + slot.getName()), toughness, AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.bySlot(slot));
        }
    }
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void projectileDamage(LivingIncomingDamageEvent event) {
        if (event.getAmount() > 0 && event.getSource().getDirectEntity() instanceof Projectile projectile) {
            double bonus = WeaponKillGrowth.projectileBonus(projectile);
            if (bonus > 0) event.setAmount((float)(event.getAmount() + bonus));
        }
    }
    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void mining(PlayerEvent.BreakSpeed event) {
        ItemStack stack = event.getEntity().getMainHandItem();
        if (!ExtremeGear.socketable(stack) || event.getNewSpeed() <= 0) return;
        float speed = event.getNewSpeed();
        if (!GearProgression.canKill(stack) && !event.getEntity().isInWaterRainOrBubble()) speed *= 1 + GearMath.enhanceFactor(ExtremeGear.grade(stack));
        event.setNewSpeed(speed);
    }
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void incoming(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || event.isCanceled()) return;
        GemType type = event.getSource().is(DamageTypeTags.IS_FIRE) ? GemType.FIREPROOF
                : event.getSource().is(DamageTypeTags.IS_EXPLOSION) ? GemType.EXPLOSION_PROOF : null;
        if (type == null || event.getSource().is(DamageTypeTags.BYPASSES_ENCHANTMENTS)) return;
        // Each eligible chest/leg piece applies its own reduction without allowing negative damage.
        float amount = event.getAmount();
        for (EquipmentSlot slot : List.of(EquipmentSlot.CHEST, EquipmentSlot.LEGS))
            amount *= 1F - ExtremeGear.activeRank(player.getItemBySlot(slot), type) * .125F;
        event.setAmount(amount);
    }
    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        long kills = WeaponKillGrowth.kills(stack);
        if (kills > 0 && GearProgression.canKill(stack)) {
            event.getToolTip().add(Component.translatable("tooltip.modern_ite.weapon_kills", kills, WeaponKillGrowth.displayBonus(kills))
                    .withStyle(ChatFormatting.DARK_GREEN));
        }
        if (!ExtremeGear.socketable(stack)) return;
        int grade = ExtremeGear.grade(stack), grindings = stack.getOrDefault(ExtremeGear.GRINDINGS.get(), 0);
        if (grade > 0) event.getToolTip().add(Component.translatable("tooltip.modern_ite.forge_grade", grade,
                Math.round(GearMath.enhanceFactor(grade) * 100)).withStyle(ChatFormatting.GOLD));
        if (grindings > 0) event.getToolTip().add(Component.translatable("tooltip.modern_ite.grindings", grindings).withStyle(ChatFormatting.AQUA));
        for (GemType type : GemType.values()) {
            int rank = ExtremeGear.rank(stack, type);
            if (rank > 0) event.getToolTip().add(Component.translatable("tooltip.modern_ite.socket", Component.translatable("gem.modern_ite." + type.id), rank)
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }
}
