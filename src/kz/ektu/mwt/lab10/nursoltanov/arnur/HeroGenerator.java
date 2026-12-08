package kz.ektu.mwt.lab10.nursoltanov.arnur;

import java.util.Random;
import java.util.function.Supplier;

public class HeroGenerator implements Supplier<Hero> {
    private static final String[] START = {"Ар", "Бек", "Да", "Ка", "Нур", "Са", "Те", "Ай", "Ер", "Жан"};
    private static final String[] END = {"ман", "сай", "рин", "лан", "бол", "тай", "гуль", "жан", "мир", "дос"};

    private final Random random;
    private int nextId = 1;
    private int generated = 0;

    public HeroGenerator(long seed) {
        this.random = new Random(seed);
    }

    @Override
    public Hero get() {
        generated++;
        String name = START[random.nextInt(START.length)] + END[random.nextInt(END.length)];
        HeroClass heroClass = HeroClass.values()[random.nextInt(HeroClass.values().length)];
        Rarity rarity = rollRarity();
        int bonus = rarity.ordinal() + 1;
        int level = 1 + random.nextInt(10 * bonus);
        int hp = 100 + random.nextInt(200) * bonus;
        int attack = 10 + random.nextInt(30) * bonus;
        return new Hero(nextId++, name, heroClass, rarity, level, hp, attack);
    }

    private Rarity rollRarity() {
        int roll = random.nextInt(100);
        int sum = 0;
        for (Rarity r : Rarity.values()) {
            sum += r.getChance();
            if (roll < sum) {
                return r;
            }
        }
        return Rarity.COMMON;
    }

    public int getGenerated() {
        return generated;
    }
}
