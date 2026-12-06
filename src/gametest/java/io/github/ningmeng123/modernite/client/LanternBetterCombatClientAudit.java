package io.github.ningmeng123.modernite.client;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ningmeng123.mite.client.BetterCombatPlayerAnimationState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.RenderHandEvent;

/** Real Better Combat layer, both dominant arms, active strike and cancellation recovery. @author NingMeng123 */
final class LanternBetterCombatClientAudit {
    private LanternBetterCombatClientAudit() {}
    static JsonObject capture(Minecraft mc, ItemStack lantern) throws Exception {
        JsonObject result = new JsonObject();
        if (!ModList.get().isLoaded("bettercombat")) {
            result.addProperty("status", "skipped_bettercombat_not_installed"); return result;
        }
        var player = mc.player;
        var main = player.getMainHandItem(); var off = player.getOffhandItem(); var arm = player.getMainArm();
        Class<?> animatable = Class.forName("net.bettercombat.client.animation.PlayerAttackAnimatable");
        Class<?> hand = Class.forName("net.bettercombat.logic.AnimatedHand");
        Object stack = Class.forName("dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess")
                .getMethod("getPlayerAnimLayer", AbstractClientPlayer.class).invoke(null, player);
        var tick = stack.getClass().getMethod("tick");
        try {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
            player.setItemInHand(InteractionHand.OFF_HAND, lantern);
            for (var dominant : net.minecraft.world.entity.HumanoidArm.values()) {
                player.setMainArm(dominant);
                animatable.getMethod("playAttackAnimation", String.class, hand, float.class, float.class)
                        .invoke(player, "bettercombat:one_handed_slash_horizontal_right", hand.getField("MAIN_HAND").get(null), 20F, .4F);
                for (int i = 0; i < 3; i++) tick.invoke(stack);
                checkYield(mc, lantern);
                animatable.getMethod("stopAttackAnimation", float.class).invoke(player, 6F);
                tick.invoke(stack); tick.invoke(stack);
                checkYield(mc, lantern);
                for (int i = 0; i < 12; i++) tick.invoke(stack);
                if (BetterCombatPlayerAnimationState.active(player)) throw new IllegalStateException("Attack guard did not release");
            }
            result.addProperty("status", "passed");
            result.addProperty("both_main_arms_and_recovery", true);
            return result;
        } finally {
            animatable.getMethod("stopAttackAnimation", float.class).invoke(player, 0F);
            tick.invoke(stack); tick.invoke(stack);
            player.setItemInHand(InteractionHand.MAIN_HAND, main); player.setItemInHand(InteractionHand.OFF_HAND, off);
            player.setMainArm(arm);
        }
    }
    private static void checkYield(Minecraft mc, ItemStack lantern) {
        if (!BetterCombatPlayerAnimationState.active(mc.player)) throw new IllegalStateException("Real attack layer is inactive");
        var model = ((PlayerRenderer)mc.getEntityRenderDispatcher().getRenderer(mc.player)).getModel();
        float left = model.leftArm.xRot, right = model.rightArm.xRot;
        LanternArmPose.apply(model, mc.player, 0, 0, 0);
        if (model.leftArm.xRot != left || model.rightArm.xRot != right) throw new IllegalStateException("Lantern overwrote attack arms");
        var event = new RenderHandEvent(InteractionHand.OFF_HAND, new PoseStack(), mc.renderBuffers().bufferSource(),
                LightTexture.FULL_BRIGHT, 1, 0, 0, 0, lantern);
        LanternCarryRendering.hand(event);
        if (event.isCanceled()) throw new IllegalStateException("Lantern replaced Better Combat's first-person hand");
    }
}
