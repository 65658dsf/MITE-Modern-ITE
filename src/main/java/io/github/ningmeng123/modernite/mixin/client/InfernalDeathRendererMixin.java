package io.github.ningmeng123.modernite.mixin.client;

import io.github.ningmeng123.modernite.client.InfernalDeathView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Do not tilt the distant shot with the dying player's head. @author NingMeng123 */
@Mixin(GameRenderer.class)
public abstract class InfernalDeathRendererMixin {
    @Inject(method = {"bobHurt", "bobView", "renderItemInHand"}, at = @At("HEAD"), cancellable = true)
    private void modernIte$steadyShot(CallbackInfo ci) {
        if (Minecraft.getInstance().screen instanceof InfernalDeathView) ci.cancel();
    }
}
