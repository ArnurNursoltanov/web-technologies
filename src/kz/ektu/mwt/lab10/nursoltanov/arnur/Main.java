package kz.ektu.mwt.lab10.nursoltanov.arnur;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {
    private static final Path PARTY_FILE = Paths.get("resources", "lab10_party.txt");
    private static final Scanner sc = new Scanner(System.in);
    private static final Dungeon dungeon = new Dungeon();
    private static List<Hero> lastParty = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("=== Lab 10: генерация Stream и свои источники данных ===");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> generateParty();
                    case "2" -> experienceTable();
                    case "3" -> exploreDungeon();
                    case "4" -> lazySearch();
                    case "5" -> dungeonStats();
                    case "6" -> saveParty();
                    case "0" -> running = false;
                    default -> System.out.println("Ошибка: пункта \"" + choice + "\" нет в меню.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: нужно ввести целое число.");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("Ошибка записи файла: " + e.getMessage());
            }
        }
        System.out.println("Работа завершена.");
    }

    private static void printMenu() {
        System.out.println("\n----- Меню -----");
        System.out.println("1. Собрать отряд героев (бесконечный Stream.generate)");
        System.out.println("2. Таблица опыта по уровням (Stream.iterate)");
        System.out.println("3. Обойти подземелье (свой Spliterator)");
        System.out.println("4. Ленивый поиск сокровища в подземелье");
        System.out.println("5. Статистика подземелья по этажам");
        System.out.println("6. Сохранить последний отряд в " + PARTY_FILE);
        System.out.println("0. Выход");
        System.out.print("Ваш выбор: ");
    }

    private static int readInt(String prompt, int min, int max) {
        System.out.print(prompt);
        int value = Integer.parseInt(sc.nextLine().trim());
        if (value < min || value > max) {
            throw new IllegalArgumentException("значение должно быть от " + min + " до " + max + ", введено " + value);
        }
        return value;
    }

    private static void generateParty() {
        int size = readInt("Сколько героев в отряде (1-10): ", 1, 10);
        System.out.print("Минимальная редкость (COMMON, RARE, EPIC, LEGENDARY): ");
        String rarityInput = sc.nextLine().trim().toUpperCase();
        Rarity minRarity;
        try {
            minRarity = Rarity.valueOf(rarityInput);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("неизвестная редкость \"" + rarityInput
                    + "\" (допустимо COMMON, RARE, EPIC, LEGENDARY)");
        }
        int seed = readInt("Зерно генератора (любое число 0-99999): ", 0, 99999);

        HeroGenerator generator = new HeroGenerator(seed);
        lastParty = Stream.generate(generator)
                .filter(h -> h.getRarity().atLeast(minRarity))
                .limit(size)
                .sorted(Comparator.comparingInt(Hero::getPower).reversed())
                .collect(Collectors.toList());

        System.out.println("\nОтряд (редкость от «" + minRarity.getTitle() + "»), по убыванию силы:");
        lastParty.stream()
                .map(Hero::toString)
                .forEach(s -> System.out.println("  " + s));

        IntSummaryStatistics stats = lastParty.stream().mapToInt(Hero::getPower).summaryStatistics();
        System.out.printf("Сила отряда: сумма %d, средняя %.1f, max %d, min %d%n",
                stats.getSum(), stats.getAverage(), stats.getMax(), stats.getMin());
        System.out.println("Генератор создал кандидатов: " + generator.getGenerated()
                + " (ровно столько, сколько понадобилось — ленивость Stream)");
    }

    private static void experienceTable() {
        int maxXp = readInt("Максимальный опыт для таблицы (100-1000000): ", 100, 1_000_000);
        System.out.println("Уровень | Опыт до следующего уровня");
        Stream.iterate(new int[]{1, 100}, lv -> new int[]{lv[0] + 1, (int) (lv[1] * 1.5)})
                .takeWhile(lv -> lv[1] <= maxXp)
                .map(lv -> String.format("  %5d | %,d", lv[0], lv[1]))
                .forEach(System.out::println);
    }

    private static void exploreDungeon() {
        DungeonSpliterator spliterator = dungeon.newSpliterator(false);
        System.out.println("Обход подземелья в ширину (этаж за этажом):");
        dungeon.rooms(spliterator).forEach(System.out::println);
        System.out.println("Всего комнат: " + spliterator.getVisited());
    }

    private static void lazySearch() {
        int gold = readInt("Найти первую комнату, где золота не меньше (1-1000): ", 1, 1000);
        DungeonSpliterator spliterator = dungeon.newSpliterator(true);
        Optional<DungeonRoom> found = dungeon.rooms(spliterator)
                .filter(r -> r.getTreasure() >= gold)
                .findFirst();
        if (found.isPresent()) {
            System.out.println("Найдено: " + found.get().toString().trim());
        } else {
            System.out.println("Комнаты с таким количеством золота нет.");
        }
        System.out.println("Посещено комнат: " + spliterator.getVisited() + " из 16");
    }

    private static void dungeonStats() {
        Map<Integer, List<DungeonRoom>> byFloor = dungeon.rooms(dungeon.newSpliterator(false))
                .collect(Collectors.groupingBy(DungeonRoom::getDepth, TreeMap::new, Collectors.toList()));
        System.out.println("Этаж | Комнат | Монстров | Золото | Самая богатая комната");
        byFloor.forEach((floor, rooms) -> {
            int monsters = rooms.stream().mapToInt(DungeonRoom::getMonsters).sum();
            int gold = rooms.stream().mapToInt(DungeonRoom::getTreasure).sum();
            String richest = rooms.stream()
                    .max(Comparator.comparingInt(DungeonRoom::getTreasure))
                    .map(DungeonRoom::getName)
                    .orElse("-");
            System.out.printf("%4d | %6d | %8d | %6d | %s%n", floor, rooms.size(), monsters, gold, richest);
        });
    }

    private static void saveParty() throws IOException {
        if (lastParty.isEmpty()) {
            throw new IllegalStateException("отряд ещё не собран (пункт 1).");
        }
        Files.createDirectories(PARTY_FILE.getParent());
        try (BufferedWriter writer = Files.newBufferedWriter(PARTY_FILE, StandardCharsets.UTF_8)) {
            writer.write("Отряд героев (" + lastParty.size() + ")");
            writer.newLine();
            for (Hero h : lastParty) {
                writer.write(h.toString());
                writer.newLine();
            }
        }
        System.out.println("Отряд сохранён в " + PARTY_FILE);
    }
}
