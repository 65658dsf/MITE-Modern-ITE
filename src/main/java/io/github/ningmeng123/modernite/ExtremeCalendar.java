package io.github.ningmeng123.modernite;
/** Agreed ITE calendar, independent of Minecraft initialization. @author NingMeng123 */
public final class ExtremeCalendar {
    private ExtremeCalendar() {}
    public static boolean blood(long day) { return day>0 && day!=128 && day%(day<128?32:16)==0; }
    public static long bloodCount(long day) { day=Math.max(0,day);return day<128?day/32:3+(day-128)/16; }
    public static long day(long time) { return Math.max(0,time)/24000+1; }
    /** ITE 2.0.28: add the displayed date after chunk scaling, then double the deep allowance. @author NingMeng123 */
    public static int referenceCap(long day,int chunks,boolean blood,boolean deep) {
        if(chunks<=0)return 0;
        long allowance=Math.min(Integer.MAX_VALUE,50L*chunks/(blood?128:256)
                +Math.min(Integer.MAX_VALUE,Math.max(0L,day)));
        return (int)Math.min(Integer.MAX_VALUE,allowance*(deep?2L:1L));
    }
    /** Extreme LH truncates the area term and the combined allowance before applying either multiplier. */
    public static int configuredCap(long day,int chunks,boolean blood,boolean deep,double bloodMultiplier,double growthPerDay,
                                    int chunkBase,int dayMinimum,int dayMaximum,double deepMultiplier) {
        if(chunks<=0)return 0;
        double growth=Math.max(Math.max(0L,day),dayMinimum)*growthPerDay;
        if(dayMaximum>0)growth=Math.min(growth,dayMaximum);
        double allowance=Math.floor((long)chunkBase*chunks/128L+growth);
        if(blood)allowance=Math.floor(allowance*bloodMultiplier);
        return (int)Math.clamp(Math.floor(allowance*(deep?deepMultiplier:1D)),0D,Integer.MAX_VALUE);
    }
    public static int cap(long day,int chunks,boolean blood,boolean deep) {
        return cap(day,chunks,blood,deep,3D,1D);
    }
    public static int cap(long day,int chunks,boolean blood,boolean deep,double bloodMultiplier,double growthPerDay) {
        return cap(day,chunks,blood,deep,bloodMultiplier,growthPerDay,50,100,0);
    }
    public static int cap(long day,int chunks,boolean blood,boolean deep,double bloodMultiplier,double growthPerDay,
                          int chunkBase,int dayMinimum,int dayMaximum) {
        return configuredCap(day,chunks,blood,deep,bloodMultiplier,growthPerDay,chunkBase,dayMinimum,dayMaximum,2D);
    }
}
