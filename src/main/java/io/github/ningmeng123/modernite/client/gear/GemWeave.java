package io.github.ningmeng123.modernite.client.gear;

import org.joml.Vector3f;

/** Two helices of stars unwind into separate cape streamers on the upper back. @author NingMeng123 */
public final class GemWeave {
    static final int DURATION = 132;
    static final int STEPS = RibbonPhysics.SEGMENTS * 2;
    private static final float PI = (float) Math.PI;
    private final RibbonPhysics[] ribbons;
    private final float partial;
    final float time;

    GemWeave(RibbonPhysics[] ribbons, float time, float partial) {
        this.ribbons = ribbons;
        this.time = time;
        this.partial = partial;
    }

    static float ease(float from, float to, float value) {
        float u = Math.clamp((value - from) / (to - from), 0F, 1F);
        return u * u * (3F - 2F * u);
    }

    static float cameraBlend(float time) {
        return ease(0, 27, time) * (1F - ease(106, DURATION, time));
    }

    public record Shot(float yaw, float pitch, float distance, float blend) {}

    public static Shot shot(float time, float body, float yaw, float pitch, boolean thirdPerson, boolean mirrored) {
        float blend = cameraBlend(time);
        float turn = (body - yaw) % 360F;
        if (turn > 180F) turn -= 360F;
        if (turn < -180F) turn += 360F;
        float orbit = 149F + 168F * ease(24, 110, time);
        float home = mirrored ? 180F : time < 90F ? 0F : 360F;
        float tilt = 5F + 11F * ease(29, 61, time) - 10F * ease(62, 102, time);
        float range = 2.55F + 1.04F * ease(30, 52, time) - .28F * ease(72, 98, time);
        float distance = thirdPerson ? 4F + blend * (range - 4F)
                : range * ease(0, 18, time) * (1F - ease(112, DURATION, time));
        float originalPitch = mirrored ? -pitch : pitch;
        return new Shot(yaw + home + blend * (turn + orbit - home),
                originalPitch + blend * (tilt - originalPitch),
                distance, blend);
    }

    float lift(float u) { return ease(16 + 8 * u, 36 + 8 * u, time); }
    float dissolve(float u) { return ease(59 + 9 * u, 75 + 9 * u, time); }
    float connect(float u) { return ease(46 + 11 * u, 63 + 11 * u, time); }
    float settle(float u) { return ease(66 + 12 * u, 86 + 12 * u, time); }

    void star(Vector3f position, int lane, float u) {
        float lift = lift(u);
        if (lift == 0) return;
        float spread = ease(36, 54, time);
        Vector3f target = strand(lane, u);
        target.x += position.x * 2.2F * (1F - spread);
        target.y += (position.y - .35F) * (1F - spread);
        if (lift == 1) {
            position.set(target);
            return;
        }
        position.lerp(target, lift);
        position.y -= .18F * (float) Math.sin(lift * PI);
    }

    /** Close the orbit behind the player before pulling its radius in toward the two back anchors. */
    Vector3f strand(int lane, float u) {
        float wind = settle(u);
        RibbonPhysics ribbon = ribbons[lane];
        Vector3f target = tail(ribbon, u);
        if (wind >= 1) return target;
        float spread = ease(36, 54, time);
        float offset = ribbon.silver ? -PI * .5F : PI * .5F;
        float angle = PI * 2F * ease(34, 84, time) + spread * (offset + 5.1F * (u - .5F));
        float radius = .68F + spread * (.38F + .11F * (float) Math.sin(u * 7 + time * .13F + offset));
        float y = -.22F + spread * (.54F + (u - .5F) * 1.13F + .14F * (float) Math.sin(angle * 1.6F - time * .14F));
        float endAngle = 3F * PI + (float) Math.atan2(-target.x, target.z);
        angle += wind * (endAngle - angle);
        radius += ease(.34F, 1F, wind) * ((float) Math.hypot(target.x, target.z) - radius);
        return target.set(radius * (float) Math.sin(angle), y + wind * (target.y - y), -radius * (float) Math.cos(angle));
    }

    private Vector3f tail(RibbonPhysics physics, float u) {
        float t = u * RibbonPhysics.SEGMENTS;
        int i = (int) t;
        Vector3f a = physics.sample(i, partial, new Vector3f());
        if (i == t) return a;
        Vector3f b = physics.sample(i + 1, partial, new Vector3f());
        Vector3f before = physics.sample(Math.max(0, i - 1), partial, new Vector3f());
        Vector3f after = physics.sample(Math.min(RibbonPhysics.SEGMENTS, i + 2), partial, new Vector3f());
        // Cubic Hermite interpolation keeps the silhouette smooth between simulated links.
        float f = t - i, h = f * f * (3F - 2F * f);
        before.sub(b).mul(-.5F * f * (1F - f) * (1F - f));
        after.sub(a).mul(-.5F * f * f * (1F - f));
        return a.lerp(b, h).add(before).add(after);
    }
}
