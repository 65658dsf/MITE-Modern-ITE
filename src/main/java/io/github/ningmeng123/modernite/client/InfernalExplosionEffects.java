package io.github.ningmeng123.modernite.client;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.ningmeng123.modernite.ModernIte;
import io.github.ningmeng123.modernite.entity.InfernalExplosionPayload;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.LargeSmokeParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/** Each burst owns one continuous, camera-independent volume. @author NingMeng123 */
@EventBusSubscriber(modid = ModernIte.MOD_ID, value = Dist.CLIENT)
public final class InfernalExplosionEffects {
    private static final int DURATION = 360;
    private static final int MAX_CLOUDS = 4;
    private static final List<Cloud> CLOUDS = new ArrayList<>();
    private InfernalExplosionEffects() {}

    @EventBusSubscriber(modid = ModernIte.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static final class Providers {
        private Providers() {}
        @SubscribeEvent public static void shaders(RegisterShadersEvent event) {
            InfernalBurst.register(event);
        }

        @SubscribeEvent public static void register(RegisterParticleProvidersEvent event) {
            // Preserve the existing /particle ID. Actual detonations do not use the particle queue.
            event.registerSpriteSet(InfernalExplosionPayload.CLOUD.get(), LargeSmokeParticle.Provider::new);
        }
    }

    public static void start(InfernalExplosionPayload payload) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || !mc.level.dimension().location().equals(payload.dimension())) return;
        var center = new Vec3(payload.x(), payload.y(), payload.z());
        InfernalImpact.flash(payload.dimension(), center.add(0, 3, 0));
        CLOUDS.removeIf(cloud -> cloud.level != mc.level);
        if (CLOUDS.size() >= MAX_CLOUDS)
            CLOUDS.remove(InfernalDeathView.watching(CLOUDS.getFirst()) ? 1 : 0);
        CLOUDS.add(new Cloud(mc.level, center, payload.radius() / 40F, payload.seed()));
    }

    static Cloud find(long seed) {
        for (Cloud cloud : CLOUDS) if (cloud.seed == seed) return cloud;
        return null;
    }

    static int activeClouds() { return CLOUDS.size(); }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if (CLOUDS.isEmpty()) return;
        var mc = Minecraft.getInstance();
        CLOUDS.removeIf(cloud -> cloud.level != mc.level || !mc.isPaused() && ++cloud.age >= DURATION);
    }

    @SubscribeEvent public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || CLOUDS.isEmpty()) return;
        var mc = Minecraft.getInstance();
        if (CLOUDS.getFirst().level != mc.level) return;
        InfernalImpact.project(event);
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        var eye = event.getCamera().getPosition();
        var vp = new Matrix4f(event.getProjectionMatrix()).mul(event.getModelViewMatrix());
        var previous = RenderSystem.getShader();
        int texture = RenderSystem.getShaderTexture(0);
        // Composite after the level (including shader packs), before the hand clears world depth.
        var matrices = RenderSystem.getModelViewStack();
        matrices.pushMatrix();
        try {
            matrices.set(event.getModelViewMatrix());
            RenderSystem.applyModelViewMatrix();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            var sorted = new ArrayList<>(CLOUDS);
            sorted.sort(Comparator.comparingDouble(cloud -> -cloud.center.distanceToSqr(eye)));
            for (var cloud : sorted) {
                if (!event.getFrustum().isVisible(cloud.bounds)) continue;
                int samples = switch (mc.options.particles().get()) {
                    case ALL -> 80;
                    case DECREASED -> 44;
                    case MINIMAL -> 30;
                };
                if (CLOUDS.size() > 1 || cloud.center.distanceToSqr(eye) > 160 * 160) samples = Math.min(samples, 38);
                // A hillside or cave roof must not hide the fatal effect from the detached camera.
                boolean replay = InfernalDeathView.watching(cloud);
                if (replay) RenderSystem.disableDepthTest();
                InfernalBurst.draw(cloud, vp, eye, partial, samples);
                if (replay) RenderSystem.enableDepthTest();
            }
        } finally {
            matrices.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setShaderTexture(0, texture);
            RenderSystem.setShader(() -> previous);
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        }
    }

    static final class Cloud {
        final ClientLevel level;
        final Vec3 center;
        final float scale;
        final long seed;
        final AABB bounds;
        int age;

        Cloud(ClientLevel level, Vec3 center, float scale, long seed) {
            this.level = level;
            this.center = center;
            this.scale = scale;
            this.seed = seed;
            bounds = new AABB(center, center).inflate(105 * scale, 95 * scale, 105 * scale);
        }

        static float height(float t) {
            return 1 + 10 * (1 - (float)Math.exp(-t / 12)) + 45 * ease((t - 15) / 105) + 9 * ease((t - 120) / 240);
        }

        static float ease(float t) {
            t = Mth.clamp(t, 0F, 1F);
            return t * t * (3 - 2 * t);
        }
    }
}
