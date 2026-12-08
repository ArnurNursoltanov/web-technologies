package kz.ektu.mwt.lab11.nursoltanov.arnur;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FlightService {
    private final List<Flight> flights = new ArrayList<>();

    public FlightService() {
        flights.add(Flight.of("KC 942", "Лондон", "Europe/London", LocalDateTime.of(2026, 12, 11, 21, 30),
                "Алматы", "Asia/Almaty", 7, 5));
        flights.add(Flight.of("TK 350", "Стамбул", "Europe/Istanbul", LocalDateTime.of(2026, 12, 12, 1, 55),
                "Алматы", "Asia/Almaty", 5, 10));
        flights.add(Flight.of("FZ 1721", "Дубай", "Asia/Dubai", LocalDateTime.of(2026, 12, 12, 10, 0),
                "Астана", "Asia/Almaty", 3, 40));
        flights.add(Flight.of("KE 211", "Сеул", "Asia/Seoul", LocalDateTime.of(2026, 12, 13, 17, 40),
                "Алматы", "Asia/Almaty", 6, 50));
        flights.add(Flight.of("KC 905", "Алматы", "Asia/Almaty", LocalDateTime.of(2026, 12, 14, 3, 0),
                "Франкфурт", "Europe/Berlin", 7, 25));
        flights.add(Flight.of("KC 001", "Астана", "Asia/Almaty", LocalDateTime.of(2026, 12, 18, 23, 50),
                "Нью-Йорк", "America/New_York", 13, 45));
    }

    public List<Flight> getFlights() {
        return flights;
    }

    public Flight delayFlight(Flight flight, Duration delay) {
        if (delay.isNegative()) {
            throw new IllegalArgumentException("задержка не может быть отрицательной");
        }
        return new Flight(flight.getFlightNumber(),
                flight.getDeparture().plus(delay),
                flight.getArrival().plus(delay),
                flight.getFrom(), flight.getTo());
    }

    public Optional<Flight> findByNumber(String number) {
        return flights.stream()
                .filter(f -> f.getFlightNumber().replace(" ", "").equalsIgnoreCase(number.replace(" ", "")))
                .findFirst();
    }

    public boolean arrivesOnWeekend(Flight flight) {
        DayOfWeek day = flight.getArrival().getDayOfWeek();
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    }
}
