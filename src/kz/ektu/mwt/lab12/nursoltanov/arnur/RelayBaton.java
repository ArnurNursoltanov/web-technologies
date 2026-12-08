package kz.ektu.mwt.lab12.nursoltanov.arnur;

import java.util.ArrayList;
import java.util.List;

public class RelayBaton {
    private final int participants;
    private int turn = 0;
    private final List<String> journal = new ArrayList<>();

    public RelayBaton(int participants) {
        this.participants = participants;
    }

    public synchronized void runStage(int myIndex, String name, int round) throws InterruptedException {
        while (turn != myIndex) {
            wait();
        }
        String entry = "Круг " + round + ": " + name + " (позиция " + (myIndex + 1) + ")";
        journal.add(entry);
        System.out.println("  " + entry);
        turn = (turn + 1) % participants;
        notifyAll();
    }

    public synchronized List<String> getJournal() {
        return new ArrayList<>(journal);
    }
}
