package io.github.ningmeng123.modernite.client.gear;

import org.joml.Matrix4fc;
import org.joml.Vector3f;

/** The moving outside face of a cape, expressed in the wearer's torso frame. @author NingMeng123 */
record CapeSurface(Vector3f pin, Vector3f normal, Vector3f across, Vector3f down) {
    static CapeSurface find(Vector3f[] vertices, int count, Matrix4fc intoTorso) {
        CapeSurface best = null;
        float outer = Float.NEGATIVE_INFINITY;
        for (int i = 0; i + 3 < count; i += 4) {
            Vector3f a = intoTorso.transformPosition(vertices[i]);
            Vector3f b = intoTorso.transformPosition(vertices[i + 1]);
            Vector3f c = intoTorso.transformPosition(vertices[i + 2]);
            Vector3f d = intoTorso.transformPosition(vertices[i + 3]);
            // Both vanilla and FA render a 10 by 16 pixel panel. Ignore the thin side faces.
            if (a.distanceSquared(b) > b.distanceSquared(c)) {
                Vector3f swap = b;
                b = d;
                d = swap;
            }
            float width = a.distance(b), height = b.distance(c);
            if (width < .45F || width > .8F || height < .75F || height > 1.25F) continue;
            Vector3f across = b.sub(a, new Vector3f());
            Vector3f top = a.lerp(b, .5F), bottom = c.lerp(d, .5F);
            if (bottom.lengthSquared() < top.lengthSquared()) {
                Vector3f swap = top;
                top = bottom;
                bottom = swap;
            }
            if (top.lengthSquared() > .45F) continue;
            Vector3f down = bottom.sub(top).normalize();
            Vector3f normal = across.normalize().cross(down, new Vector3f()).normalize();
            if (normal.z < .6F * normal.y) normal.negate();
            float depth = top.dot(normal);
            if (depth > outer) {
                outer = depth;
                best = new CapeSurface(top.fma(.135F, down).fma(.012F, normal), normal, across, down);
            }
        }
        return best;
    }

    void clear(Vector3f point, float length) {
        float distance = normal.dot(point) - normal.dot(pin);
        // Keep enough space for the curved edges, not just the strip's centerline. Fade the
        // constraint beyond the actual panel boundaries, including when it swings sideways.
        float margin = Math.min(.125F, length * .30F);
        if (distance >= margin) return;
        float x = across.dot(point) - across.dot(pin);
        float y = down.dot(point) - down.dot(pin);
        float overlap = (1 - GemWeave.ease(.36F, .69F, Math.abs(x))) * (1 - GemWeave.ease(.94F, 1.4F, y));
        point.fma((margin - distance) * overlap, normal);
    }
}
