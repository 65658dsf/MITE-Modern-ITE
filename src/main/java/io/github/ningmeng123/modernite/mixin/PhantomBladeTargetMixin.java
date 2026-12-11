package io.github.ningmeng123.modernite.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.ningmeng123.mite.entity.NativeArachnidEvents;
import io.github.ningmeng123.mite.phantom.PhantomBladeSystem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.piglin.Piglin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Use the same hostility rules during acquisition, flight and impact. @author NingMeng123 */
@Mixin(value = PhantomBladeSystem.class, remap = false)
public abstract class PhantomBladeTargetMixin {
    @ModifyReturnValue(method = "validTarget", at = @At("RETURN"))
    private static boolean modernite$avoidNeutralTargets(boolean allowed, ServerPlayer owner, LivingEntity target) {
        if (!allowed) return false;
        if (target instanceof Spider spider && NativeArachnidEvents.peacefulHere(spider)) {
            return spider.getTarget() == owner;
        }
        if (target instanceof Piglin piglin) {
            return piglin.getTarget() == owner || piglin.getBrain().isMemoryValue(MemoryModuleType.ANGRY_AT, owner.getUUID());
        }
        return true;
    }
}
