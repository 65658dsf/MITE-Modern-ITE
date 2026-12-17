package io.github.ningmeng123.modernite.mixin.entity;

import io.github.ningmeng123.modernite.entity.InfernalExplosionLoot;
import io.github.ningmeng123.modernite.entity.InfernalExplosionPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only signal a confirmed death, after cancellation checks and before either vanilla kill packet. @author NingMeng123 */
@Mixin(ServerPlayer.class)
public abstract class InfernalPlayerDeathMixin {
    @Inject(method = "die", at = @At(value = "NEW", target = "net/minecraft/network/protocol/game/ClientboundPlayerCombatKillPacket"))
    private void modernIte$infernalDeath(DamageSource source, CallbackInfo ci) {
        if (InfernalExplosionLoot.isDirectKill(source))
            InfernalExplosionPayload.fatal((ServerPlayer)(Object)this, source.getDirectEntity().getUUID().getLeastSignificantBits());
    }
}
