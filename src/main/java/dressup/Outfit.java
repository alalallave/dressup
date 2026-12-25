package dressup;

/** The six places a zombie can wear something, and what can go there. Index 0 of every slot means nothing. */
public final class Outfit {
    public static final int HEAD = 0, FACE = 1, LEFT_HAND = 2, LEGS = 3, RIGHT_HAND = 4, BODY = 5, SLOTS = 6;
    public static final String[] SLOT_NAMES = {"Head", "Face", "Left Hand", "Legs", "Right Hand", "Body"};
    public static final String[][] ITEMS = {
        {"Party Hat", "Top Hat", "Propeller Cap", "Bunny Ears", "Crown", "Chef Hat"},
        {"Cool Shades", "Funny Nose Glasses", "Clown Nose", "Heart Glasses", "Big Mustache"},
        {"Sunflower", "Ice Cream", "Rubber Duck"},
        {"Tutu", "Duck Float", "Rubber Boots"},
        {"Balloon", "Lollipop", "Pinwheel"},
        {"Bow Tie", "Hero Cape", "Flower Necklace", "Necktie"},
    };

    private Outfit() {}

    public static String name(int slot, int value) {
        return value <= 0 ? "nothing" : ITEMS[slot][value - 1];
    }

    public static boolean any(byte[] o) {
        if (o == null) return false;
        for (byte b : o) if (b != 0) return true;
        return false;
    }
}
