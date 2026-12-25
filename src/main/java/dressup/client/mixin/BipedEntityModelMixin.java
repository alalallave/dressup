package dressup.client.mixin;

import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BipedEntityModel.class)
public class BipedEntityModelMixin {
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart rightLeg;
    @Shadow @Final public ModelPart leftLeg;

    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void dressup$poses(LivingEntity e, float limbAngle, float limbDistance, float t, float headYaw, float headPitch, CallbackInfo ci) {
        if (e instanceof PlayerEntity p && p.getFirstPassenger() instanceof ZombieEntity) {
            // Seen from outside, the carrier holds the zombie out with both arms.
            rightArm.pitch = leftArm.pitch = -1.2f;
            rightArm.yaw = -0.4f;
            leftArm.yaw = 0.4f;
            rightArm.roll = leftArm.roll = 0;
        } else if (e instanceof ZombieEntity && e.getVehicle() instanceof PlayerEntity) {
            // The carried zombie swings its little legs.
            float s = MathHelper.sin(t * 0.35f) * 0.45f;
            rightLeg.pitch = s;
            leftLeg.pitch = -s;
            rightLeg.yaw = leftLeg.yaw = 0;
            rightLeg.roll = 0.06f;
            leftLeg.roll = -0.06f;
        }
    }
}
