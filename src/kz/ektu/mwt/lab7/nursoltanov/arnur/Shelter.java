package kz.ektu.mwt.lab7.nursoltanov.arnur;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class Shelter {
    private final Map<Integer, Animal> animals = new LinkedHashMap<>();
    private final List<Animal> adopted = new ArrayList<>();
    private final Set<String> types = new TreeSet<>();

    public void addAnimal(Animal animal) {
        animals.put(animal.getId(), animal);
        types.add(animal.getType());
    }

    public Set<String> getTypes() {
        return types;
    }

    public List<Animal> getAvailableByType(String type) {
        List<Animal> result = new ArrayList<>();
        for (Animal a : animals.values()) {
            if (a.getType().equals(type) && !a.isAdopted()) {
                result.add(a);
            }
        }
        return result;
    }

    public List<Animal> getAllAvailable() {
        List<Animal> result = new ArrayList<>();
        for (Animal a : animals.values()) {
            if (!a.isAdopted()) {
                result.add(a);
            }
        }
        return result;
    }

    public Animal findById(int id) throws AnimalNotFoundException {
        Animal animal = animals.get(id);
        if (animal == null) {
            throw new AnimalNotFoundException("Животного с номером #" + id + " в приюте нет.");
        }
        return animal;
    }

    public Animal adopt(int id, String type, String ownerName) throws AnimalNotFoundException {
        Animal animal = findById(id);
        if (animal.isAdopted()) {
            throw new AnimalNotFoundException(animal.getName() + " уже нашёл(ла) дом у " + animal.getOwnerName() + ".");
        }
        if (!animal.getType().equals(type)) {
            throw new AnimalNotFoundException("#" + id + " — это " + animal.getType() + ", а вы ищете: " + type + ".");
        }
        animal.adopt(ownerName);
        adopted.add(animal);
        return animal;
    }

    public List<Animal> getAdopted() {
        return adopted;
    }

    public int getTotalCount() {
        return animals.size();
    }

    public void loadDefaultData() {
        addAnimal(new Cat(1, "Барсик", 3, "британская", true));
        addAnimal(new Cat(2, "Мурка", 5, "дворовая", false));
        addAnimal(new Cat(3, "Снежок", 1, "турецкая ангора", true));
        addAnimal(new Cat(4, "Рыжик", 2, "дворовая", false));
        addAnimal(new Cat(5, "Луна", 4, "сиамская", true));
        addAnimal(new Cat(6, "Симба", 1, "мейн-кун", true));
        addAnimal(new Cat(7, "Пушок", 7, "персидская", true));
        addAnimal(new Cat(8, "Тигра", 3, "бенгальская", false));
        addAnimal(new Cat(9, "Соня", 6, "шотландская вислоухая", true));
        addAnimal(new Cat(10, "Кузя", 2, "дворовая", false));
        addAnimal(new Cat(11, "Маркиз", 8, "русская голубая", true));
        addAnimal(new Cat(12, "Белла", 1, "сфинкс", true));
        addAnimal(new Cat(13, "Оскар", 4, "абиссинская", false));
        addAnimal(new Cat(14, "Ника", 2, "норвежская лесная", false));
        addAnimal(new Cat(15, "Тимофей", 9, "дворовая", true));

        addAnimal(new Dog(16, "Шарик", 4, "дворняга", "средняя"));
        addAnimal(new Dog(17, "Рекс", 5, "немецкая овчарка", "большая"));
        addAnimal(new Dog(18, "Бобик", 2, "дворняга", "маленькая"));
        addAnimal(new Dog(19, "Лайма", 3, "хаски", "большая"));
        addAnimal(new Dog(20, "Тузик", 1, "такса", "маленькая"));
        addAnimal(new Dog(21, "Граф", 6, "доберман", "большая"));
        addAnimal(new Dog(22, "Жучка", 7, "дворняга", "средняя"));
        addAnimal(new Dog(23, "Буля", 2, "французский бульдог", "маленькая"));
        addAnimal(new Dog(24, "Арчи", 1, "корги", "маленькая"));
        addAnimal(new Dog(25, "Дина", 4, "лабрадор", "большая"));
        addAnimal(new Dog(26, "Тайсон", 3, "алабай", "большая"));
        addAnimal(new Dog(27, "Чарли", 5, "бигль", "средняя"));
        addAnimal(new Dog(28, "Найда", 8, "дворняга", "средняя"));
        addAnimal(new Dog(29, "Кекс", 2, "шпиц", "маленькая"));
        addAnimal(new Dog(30, "Акбар", 4, "тобет", "большая"));
    }
}