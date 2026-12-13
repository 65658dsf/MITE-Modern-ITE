package io.github.ningmeng123.modernite.mixin.client;

import io.github.ningmeng123.modernite.client.gear.GemAscensionClient;
import io.github.ningmeng123.modernite.client.gear.GemWeave;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Borrow the main camera after native eye interpolation, without writing options or player rotation. @author NingMeng123 */
@Mixin(Camera.class)
public abstract class GemAscensionCameraMixin {
    @Shadow private boolean detached;
    @Shadow protected abstract void setRotation(float yaw, float pitch, float roll);
    @Shadow protected abstract void setPosition(Vec3 position);
    @Shadow protected abstract void move(float forward, float up, float left);
    @Shadow private float getMaxZoom(float distance) { throw new AssertionError(); }

    @Inject(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setPosition(DDD)V",
            shift = At.Shift.AFTER), cancellable = true)
    private void modernite$gemOrbit(BlockGetter level, Entity entity, boolean thirdPerson, boolean mirrored,
                                    float partial, CallbackInfo ci) {
        Camera camera = (Camera) (Object) this;
        if (camera != Minecraft.getInstance().gameRenderer.getMainCamera()) return;
        float t = GemAscensionClient.cameraTime(entity, partial);
        if (t < 0 || !(entity instanceof Player player)) return;
        float body = Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot);
        var shot = GemWeave.shot(t, body, camera.getYRot(), camera.getXRot(), thirdPerson, mirrored);
        float scale = player.getScale();
        setRotation(shot.yaw(), shot.pitch(), camera.getRoll() * (mirrored ? -1F : 1F) * (1F - shot.blend()));
        setPosition(camera.getPosition().add(0, -shot.blend() * player.getEyeHeight() * .36F, 0));
        float distance = getMaxZoom(shot.distance() * scale);
        detached = distance > .48F * scale;
        move(-distance, 0, 0);
        ci.cancel();
    }
}
