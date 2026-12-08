package kz.ektu.mwt.lab11.nursoltanov.arnur;

import java.time.ZoneId;

public class TimeZoneConverter {

    public Flight convertToZone(Flight flight, ZoneId zone) {
        return new Flight(
                flight.getFlightNumber(),
                flight.getDeparture().withZoneSameInstant(zone),
                flight.getArrival().withZoneSameInstant(zone),
                flight.getFrom(),
                flight.getTo());
    }
}
