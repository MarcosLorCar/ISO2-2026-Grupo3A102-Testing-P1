package es.uclm.iso2.parking.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Test cases of ParkingFeeCalculator (TC-16 to TC-31 of the test design of Pair 2). */
class ParkingFeeCalculatorTest {

    @Test
    @DisplayName("TC-16 0 minutes cost 0 cents")
    void tc16() {
        long fee = ParkingFeeCalculator.calculateFeeCents(0L);

        assertEquals(0L, fee);
    }

    @Test
    @DisplayName("TC-17 1 minutes cost 0 cents")
    void tc17() {
        long fee = ParkingFeeCalculator.calculateFeeCents(1L);

        assertEquals(0L, fee);
    }

    @Test
    @DisplayName("TC-18 29 minutes cost 0 cents")
    void tc18() {
        long fee = ParkingFeeCalculator.calculateFeeCents(29L);

        assertEquals(0L, fee);
    }

    @Test
    @DisplayName("TC-19 30 minutes cost 0 cents")
    void tc19() {
        long fee = ParkingFeeCalculator.calculateFeeCents(30L);

        assertEquals(0L, fee);
    }

    @Test
    @DisplayName("TC-20 31 minutes cost 5 cents")
    void tc20() {
        long fee = ParkingFeeCalculator.calculateFeeCents(31L);

        assertEquals(5L, fee);
    }

    @Test
    @DisplayName("TC-21 429 minutes cost 1995 cents")
    void tc21() {
        long fee = ParkingFeeCalculator.calculateFeeCents(429L);

        assertEquals(1995L, fee);
    }

    @Test
    @DisplayName("TC-22 430 minutes cost 2000 cents")
    void tc22() {
        long fee = ParkingFeeCalculator.calculateFeeCents(430L);

        assertEquals(2000L, fee);
    }

    @Test
    @DisplayName("TC-23 431 minutes cost 2000 cents")
    void tc23() {
        long fee = ParkingFeeCalculator.calculateFeeCents(431L);

        assertEquals(2000L, fee);
    }

    @Test
    @DisplayName("TC-24 1439 minutes cost 2000 cents")
    void tc24() {
        long fee = ParkingFeeCalculator.calculateFeeCents(1439L);

        assertEquals(2000L, fee);
    }

    @Test
    @DisplayName("TC-25 1440 minutes cost 2000 cents")
    void tc25() {
        long fee = ParkingFeeCalculator.calculateFeeCents(1440L);

        assertEquals(2000L, fee);
    }

    @Test
    @DisplayName("TC-26 1441 minutes cost 2000 cents")
    void tc26() {
        long fee = ParkingFeeCalculator.calculateFeeCents(1441L);

        assertEquals(2000L, fee);
    }

    @Test
    @DisplayName("TC-27 1469 minutes cost 2000 cents")
    void tc27() {
        long fee = ParkingFeeCalculator.calculateFeeCents(1469L);

        assertEquals(2000L, fee);
    }

    @Test
    @DisplayName("TC-28 1470 minutes cost 2000 cents")
    void tc28() {
        long fee = ParkingFeeCalculator.calculateFeeCents(1470L);

        assertEquals(2000L, fee);
    }

    @Test
    @DisplayName("TC-29 1471 minutes cost 2005 cents")
    void tc29() {
        long fee = ParkingFeeCalculator.calculateFeeCents(1471L);

        assertEquals(2005L, fee);
    }

    @Test
    @DisplayName("TC-30 4350 minutes cost 6000 cents")
    void tc30() {
        long fee = ParkingFeeCalculator.calculateFeeCents(4350L);

        assertEquals(6000L, fee);
    }

    @Test
    @DisplayName("TC-31 2880000030 minutes cost 4000000000 cents")
    void tc31() {
        long fee = ParkingFeeCalculator.calculateFeeCents(2880000030L);

        assertEquals(4000000000L, fee);
    }
}
