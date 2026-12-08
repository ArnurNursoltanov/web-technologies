package kz.ektu.mwt.lab7.nursoltanov.arnur;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final Shelter shelter = new Shelter();

    public static void main(String[] args) {
        shelter.loadDefaultData();
        System.out.println("=== Приют для животных «Добрые лапки» ===");
        System.out.println("В приюте сейчас " + shelter.getTotalCount() + " животных.");

        String owner = readOwnerName();
        String type = readType();

        while (true) {
            printMenu(owner, type);
            int choice;
            try {
                choice = readInt("Ваш выбор: ");
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите номер пункта меню цифрой.");
                continue;
            }

            switch (choice) {
                case 1 -> showList("Свободные животные (" + type + ")", shelter.getAvailableByType(type));
                case 2 -> showList("Все свободные животные", shelter.getAllAvailable());
                case 3 -> showAnimal();
                case 4 -> adopt(owner, type);
                case 5 -> showList("Усыновлённые животные", shelter.getAdopted());
                case 6 -> type = readType();
                case 0 -> {
                    System.out.println("Спасибо, " + owner + "! Всего за сеанс усыновлено: "
                            + shelter.getAdopted().size() + ". До встречи!");
                    return;
                }
                default -> System.out.println("Ошибка: пункта " + choice + " нет в меню.");
            }
        }
    }

    private static void printMenu(String owner, String type) {
        System.out.println("\n----- Меню (" + owner + ", ищем: " + type + ") -----");
        System.out.println("1. Показать свободных: " + type);
        System.out.println("2. Показать всех свободных животных");
        System.out.println("3. Познакомиться с животным по номеру");
        System.out.println("4. Усыновить животное");
        System.out.println("5. Список усыновлённых");
        System.out.println("6. Сменить тип животного");
        System.out.println("0. Выход");
    }

    private static String readOwnerName() {
        while (true) {
            System.out.print("Введите ваше имя: ");
            String name = sc.nextLine().trim();
            try {
                if (name.isEmpty()) {
                    throw new IllegalArgumentException("имя не может быть пустым.");
                }
                return name;
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static String readType() {
        while (true) {
            System.out.print("Кого хотите приютить? " + shelter.getTypes() + ": ");
            String input = sc.nextLine().trim().toLowerCase();
            try {
                if (input.equals("кот") || input.equals("кошку")) input = "кошка";
                if (input.equals("пёс") || input.equals("пес") || input.equals("собаку")) input = "собака";
                if (!shelter.getTypes().contains(input)) {
                    throw new IllegalArgumentException("такого типа нет в приюте: \"" + input + "\".");
                }
                return input;
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(sc.nextLine().trim());
    }

    private static void showList(String title, List<Animal> list) {
        System.out.println("\n" + title + ": " + list.size());
        if (list.isEmpty()) {
            System.out.println("  (пусто)");
        }
        for (Animal a : list) {
            System.out.println("  " + a);
        }
    }

    private static void showAnimal() {
        try {
            int id = readInt("Номер животного: ");
            Animal a = shelter.findById(id);
            System.out.println(a);
            System.out.println(a.makeSound());
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: номер должен быть числом.");
        } catch (AnimalNotFoundException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private static void adopt(String owner, String type) {
        try {
            int id = readInt("Номер животного для усыновления: ");
            Animal a = shelter.adopt(id, type, owner);
            System.out.println("Поздравляем! " + a.getName() + " (" + a.getType() + ") теперь живёт у " + owner + ".");
            System.out.println(a.makeSound());
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: номер должен быть числом.");
        } catch (AnimalNotFoundException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}