package dressup;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.s2c.play.EntityPassengersSetS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public class DressUp implements ModInitializer {
    public static final Identifier OUTFIT = new Identifier("dressup", "outfit");
    public static final Identifier DRESS = new Identifier("dressup", "dress");
    public static final Identifier PUT_DOWN = new Identifier("dressup", "put_down");

    /** The zombie a player is carrying, or null. Works on both sides. */
    public static ZombieEntity held(PlayerEntity p) {
        return p.getFirstPassenger() instanceof ZombieEntity z ? z : null;
    }

    public static boolean canPickUp(PlayerEntity p, Hand hand, Entity e) {
        return hand == Hand.MAIN_HAND && p.getMainHandStack().isEmpty() && !p.isSpectator() && !p.hasPassengers()
                && e instanceof ZombieEntity z && z.isBaby() && z.isAlive() && !(z.getVehicle() instanceof PlayerEntity);
    }

    @Override
    public void onInitialize() {
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!canPickUp(player, hand, entity)) return ActionResult.PASS;
            if (player instanceof ServerPlayerEntity sp) pickUp(sp, (ZombieEntity) entity);
            return ActionResult.SUCCESS;
        });
        // Nobody hurts the zombie in your arms.
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) ->
                entity.getVehicle() instanceof PlayerEntity ? ActionResult.FAIL : ActionResult.PASS);
        ServerPlayNetworking.registerGlobalReceiver(PUT_DOWN, (server, player, handler, buf, sender) -> server.execute(() -> putDown(player)));
        ServerPlayNetworking.registerGlobalReceiver(DRESS, (server, player, handler, buf, sender) -> {
            int slot = buf.readByte();
            server.execute(() -> dress(player, slot));
        });
        EntityTrackingEvents.START_TRACKING.register((entity, player) -> {
            if (entity instanceof DressHolder h && h.dressup$dressed()) ServerPlayNetworking.send(player, OUTFIT, packet(entity, h.dressup$getOutfit()));
        });
    }

    static void pickUp(ServerPlayerEntity p, ZombieEntity z) {
        if (z.hasVehicle()) z.stopRiding();
        z.setTarget(null);
        z.getNavigation().stop();
        z.extinguish();
        if (!z.startRiding(p, true)) return;
        // The vanilla tracker tells everyone but the carrier himself.
        p.networkHandler.sendPacket(new EntityPassengersSetS2CPacket(p));
        p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_ITEM_PICKUP, SoundCategory.PLAYERS, 0.6f, 0.7f);
    }

    static void putDown(ServerPlayerEntity p) {
        ZombieEntity z = held(p);
        if (z == null) return;
        z.stopRiding();
        p.networkHandler.sendPacket(new EntityPassengersSetS2CPacket(p));
        Vec3d look = Vec3d.fromPolar(0, p.getYaw()).multiply(0.9);
        z.refreshPositionAndAngles(p.getX() + look.x, p.getY(), p.getZ() + look.z, p.getYaw() + 180, 0);
        z.setVelocity(Vec3d.ZERO);
        z.velocityModified = true;
        p.getWorld().playSound(null, z.getX(), z.getY(), z.getZ(), SoundEvents.ENTITY_CHICKEN_EGG, SoundCategory.PLAYERS, 0.6f, 1.4f);
    }

    /** slot -1 picks a whole random outfit; otherwise the slot moves to its next item. */
    static void dress(ServerPlayerEntity p, int slot) {
        ZombieEntity z = held(p);
        if (z == null || slot < -1 || slot >= Outfit.SLOTS) return;
        DressHolder h = (DressHolder) z;
        byte[] o = h.dressup$getOutfit().clone();
        String said;
        if (slot == -1) {
            do {
                for (int i = 0; i < Outfit.SLOTS; i++) {
                    o[i] = (byte) (z.getRandom().nextFloat() < 0.65f ? 1 + z.getRandom().nextInt(Outfit.ITEMS[i].length) : 0);
                }
            } while (!Outfit.any(o));
            said = "Surprise outfit!";
        } else {
            o[slot] = (byte) ((o[slot] + 1) % (Outfit.ITEMS[slot].length + 1));
            said = o[slot] == 0 ? "Took off: " + Outfit.SLOT_NAMES[slot].toLowerCase() : Outfit.name(slot, o[slot]) + "!";
        }
        h.dressup$setOutfit(o);
        if (Outfit.any(o)) {
            z.setPersistent();
            z.setTarget(null);
        }
        sync(z);
        ServerWorld w = (ServerWorld) z.getWorld();
        w.spawnParticles(slot == -1 ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.HEART, z.getX(), z.getY() + 1.1, z.getZ(), slot == -1 ? 12 : 2, 0.25, 0.15, 0.25, 0);
        w.playSound(null, z.getX(), z.getY(), z.getZ(), slot == -1 ? SoundEvents.ENTITY_PLAYER_LEVELUP : SoundEvents.ENTITY_ITEM_PICKUP,
                SoundCategory.PLAYERS, slot == -1 ? 0.5f : 0.7f, slot == -1 ? 1.8f : 1.3f + z.getRandom().nextFloat() * 0.4f);
        w.playSound(null, z.getX(), z.getY(), z.getZ(), SoundEvents.BLOCK_WOOL_PLACE, SoundCategory.PLAYERS, 0.8f, 1.2f);
        p.sendMessage(Text.literal(said).formatted(Formatting.LIGHT_PURPLE), true);
    }

    static void sync(ZombieEntity z) {
        byte[] o = ((DressHolder) z).dressup$getOutfit();
        for (ServerPlayerEntity sp : PlayerLookup.tracking(z)) ServerPlayNetworking.send(sp, OUTFIT, packet(z, o));
        if (z.getVehicle() instanceof ServerPlayerEntity carrier && !PlayerLookup.tracking(z).contains(carrier)) {
            ServerPlayNetworking.send(carrier, OUTFIT, packet(z, o));
        }
    }

    private static PacketByteBuf packet(Entity e, byte[] o) {
        PacketByteBuf b = PacketByteBufs.create();
        b.writeVarInt(e.getId());
        b.writeByteArray(o);
        return b;
    }
}
