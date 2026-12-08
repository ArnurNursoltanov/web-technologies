package kz.ektu.mwt.lab9.nursoltanov.arnur;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Path INPUT       = Paths.get("resources", "login_history.txt");
    private static final Path BLOCKED     = Paths.get("resources", "login_blocked.txt");
    private static final Path INVALID_LOG = Paths.get("resources", "login_invalid.log");
    private static final Path SUCCESS     = Paths.get("resources", "login_success_stats.txt");

    private static final Scanner sc = new Scanner(System.in);
    private static final LoginAnalyzer analyzer = new LoginAnalyzer();
    private static int threshold = 5;
    private static boolean loaded = false;

    public static void main(String[] args) {
        System.out.println("=== Анализ истории входов ===");
        System.out.println("Входной файл: " + INPUT.toAbsolutePath());

        boolean running = true;
        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> loadFile();
                    case "2" -> showInvalid();
                    case "3" -> blocked();
                    case "4" -> successStats();
                    case "5" -> userHistory();
                    case "6" -> changeThreshold();
                    case "0" -> running = false;
                    default -> System.out.println("Ошибка: пункта \"" + choice + "\" нет в меню.");
                }
            } catch (NoSuchFileException e) {
                System.out.println("Ошибка: файл не найден: " + e.getFile());
            } catch (IOException e) {
                System.out.println("Ошибка ввода-вывода: " + e.getMessage());
            } catch (IllegalStateException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
        System.out.println("Работа завершена.");
    }

    private static void printMenu() {
        System.out.println("\n----- Меню (порог блокировки: " + threshold + " FAIL подряд) -----");
        System.out.println("1. Загрузить и проверить " + INPUT);
        System.out.println("2. Показать невалидные строки и записать " + INVALID_LOG);
        System.out.println("3. Найти заблокированных и записать " + BLOCKED);
        System.out.println("4. Статистика успешных входов -> " + SUCCESS);
        System.out.println("5. История входов пользователя");
        System.out.println("6. Изменить порог блокировки");
        System.out.println("0. Выход");
        System.out.print("Ваш выбор: ");
    }

    private static void requireLoaded() {
        if (!loaded) {
            throw new IllegalStateException("сначала загрузите файл (пункт 1).");
        }
    }

    private static void loadFile() throws IOException {
        analyzer.load(INPUT);
        loaded = true;
        System.out.println("Загружено валидных записей: " + analyzer.getEvents().size());
        System.out.println("Невалидных строк: " + analyzer.getInvalidLines().size());
        System.out.println("Пользователей: " + analyzer.groupByUser().size());
        LoginAnalyzer.writeLines(INVALID_LOG, "Невалидные строки файла " + INPUT, analyzer.getInvalidLines());
        System.out.println("Лог ошибок обновлён: " + INVALID_LOG);
    }

    private static void showInvalid() throws IOException {
        requireLoaded();
        List<String> invalid = analyzer.getInvalidLines();
        System.out.println("Невалидные строки (" + invalid.size() + "):");
        for (String s : invalid) {
            System.out.println("  " + s);
        }
        LoginAnalyzer.writeLines(INVALID_LOG, "Невалидные строки файла " + INPUT, invalid);
        System.out.println("Записано в " + INVALID_LOG);
    }

    private static void blocked() throws IOException {
        requireLoaded();
        List<BlockInfo> blocked = analyzer.findBlocked(threshold);
        List<String> lines = new ArrayList<>();
        for (BlockInfo b : blocked) {
            lines.add(b.toString());
        }
        if (lines.isEmpty()) {
            lines.add("Заблокированных пользователей нет.");
        }
        System.out.println("Заблокированы (>= " + threshold + " FAIL подряд): " + blocked.size());
        for (String s : lines) {
            System.out.println("  " + s);
        }
        LoginAnalyzer.writeLines(BLOCKED, "Пользователи с " + threshold + " и более неудачными входами подряд", lines);
        System.out.println("Записано в " + BLOCKED);
    }

    private static void successStats() throws IOException {
        requireLoaded();
        List<String> lines = new ArrayList<>();
        int place = 1;
        for (Map.Entry<String, Integer> e : analyzer.successStats()) {
            lines.add(String.format("%2d. %-12s %d", place++, e.getKey(), e.getValue()));
        }
        System.out.println("Успешные входы по пользователям:");
        for (String s : lines) {
            System.out.println("  " + s);
        }
        LoginAnalyzer.writeLines(SUCCESS, "Количество успешных входов (SUCCESS) по пользователям", lines);
        System.out.println("Записано в " + SUCCESS);
    }

    private static void userHistory() {
        requireLoaded();
        System.out.print("Имя пользователя: ");
        String name = sc.nextLine().trim();
        List<LoginEvent> list = analyzer.groupByUser().get(name);
        if (list == null) {
            System.out.println("Пользователь \"" + name + "\" в истории не найден.");
            return;
        }
        System.out.println("История входов " + name + " (" + list.size() + "):");
        for (LoginEvent e : list) {
            System.out.println("  " + e);
        }
    }

    private static void changeThreshold() {
        System.out.print("Новый порог (от 2 до 20): ");
        String input = sc.nextLine().trim();
        try {
            int value = Integer.parseInt(input);
            if (value < 2 || value > 20) {
                throw new IllegalArgumentException("порог должен быть от 2 до 20, введено " + value);
            }
            threshold = value;
            System.out.println("Порог изменён: " + threshold);
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: \"" + input + "\" — не число.");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}