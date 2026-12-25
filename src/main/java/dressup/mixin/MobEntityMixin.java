package dressup.mixin;

import dressup.DressHolder;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEntity.class)
public class MobEntityMixin {
    /** A zombie held in someone's arms just hangs there and does not think. */
    @Inject(method = "tickNewAi", at = @At("HEAD"), cancellable = true)
    private void dressup$held(CallbackInfo ci) {
        MobEntity self = (MobEntity) (Object) this;
        if (self instanceof DressHolder && self.getVehicle() instanceof PlayerEntity) ci.cancel();
    }

    /** A dressed zombie is a friendly zombie: it never picks a target. */
    @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true)
    private void dressup$friendly(LivingEntity target, CallbackInfo ci) {
        if (target != null && this instanceof DressHolder h && h.dressup$dressed()) ci.cancel();
    }

    /** A dressed zombie, or one in your arms, is not burned by the sun. */
    @Inject(method = "isAffectedByDaylight", at = @At("HEAD"), cancellable = true)
    private void dressup$noBurn(CallbackInfoReturnable<Boolean> cir) {
        MobEntity self = (MobEntity) (Object) this;
        if (this instanceof DressHolder h && (h.dressup$dressed() || self.getVehicle() instanceof PlayerEntity)) cir.setReturnValue(false);
    }
}
