package dressup;

/** Added to every zombie by ZombieEntityMixin. */
public interface DressHolder {
    byte[] dressup$getOutfit();

    void dressup$setOutfit(byte[] outfit);

    default boolean dressup$dressed() {
        return Outfit.any(dressup$getOutfit());
    }
}
