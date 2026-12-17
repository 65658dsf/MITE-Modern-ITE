package io.github.ningmeng123.modernite.mixin.client;

import io.github.ningmeng123.modernite.client.InfernalDeathView;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Frame only the fatal blast without moving the player or changing their camera settings. @author NingMeng123 */
@Mixin(Camera.class)
public abstract class InfernalDeathCameraMixin {
    @Shadow private boolean detached;
    @Shadow protected abstract void setRotation(float yaw, float pitch, float roll);
    @Shadow protected abstract void setPosition(Vec3 position);

    @Inject(method = "setup", at = @At("RETURN"))
    private void modernIte$infernalShot(BlockGetter level, Entity entity, boolean thirdPerson, boolean mirrored,
                                         float partial, CallbackInfo ci) {
        var mc = Minecraft.getInstance();
        if ((Object)this != mc.gameRenderer.getMainCamera() || !(mc.screen instanceof InfernalDeathView view)) return;
        var shot = view.shot(partial);
        detached = true;
        setRotation(shot.yaw(), shot.pitch(), 0);
        setPosition(shot.position());
    }
}
