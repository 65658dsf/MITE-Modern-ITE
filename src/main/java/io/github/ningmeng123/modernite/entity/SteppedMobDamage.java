package io.github.ningmeng123.modernite.entity;

import io.github.ningmeng123.mite.item.EquipmentDurability;
import io.github.ningmeng123.mite.item.SourceArmorDefense;
import io.github.ningmeng123.mite.progression.GearModifierEffects;
import io.github.ningmeng123.mite.rules.SourceArmorDefenseRules;
import io.github.ningmeng123.modernite.ExtremeRules;
import io.github.ningmeng123.modernite.config.IteConfig;
import io.github.ningmeng123.modernite.enchantment.ExtremeEnchantments;
import io.github.ningmeng123.modernite.item.IteItemRules;
import java.util.Collections;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.common.damagesource.DamageContainer.Reduction;
import org.jetbrains.annotations.Nullable;

/** One accepted mob hit, from ITE's attack counter through R196 player defense. @author NingMeng123 */
public final class SteppedMobDamage {
    private static final String HISTORY = "modern_ite:stepped_mobs_v1";
    private static final int MAX_ATTACKERS = 256;
    private static final int MAX_HITS = 1_000_000;
    private static final float MAX_DAMAGE_MULTIPLIER = 1.5F;
    private final Player player;
    private final DamageContainer hit;
    private final boolean lightningArrow;
    private boolean fullyBlocked;

    private SteppedMobDamage(Player player, DamageContainer hit, boolean lightningArrow) {
        this.player = player;
        this.hit = hit;
        this.lightningArrow = lightningArrow;
    }

    private static @Nullable Mob responsibleMob(LivingEntity target, DamageSource source) {
        if (!(target instanceof Player) || !(target.level() instanceof ServerLevel level)
                || !(source.getEntity() instanceof Mob mob) || mob instanceof EnderDragon || mob instanceof Slime) return null;
        // EntityPlayerTrans uses progress only as an enable check, never as a damage multiplier.
        double progress = IteConfig.number("stepped_mob_damage_factor")
                + (float) ExtremeRules.currentDay(level) / IteConfig.integer("stepped_mob_damage_progress_increase_day");
        return Math.min(progress, IteConfig.number("stepped_mob_damage_progress_max")) != 0 ? mob : null;
    }

    public static boolean applies(LivingEntity target, DamageSource source) {
        return responsibleMob(target, source) != null;
    }

    public static @Nullable SteppedMobDamage begin(Player player, DamageContainer hit) {
        Mob attacker = responsibleMob(player, hit.getSource());
        if (attacker == null || !(hit.getNewDamage() > 0)) return null;
        var data = player.getPersistentData();
        var hits = data.getCompound(HISTORY);
        String key = attacker.getStringUUID();
        if (!hits.contains(key) && hits.size() >= MAX_ATTACKERS) hits.remove(Collections.min(hits.getAllKeys()));
        int previous = Math.clamp(hits.getInt(key), 0, MAX_HITS);
        hits.putInt(key, Math.min(previous + 1, MAX_HITS));
        data.put(HISTORY, hits);
        // Extreme's EntityArrowMixin supplies six absolute points before EntityPlayerTrans adds the count.
        float lightning = ExtremeMobEvents.lightningArrowDamage(hit.getSource());
        float base = lightning > 0F ? lightning : hit.getNewDamage();
        // Count every attack, but cap the total against this hit's own damage before defense.
        float stepped = Math.min(base + previous, base * MAX_DAMAGE_MULTIPLIER);
        hit.setNewDamage(Math.max(1F, stepped));
        return new SteppedMobDamage(player, hit, lightning > 0F);
    }

    public boolean prepareDefense() {
        // The cooldown has already subtracted the last hit. A fractional difference cannot wear armor.
        float amount = hit.getNewDamage();
        if (amount < 1F) {
            hit.setNewDamage(0F);
            return false;
        }
        var source = hit.getSource();
        var flags = SourceArmorDefense.flags(source);
        boolean absolute = lightningArrow || flags.absolute();
        if (!absolute) {
            if (!flags.bypassesMundaneArmor())
                amount = Math.max(1F, ExtremeEnchantments.guardDamage(player, source, amount));
            if (!flags.ignoresProtectionEnchantments() && IteItemRules.fullProtectionFive(player))
                amount *= 1D - IteConfig.number("all_protection_v_defence_fraction");
        }
        hit.setNewDamage(amount);
        // Snapshot protection before native armor wear. The roll runs after that wear, just as in Damage.java.
        float protection = absolute ? 0F : protection(source, flags);
        hit.addModifier(Reduction.ARMOR, (damage, ignored) -> {
            float incoming = damage.getNewDamage();
            float remaining = SourceArmorDefenseRules.damage(incoming, protection, 0F, absolute, player.getRandom()::nextFloat);
            fullyBlocked = remaining == 0F;
            return incoming - remaining;
        });
        // Protection enchantments and Resistance are already included in the flat defense above.
        hit.addModifier(Reduction.ENCHANTMENTS, (damage, ignored) -> 0F);
        hit.addModifier(Reduction.MOB_EFFECTS, (damage, ignored) -> 0F);
        hit.addModifier(Reduction.ABSORPTION, (damage, absorbed) -> {
            // R196 spends the absorption hearts, then floors a non-blocked hit at one health point.
            if (damage.getNewDamage() > 0F && damage.getNewDamage() - absorbed < 1F)
                damage.setNewDamage(absorbed + 1F);
            return absorbed;
        });
        return true;
    }

    private float protection(DamageSource source, SourceArmorDefenseRules.Source flags) {
        var resistance = player.getEffect(MobEffects.DAMAGE_RESISTANCE);
        int levels = resistance != null && !source.is(DamageTypeTags.BYPASSES_EFFECTS)
                && !source.is(DamageTypeTags.BYPASSES_RESISTANCE) ? resistance.getAmplifier() + 1 : 0;
        float total = SourceArmorDefenseRules.defense(SourceArmorDefense.pieces(player), flags, levels, 0).total();
        if (!flags.bypassesMundaneArmor() && !flags.unblockable())
            total += extraArmor() + GearModifierEffects.conditionalArmor(player, source);
        return SourceArmorDefense.armorAfterPiercing(player, source, total);
    }

    /** Replace only the modern material points. Keep sockets, forging, growth and unprofiled equipment. */
    private float extraArmor() {
        var armor = player.getAttribute(Attributes.ARMOR);
        if (armor == null || armor.getValue() <= 0) return 0F;
        // Remove the material before the attribute cap can discard high-grade forging bonuses.
        var extra = new AttributeInstance(armor.getAttribute(), ignored -> {});
        extra.replaceFrom(armor);
        for (var stack : player.getArmorSlots()) {
            if (!(stack.getItem() instanceof ArmorItem item) || EquipmentDurability.armorProfile(stack) == null) continue;
            extra.removeModifier(ResourceLocation.withDefaultNamespace("armor." + item.getType().getName()));
        }
        return (float) extra.getValue();
    }

    public boolean fullyBlocked() { return fullyBlocked; }
}
