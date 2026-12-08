package kz.ektu.mwt.lab10.nursoltanov.arnur;

import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class Dungeon {
    private final DungeonRoom entrance;

    public Dungeon() {
        entrance = build();
    }

    public Stream<DungeonRoom> rooms(DungeonSpliterator spliterator) {
        return StreamSupport.stream(spliterator, false);
    }

    public DungeonSpliterator newSpliterator(boolean verbose) {
        return new DungeonSpliterator(entrance, verbose);
    }

    private static DungeonRoom build() {
        DungeonRoom gate = new DungeonRoom("Ворота", 0, 0, 0);

        DungeonRoom hall = gate.addDoor(new DungeonRoom("Главный зал", 1, 3, 20));
        DungeonRoom crypt = gate.addDoor(new DungeonRoom("Склеп", 1, 5, 40));

        DungeonRoom armory = hall.addDoor(new DungeonRoom("Оружейная", 2, 2, 60));
        DungeonRoom library = hall.addDoor(new DungeonRoom("Библиотека", 2, 1, 35));
        DungeonRoom kitchen = hall.addDoor(new DungeonRoom("Кухня", 2, 4, 10));
        DungeonRoom catacombs = crypt.addDoor(new DungeonRoom("Катакомбы", 2, 7, 80));

        armory.addDoor(new DungeonRoom("Тайник кузнеца", 3, 0, 150));
        DungeonRoom archive = library.addDoor(new DungeonRoom("Запретный архив", 3, 6, 120));
        kitchen.addDoor(new DungeonRoom("Погреб", 3, 3, 25));
        DungeonRoom bones = catacombs.addDoor(new DungeonRoom("Зал костей", 3, 9, 90));
        catacombs.addDoor(new DungeonRoom("Затопленный коридор", 3, 2, 15));

        archive.addDoor(new DungeonRoom("Лаборатория алхимика", 4, 4, 200));
        bones.addDoor(new DungeonRoom("Логово дракона", 4, 12, 500));
        bones.addDoor(new DungeonRoom("Сокровищница", 4, 8, 350));
        archive.addDoor(new DungeonRoom("Портал", 4, 0, 0));
        return gate;
    }
}
