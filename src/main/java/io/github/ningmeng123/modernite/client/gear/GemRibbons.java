package io.github.ningmeng123.modernite.client.gear;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.FastColor;
import org.joml.Vector3f;

/** Two curved, double-sided strips with fine luminous strands and drifting embers. @author NingMeng123 */
final class GemRibbons {
    private static final float[] EDGES = {-2.1F, -1F, -.88F, -.78F, -.61F, -.14F, .38F, .7F, .83F, 1F, 2.1F};
    private static final int[] ALPHA = {0, 90, 193, 241, 250, 255, 251, 232, 182, 82, 0};
    private static final int[] FIRE = {0xFF2408, 0xA8071F, 0xFF7223, 0xF22B10, 0xFF1306, 0xFF3923,
            0xFE1408, 0xDC1018, 0xFF5D1A, 0xA60615, 0xFF2607};
    private static final int[] GOLD = {0xFF7A11, 0xFF7412, 0xFFF69C, 0xFFAF20, 0xFFDF22, 0xFFFFAE,
            0xFFDF41, 0xFFB423, 0xFFF59C, 0xFF6710, 0xFF6B0F};
    private static final int[] SILVER = {0xBCD1FF, 0x444965, 0xE8F2FF, 0x84839C, 0x9396AC, 0xEEEFFF,
            0xA0A6B7, 0x686E86, 0xE0F2FF, 0x4B546C, 0xA3B7F7};

    private GemRibbons() {}

    static void render(PoseStack.Pose pose, VertexConsumer out, GemWeave weave, float ticks) {
        draw(pose, out, weave, ticks, 0);
        draw(pose, out, weave, ticks, 1);
    }

    private static void draw(PoseStack.Pose pose, VertexConsumer out, GemWeave weave, float ticks, int lane) {
        boolean silver = lane == 1;
        Vector3f a = weave.strand(lane, 0), b = weave.strand(lane, 1F / GemWeave.STEPS);
        Section from = new Section(), to = new Section();
        from.set(a, a, b, 0, weave, ticks, silver);
        for (int i = 1; i <= GemWeave.STEPS; i++) {
            float u = (float) i / GemWeave.STEPS;
            Vector3f next = i < GemWeave.STEPS ? weave.strand(lane, (float) (i + 1) / GemWeave.STEPS) : b;
            to.set(a, b, next, u, weave, ticks, silver);
            if (from.alpha > 0 || to.alpha > 0) {
                for (int j = 0; j < EDGES.length - 1; j++) {
                    from.edge(pose, out, j);
                    from.edge(pose, out, j + 1);
                    to.edge(pose, out, j + 1);
                    to.edge(pose, out, j);
                }
                for (int side = -1; side <= 1; side += 2) {
                    from.fringe(pose, out, side, -.035F);
                    from.fringe(pose, out, side, .035F);
                    to.fringe(pose, out, side, .035F);
                    to.fringe(pose, out, side, -.035F);
                }
            }
            Section swap = from;
            from = to;
            to = swap;
            a = b;
            b = next;
        }
        if (weave.settle(1) > 0) embers(pose, out, from.center, ticks, weave.settle(1), silver);
    }

    private static final class Section {
        private final Vector3f across = new Vector3f();
        private final Vector3f tangent = new Vector3f();
        private final Vector3f normal = new Vector3f();
        private final int[] colors = new int[EDGES.length];
        private Vector3f center;
        private float alpha, flare;

        void set(Vector3f prev, Vector3f p, Vector3f next, float u, GemWeave weave, float ticks, boolean silver) {
            center = p;
            float settle = weave.settle(u);
            float wave = ticks * .21F - u * 6.8F + (silver ? 1.7F : 0F);
            float sine = (float) Math.sin(wave);
            tangent.set(next).sub(prev);
            if (tangent.lengthSquared() < 1e-7F) tangent.set(0, .55F, 1);
            tangent.normalize();
            float angle = 1.57F - settle * (1.57F + (silver ? -.35F : .35F) + .32F * sine);
            across.set((float) Math.cos(angle), (float) Math.sin(angle), 0);
            across.fma(-across.dot(tangent), tangent);
            if (across.lengthSquared() < .01F) across.set(0, 0, 1);
            across.normalize();
            float connect = weave.connect(u);
            float width = (.012F + (silver ? .066F : .094F) * connect)
                    * (.24F + .76F * GemWeave.ease(0, .16F, u)) * (1 - .8F * GemWeave.ease(.72F, 1, u));
            tangent.cross(across, normal).mul(width * (.33F + .08F * sine));
            across.mul(width);
            alpha = connect * (1 - GemWeave.ease(.85F, 1, u)) * Math.max(settle, GemWeave.ease(0, .1F, u));
            flare = 1.13F + .16F * sine + .84F * u;
            float heat = GemWeave.ease(.14F, .91F, u + .05F * sine);
            float gleam = (float) Math.pow(.5F + .5F * Math.cos(11 * u - ticks * .18F), 8);
            for (int j = 0; j < colors.length; j++) {
                int color = silver ? FastColor.ARGB32.lerp(heat * .85F, SILVER[j], 0xFFFFFF)
                        : FastColor.ARGB32.lerp(heat, FIRE[j], GOLD[j]);
                colors[j] = FastColor.ARGB32.lerp(.24F * gleam, color, silver ? 0xFFFFFF : 0xFFFFC6);
            }
        }

        void edge(PoseStack.Pose pose, VertexConsumer out, int index) {
            point(pose, out, EDGES[index], colors[index], Math.round(alpha * ALPHA[index]));
        }

        void fringe(PoseStack.Pose pose, VertexConsumer out, int side, float width) {
            point(pose, out, side * flare + width, colors[2], Math.round(112 * alpha));
        }

        void point(PoseStack.Pose pose, VertexConsumer out, float offset, int color, int opacity) {
            float arch = Math.max(0F, 1F - offset * offset);
            vertex(pose, out, center.x + across.x * offset + normal.x * arch,
                    center.y + across.y * offset + normal.y * arch, center.z + across.z * offset + normal.z * arch,
                    color, opacity);
        }
    }

    private static void embers(PoseStack.Pose pose, VertexConsumer out, Vector3f tip, float ticks, float opacity,
                               boolean silver) {
        for (int i = 0; i < 12; i++) {
            float f = ((ticks + i * 7.3F + (silver ? 4 : 0)) % 19F) / 19F;
            float x = tip.x + (float) Math.sin(i * 2.4F + f) * (.04F + .12F * f);
            float y = tip.y - f * (.1F + .24F * (float) Math.sin(i * 3.8F));
            float z = tip.z + f * .37F;
            int alpha = Math.round(220 * opacity * (float) Math.sin(Math.PI * f));
            vertex(pose, out, x - .008F, y, z, silver ? 0xDCEAFF : 0xFFB522, alpha);
            vertex(pose, out, x, y - .012F, z + .026F, 0xFFFFFF, alpha);
            vertex(pose, out, x + .008F, y, z, silver ? 0xDFEFFF : 0xFFD530, alpha);
            vertex(pose, out, x, y + .012F, z - .026F, silver ? 0xFFFFFF : 0xFFFFBF, alpha);
        }
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, float x, float y, float z, int rgb, int alpha) {
        out.addVertex(pose, x, y, z).setColor(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, alpha)
                .setUv(.5F, .5F).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT)
                .setNormal(0, 1, 0);
    }
}
