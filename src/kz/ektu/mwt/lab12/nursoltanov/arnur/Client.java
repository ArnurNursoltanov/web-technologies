package kz.ektu.mwt.lab12.nursoltanov.arnur;

public class Client implements Runnable {
    private final String name;
    private final int amount;
    private final BankAccount account;

    public Client(String name, int amount, BankAccount account) {
        this.name = name;
        this.amount = amount;
        this.account = account;
    }

    @Override
    public void run() {
        try {
            account.withdraw(name, amount);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("  [" + name + "] ожидание прервано");
        }
    }
}
