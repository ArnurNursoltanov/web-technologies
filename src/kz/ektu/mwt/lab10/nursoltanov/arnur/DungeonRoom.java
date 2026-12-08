package kz.ektu.mwt.lab10.nursoltanov.arnur;

import java.util.ArrayList;
import java.util.List;

public class DungeonRoom {
    private final String name;
    private final int depth;
    private final int monsters;
    private final int treasure;
    private final List<DungeonRoom> doors = new ArrayList<>();

    public DungeonRoom(String name, int depth, int monsters, int treasure) {
        this.name = name;
        this.depth = depth;
        this.monsters = monsters;
        this.treasure = treasure;
    }

    public DungeonRoom addDoor(DungeonRoom room) {
        doors.add(room);
        return room;
    }

    public String getName() { return name; }
    public int getDepth() { return depth; }
    public int getMonsters() { return monsters; }
    public int getTreasure() { return treasure; }
    public List<DungeonRoom> getDoors() { return doors; }

    @Override
    public String toString() {
        return "  ".repeat(depth) + name + " (этаж " + depth + ", монстров: " + monsters + ", золото: " + treasure + ")";
    }
}
