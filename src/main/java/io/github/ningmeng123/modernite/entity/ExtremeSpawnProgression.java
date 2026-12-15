package io.github.ningmeng123.modernite.entity;

/** Shared automatic-spawn unlocks use complete registry identities. @author NingMeng123 */
public final class ExtremeSpawnProgression {
    /** Extreme LH leaves the opening date to each species. */
    public static final int FIRST_ITE_DAY = 1;

    private ExtremeSpawnProgression() {}

    public static int firstDay(String id) {
        return firstDay(id,FIRST_ITE_DAY);
    }

    public static int firstDay(String id,int iteDay) {
        if (id.startsWith("modern_ite:")) return Math.max(1,iteDay);
        return switch (id) {
            case "mite:bone_lord", "mite:ancient_bone_lord" -> 33;
            default -> 0;
        };
    }

    public static boolean unlocked(String id, long highestDay) {
        return highestDay >= firstDay(id);
    }
    public static boolean unlocked(String id,long highestDay,int ancientBoneLordDay) {
        return unlocked(id,highestDay,ancientBoneLordDay,FIRST_ITE_DAY);
    }
    public static boolean unlocked(String id,long highestDay,int ancientBoneLordDay,int iteDay) {
        return highestDay >= (id.equals("mite:ancient_bone_lord")?ancientBoneLordDay:firstDay(id,iteDay));
    }
}
