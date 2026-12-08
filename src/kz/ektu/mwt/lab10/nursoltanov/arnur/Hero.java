package kz.ektu.mwt.lab10.nursoltanov.arnur;

public class Hero {
    private final int id;
    private final String name;
    private final HeroClass heroClass;
    private final Rarity rarity;
    private final int level;
    private final int hp;
    private final int attack;

    public Hero(int id, String name, HeroClass heroClass, Rarity rarity, int level, int hp, int attack) {
        this.id = id;
        this.name = name;
        this.heroClass = heroClass;
        this.rarity = rarity;
        this.level = level;
        this.hp = hp;
        this.attack = attack;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public HeroClass getHeroClass() { return heroClass; }
    public Rarity getRarity() { return rarity; }
    public int getLevel() { return level; }
    public int getHp() { return hp; }
    public int getAttack() { return attack; }

    public int getPower() {
        return level * 10 + attack * 2 + hp / 10;
    }

    @Override
    public String toString() {
        return String.format("#%-4d %-10s %-9s %-12s ур.%-2d HP %-4d ATK %-3d сила %d",
                id, name, heroClass.getTitle(), rarity.getTitle(), level, hp, attack, getPower());
    }
}
