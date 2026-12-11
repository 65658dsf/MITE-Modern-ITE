package io.github.ningmeng123.modernite.gear;

import io.github.ningmeng123.mite.progression.ProgressionThrownWeapon;
import java.math.BigDecimal;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;

/** Keep an integer count on the weapon so fractional damage never accumulates rounding errors. @author NingMeng123 */
public final class WeaponKillGrowth {
    private static final String FIRED_KILLS = "modern_ite:weapon_kills";
    private static final int KILLS_PER_DAMAGE = 2000;

    private WeaponKillGrowth() {}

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
