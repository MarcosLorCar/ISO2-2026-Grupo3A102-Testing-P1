package es.uclm.iso2.parking.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Test case of Main (TC-50 of the test design of Pair 2). */
class MainTest {

    @Test
    @DisplayName("TC-50 main with the exit command")
    void tc50() {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream("exit\n".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(bytes, true, StandardCharsets.UTF_8));

            Main.main(new String[0]);
        } finally {
            // Put the real keyboard and screen back
            System.setIn(originalIn);
            System.setOut(originalOut);
        }

        String line = System.lineSeparator();
        assertEquals("Parking Fee Calculator (type 'exit' at any prompt to quit)" + line
                + "Enter entry date/time (yyyy-MM-dd HH:mm[:ss]) or 'exit' to quit: "
                + "Goodbye." + line, bytes.toString(StandardCharsets.UTF_8));
    }
}
