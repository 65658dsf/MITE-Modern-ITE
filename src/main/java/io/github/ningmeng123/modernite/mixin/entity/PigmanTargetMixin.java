package io.github.ningmeng123.modernite.mixin.entity;

import io.github.ningmeng123.modernite.config.IteConfig;
import io.github.ningmeng123.modernite.entity.ExtremeMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.ZombifiedPiglin;
import net.minecraft.world.entity.npc.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Add prey once while retaining native retaliation, anger checks and universal anger. @author NingMeng123 */
@Mixin(ZombifiedPiglin.class)
public abstract class PigmanTargetMixin {
    @Inject(method = "addBehaviourGoals", at = @At("TAIL"))
    private void modernIte$addPrey(CallbackInfo ci) {
        ZombifiedPiglin pig = (ZombifiedPiglin)(Object)this;
        if (pig.getType() != EntityType.ZOMBIFIED_PIGLIN) return;
        pig.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(pig, Villager.class, false));
        pig.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(pig, Animal.class, true) {
            @Override public boolean canUse() {
                return IteConfig.bool("Entities.zombie_pigman_attack_animails") && super.canUse();
            }
            @Override public boolean canContinueToUse() {
                return IteConfig.bool("Entities.zombie_pigman_attack_animails") && super.canContinueToUse();
            }
        });
    }

    // The lord inherits the periodic alarm, but its own proactive hunt is not a provocation.
    @Inject(method = "alertOthers", at = @At("HEAD"), cancellable = true)
    private void modernIte$onlyBroadcastRetaliation(CallbackInfo ci) {
        ZombifiedPiglin pig = (ZombifiedPiglin)(Object)this;
        if (pig instanceof ExtremeMob && pig.getLastHurtByMob() != pig.getTarget()) ci.cancel();
    }
}
