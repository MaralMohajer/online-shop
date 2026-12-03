package org.example.cli;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Function;

/**
 * Reads user input from the terminal.
 */
public class InputReader {

    private static final int FIRST_CHOICE = 1;

    private final Scanner scanner;

    /**
     * Creates a reader.
     *
     * @param scanner the scanner to read lines from
     */
    public InputReader(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Shows a prompt and reads one line.
     *
     * @param prompt the text shown before the cursor
     * @return the line without its line break
     */
    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    /**
     * Shows a prompt and reads a whole number, asking again until one is entered.
     *
     * @param prompt the text shown before the cursor
     * @return the number
     */
    public int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt).trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    /**
     * Shows a prompt and reads an optional value; an empty line means "no value".
     *
     * @param prompt the text shown before the cursor
     * @return the trimmed text, or empty if the line was blank
     */
    public Optional<String> readOptional(String prompt) {
        String line = readLine(prompt).trim();
        return line.isEmpty() ? Optional.empty() : Optional.of(line);
    }

    /**
     * Shows a numbered list and reads the number of one option, asking again until a valid
     * number is entered.
     *
     * @param prompt  the title shown above the list
     * @param options the options to choose from
     * @param label   turns an option into the text shown for it
     * @param <T>     the option type
     * @return the chosen option
     * @throws IllegalArgumentException if there are no options
     */
    public <T> T readChoice(String prompt, List<T> options, Function<T, String> label) {
        if (options.isEmpty()) {
            throw new IllegalArgumentException("There is nothing to choose from.");
        }
        System.out.println(prompt);
        for (int i = 0; i < options.size(); i++) {
            System.out.println("  " + (i + FIRST_CHOICE) + ") " + label.apply(options.get(i)));
        }
        return readListedChoice("Enter a number: ", options);
    }

    /**
     * Reads the number of an option from a numbered list that is already on the screen,
     * asking again until a valid number is entered.
     *
     * @param prompt  the text shown before the cursor
     * @param options the options, in the order they were numbered from 1
     * @param <T>     the option type
     * @return the chosen option
     * @throws IllegalArgumentException if there are no options
     */
    public <T> T readListedChoice(String prompt, List<T> options) {
        if (options.isEmpty()) {
            throw new IllegalArgumentException("There is nothing to choose from.");
        }
        while (true) {
            int choice = readInt(prompt);
            if (choice >= FIRST_CHOICE && choice < options.size() + FIRST_CHOICE) {
                return options.get(choice - FIRST_CHOICE);
            }
            System.out.println("Please choose a number between " + FIRST_CHOICE + " and "
                    + options.size() + ".");
        }
    }
}
