package io.github.ningmeng123.modernite.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.ningmeng123.modernite.client.gear.GemAscensionClient;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Observe the final cape geometry, including a custom EMF cloak pose. @author NingMeng123 */
@Mixin(CapeLayer.class)
public abstract class GemRibbonCapeMixin {
    @ModifyArg(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/PlayerModel;renderCloak(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V"),
            index = 1, require = 0)
    private VertexConsumer modernite$followCape(VertexConsumer vertices, @Local(argsOnly = true) AbstractClientPlayer player) {
        return GemAscensionClient.followCape(player, vertices);
    }
}
