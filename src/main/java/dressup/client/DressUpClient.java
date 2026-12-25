package dressup.client;

import dressup.DressUp;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class DressUpClient implements ClientModInitializer {
    public static final KeyBinding WHEEL = new KeyBinding("key.dressup.wheel", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.dressup");

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void onInitializeClient() {
        KeyBindingHelper.registerKeyBinding(WHEEL);
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, ctx) -> {
            if (renderer.getModel() instanceof BipedEntityModel) helper.register(new OutfitFeature(renderer));
        });
        ClientPlayNetworking.registerGlobalReceiver(DressUp.OUTFIT, (client, handler, buf, sender) -> {
            int id = buf.readVarInt();
            byte[] o = buf.readByteArray();
            client.execute(() -> OutfitCache.put(id, o));
        });
        ClientPlayConnectionEvents.DISCONNECT.register((h, c) -> c.execute(OutfitCache::clear));
        // Right-click while carrying puts the zombie down; it is caught before vanilla sees the click.
        ClientTickEvents.START_CLIENT_TICK.register(c -> {
            if (c.player == null || DressUp.held(c.player) == null || c.currentScreen != null) return;
            boolean put = false;
            while (c.options.useKey.wasPressed()) put = true;
            if (put) ClientPlayNetworking.send(DressUp.PUT_DOWN, PacketByteBufs.create());
        });
        ClientTickEvents.END_CLIENT_TICK.register(c -> {
            boolean holding = c.player != null && DressUp.held(c.player) != null;
            while (WHEEL.wasPressed()) if (holding && c.currentScreen == null) c.setScreen(new DressWheelScreen());
        });
        HudRenderCallback.EVENT.register((ctx, delta) -> {
            MinecraftClient c = MinecraftClient.getInstance();
            if (c.player == null || DressUp.held(c.player) == null || c.currentScreen != null || c.options.hudHidden) return;
            String key = WHEEL.getBoundKeyLocalizedText().getString();
            ctx.drawCenteredTextWithShadow(c.textRenderer, "Hold " + key + ": dress up    Right-click: put down", ctx.getScaledWindowWidth() / 2, ctx.getScaledWindowHeight() - 92, 0xFFFFFF);
        });
    }
}
