package kz.ektu.mwt.lab12.nursoltanov.arnur;

public class Depositor implements Runnable {
    private final BankAccount account;
    private final int clients;
    private final int step;
    private final int total;

    public Depositor(BankAccount account, int clients, int step, int total) {
        this.account = account;
        this.clients = clients;
        this.step = step;
        this.total = total;
    }

    @Override
    public void run() {
        try {
            account.awaitClients(clients);
            int added = 0;
            while (added < total) {
                int portion = Math.min(step, total - added);
                account.deposit(portion);
                added += portion;
            }
            System.out.println("  Кассир закончил, внесено всего " + added);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("  Кассир прерван");
        }
    }
}
