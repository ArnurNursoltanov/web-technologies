package kz.ektu.mwt.lab7.nursoltanov.arnur;

public abstract class Animal implements Adoptable {
    private final int id;
    private final String name;
    private final int age;
    private final String breed;
    private String ownerName;

    public Animal(int id, String name, int age, String breed) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.breed = breed;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getBreed() { return breed; }

    public abstract String getType();
    public abstract String makeSound();

    @Override
    public void adopt(String ownerName) {
        this.ownerName = ownerName;
    }

    @Override
    public boolean isAdopted() {
        return ownerName != null;
    }

    @Override
    public String getOwnerName() {
        return ownerName;
    }

    @Override
    public String toString() {
        return String.format("#%-2d %-6s %-10s %2d г.  %-22s %s",
                id, getType(), name, age, breed,
                isAdopted() ? "(хозяин: " + ownerName + ")" : "");
    }
}