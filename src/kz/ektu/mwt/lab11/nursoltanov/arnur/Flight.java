package kz.ektu.mwt.lab11.nursoltanov.arnur;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class Flight {
    private final String flightNumber;
    private final ZonedDateTime departure;
    private final ZonedDateTime arrival;
    private final String from;
    private final String to;

    public Flight(String flightNumber, ZonedDateTime departure, ZonedDateTime arrival, String from, String to) {
        if (arrival.isBefore(departure)) {
            throw new IllegalArgumentException("прилёт рейса " + flightNumber + " раньше вылета");
        }
        this.flightNumber = flightNumber;
        this.departure = departure;
        this.arrival = arrival;
        this.from = from;
        this.to = to;
    }

    public static Flight of(String number, String from, String fromZone, LocalDateTime localDeparture,
                            String to, String toZone, int hours, int minutes) {
        ZonedDateTime dep = ZonedDateTime.of(localDeparture, ZoneId.of(fromZone));
        ZonedDateTime arr = dep.plusHours(hours).plusMinutes(minutes).withZoneSameInstant(ZoneId.of(toZone));
        return new Flight(number, dep, arr, from, to);
    }

    public Duration getFlightDuration() {
        return Duration.between(departure, arrival);
    }

    public String getFlightNumber() { return flightNumber; }
    public ZonedDateTime getDeparture() { return departure; }
    public ZonedDateTime getArrival() { return arrival; }
    public String getFrom() { return from; }
    public String getTo() { return to; }
}
