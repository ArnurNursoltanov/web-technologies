package kz.ektu.mwt.lab9.nursoltanov.arnur;

import java.time.LocalDateTime;

public class BlockInfo {
    private final String username;
    private final int failStreak;
    private final LocalDateTime from;
    private final LocalDateTime to;

    public BlockInfo(String username, int failStreak, LocalDateTime from, LocalDateTime to) {
        this.username = username;
        this.failStreak = failStreak;
        this.from = from;
        this.to = to;
    }

    public String getUsername() { return username; }
    public int getFailStreak() { return failStreak; }

    @Override
    public String toString() {
        return String.format("%-12s FAIL подряд: %d  (с %s по %s)",
                username, failStreak, from.format(LoginEvent.FORMAT), to.format(LoginEvent.FORMAT));
    }
}