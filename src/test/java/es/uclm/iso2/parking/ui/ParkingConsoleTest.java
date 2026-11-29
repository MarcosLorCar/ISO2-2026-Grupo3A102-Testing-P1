package es.uclm.iso2.parking.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Test cases of ParkingConsole (TC-32 to TC-49 of the test design of Pair 2). */
class ParkingConsoleTest {

    private static final String STREAMS_MESSAGE = "Input and output streams cannot be null.";
    private static final String BLANK_MESSAGE = "Date/time input cannot be null or blank.";

    private static final String BANNER = "Parking Fee Calculator (type 'exit' at any prompt to quit)";
    private static final String ENTRY = "Enter entry date/time (yyyy-MM-dd HH:mm[:ss]) or 'exit' to quit: ";
    private static final String EXIT = "Enter exit date/time (yyyy-MM-dd HH:mm[:ss]) or 'exit' to quit: ";
    private static final String BYE = "Goodbye.";
    private static final String FORMAT_ERROR =
            "Error: invalid date/time format. Expected yyyy-MM-dd HH:mm or yyyy-MM-dd HH:mm:ss.";
    private static final String ORDER_ERROR = "Error: Exit date/time must be strictly after entry date/time.";

    private InputStream input(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }

    private PrintStream output(ByteArrayOutputStream bytes) {
        return new PrintStream(bytes, true, StandardCharsets.UTF_8);
    }

    private void assertRejected(InputStream in, PrintStream out) {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new ParkingConsole(in, out));
        assertEquals(STREAMS_MESSAGE, error.getMessage());
    }

    // Runs the console with the given lines and returns everything it printed
    private String runConsole(String lines) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        new ParkingConsole(input(lines), output(bytes)).run();
        return bytes.toString(StandardCharsets.UTF_8);
    }

    // Builds the expected text: prompts have no line break, the other messages do
    private String transcript(String... parts) {
        StringBuilder text = new StringBuilder();
        for (String part : parts) {
            text.append(part);
            if (!part.equals(ENTRY) && !part.equals(EXIT)) {
                text.append(System.lineSeparator());
            }
        }
        return text.toString();
    }

    @Test
    @DisplayName("TC-32 console with both streams")
    void tc32() {
        ParkingConsole console = new ParkingConsole(input(""), output(new ByteArrayOutputStream()));

        assertNotNull(console);
    }

    @Test
    @DisplayName("TC-33 console with null input and null output")
    void tc33() {
        assertRejected(null, null);
    }

    @Test
    @DisplayName("TC-34 console with null output")
    void tc34() {
        assertRejected(input(""), null);
    }

    @Test
    @DisplayName("TC-35 console with null input")
    void tc35() {
        assertRejected(null, output(new ByteArrayOutputStream()));
    }

    @Test
    @DisplayName("TC-36 parse null")
    void tc36() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> ParkingConsole.parseDateTime(null));

        assertEquals(BLANK_MESSAGE, error.getMessage());
    }

    @Test
    @DisplayName("TC-37 parse three spaces")
    void tc37() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> ParkingConsole.parseDateTime("   "));

        assertEquals(BLANK_MESSAGE, error.getMessage());
    }

    @Test
    @DisplayName("TC-38 parse a text that is not a date")
    void tc38() {
        DateTimeParseException error = assertThrows(DateTimeParseException.class,
                () -> ParkingConsole.parseDateTime("bad"));

        assertEquals("Text 'bad' could not be parsed at index 0", error.getMessage());
    }

    @Test
    @DisplayName("TC-39 parse a date with minutes")
    void tc39() {
        LocalDateTime result = ParkingConsole.parseDateTime("2026-11-28 12:00");

        assertEquals(LocalDateTime.of(2026, 11, 28, 12, 0), result);
    }

    @Test
    @DisplayName("TC-40 parse a date with seconds and spaces around it")
    void tc40() {
        LocalDateTime result = ParkingConsole.parseDateTime("  2026-11-28 12:00:59  ");

        assertEquals(LocalDateTime.of(2026, 11, 28, 12, 0, 59), result);
    }

    @Test
    @DisplayName("TC-41 format a negative amount")
    void tc41() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> ParkingConsole.formatEuros(-1));

        assertEquals("Fee in cents cannot be negative.", error.getMessage());
    }

    @Test
    @DisplayName("TC-42 format 0 cents")
    void tc42() {
        String text = ParkingConsole.formatEuros(0);

        assertEquals("€0.00", text);
    }

    @Test
    @DisplayName("TC-43 format 5 cents")
    void tc43() {
        String text = ParkingConsole.formatEuros(5);

        assertEquals("€0.05", text);
    }

    @Test
    @DisplayName("TC-44 format 99 cents")
    void tc44() {
        String text = ParkingConsole.formatEuros(99);

        assertEquals("€0.99", text);
    }

    @Test
    @DisplayName("TC-45 format 100 cents")
    void tc45() {
        String text = ParkingConsole.formatEuros(100);

        assertEquals("€1.00", text);
    }

    @Test
    @DisplayName("TC-46 run with no input")
    void tc46() {
        String text = runConsole("");

        assertEquals(transcript(BANNER, ENTRY, BYE), text);
    }

    @Test
    @DisplayName("TC-47 run with the exit command in mixed case")
    void tc47() {
        String text = runConsole("  eXiT  \n");

        assertEquals(transcript(BANNER, ENTRY, BYE), text);
    }

    @Test
    @DisplayName("TC-48 input ends at the exit prompt")
    void tc48() {
        String text = runConsole("2026-11-28 12:00\n");

        assertEquals(transcript(BANNER, ENTRY, EXIT, BYE), text);
    }

    @Test
    @DisplayName("TC-49 errors, a successful retry and the exit command")
    void tc49() {
        String a = "2026-11-28 12:00\n";
        String b = "2026-11-28 12:31\n";
        String lines = "\n" + "bad\n" + a + a + a + b + a + "eXiT\n";

        String text = runConsole(lines);

        assertEquals(transcript(BANNER,
                ENTRY, FORMAT_ERROR,
                ENTRY, FORMAT_ERROR,
                ENTRY, EXIT, ORDER_ERROR,
                ENTRY, EXIT, "Total parking fee: €0.05",
                ENTRY, EXIT, BYE), text);
    }
}
