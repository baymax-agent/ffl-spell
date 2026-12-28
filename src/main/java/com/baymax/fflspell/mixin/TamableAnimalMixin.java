package com.baymax.fflspell.mixin;

import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Wolf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TamableAnimal.class)
public abstract class TamableAnimalMixin {
    /**
     * A commanded wolf chasing a live target must not teleport back to its owner.
     * Once the target is lost or dies, normal teleporting resumes.
     */
    @Inject(method = "tryToTeleportToOwner", at = @At("HEAD"), cancellable = true)
    private void fflspell$preventTeleportWhileEngaged(CallbackInfo ci) {
        var self = (TamableAnimal) (Object) this;
        if (self instanceof Wolf wolf) {
            var target = wolf.getTarget();
            if (target != null && target.isAlive()) {
                ci.cancel();
            }
        }
    }
}
