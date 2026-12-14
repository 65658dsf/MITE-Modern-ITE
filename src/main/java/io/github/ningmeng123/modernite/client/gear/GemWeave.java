package io.github.ningmeng123.modernite.client.gear;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

/** Two helices of stars meet at one pin on the upper back and fan out as streamers. @author NingMeng123 */
public final class GemWeave {
    static final int DURATION = 132;
    static final int STEPS = RibbonPhysics.SEGMENTS * 2;
    private static final float PI = (float) Math.PI;
    private final RibbonPhysics[] ribbons;
    private final Vector3f[][] points = new Vector3f[2][RibbonPhysics.SEGMENTS + 1];
    final float time;

    GemWeave(RibbonPhysics[] ribbons, float time, float partial) {
        this.ribbons = ribbons;
        this.time = time;
        for (int lane = 0; lane < points.length; lane++)
            for (int i = 0; i < points[lane].length; i++)
                points[lane][i] = ribbons[lane].sample(i, partial, new Vector3f());
    }

    /**
     * The player layer already includes the animated torso. Keep the pin in that pose, but let
     * the loose end follow the simulation in player space. Use the actual draw matrices so EMF,
     * crouching and other animation layers work without inspecting or changing their model parts.
     */
    void fitToBack(Matrix4fc base, Matrix4fc torso, boolean armored, boolean cape, CapeSurface surface) {
        if (time < 66) return;
        Matrix4f intoTorso = new Matrix4f(torso).invertAffine().mul(base);
        if (!intoTorso.isFinite()) return;
        // In a prone pose the wearer's back points up. Keep the cloth on that side of the body.
        float upright = ease(.16F, .76F, intoTorso.m22());
        float back = (armored ? 3F : 2F) / 16F;
        Vector3f pin = surface == null
                ? new Vector3f(0, RibbonPhysics.PIN_Y, back + (cape ? 1.55F / 16F : 0))
                : surface.pin();
        Vector3f free = new Vector3f(), lastTarget = new Vector3f(), step = new Vector3f();
        for (int lane = 0; lane < points.length; lane++) {
            Vector3f[] strand = points[lane];
            Vector3f origin = new Vector3f(strand[0]);
            strand[0].set(pin);
            lastTarget.set(pin);
            for (int i = 1; i < strand.length; i++) {
                Vector3f p = strand[i], prev = strand[i - 1];
                float release = upright * ease(.04F, .55F, (float) i / RibbonPhysics.SEGMENTS);
                p.sub(origin);
                intoTorso.transformDirection(p, free);
                p.lerp(free, release).add(pin);
                p.z = Math.max(p.z, back + Math.min(.28F, i * .055F));
                float link = ribbons[lane].link;
                if (surface != null) surface.clear(p, i * link);
                // Preserve the direction between raw targets. Measuring from the corrected point
                // would fold the next link back on itself when a cape swings towards the camera.
                p.sub(lastTarget, step);
                lastTarget.set(p);
                if (step.lengthSquared() < 1e-8F) step.set(0, 0, 1);
                p.set(prev).add(step.normalize(link));
            }
        }
    }

    static float ease(float from, float to, float value) {
        float u = Math.clamp((value - from) / (to - from), 0F, 1F);
        return u * u * (3F - 2F * u);
    }

    static float cameraBlend(float time) {
        return ease(0, 27, time) * (1F - ease(106, DURATION, time));
    }

    /** Distance along the cloth, independent of which way it bends. A soft wake follows the bright front. */
    static float light(float u, float ticks, boolean silver) {
        float period = silver ? 33F : 29F;
        float offset = .92F * u - (ticks % period) / period + (silver ? .39F : 0);
        offset -= Math.round(offset);
        return 1F - ease(0, offset < 0 ? .45F : .22F, Math.abs(offset));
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

    /** Close the orbit behind the player before drawing both strands into the central pin. */
    Vector3f strand(int lane, float u) {
        float wind = settle(u);
        RibbonPhysics ribbon = ribbons[lane];
        Vector3f target = tail(points[lane], u);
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

    private static Vector3f tail(Vector3f[] strand, float u) {
        float t = u * RibbonPhysics.SEGMENTS;
        int i = (int) t;
        Vector3f a = strand[i];
        if (i == t) return new Vector3f(a);
        Vector3f b = strand[i + 1];
        Vector3f before = strand[Math.max(0, i - 1)];
        Vector3f after = strand[Math.min(RibbonPhysics.SEGMENTS, i + 2)];
        // Cubic Hermite interpolation keeps the silhouette smooth between simulated links.
        float f = t - i, h = f * f * (3F - 2F * f);
        float left = .5F * f * (1F - f) * (1F - f), right = .5F * f * f * (1F - f);
        return new Vector3f(a).mul(1 - h + right).fma(h + left, b).fma(-left, before).fma(-right, after);
    }
}
