package dressup.mixin;

import dressup.DressHolder;
import dressup.Outfit;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.nbt.NbtCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Every zombie can wear an outfit, and keeps it when the world is saved. */
@Mixin(ZombieEntity.class)
public class ZombieEntityMixin implements DressHolder {
    @Unique
    private byte[] dressup$outfit = new byte[Outfit.SLOTS];

    @Override
    public byte[] dressup$getOutfit() {
        return dressup$outfit;
    }

    @Override
    public void dressup$setOutfit(byte[] outfit) {
        dressup$outfit = outfit;
    }

    @Inject(method = "writeCustomDataToNbt", at = @At("TAIL"))
    private void dressup$save(NbtCompound nbt, CallbackInfo ci) {
        if (Outfit.any(dressup$outfit)) nbt.putByteArray("DressUp", dressup$outfit);
    }

    @Inject(method = "readCustomDataFromNbt", at = @At("TAIL"))
    private void dressup$load(NbtCompound nbt, CallbackInfo ci) {
        byte[] b = nbt.getByteArray("DressUp");
        if (b.length == Outfit.SLOTS) dressup$outfit = b;
    }
}
