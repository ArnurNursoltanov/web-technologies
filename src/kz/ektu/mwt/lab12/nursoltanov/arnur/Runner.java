package kz.ektu.mwt.lab12.nursoltanov.arnur;

public class Runner implements Runnable {
    private final int index;
    private final String name;
    private final int rounds;
    private final RelayBaton baton;

    public Runner(int index, String name, int rounds, RelayBaton baton) {
        this.index = index;
        this.name = name;
        this.rounds = rounds;
        this.baton = baton;
    }

    @Override
    public void run() {
        try {
            for (int round = 1; round <= rounds; round++) {
                baton.runStage(index, name, round);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("  [" + name + "] прерван");
        }
    }
}
