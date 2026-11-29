package es.uclm.iso2.parking.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Test cases of ParkingStay (TC-01 to TC-15, TC-51 and TC-52 of the test design of Pair 2). */
class ParkingStayTest {

    private static final LocalDateTime E = LocalDateTime.of(2026, 11, 28, 12, 0);
    private static final String NULL_MESSAGE = "Entry and exit date/times cannot be null.";
    private static final String ORDER_MESSAGE = "Exit date/time must be strictly after entry date/time.";

    // The three entry dates of the stay fee cases
    private static final LocalDateTime ORDINARY = LocalDateTime.of(2026, 11, 10, 23, 55);
    private static final LocalDateTime MONTH_END = LocalDateTime.of(2026, 4, 30, 23, 55);
    private static final LocalDateTime LEAP_DAY = LocalDateTime.of(2028, 2, 28, 23, 55);

    // Checks that the constructor rejects the two date/times with the expected message
    private void assertRejected(LocalDateTime entry, LocalDateTime exit, String message) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new ParkingStay(entry, exit));
        assertEquals(message, error.getMessage());
    }

    // Checks the fee of a stay and that the date/times are kept
    private void assertFee(LocalDateTime entry, LocalDateTime exit, long expectedCents) {
        ParkingStay stay = new ParkingStay(entry, exit);

        long fee = stay.calculateFeeCents();

        assertEquals(expectedCents, fee);
        assertEquals(entry, stay.getEntry());
        assertEquals(exit, stay.getExit());
    }

    @Test
    @DisplayName("TC-01 null entry and null exit")
    void tc01() {
        assertRejected(null, null, NULL_MESSAGE);
    }

    @Test
    @DisplayName("TC-02 null entry")
    void tc02() {
        assertRejected(null, E, NULL_MESSAGE);
    }

    @Test
    @DisplayName("TC-03 null exit")
    void tc03() {
        assertRejected(E, null, NULL_MESSAGE);
    }

    @Test
    @DisplayName("TC-04 exit one nanosecond before entry")
    void tc04() {
        assertRejected(E, E.minusNanos(1), ORDER_MESSAGE);
    }

    @Test
    @DisplayName("TC-05 exit equal to entry")
    void tc05() {
        assertRejected(E, E, ORDER_MESSAGE);
    }

    @Test
    @DisplayName("TC-06 exit one nanosecond after entry")
    void tc06() {
        assertFee(E, E.plusNanos(1), 0);
    }

    @Test
    @DisplayName("TC-07 stay of 1470 min and 1 s, ordinary day")
    void tc07() {
        assertFee(ORDINARY, ORDINARY.plusMinutes(1470).plusSeconds(1), 2005);
    }

    @Test
    @DisplayName("TC-08 stay of 30 min and 1 s, month end")
    void tc08() {
        assertFee(MONTH_END, MONTH_END.plusMinutes(30).plusSeconds(1), 5);
    }

    @Test
    @DisplayName("TC-09 stay of 430 min and 1 s, leap day")
    void tc09() {
        assertFee(LEAP_DAY, LEAP_DAY.plusMinutes(430).plusSeconds(1), 2000);
    }

    @Test
    @DisplayName("TC-10 stay of 430 min, ordinary day")
    void tc10() {
        assertFee(ORDINARY, ORDINARY.plusMinutes(430), 2000);
    }

    @Test
    @DisplayName("TC-11 stay of 1470 min, month end")
    void tc11() {
        assertFee(MONTH_END, MONTH_END.plusMinutes(1470), 2000);
    }

    @Test
    @DisplayName("TC-12 stay of 30 min, leap day")
    void tc12() {
        assertFee(LEAP_DAY, LEAP_DAY.plusMinutes(30), 0);
    }

    @Test
    @DisplayName("TC-13 stay of 30 min and 1 ns, ordinary day")
    void tc13() {
        assertFee(ORDINARY, ORDINARY.plusMinutes(30).plusNanos(1), 5);
    }

    @Test
    @DisplayName("TC-14 stay of 430 min and 1 ns, month end")
    void tc14() {
        assertFee(MONTH_END, MONTH_END.plusMinutes(430).plusNanos(1), 2000);
    }

    @Test
    @DisplayName("TC-15 stay of 1470 min and 1 ns, leap day")
    void tc15() {
        assertFee(LEAP_DAY, LEAP_DAY.plusMinutes(1470).plusNanos(1), 2005);
    }

    @Test
    @DisplayName("TC-51 null entry and exit one nanosecond before the reference")
    void tc51() {
        assertRejected(null, E.minusNanos(1), NULL_MESSAGE);
    }

    @Test
    @DisplayName("TC-52 null entry and exit one nanosecond after the reference")
    void tc52() {
        assertRejected(null, E.plusNanos(1), NULL_MESSAGE);
    }
}
