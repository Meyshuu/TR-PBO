package id.tiketbus;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public final class DepartureDateValidationTest {
    private DepartureDateValidationTest() {
    }

    public static void main(String[] args) {
        LocalDateTime expected = LocalDateTime.of(2026, 3, 15, 9, 30);
        require(TiketBusFrame.parseDeparture("2026-03-15 09:30").equals(expected),
                "A valid departure date should be preserved.");

        try {
            TiketBusFrame.parseDeparture("2026-02-30 09:00");
            throw new AssertionError("An impossible calendar date must be rejected.");
        } catch (DateTimeParseException expectedFailure) {
            System.out.println("Departure date validation passed.");
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
