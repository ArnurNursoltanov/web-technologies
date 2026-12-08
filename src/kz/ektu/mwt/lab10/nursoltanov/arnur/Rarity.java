package kz.ektu.mwt.lab10.nursoltanov.arnur;

public enum Rarity {
    COMMON("обычный", 60), RARE("редкий", 25), EPIC("эпический", 12), LEGENDARY("легендарный", 3);

    private final String title;
    private final int chance;

    Rarity(String title, int chance) {
        this.title = title;
        this.chance = chance;
    }

    public String getTitle() { return title; }
    public int getChance() { return chance; }

    public boolean atLeast(Rarity other) {
        return this.ordinal() >= other.ordinal();
    }
}
