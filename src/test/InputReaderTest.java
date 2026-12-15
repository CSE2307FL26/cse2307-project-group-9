package test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import main.InputReader;

public class InputReaderTest {

    private final PrintStream originalOut = System.out;

    @BeforeEach
    public void setUp() {
        System.setOut(new PrintStream(new ByteArrayOutputStream()));
    }

    @AfterEach
    public void tearDown() {
        System.setOut(originalOut);
    }

    private InputReader readerWithInput(String input) {
        return new InputReader(new Scanner(input));
    }

    @Test
    public void testReadWord() {
        assertEquals("hello", readerWithInput("hello\n").readWord());
    }

    @Test
    public void testReadIntSkipsLetters() {
        assertEquals(7, readerWithInput("abc\n7\n").readInt());
    }

    @Test
    public void testReadDoubleSkipsLetters() {
        assertEquals(2.5, readerWithInput("abc\n2.5\n").readDouble(), 0.001);
    }

    @Test
    public void testReadChoiceAsksAgainWhenOutOfRange() {
        assertEquals(3, readerWithInput("0\n5\n3\n").readChoice("Pick: ", 4));
    }

    @Test
    public void testReadPositiveAmountAsksAgainForZeroOrNegative() {
        assertEquals(10.0, readerWithInput("0\n-5\n10\n").readPositiveAmount("Amount: "), 0.001);
    }

    @Test
    public void testReadYes() {
        assertTrue(readerWithInput("YES\n").readYes("Continue? "));
        assertFalse(readerWithInput("no\n").readYes("Continue? "));
        assertFalse(readerWithInput("maybe\n").readYes("Continue? "));
    }
}
