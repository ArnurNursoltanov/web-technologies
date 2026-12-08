package kz.ektu.mwt.lab10.nursoltanov.arnur;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Spliterator;
import java.util.function.Consumer;

public class DungeonSpliterator implements Spliterator<DungeonRoom> {
    private final Deque<DungeonRoom> queue = new ArrayDeque<>();
    private final boolean verbose;
    private int visited = 0;

    public DungeonSpliterator(DungeonRoom entrance, boolean verbose) {
        queue.add(entrance);
        this.verbose = verbose;
    }

    @Override
    public boolean tryAdvance(Consumer<? super DungeonRoom> action) {
        DungeonRoom room = queue.poll();
        if (room == null) {
            return false;   // комнаты закончились
        }
        visited++;
        if (verbose) {
            System.out.println("    [обход] заходим в комнату: " + room.getName());
        }
        queue.addAll(room.getDoors());
        action.accept(room);
        return true;
    }

    @Override
    public Spliterator<DungeonRoom> trySplit() {
        return null;
    }

    @Override
    public long estimateSize() {
        return Long.MAX_VALUE;
    }

    @Override
    public int characteristics() {
        return ORDERED | NONNULL;
    }

    public int getVisited() {
        return visited;
    }
}
