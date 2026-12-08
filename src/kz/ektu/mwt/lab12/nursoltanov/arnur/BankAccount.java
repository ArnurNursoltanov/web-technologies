package kz.ektu.mwt.lab12.nursoltanov.arnur;

import java.util.ArrayList;
import java.util.List;

public class BankAccount {
    private int balance = 0;
    private int totalDeposited = 0;
    private int totalWithdrawn = 0;
    private final List<Integer> pending = new ArrayList<>();

    public synchronized void withdraw(String client, int amount) throws InterruptedException {
        if (amount <= 0) {
            throw new IllegalArgumentException("сумма снятия должна быть положительной");
        }
        pending.add(amount);
        notifyAll();
        while (balance < amount) {
            wait();
        }
        pending.remove(Integer.valueOf(amount));
        balance -= amount;
        totalWithdrawn += amount;
        System.out.println("    -> " + client + " снял " + amount + ", остаток " + balance);
        notifyAll();
    }

    public synchronized void awaitClients(int count) throws InterruptedException {
        while (pending.size() < count) {
            wait();
        }
        List<Integer> sorted = new ArrayList<>(pending);
        sorted.sort(null);
        System.out.println("  Все клиенты ждут денег, запросы: " + sorted + ", на счёте " + balance);
    }

    public synchronized void deposit(int amount) throws InterruptedException {
        if (amount <= 0) {
            throw new IllegalArgumentException("сумма пополнения должна быть положительной");
        }
        balance += amount;
        totalDeposited += amount;
        System.out.println("  Кассир внёс " + amount + ", на счёте " + balance);
        notifyAll();
        while (someoneCanWithdraw()) {
            wait();
        }
    }

    private boolean someoneCanWithdraw() {
        for (int need : pending) {
            if (need <= balance) {
                return true;
            }
        }
        return false;
    }

    public synchronized int getBalance() { return balance; }
    public synchronized int getTotalDeposited() { return totalDeposited; }
    public synchronized int getTotalWithdrawn() { return totalWithdrawn; }
}
