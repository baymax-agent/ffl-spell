package com.baymax.fflspell.mixin;

import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.animal.Wolf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FollowOwnerGoal.class)
public abstract class FollowOwnerGoalMixin {
    @Shadow
    @Final
    private TamableAnimal tamable;

    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void fflspell$pauseFollowForEngagedWolf(CallbackInfoReturnable<Boolean> cir) {
        if (isEngagedWolf(this.tamable)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "canContinueToUse", at = @At("HEAD"), cancellable = true)
    private void fflspell$continueFollowForEngagedWolf(CallbackInfoReturnable<Boolean> cir) {
        if (isEngagedWolf(this.tamable)) {
            cir.setReturnValue(false);
        }
    }

    private static boolean isEngagedWolf(TamableAnimal tamable) {
        if (tamable instanceof Wolf wolf) {
            var target = wolf.getTarget();
            return target != null && target.isAlive();
        }
        return false;
    }
}
