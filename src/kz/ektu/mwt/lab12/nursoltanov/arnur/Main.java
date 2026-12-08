package kz.ektu.mwt.lab12.nursoltanov.arnur;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== Lab 12: синхронизация потоков (вариант 8) ===");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> conditionalAccess();
                    case "2" -> strictOrder();
                    case "0" -> running = false;
                    default -> System.out.println("Ошибка: пункта \"" + choice + "\" нет в меню.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: нужно ввести целое число.");
            } catch (IllegalArgumentException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Ошибка: основной поток прерван.");
                running = false;
            }
        }
        System.out.println("Работа завершена.");
    }

    private static void printMenu() {
        System.out.println("\n----- Меню -----");
        System.out.println("1. Задача 1: условный доступ (снятие денег ждёт пополнения)");
        System.out.println("2. Задача 2: очерёдность (эстафета потоков в заданном порядке)");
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

    private static void conditionalAccess() throws InterruptedException {
        int clients = readInt("Сколько клиентов (1-5): ", 1, 5);
        int step = readInt("Кассир вносит частями по (50-200): ", 50, 200);

        BankAccount account = new BankAccount();
        List<Thread> threads = new ArrayList<>();
        int need = 0;
        for (int i = 1; i <= clients; i++) {
            int amount = i * 200;
            need += amount;
            threads.add(new Thread(new Client("Клиент " + i, amount, account)));
        }
        System.out.println("Клиенты хотят снять всего: " + need + ". Счёт пуст.");

        for (Thread t : threads) {
            t.start();
        }
        Thread depositor = new Thread(new Depositor(account, clients, step, need));
        depositor.start();
        threads.add(depositor);

        for (Thread t : threads) {
            t.join();
        }

        System.out.println("Итог: внесено " + account.getTotalDeposited() + ", снято " + account.getTotalWithdrawn()
                + ", остаток " + account.getBalance());
        System.out.println(account.getBalance() == 0 && account.getTotalWithdrawn() == need
                ? "Проверка пройдена: каждый клиент получил свою сумму, баланс ни разу не ушёл в минус."
                : "Проверка НЕ пройдена!");
    }

    private static void strictOrder() throws InterruptedException {
        System.out.print("Порядок участников через запятую (2-6 имён), например Арнур,Дана,Тимур: ");
        String[] names = sc.nextLine().split(",");
        List<String> order = new ArrayList<>();
        for (String n : names) {
            if (!n.isBlank()) {
                order.add(n.trim());
            }
        }
        if (order.size() < 2 || order.size() > 6) {
            throw new IllegalArgumentException("нужно от 2 до 6 имён, введено " + order.size());
        }
        int rounds = readInt("Количество кругов (1-5): ", 1, 5);

        RelayBaton baton = new RelayBaton(order.size());
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < order.size(); i++) {
            threads.add(new Thread(new Runner(i, order.get(i), rounds, baton), order.get(i)));
        }

        System.out.println("Потоки запускаются в обратном порядке, но бегут строго по списку:");
        for (int i = threads.size() - 1; i >= 0; i--) {
            threads.get(i).start();
        }
        for (Thread t : threads) {
            t.join();
        }

        List<String> journal = baton.getJournal();
        boolean ok = journal.size() == order.size() * rounds;
        for (int k = 0; ok && k < journal.size(); k++) {
            ok = journal.get(k).contains(": " + order.get(k % order.size()) + " (");
        }
        System.out.println(ok
                ? "Проверка пройдена: все " + journal.size() + " этапов выполнены строго в заданном порядке."
                : "Проверка НЕ пройдена!");
    }
}
