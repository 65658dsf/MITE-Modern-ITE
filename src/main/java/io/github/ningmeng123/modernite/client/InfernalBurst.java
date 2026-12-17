package io.github.ningmeng123.modernite.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import io.github.ningmeng123.modernite.ModernIte;
import io.github.ningmeng123.modernite.client.InfernalExplosionEffects.Cloud;
import java.io.IOException;
import java.util.Random;
import java.util.function.Consumer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.joml.Matrix4f;

/** Animated volume with a shared noise field, pressure fronts and ballistic ejecta. @author NingMeng123 */
final class InfernalBurst {
    private static ShaderInstance burst;
    private static DynamicTexture noise;
    private InfernalBurst() {}

    static void register(RegisterShadersEvent event) {
        load(event, "infernal_impact", DefaultVertexFormat.POSITION_TEX, shader -> InfernalImpact.shader = shader);
        load(event, "infernal_burst", DefaultVertexFormat.POSITION, shader -> burst = shader);
        if (noise != null) { noise.close(); noise = null; }
    }

    private static void load(RegisterShadersEvent event, String name, VertexFormat format, Consumer<ShaderInstance> sink) {
        sink.accept(null);
        try {
            var id = ResourceLocation.fromNamespaceAndPath(ModernIte.MOD_ID, name);
            event.registerShader(new ShaderInstance(event.getResourceProvider(), id, format), sink);
        } catch (IOException failure) {
            LogUtils.getLogger().warn("Using fallback explosion effects for {}", name, failure);
        }
    }

    // Two adjacent Z slices in R/G give trilinear 3D noise with a single filtered fetch.
    private static DynamicTexture noiseTexture() {
        var image = new NativeImage(256, 256, false);
        byte[] values = new byte[256 * 256];
        new Random(0x1FEB1A57L).nextBytes(values);
        for (int y = 0; y < 256; y++) for (int x = 0; x < 256; x++) {
            int lo = values[y * 256 + x] & 255;
            int hi = values[((y + 17) & 255) * 256 + ((x + 37) & 255)] & 255;
            image.setPixelRGBA(x, y, 0xff000000 | (hi << 8) | lo);
        }
        var result = new DynamicTexture(image);
        result.setFilter(true, false);
        return result;
    }

    static boolean ready() { return burst != null; }

    static void draw(Cloud cloud, Matrix4f vp, Vec3 eye, float partial, int samples) {
        float t = cloud.age + partial;
        float h = Cloud.height(t);
        float r = 1 + 12 * (1 - (float)Math.exp(-t / 11)) + 25 * Cloud.ease((t - 15) / 102) + 7 * Cloud.ease((t - 117) / 240);
        var center = cloud.center.subtract(eye);
        if (burst != null) {
            if (noise == null) noise = noiseTexture();
            RenderSystem.setShaderTexture(0, noise.getId());
            RenderSystem.setShader(() -> burst);
            burst.safeGetUniform("ViewProjection").set(vp);
            burst.safeGetUniform("Center").set((float)center.x, (float)center.y, (float)center.z, cloud.scale);
            burst.safeGetUniform("Shape").set(t, h, r, (float)(cloud.seed & 255));
            burst.safeGetUniform("Samples").set(samples);
            var quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
            quad.addVertex(-1, -1, 0);
            quad.addVertex( 1, -1, 0);
            quad.addVertex( 1,  1, 0);
            quad.addVertex(-1,  1, 0);
            BufferUploader.drawWithShader(quad.buildOrThrow());
        }
        if (t < 165 || burst == null) {
            RenderSystem.setShader(GameRenderer::getPositionColorShader);
            var mesh = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            if (t < 76) {
                wave(mesh, center, cloud.scale, 1.6F + t * .05F, 2 + 1.3F * t, 2 + t * .10F, 1 - t / 76);
                ejecta(mesh, center, cloud, t, Math.min(64, samples));
            }
            if (t > 38 && t < 165) {
                float k = (t - 38) / 127;
                wave(mesh, center, cloud.scale, h * .67F, 12 + 35 * k, 4, .86F * Mth.sin(k * Mth.PI));
            }
            if (burst == null) {
                float fade = 1 - Cloud.ease((t - 270) / 90);
                for (int i = 0; i < 20; i++) {
                    float k = i / 19F;
                    wave(mesh, center, cloud.scale, h * k, r * (.16F + .84F * k * k * k * k), r * .3F, .75F * fade);
                }
            }
            var data = mesh.build();
            if (data != null) BufferUploader.drawWithShader(data);
        }
    }

    private static void wave(BufferBuilder mesh, Vec3 center, float scale, float height, float radius, float width, float opacity) {
        float x = (float)center.x, y = (float)center.y + height * scale, z = (float)center.z;
        float inner = Math.max(0, radius - width) * scale;
        float crest = (radius - width * .12F) * scale;
        float outer = radius * scale;
        float cos = 1, sin = 0;
        for (int i = 1; i <= 128; i++) {
            float angle = i * Mth.TWO_PI / 128;
            float c = Mth.cos(angle), s = Mth.sin(angle);
            int alpha = (int)(opacity * (x * c + z * s > 0 ? 82 : 248));
            mesh.addVertex(x + inner * cos, y, z + inner * sin).setColor(235, 243, 255, 0);
            mesh.addVertex(x + crest * cos, y, z + crest * sin).setColor(255, 255, 255, alpha);
            mesh.addVertex(x + crest * c, y, z + crest * s).setColor(255, 255, 255, alpha);
            mesh.addVertex(x + inner * c, y, z + inner * s).setColor(235, 243, 255, 0);
            mesh.addVertex(x + crest * cos, y, z + crest * sin).setColor(255, 255, 255, alpha);
            mesh.addVertex(x + outer * cos, y, z + outer * sin).setColor(255, 255, 255, 0);
            mesh.addVertex(x + outer * c, y, z + outer * s).setColor(255, 255, 255, 0);
            mesh.addVertex(x + crest * c, y, z + crest * s).setColor(255, 255, 255, alpha);
            cos = c;
            sin = s;
        }
    }

    private static void ejecta(BufferBuilder mesh, Vec3 center, Cloud cloud, float t, int count) {
        Random random = new Random(cloud.seed);
        float scale = cloud.scale;
        for (int i = 0; i < count; i++) {
            float angle = random.nextFloat() * Mth.TWO_PI;
            float v = .55F + 1.55F * random.nextFloat();
            float speed = .52F + 1.08F * random.nextFloat();
            float time = t - 9 * random.nextFloat();
            if (time <= 0 || time * .029F > v) continue;
            float c = Mth.cos(angle), s = Mth.sin(angle);
            float dt = Math.min(time, 7);
            float y = (float)center.y + scale * (1 + time * (v - .029F * time));
            float x = (float)center.x + scale * c * speed * time;
            float z = (float)center.z + scale * s * speed * time;
            float dx = scale * c * speed * dt, dz = scale * s * speed * dt;
            float dy = scale * dt * (v - .029F * (2 * time - dt));
            float w = scale * (.1F + .13F * v) * (1 - time / 76F);
            mesh.addVertex(x - dx - s * w, y - dy, z - dz + c * w).setColor(255, 70, 8, 0);
            mesh.addVertex(x - s * w, y, z + c * w).setColor(255, 202, 81, 247);
            mesh.addVertex(x + s * w, y + w, z - c * w).setColor(255, 253, 205, 247);
            mesh.addVertex(x - dx + s * w, y - dy, z - dz - c * w).setColor(255, 70, 8, 0);
        }
    }
}
