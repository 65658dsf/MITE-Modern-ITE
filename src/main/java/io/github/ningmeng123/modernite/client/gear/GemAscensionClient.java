package io.github.ningmeng123.modernite.client.gear;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.ningmeng123.modernite.ModernIte;
import io.github.ningmeng123.modernite.gear.EquippedGems;
import io.github.ningmeng123.modernite.gear.GemAscension;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

/** Per-wearer cloth and one-shot reveal. Only the local wearer gets a camera track. @author NingMeng123 */
@EventBusSubscriber(modid = ModernIte.MOD_ID, value = Dist.CLIENT)
public final class GemAscensionClient {
    private static final Map<Player, State> PLAYERS = new WeakHashMap<>();
    private static KeyMapping ascend;

    private GemAscensionClient() {}

    @SubscribeEvent public static void register(RegisterKeyMappingsEvent event) {
        ascend = new KeyMapping(GemAscension.KEY, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, "key.categories.modern_ite");
        event.register(ascend);
    }

    @SubscribeEvent public static void key(ClientTickEvent.Post event) {
        if (ascend == null || !ascend.consumeClick()) return;
        while (ascend.consumeClick()) { /* Only one request per tick. */ }
        Minecraft mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null || mc.screen != null || mc.isPaused() || mc.getCameraEntity() != player
                || !eligible(player) || GemAscension.unlocked(player) || !EquippedGems.full(player)) return;
        if (player.connection.hasChannel(GemAscension.Request.TYPE))
            PacketDistributor.sendToServer(new GemAscension.Request());
    }

    public static void reveal(int playerId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(playerId) instanceof AbstractClientPlayer player)) return;
        State state = PLAYERS.computeIfAbsent(player, ignored -> new State());
        state.time = 0;
        if (player == mc.player && mc.screen == null && mc.getCameraEntity() == player)
            state.perspective = mc.options.getCameraType();
    }

    private static boolean eligible(Player player) {
        return player.isAlive() && !player.isRemoved() && !player.isSleeping() && !player.isSpectator();
    }

    @SubscribeEvent public static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof AbstractClientPlayer player)) return;
        if (!GemAscension.unlocked(player) || !eligible(player) || !EquippedGems.full(player)) {
            PLAYERS.remove(player);
            return;
        }
        State state = PLAYERS.computeIfAbsent(player, ignored -> new State());
        for (RibbonPhysics ribbon : state.ribbons)
            ribbon.tick(player.getX(), player.getY(), player.getZ(), player.yBodyRot, player.getScale(),
                    player.tickCount, player.isCrouching(), player.isInWater());
        if (state.time >= GemWeave.DURATION) return;
        state.time++;
        if (state.perspective == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.getCameraEntity() != player || mc.options.getCameraType() != state.perspective
                || mc.screen != null || player.hurtTime > 0 || state.time == GemWeave.DURATION) {
            state.perspective = null;
            return;
        }
        switch (state.time) {
            case 17, 24, 31 -> player.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, .65F, .7F + state.time * .025F);
            case 53 -> player.playSound(SoundEvents.BEACON_ACTIVATE, .45F, 1.5F);
            case 84 -> player.playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, .8F, 1.25F);
        }
    }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        PLAYERS.clear();
    }

    public static boolean hasRibbons(Player player) {
        return PLAYERS.containsKey(player);
    }

    /** The cape renders before our layer. Sample its faces without retaining the game's buffer. */
    public static VertexConsumer followCape(Player player, VertexConsumer original) {
        State state = PLAYERS.get(player);
        if (state == null) return original;
        state.count = 0;
        return new VertexConsumerWrapper(original) {
            @Override public VertexConsumer addVertex(float x, float y, float z) {
                if (state.count < state.cape.length) {
                    int i = state.count++;
                    if (state.cape[i] == null) state.cape[i] = new Vector3f();
                    state.cape[i].set(x, y, z);
                }
                return super.addVertex(x, y, z);
            }
        };
    }

    static CapeSurface takeCape(Player player, Matrix4f torso) {
        State state = PLAYERS.get(player);
        if (state == null || state.count == 0) return null;
        int count = state.count;
        state.count = 0;
        return CapeSurface.find(state.cape, count, new Matrix4f(torso).invertAffine());
    }

    static GemWeave weave(Player player, float partial) {
        State state = PLAYERS.get(player);
        return state == null ? null : new GemWeave(state.ribbons, state.time + partial, partial);
    }

    public static float cameraTime(Entity entity, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (entity == null || entity != mc.player || mc.getCameraEntity() != entity || mc.screen != null) return -1;
        State state = PLAYERS.get(mc.player);
        if (state == null || state.perspective != mc.options.getCameraType() || !eligible(mc.player)) return -1;
        return state.time + partial;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void cinematicBars(RenderGuiEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        float t = cameraTime(mc.player, event.getPartialTick().getGameTimeDeltaPartialTick(false));
        if (t < 0) return;
        event.setCanceled(true);
        var graphics = event.getGuiGraphics();
        int w = graphics.guiWidth(), h = graphics.guiHeight();
        // Hide the instant the helmet enters or leaves the near plane at the player's eyes.
        if (mc.options.getCameraType().isFirstPerson()) {
            float near = Math.min(t, GemWeave.DURATION - t);
            float fade = GemWeave.ease(0, 4.2F, near) * (1 - GemWeave.ease(6.2F, 12, near));
            if (fade > 0) graphics.fill(0, 0, w, h, (Math.round(255 * fade) << 24) | 0x100D19);
        }
        int height = Math.round(h * .085F * GemWeave.cameraBlend(t));
        graphics.fill(0, 0, w, height, 0xFF000000);
        graphics.fill(0, h - height, w, h, 0xFF000000);
    }

    private static final class State {
        final RibbonPhysics[] ribbons = {new RibbonPhysics(false), new RibbonPhysics(true)};
        final Vector3f[] cape = new Vector3f[24];
        int count;
        int time = GemWeave.DURATION;
        CameraType perspective;
    }
}
