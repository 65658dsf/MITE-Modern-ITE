package io.github.ningmeng123.modernite.client;

import io.github.ningmeng123.modernite.ModernIte;
import io.github.ningmeng123.modernite.client.InfernalExplosionEffects.Cloud;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** A transparent, non-pausing interlude. Vanilla owns the death message and all respawn actions. @author NingMeng123 */
@EventBusSubscriber(modid = ModernIte.MOD_ID, value = Dist.CLIENT)
public final class InfernalDeathView extends Screen {
    private static InfernalDeathView pending;
    private final LocalPlayer victim;
    private final Cloud cloud;
    private final double bearing;
    private DeathScreen result;

    private InfernalDeathView(LocalPlayer victim, Cloud cloud) {
        super(CommonComponents.EMPTY);
        this.victim = victim;
        this.cloud = cloud;
        bearing = Math.atan2(victim.getX() - cloud.center.x, victim.getZ() - cloud.center.z);
    }

    public static void prepare(long seed) {
        Minecraft mc = Minecraft.getInstance();
        Cloud cloud = InfernalExplosionEffects.find(seed);
        if (cloud != null && cloud.level == mc.level && mc.player != null && mc.player.shouldShowDeathScreen())
            pending = new InfernalDeathView(mc.player, cloud);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void opening(ScreenEvent.Opening event) {
        if (pending == null || !(event.getNewScreen() instanceof DeathScreen death)) return;
        var view = pending;
        pending = null;
        if (!view.currentVictim()) return;
        view.result = death;
        event.setNewScreen(view);
    }

    @SubscribeEvent public static void expire(ClientTickEvent.Post event) {
        // The fatal cue is immediately followed by vanilla's kill packet. Never claim a later death.
        if (pending != null && (!pending.currentVictim() || pending.cloud.age > 5
                || InfernalExplosionEffects.find(pending.cloud.seed) != pending.cloud)) pending = null;
    }

    private boolean currentVictim() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player == victim && mc.level == cloud.level;
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void render(GuiGraphics graphics, int x, int y, float partial) {}
    @Override public void onClose() {
        minecraft.setScreen(currentVictim() && victim.isDeadOrDying() ? result : null);
    }

    @Override public void tick() {
        // LocalPlayer is removed after 20 death ticks. Only a player replacement ends the shot early.
        if (!currentVictim() || InfernalExplosionEffects.find(cloud.seed) != cloud) onClose();
    }

    static boolean watching(Cloud cloud) {
        return Minecraft.getInstance().screen instanceof InfernalDeathView view && view.cloud == cloud;
    }

    @SubscribeEvent public static void framing(ViewportEvent.ComputeFov event) {
        if (Minecraft.getInstance().screen instanceof InfernalDeathView) event.setFOV(67);
    }

    public record Shot(Vec3 position, float yaw, float pitch) {}

    public Shot shot(float partial) {
        float time = cloud.age + partial;
        double pull = 1 - Math.exp(-time / 37.0);
        double angle = bearing + .38 * pull + time * .0008;
        double range = (46 + 60 * pull) * cloud.scale;
        double height = (15 + 19 * pull) * cloud.scale;
        double aim = (5 + .49 * Cloud.height(time)) * cloud.scale;
        Vec3 position = cloud.center.add(Math.sin(angle) * range, height, Math.cos(angle) * range);
        return new Shot(position, (float)(180 - angle * Mth.RAD_TO_DEG),
                (float)(Math.atan2(height - aim, range) * Mth.RAD_TO_DEG));
    }
}
