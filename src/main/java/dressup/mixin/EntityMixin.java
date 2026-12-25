package dressup.mixin;

import dressup.DressHolder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityMixin {
    /** A zombie carried by a player is held up in front of the chest, facing the player. */
    @Inject(method = "updatePassengerPosition(Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/Entity$PositionUpdater;)V", at = @At("HEAD"), cancellable = true)
    private void dressup$carry(Entity passenger, Entity.PositionUpdater updater, CallbackInfo ci) {
        if (!((Object) this instanceof PlayerEntity p) || !(passenger instanceof DressHolder)) return;
        float yaw = p.getYaw();
        double rad = Math.toRadians(yaw);
        double d = 1.1;
        double x = p.getX() - Math.sin(rad) * d, z = p.getZ() + Math.cos(rad) * d;
        updater.accept(passenger, x, p.getY() + 0.5, z);
        float face = MathHelper.wrapDegrees(yaw + 180);
        passenger.setYaw(face);
        passenger.setBodyYaw(face);
        passenger.setHeadYaw(face);
        passenger.setPitch(0);
        ci.cancel();
    }
}
