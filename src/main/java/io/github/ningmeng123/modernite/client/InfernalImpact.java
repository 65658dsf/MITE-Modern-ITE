package io.github.ningmeng123.modernite.client;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import io.github.ningmeng123.modernite.ModernIte;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Vector4f;

/** A single ink reversal and fading afterimage, independent of particle settings and chunk tracking. @author NingMeng123 */
@EventBusSubscriber(modid = ModernIte.MOD_ID, value = Dist.CLIENT)
public final class InfernalImpact {
    private static final int DURATION = 60;
    private static ClientLevel level;
    private static int age;
    private static Vec3 origin;
    private static float focusX, focusY;
    private static int captured;
    private static float capturedX, capturedY;
    private static TextureTarget scene;
    static ShaderInstance shader;

    private InfernalImpact() {}

    public static void flash(ResourceLocation dimension) { flash(dimension, null); }

    static void flash(ResourceLocation dimension, Vec3 center) {
        var current = Minecraft.getInstance().level;
        if (current == null || !current.dimension().location().equals(dimension)) return;
        // Chain reactions must not repeatedly restart the high-contrast frames.
        if (current == level && age < 20) return;
        level = current;
        origin = center;
        focusX = focusY = .5F;
        age = 0;
        captured = -1;
    }

    static boolean active() { return level != null && level == Minecraft.getInstance().level && age < DURATION; }

    @SubscribeEvent public static void tick(ClientTickEvent.Post event) {
        if (level == null) return;
        var mc = Minecraft.getInstance();
        if (level == mc.level && !mc.isPaused()) age++;
        if (level != mc.level || age >= DURATION) {
            level = null;
            origin = null;
            if (scene != null) {
                scene.destroyBuffers();
                mc.getMainRenderTarget().bindWrite(true);
                scene = null;
            }
        }
    }

    // Hold only the captured colour buffer. The world, input, HUD and server keep ticking.
    // Two key poses, then 10 and 20 fps, easing back to the live frame rate.
    private static int pose(int tick) {
        if (tick < 4) return 0;
        if (tick < 7) return 4;
        if (tick < 15) return 7 + (tick - 7) / 2 * 2;
        return tick;
    }

    static void project(RenderLevelStageEvent event) {
        if (origin == null || !active()) return;
        var relative = origin.subtract(event.getCamera().getPosition());
        var clip = new Vector4f((float)relative.x, (float)relative.y, (float)relative.z, 1);
        event.getModelViewMatrix().transform(clip);
        event.getProjectionMatrix().transform(clip);
        // Off-camera or very distant detonations still get an on-screen impact frame.
        focusX = clip.w > 0 ? Mth.clamp(.5F + .5F * clip.x / clip.w, .15F, .85F) : .5F;
        focusY = clip.w > 0 ? Mth.clamp(.5F + .5F * clip.y / clip.w, .15F, .85F) : .5F;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void beforeHud(RenderGuiEvent.Pre event) {
        var mc = Minecraft.getInstance();
        if (mc.screen instanceof InfernalDeathView) event.setCanceled(true);
        if (!active()) return;
        float strength = mc.options.screenEffectScale().get().floatValue();
        if (mc.options.hideLightningFlash().get()) strength *= .18F;
        if (strength <= 0) return;
        float t = age + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        if (shader == null) {
            var gui = event.getGuiGraphics();
            int alpha = (int)(strength * 185 * (1 - t / DURATION));
            gui.fill(0, 0, gui.guiWidth(), gui.guiHeight(), (alpha << 24) | (t < 3 ? 0 : 0xffffff));
            return;
        }

        var main = mc.getMainRenderTarget();
        int previousTexture = RenderSystem.getShaderTexture(0);
        var previousShader = RenderSystem.getShader();
        boolean hold = age < 24 && strength > .4F;
        int key = hold ? pose(age) : age;
        if (scene == null) scene = new TextureTarget(main.width, main.height, false, Minecraft.ON_OSX);
        else if (scene.width != main.width || scene.height != main.height) {
            scene.resize(main.width, main.height, Minecraft.ON_OSX);
            captured = -1;
        }
        try {
            if (!hold || captured != key) {
                scene.bindWrite(true);
                main.blitToScreen(main.width, main.height);
                main.bindWrite(true);
                captured = key;
                capturedX = focusX;
                capturedY = focusY;
            }
            RenderSystem.disableDepthTest();
            RenderSystem.disableBlend();
            RenderSystem.setShaderTexture(0, scene.getColorTextureId());
            RenderSystem.setShader(() -> shader);
            shader.safeGetUniform("Impact").set(hold ? key : t, strength, capturedX, capturedY);
            var quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            quad.addVertex(-1, -1, 0).setUv(0, 0);
            quad.addVertex( 1, -1, 0).setUv(1, 0);
            quad.addVertex( 1,  1, 0).setUv(1, 1);
            quad.addVertex(-1,  1, 0).setUv(0, 1);
            BufferUploader.drawWithShader(quad.buildOrThrow());
        } finally {
            main.bindWrite(true);
            RenderSystem.setShaderTexture(0, previousTexture);
            RenderSystem.setShader(() -> previousShader);
            RenderSystem.enableDepthTest();
        }
    }
}
