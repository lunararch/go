package be.kdg.ip3.go.shared;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public record GoDateTime(LocalDateTime dateTime) {

    public GoDateTime {
        if (dateTime == null) {
            throw new IllegalArgumentException("dateTime cannot be null");
        }
    }

    public static GoDateTime now() {
        return new GoDateTime(LocalDateTime.now());
    }

    public static GoDateTime now(ZoneId zone) {
        return new GoDateTime(LocalDateTime.now(zone));
    }

    public static GoDateTime of(LocalDateTime dateTime) {
        return new GoDateTime(dateTime);
    }

    public static GoDateTime addSeconds(GoDateTime goDateTime, long seconds) {
        return new GoDateTime(goDateTime.dateTime.plusSeconds(seconds));
    }

    public static GoDateTime addMinutes(GoDateTime goDateTime, long minutes) {
        return new GoDateTime(goDateTime.dateTime.plusMinutes(minutes));
    }

    public static boolean isAfter(GoDateTime first, GoDateTime second) {
        return first.dateTime.isAfter(second.dateTime);
    }

    public static boolean isBefore(GoDateTime first, GoDateTime second) {
        return first.dateTime.isBefore(second.dateTime);
    }

    public static GoDateTime format(GoDateTime time, DateTimeFormatter pattern) {
        String formattedString = time.dateTime.format(pattern);
        LocalDateTime parsedDateTime = LocalDateTime.parse(formattedString, pattern);
        return new GoDateTime(parsedDateTime);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        GoDateTime that = (GoDateTime) o;
        return Objects.equals(dateTime, that.dateTime);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(dateTime);
    }

    @Override
    public String toString() {
        return dateTime.toString();
    }


}
