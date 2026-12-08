package kz.ektu.mwt.lab7.nursoltanov.arnur;

public class Dog extends Animal {
    private final String size;

    public Dog(int id, String name, int age, String breed, String size) {
        super(id, name, age, breed);
        this.size = size;
    }

    @Override
    public String getType() { return "собака"; }

    @Override
    public String makeSound() {
        return getName() + ": Гав! Я " + size + " собака и очень жду хозяина.";
    }
}