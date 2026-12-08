package kz.ektu.mwt.lab11.nursoltanov.arnur;

import java.time.DateTimeException;
import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import java.util.Scanner;

public class Main {
    private static final ZoneId ALMATY = ZoneId.of("Asia/Almaty");
    private static final Locale RU = Locale.forLanguageTag("ru");
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM HH:mm EEE xxx", RU);

    private static final Scanner sc = new Scanner(System.in);
    private static final FlightService service = new FlightService();
    private static final TimeZoneConverter converter = new TimeZoneConverter();

    public static void main(String[] args) {
        System.out.println("=== AirlineTimeConverter: рейсы и часовые пояса ===");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> printTable("Рейсы (местное время городов)", service.getFlights());
                    case "2" -> printTable("Рейсы во времени Asia/Almaty", convertAll(ALMATY));
                    case "3" -> convertToUserZone();
                    case "4" -> randomDelays();
                    case "5" -> manualDelay();
                    case "0" -> running = false;
                    default -> System.out.println("Ошибка: пункта \"" + choice + "\" нет в меню.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: нужно ввести целое число.");
            } catch (DateTimeException e) {
                System.out.println("Ошибка: неизвестный часовой пояс (" + e.getMessage() + ").");
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
        System.out.println("Работа завершена.");
    }

    private static void printMenu() {
        System.out.println("\n----- Меню -----");
        System.out.println("1. Все рейсы (местное время вылета и прилёта)");
        System.out.println("2. Все рейсы во времени Алматы (Asia/Almaty)");
        System.out.println("3. Конвертировать рейсы в другой часовой пояс");
        System.out.println("4. Случайные задержки 15–120 минут для всех рейсов");
        System.out.println("5. Задержать один рейс вручную");
        System.out.println("0. Выход");
        System.out.print("Ваш выбор: ");
    }

    private static List<Flight> convertAll(ZoneId zone) {
        return service.getFlights().stream()
                .map(f -> converter.convertToZone(f, zone))
                .toList();
    }

    private static void printTable(String title, List<Flight> flights) {
        System.out.println("\n" + title);
        String line = "-".repeat(97);
        System.out.println(line);
        System.out.printf("%-8s| %-22s| %-24s| %-24s| %s%n", "Flight", "From -> To", "Departure", "Arrival", "Duration");
        System.out.println(line);
        for (Flight f : flights) {
            System.out.printf("%-8s| %-22s| %-24s| %-24s| %s%n",
                    f.getFlightNumber(), f.getFrom() + " -> " + f.getTo(),
                    show(f.getDeparture()), show(f.getArrival()), format(f.getFlightDuration()));
        }
        System.out.println(line);
    }
1
    private static String show(ZonedDateTime time) {
        return time.format(FMT);
    }

    private static String format(Duration d) {
        return String.format("%d ч %02d мин", d.toHours(), d.toMinutesPart());
    }

    private static void convertToUserZone() {
        System.out.print("Часовой пояс (например Europe/Moscow, Asia/Tokyo, America/Los_Angeles): ");
        ZoneId zone = ZoneId.of(sc.nextLine().trim());   // при ошибке — DateTimeException
        printTable("Рейсы во времени " + zone, convertAll(zone));
    }

    private static void randomDelays() {
        System.out.print("Зерно для случайных задержек (Enter — случайное): ");
        String input = sc.nextLine().trim();
        Random random = input.isEmpty() ? new Random() : new Random(Long.parseLong(input));

        for (Flight flight : service.getFlights()) {
            Duration delay = Duration.ofMinutes(15 + random.nextInt(106));   // 15..120
            printDelay(flight, service.delayFlight(flight, delay), delay);
        }
    }

    private static void manualDelay() {
        System.out.print("Номер рейса (например KC 942): ");
        String number = sc.nextLine().trim();
        Optional<Flight> found = service.findByNumber(number);
        if (found.isEmpty()) {
            System.out.println("Рейс \"" + number + "\" не найден.");
            return;
        }
        System.out.print("Задержка в минутах (15–120): ");
        int minutes = Integer.parseInt(sc.nextLine().trim());
        if (minutes < 15 || minutes > 120) {
            throw new IllegalArgumentException("задержка должна быть от 15 до 120 минут, введено " + minutes);
        }
        Duration delay = Duration.ofMinutes(minutes);
        printDelay(found.get(), service.delayFlight(found.get(), delay), delay);
    }

    private static void printDelay(Flight before, Flight after, Duration delay) {
        System.out.println("\nРейс " + before.getFlightNumber() + " " + before.getFrom() + " -> " + before.getTo()
                + " | задержка " + delay.toMinutes() + " мин");
        System.out.println("  Вылет:  " + show(before.getDeparture()) + "  ->  " + show(after.getDeparture()));
        System.out.println("  Прилёт: " + show(before.getArrival()) + "  ->  " + show(after.getArrival()));
        System.out.println("  В пути: " + format(after.getFlightDuration()));
        if (service.arrivesOnWeekend(after)) {
            System.out.println("  * Прилёт на выходной — Выгодный день для отдыха");
        }
    }
}
