package kz.ektu.mwt.lab7.nursoltanov.arnur;

public class Cat extends Animal {
    private final boolean indoor;

    public Cat(int id, String name, int age, String breed, boolean indoor) {
        super(id, name, age, breed);
        this.indoor = indoor;
    }

    @Override
    public String getType() { return "кошка"; }

    @Override
    public String makeSound() {
        return getName() + ": Мяу! " + (indoor ? "Люблю диван и тёплый плед." : "Обожаю гулять во дворе.");
    }
}