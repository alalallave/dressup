package dressup.client.mixin;

import dressup.DressUp;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    /** While carrying a zombie, both arms reach forward to hold it, and nothing else is in the hands. */
    @Inject(method = "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
            at = @At("HEAD"), cancellable = true)
    private void dressup$bothArms(float tickDelta, MatrixStack ms, VertexConsumerProvider.Immediate buffers, ClientPlayerEntity player, int light, CallbackInfo ci) {
        if (DressUp.held(player) == null || player.isInvisible()) return;
        PlayerEntityRenderer r = (PlayerEntityRenderer) MinecraftClient.getInstance().getEntityRenderDispatcher().getRenderer(player);
        for (int side = 1; side >= -1; side -= 2) {
            float f = side;
            ms.push();
            ms.translate(f * 0.56f, -0.52f, -0.72f);
            ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f * 45));
            ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f * -28));
            ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(12));
            ms.translate(f * -1.0f, 3.6f, 3.5f);
            ms.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(f * 120));
            ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(200));
            ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f * -135));
            ms.translate(f * 5.6f, 0, 0);
            if (side > 0) r.renderRightArm(ms, buffers, light, player);
            else r.renderLeftArm(ms, buffers, light, player);
            ms.pop();
        }
        buffers.draw();
        ci.cancel();
    }
}
