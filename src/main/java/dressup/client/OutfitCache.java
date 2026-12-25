package dressup.client;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

/** What each zombie the client knows about is wearing, by entity id. */
public final class OutfitCache {
    private static final Int2ObjectOpenHashMap<byte[]> MAP = new Int2ObjectOpenHashMap<>();

    private OutfitCache() {}

    public static byte[] get(int id) {
        return MAP.get(id);
    }

    static void put(int id, byte[] o) {
        MAP.put(id, o);
    }

    static void clear() {
        MAP.clear();
    }
}
