package kz.ektu.mwt.lab10.nursoltanov.arnur;

public enum HeroClass {
    WARRIOR("Воин"), MAGE("Маг"), ARCHER("Лучник"), HEALER("Целитель");

    private final String title;

    HeroClass(String title) { this.title = title; }

    public String getTitle() { return title; }
}
