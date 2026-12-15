package io.github.ningmeng123.modernite.gear;

import io.github.ningmeng123.mite.progression.GearModifier;
import io.github.ningmeng123.mite.progression.ProgressionThrownWeapon;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

/** Keep an integer count on the weapon so fractional damage never accumulates rounding errors. @author NingMeng123 */
public final class WeaponKillGrowth {
    public static final EnumProxy<GearModifier> EXPERIENCE = new EnumProxy<>(GearModifier.class,
            ResourceLocation.parse("modern_ite:tool/experience"), 7, 5, 5F, (Predicate<ItemStack>) GearModifier::isWeapon);
    private record Bonus(UUID player, int amount) {}
    private static final Map<LivingEntity, Bonus> BONUSES = new WeakHashMap<>();
    private static final String FIRED_KILLS = "modern_ite:weapon_kills";
    private static final int KILLS_PER_DAMAGE = 2000;

    private WeaponKillGrowth() {}

    /** Snapshot the credited weapon before that kill can level it up or the player can change hands. */
    public static void creditExperience(LivingEntity victim, ServerPlayer player, ItemStack weapon) {
        GearModifier experience = EXPERIENCE.getValue();
        int amount = (int)experience.value(weapon);
        if (amount > 0 && experience.applies(weapon)) BONUSES.put(victim, new Bonus(player.getUUID(), amount));
    }

    public static void awardExperience(LivingExperienceDropEvent event) {
        Bonus bonus = BONUSES.remove(event.getEntity());
        if (bonus == null || event.isCanceled() || event.getDroppedExperience() <= 0
                || event.getAttackingPlayer() == null || !bonus.player().equals(event.getAttackingPlayer().getUUID())) return;
        event.setDroppedExperience((int)Math.min(Integer.MAX_VALUE, (long)event.getDroppedExperience() + bonus.amount()));
    }

    public static long kills(ItemStack stack) { return stack.getOrDefault(ExtremeGear.WEAPON_KILLS.get(), 0L); }
    public static double bonus(long kills) { return (double)kills / KILLS_PER_DAMAGE; }
    public static String displayBonus(long kills) {
        return BigDecimal.valueOf(kills).divide(BigDecimal.valueOf(KILLS_PER_DAMAGE)).toPlainString();
    }

    public static void record(ItemStack weapon) {
        long count = kills(weapon);
        if (count < Long.MAX_VALUE) weapon.set(ExtremeGear.WEAPON_KILLS.get(), count + 1);
    }

    public static void fired(Projectile projectile, ItemStack weapon) {
        // A returning phantom sword reuses the same entity across attacks.
        projectile.getPersistentData().putLong(FIRED_KILLS, kills(weapon));
    }

    public static double projectileBonus(Projectile projectile) {
        var data = projectile.getPersistentData();
        if (data.contains(FIRED_KILLS)) return bonus(data.getLong(FIRED_KILLS));
        ItemStack weapon = projectile instanceof ProgressionThrownWeapon thrown
                ? thrown.mite$progressionWeapon() : projectile.getWeaponItem();
        return weapon == null ? 0 : bonus(kills(weapon));
    }
}
