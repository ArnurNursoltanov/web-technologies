package kz.ektu.mwt.lab9.nursoltanov.arnur;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class LoginAnalyzer {
    private final List<LoginEvent> events = new ArrayList<>();
    private final List<String> invalidLines = new ArrayList<>();

    public void load(Path input) throws IOException {
        events.clear();
        invalidLines.clear();
        try (BufferedReader reader = Files.newBufferedReader(input, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                try {
                    events.add(LoginEvent.parse(line));
                } catch (InvalidLoginEventException e) {
                    invalidLines.add("строка " + lineNumber + ": [" + line + "] -> " + e.getMessage());
                }
            }
        }
        events.sort(Comparator.comparing(LoginEvent::getTimestamp));
    }

    public List<LoginEvent> getEvents() { return events; }
    public List<String> getInvalidLines() { return invalidLines; }

    public Map<String, List<LoginEvent>> groupByUser() {
        Map<String, List<LoginEvent>> map = new TreeMap<>();
        for (LoginEvent e : events) {
            map.computeIfAbsent(e.getUsername(), k -> new ArrayList<>()).add(e);
        }
        return map;
    }

    public List<BlockInfo> findBlocked(int threshold) {
        List<BlockInfo> blocked = new ArrayList<>();
        for (Map.Entry<String, List<LoginEvent>> entry : groupByUser().entrySet()) {
            int streak = 0, maxStreak = 0;
            LocalDateTime start = null, bestFrom = null, bestTo = null;
            for (LoginEvent e : entry.getValue()) {
                if (e.getResult() == LoginResult.FAIL) {
                    if (streak == 0) start = e.getTimestamp();
                    streak++;
                    if (streak > maxStreak) {
                        maxStreak = streak;
                        bestFrom = start;
                        bestTo = e.getTimestamp();
                    }
                } else {
                    streak = 0;
                }
            }
            if (maxStreak >= threshold) {
                blocked.add(new BlockInfo(entry.getKey(), maxStreak, bestFrom, bestTo));
            }
        }
        blocked.sort(Comparator.comparingInt(BlockInfo::getFailStreak).reversed()
                .thenComparing(BlockInfo::getUsername));
        return blocked;
    }

    public List<Map.Entry<String, Integer>> successStats() {
        Map<String, Integer> counts = new HashMap<>();
        for (LoginEvent e : events) {
            if (e.getResult() == LoginResult.SUCCESS) {
                counts.merge(e.getUsername(), 1, Integer::sum);
            }
        }
        List<Map.Entry<String, Integer>> list = new ArrayList<>(counts.entrySet());
        list.sort(Map.Entry.<String, Integer>comparingByValue().reversed()
                .thenComparing(Map.Entry.comparingByKey()));
        return list;
    }

    public static void writeLines(Path output, String header, List<String> lines) throws IOException {
        Path parent = output.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(output, StandardCharsets.UTF_8)) {
            writer.write(header);
            writer.newLine();
            writer.write("Сформировано: " + LocalDateTime.now().format(LoginEvent.FORMAT));
            writer.newLine();
            writer.newLine();
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }
}