package io.github.ningmeng123.modernite.client.gear;

import org.joml.Vector3f;

/** A pinned, inextensible chain in the wearer's body frame. +Y is down, +Z is back. @author NingMeng123 */
final class RibbonPhysics {
    static final int SEGMENTS = 20;
    static final float PIN_Y = .095F;
    final boolean silver;
    final float link;
    private final int side;
    private final Vector3f[] previous = points();
    private final Vector3f[] current = points();
    private final Vector3f[] velocity = points();
    private final Vector3f[] origin = points();
    private double lastX, lastY, lastZ;
    private float lastYaw;
    private boolean initialized;

    RibbonPhysics(boolean silver) {
        this.silver = silver;
        side = silver ? 1 : -1;
        link = silver ? .112F : .103F;
        reset();
    }

    private static Vector3f[] points() {
        Vector3f[] result = new Vector3f[SEGMENTS + 1];
        for (int i = 0; i <= SEGMENTS; i++) result[i] = new Vector3f();
        return result;
    }

    private void reset() {
        for (int i = 0; i <= SEGMENTS; i++) {
            current[i].set(i == 0 ? 0 : side * .43F * link * i, PIN_Y + .44F * link * i, .15F + .79F * link * i);
            previous[i].set(current[i]);
            velocity[i].zero();
        }
    }

    void tick(double x, double y, double z, float yaw, float scale, float time, boolean crouched, boolean submerged) {
        float dx = (float) (x - lastX) / scale, dy = (float) (y - lastY) / scale, dz = (float) (z - lastZ) / scale;
        float turn = (float) Math.toRadians(yaw - lastYaw);
        lastX = x;
        lastY = y;
        lastZ = z;
        lastYaw = yaw;
        if (!initialized || dx * dx + dy * dy + dz * dz > 16F) {
            initialized = true;
            reset();
            return;
        }

        // Re-express the free points in the new body frame before applying wind and gravity.
        float sin = (float) Math.sin(Math.toRadians(yaw)), cos = (float) Math.cos(Math.toRadians(yaw));
        float sideMotion = -dx * cos - dz * sin, back = dz * cos - dx * sin;
        float speed = Math.min(1F, (float) Math.hypot(dx, dz) * 3.6F);
        float drag = submerged ? .55F : .78F;
        float floor = crouched ? .98F : 1.34F;
        float c = (float) Math.cos(turn), s = (float) Math.sin(turn);
        for (int i = 1; i <= SEGMENTS; i++) {
            float u = (float) i / SEGMENTS;
            Vector3f p = current[i], v = velocity[i];
            previous[i].set(p);
            origin[i].set(c * p.x - s * p.z + sideMotion, p.y + dy, s * p.x + c * p.z + back);
            float wave = time * (silver ? .205F : .23F) - u * 6.3F + side * .7F;
            float wind = (.007F + speed * .01F) * (float) Math.sin(wave);
            v.set(c * v.x - s * v.z, v.y, s * v.x + c * v.z).mul(drag);
            float gravity = submerged ? .004F : silver ? .022F : .026F;
            float lift = gravity * (1.54F * u * u + .64F * speed);
            p.set(origin[i]).add(v).add(wind + side * (.012F + speed * .028F) + .05F * sideMotion,
                    gravity - lift + .008F * (float) Math.cos(wave * 1.27F),
                    .022F + speed * .032F + .004F * (float) Math.sin(wave * .72F));
        }

        // Distribute tension both ways. The final forward pass fixes length even after a sharp turn.
        for (int pass = 0; pass < 5; pass++) {
            for (int i = SEGMENTS; i > 1; i--) {
                Vector3f a = current[i - 1], b = current[i];
                float k = .5F * (1F - link / Math.max(.0001F, a.distance(b)));
                float sx = (b.x - a.x) * k, sy = (b.y - a.y) * k, sz = (b.z - a.z) * k;
                a.add(sx, sy, sz);
                b.sub(sx, sy, sz);
            }
            for (int i = 1; i <= SEGMENTS; i++) {
                Vector3f a = current[i - 1], b = current[i];
                if (i < SEGMENTS) {
                    // Bend resistance keeps a falling or reversing player from folding the strip into spikes.
                    Vector3f next = current[i + 1];
                    b.mul(.8F).fma(.1F, a).fma(.1F, next);
                }
                // Fan out from one central pin, then leave room for the arms and heels on turns.
                b.x = side * Math.max(side * b.x, Math.min(.145F, i * .042F) + .15F * link * i);
                b.z = Math.max(b.z, .15F + Math.min(.31F, i * .067F) + .004F * i);
                b.y = Math.clamp(b.y, .08F - .012F * i, floor);
                b.sub(a);
                if (b.lengthSquared() < 1e-8F) b.set(0, 0, 1);
                b.normalize(link).add(a);
            }
        }
        for (int i = 1; i <= SEGMENTS; i++) {
            Vector3f v = velocity[i].set(current[i]).sub(origin[i]);
            if (v.lengthSquared() > .16F) v.normalize(.4F);
        }
    }

    Vector3f sample(int index, float partial, Vector3f out) {
        return previous[index].lerp(current[index], partial, out);
    }
}
