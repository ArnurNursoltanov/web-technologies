package kz.ektu.mwt.lab9.nursoltanov.arnur;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class LoginEvent {
    public static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String username;
    private final LocalDateTime timestamp;
    private final LoginResult result;

    public LoginEvent(String username, LocalDateTime timestamp, LoginResult result) {
        this.username = username;
        this.timestamp = timestamp;
        this.result = result;
    }

    public static LoginEvent parse(String line) throws InvalidLoginEventException {
        String[] parts = line.split(";", -1);
        if (parts.length != 3) {
            throw new InvalidLoginEventException("ожидалось 3 поля, найдено " + parts.length);
        }

        String username = parts[0].trim();
        if (!username.matches("[A-Za-z0-9_.]{3,20}")) {
            throw new InvalidLoginEventException("некорректное имя пользователя \"" + username + "\"");
        }

        LocalDateTime timestamp;
        try {
            timestamp = LocalDateTime.parse(parts[1].trim(), FORMAT);
        } catch (DateTimeParseException e) {
            throw new InvalidLoginEventException("некорректная дата \"" + parts[1].trim()
                    + "\" (нужен формат yyyy-MM-dd HH:mm:ss)");
        }

        LoginResult result;
        try {
            result = LoginResult.valueOf(parts[2].trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidLoginEventException("неизвестный результат \"" + parts[2].trim()
                    + "\" (допустимо SUCCESS или FAIL)");
        }

        return new LoginEvent(username, timestamp, result);
    }

    public String getUsername() { return username; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public LoginResult getResult() { return result; }

    @Override
    public String toString() {
        return timestamp.format(FORMAT) + "  " + username + "  " + result;
    }
}