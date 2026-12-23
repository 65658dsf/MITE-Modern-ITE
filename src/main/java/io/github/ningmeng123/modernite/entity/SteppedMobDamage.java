package io.github.ningmeng123.modernite.entity;

import io.github.ningmeng123.modernite.ExtremeRules;
import io.github.ningmeng123.modernite.config.IteConfig;
import java.util.Collections;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;

/** Per-mob bonus to the incoming hit, before normal damage reductions. @author NingMeng123 */
public final class SteppedMobDamage {
    private static final String HISTORY = "modern_ite:stepped_mobs_v1";
    private static final int MAX_ATTACKERS = 256;
    private static final int MAX_HITS = 1_000_000;
    private static final float MAX_DAMAGE_MULTIPLIER = 1.5F;

    private SteppedMobDamage() {}

    private static boolean enabled(Player player, Mob mob) {
        if (!(player.level() instanceof ServerLevel level) || mob instanceof EnderDragon || mob instanceof Slime) return false;
        // Progress enables the counter. It does not scale the one-point increment.
        double progress = IteConfig.number("stepped_mob_damage_factor")
                + (float) ExtremeRules.currentDay(level) / IteConfig.integer("stepped_mob_damage_progress_increase_day");
        return Math.min(progress, IteConfig.number("stepped_mob_damage_progress_max")) > 0;
    }

    public static float damage(Player player, Mob mob, float base) {
        if (!(base > 0F) || !enabled(player, mob)) return base;
        int previous = player.getPersistentData().getCompound(HISTORY).getInt(mob.getStringUUID());
        if (previous <= 0) return base;
        return Math.min(base + Math.min(previous, MAX_HITS), base * MAX_DAMAGE_MULTIPLIER);
    }

    public static void record(Player player, Mob mob) {
        if (!enabled(player, mob)) return;
        var data = player.getPersistentData();
        var hits = data.getCompound(HISTORY);
        String key = mob.getStringUUID();
        if (!hits.contains(key) && hits.size() >= MAX_ATTACKERS) hits.remove(Collections.min(hits.getAllKeys()));
        int previous = Math.clamp(hits.getInt(key), 0, MAX_HITS);
        hits.putInt(key, Math.min(previous + 1, MAX_HITS));
        data.put(HISTORY, hits);
    }
}
