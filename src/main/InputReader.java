package main;

import java.util.Scanner;

// Reads what the user types, asking again instead of crashing on bad input.
// Shared by MainMenu and AccountActions so they read input the same way.
public class InputReader {

    private Scanner keyboardInput;

    public InputReader(Scanner keyboardInput) {
        this.keyboardInput = keyboardInput;
    }

    // Stops the app cleanly if the input ends (for example, piped input)
    private void requireInput() {
        if (!keyboardInput.hasNext()) {
            System.out.println("\nNo more input. Goodbye!");
            System.exit(0);
        }
    }

    // Reads one word of text
    public String readWord() {
        requireInput();
        return keyboardInput.next();
    }

    // Reads a whole number, asking again if the user types something else
    public int readInt() {
        while (true) {
            requireInput();
            if (keyboardInput.hasNextInt()) {
                return keyboardInput.nextInt();
            }
            keyboardInput.next();
            System.out.print("Please enter a whole number: ");
        }
    }

    // Reads a number, asking again if the user types something else
    public double readDouble() {
        while (true) {
            requireInput();
            if (keyboardInput.hasNextDouble()) {
                return keyboardInput.nextDouble();
            }
            keyboardInput.next();
            System.out.print("Please enter a number: ");
        }
    }

    // Asks until the user picks a whole number from 1 to max
    public int readChoice(String prompt, int max) {
        int choice = 0;
        while (choice < 1 || choice > max) {
            System.out.print(prompt);
            choice = readInt();
        }
        return choice;
    }

    // Asks until the user enters an amount greater than zero
    public double readPositiveAmount(String prompt) {
        double amount = 0;
        while (amount <= 0) {
            System.out.print(prompt);
            amount = readDouble();
        }
        return amount;
    }

    // Asks a yes/no question; anything other than "yes" counts as no
    public boolean readYes(String prompt) {
        System.out.print(prompt);
        return readWord().equalsIgnoreCase("yes");
    }
}
