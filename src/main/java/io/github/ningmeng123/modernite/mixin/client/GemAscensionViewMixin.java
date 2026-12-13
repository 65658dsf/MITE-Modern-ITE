package io.github.ningmeng123.modernite.mixin.client;

import io.github.ningmeng123.modernite.client.gear.GemAscensionClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keep the orbital shot free of first-person hands and walking bob. @author NingMeng123 */
@Mixin(GameRenderer.class)
public abstract class GemAscensionViewMixin {
    @Inject(method = {"renderItemInHand", "bobView"}, at = @At("HEAD"), cancellable = true)
    private void modernite$steadyOrbit(CallbackInfo ci) {
        if (GemAscensionClient.cameraTime(Minecraft.getInstance().player, 0) >= 0) ci.cancel();
    }
}
