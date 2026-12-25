package devtest;
import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.resource.DataConfiguration;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.world.*;
import net.minecraft.world.gen.GeneratorOptions;
import net.minecraft.world.gen.WorldPresets;
import net.minecraft.world.level.LevelInfo;
import org.lwjgl.glfw.GLFW;
import dressup.*;
import dressup.client.*;

public class DevTest implements ClientModInitializer {
    int t = -1; boolean started; int fails;
    void cmd(MinecraftClient c, String s) { MinecraftServer sv = c.getServer(); sv.execute(() -> sv.getCommandManager().executeWithPrefix(sp(c).getCommandSource().withLevel(4).withSilent(), s)); }
    ServerPlayerEntity sp(MinecraftClient c) { return c.getServer().getPlayerManager().getPlayerList().get(0); }
    void shot(MinecraftClient c, String n) { ScreenshotRecorder.saveScreenshot(c.runDirectory, n + ".png", c.getFramebuffer(), x -> {}); }
    void check(String n, boolean ok) { if (!ok) fails++; System.out.println("[T] " + (ok ? "PASS " : "FAIL ") + n); }
    ZombieEntity serverZombie(MinecraftClient c, String tag) { return c.getServer().submit(() -> c.getServer().getOverworld().getEntitiesByClass(ZombieEntity.class, sp(c).getBoundingBox().expand(60), z -> z.getCommandTags().contains(tag)).stream().findFirst().orElse(null)).join(); }
    ZombieEntity clientZombie(MinecraftClient c, int id) { return c.world.getEntityById(id) instanceof ZombieEntity z ? z : null; }
    byte[] outfit(MinecraftClient c, ZombieEntity z) { return c.getServer().submit(() -> ((DressHolder) z).dressup$getOutfit().clone()).join(); }
    void dressTo(MinecraftClient c, ZombieEntity z, int... target) {
        byte[] cur = outfit(c, z);
        for (int s = 0; s < Outfit.SLOTS; s++) { int n = Outfit.ITEMS[s].length + 1; int k = ((target[s] - cur[s]) % n + n) % n; for (int i = 0; i < k; i++) DressWheelScreen.apply(s); }
    }
    ZombieEntity held; float hp;
    @Override public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(c -> {
            if (!started && c.currentScreen instanceof TitleScreen && c.getOverlay() == null) {
                started = true;
                c.options.pauseOnLostFocus = false;
                GameRules g = new GameRules(); g.get(GameRules.DO_MOB_SPAWNING).set(false, null); g.get(GameRules.DO_WEATHER_CYCLE).set(false, null); g.get(GameRules.DO_DAYLIGHT_CYCLE).set(false, null);
                c.createIntegratedServerLoader().createAndStart("t" + System.currentTimeMillis(), new LevelInfo("t", GameMode.SURVIVAL, false, Difficulty.NORMAL, true, g, DataConfiguration.SAFE_MODE),
                    new GeneratorOptions(1, false, false), r -> r.get(RegistryKeys.WORLD_PRESET).entryOf(WorldPresets.FLAT).value().createDimensionsRegistryHolder());
            }
            if (c.player == null || c.world == null) return;
            t++;
            try { step(c); } catch (Throwable e) { e.printStackTrace(); System.out.println("[T] CRASH"); c.scheduleStop(); }
        });
    }
    int[][] combos = {{1, 2, 1, 1, 1, 1}, {2, 1, 2, 3, 2, 4}, {3, 3, 3, 2, 3, 2}, {4, 4, 0, 0, 0, 3}, {5, 5, 0, 0, 0, 0}, {6, 0, 0, 0, 0, 0}};
    void step(MinecraftClient c) {
        if (t == 5) { cmd(c, "time set 6000"); cmd(c, "effect give @s resistance 100000 4 true"); cmd(c, "tp @s 0 -60 0 0 0");
            cmd(c, "fill -12 -56 -12 12 -56 12 glass"); cmd(c, "summon zombie 0 -60 3 {IsBaby:1b,Tags:[\"a\"],Rotation:[180f,0f]}"); }
        if (t == 30) { c.player.setYaw(0); c.player.setPitch(20); }
        if (t == 34) { held = serverZombie(c, "a"); ZombieEntity cz = clientZombie(c, held.getId()); check("baby zombie there", cz != null && cz.isBaby());
            c.interactionManager.interactEntity(c.player, cz, Hand.MAIN_HAND); c.player.swingHand(Hand.MAIN_HAND); }
        if (t == 44) { check("picked up on the server", held.getVehicle() == sp(c)); check("held on the client", DressUp.held(c.player) != null); c.player.setPitch(22); }
        if (t == 50) shot(c, "z01_held");
        if (t == 51) hp = held.getHealth();
        if (t == 52) { c.interactionManager.attackEntity(c.player, clientZombie(c, held.getId())); }
        if (t == 58) { check("held zombie cannot be hit", held.getHealth() == hp && !held.isOnFire()); c.setScreen(new DressWheelScreen()); }
        if (t == 60) { long w = c.getWindow().getHandle(); GLFW.glfwSetCursorPos(w, c.getWindow().getWidth() / 2.0 + 150, c.getWindow().getHeight() / 2.0 - 90); }
        if (t == 66) shot(c, "z02_wheel");
        if (t == 68) { c.setScreen(null); }
        // all the outfits, one set after another
        for (int i = 0; i < combos.length; i++) {
            int at = 72 + i * 24;
            if (t == at) dressTo(c, held, combos[i]);
            if (t == at + 14) { byte[] o = outfit(c, held); boolean same = true; for (int s = 0; s < 6; s++) same &= o[s] == combos[i][s];
                byte[] co = OutfitCache.get(held.getId()); boolean synced = co != null && Arrays.equals(co, o);
                check("outfit " + (i + 1) + " on server and client", same && synced); }
            if (t == at + 18) shot(c, "z0" + (3 + i) + "_outfit" + (i + 1));
        }
        int b = 72 + combos.length * 24; // 216
        if (t == b) { dressTo(c, held, 1, 2, 1, 1, 1, 2); }
        if (t == b + 10) { c.options.setPerspective(Perspective.THIRD_PERSON_FRONT); }
        if (t == b + 16) { shot(c, "z09_third_front"); c.options.setPerspective(Perspective.THIRD_PERSON_BACK); }
        if (t == b + 22) { shot(c, "z10_third_back"); c.options.setPerspective(Perspective.FIRST_PERSON); }
        if (t == b + 26) ClientPlayNetworking.send(DressUp.PUT_DOWN, PacketByteBufs.create());
        if (t == b + 36) { check("put down", held.getVehicle() == null && DressUp.held(c.player) == null && held.isOnGround()); check("dressed zombie is persistent and saved",
                c.getServer().submit(() -> held.isPersistent() && held.writeNbt(new NbtCompound()).getByteArray("DressUp").length == 6).join());
            cmd(c, "tp @s 0 -60 -1.5 0 15"); }
        if (t == b + 44) shot(c, "z11_on_ground");
        if (t == b + 46) { cmd(c, "summon zombie 4 -60 4 {IsBaby:1b,Tags:[\"b\"]}"); }
        if (t == b + 120) { ZombieEntity u = serverZombie(c, "b");
            check("dressed zombie stays friendly", c.getServer().submit(() -> held.getTarget() == null).join());
            check("undressed zombie still hunts", c.getServer().submit(() -> u.getTarget() == sp(c)).join());
            cmd(c, "tp @e[tag=a] 20 -60 0"); cmd(c, "tp @e[tag=b] 20 -60 4"); cmd(c, "tp @s 17 -60 2 -90 10"); }
        if (t == b + 170) { ZombieEntity u = serverZombie(c, "b");
            check("dressed zombie does not burn in the sun", c.getServer().submit(() -> !held.isOnFire()).join());
            check("undressed zombie burns", c.getServer().submit(() -> u.isOnFire() || !u.isAlive()).join());
            shot(c, "z12_sun"); }
        if (t == b + 180) { System.out.println("[T] DONE fails=" + fails); c.scheduleStop(); }
    }
}
