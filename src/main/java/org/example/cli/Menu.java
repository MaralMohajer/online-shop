package org.example.cli;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * A numbered terminal menu. Options are numbered automatically from 1 and option 0 always
 * leaves the menu.
 *
 * <p>This is the single place where business errors are turned into messages for the user.
 * After an action the user is asked to press Enter, so that its result is not pushed off the
 * screen by the next menu; opening a submenu does not pause.
 */
public class Menu {

    private static final int BACK_CHOICE = 0;
    private static final int FIRST_CHOICE = 1;
    private static final String CHOICE_PROMPT = "Choose an option: ";
    private static final String UNKNOWN_OPTION = "Unknown option, please try again.";
    private static final String CONTINUE_PROMPT = "\nPress Enter to return to the menu: ";

    private final InputReader inputReader;
    private final String title;
    private final String backLabel;
    private final List<Option> options;
    private Runnable header;
    private BooleanSupplier openWhile;

    private record Option(String label, Runnable action, boolean pauseAfter) {
    }

    /**
     * Creates an empty menu.
     *
     * @param inputReader reads the user's choice
     * @param title       the heading shown above the options
     * @param backLabel   the text of option 0, for example "Back" or "Exit"
     */
    public Menu(InputReader inputReader, String title, String backLabel) {
        this.inputReader = inputReader;
        this.title = title;
        this.backLabel = backLabel;
        this.options = new ArrayList<>();
        this.header = () -> { };
        this.openWhile = () -> true;
    }

    /**
     * Sets something to print between the title and the options every time the menu is
     * shown, for example the current product list.
     *
     * @param header prints the header
     * @return this menu
     */
    public Menu header(Runnable header) {
        this.header = header;
        return this;
    }

    /**
     * Keeps the menu open only while a condition holds, for example while a user is logged
     * in.
     *
     * @param condition checked before the menu is shown each time
     * @return this menu
     */
    public Menu openWhile(BooleanSupplier condition) {
        this.openWhile = condition;
        return this;
    }

    /**
     * Adds an option whose result the user reads before the menu is shown again.
     *
     * @param label  the option text
     * @param action what the option does
     * @return this menu
     */
    public Menu action(String label, Runnable action) {
        options.add(new Option(label, action, true));
        return this;
    }

    /**
     * Adds an option that opens another screen or changes this menu's header, so no pause
     * is needed afterwards. Errors are still shown with a pause.
     *
     * @param label  the option text
     * @param action what the option does
     * @return this menu
     */
    public Menu screen(String label, Runnable action) {
        options.add(new Option(label, action, false));
        return this;
    }

    /**
     * Shows the menu until the user chooses option 0 or the {@link #openWhile} condition no
     * longer holds.
     *
     * @return true if the user chose option 0, false if the menu closed by itself
     */
    public boolean run() {
        while (openWhile.getAsBoolean()) {
            show();
            int choice = inputReader.readInt(CHOICE_PROMPT);
            if (choice == BACK_CHOICE) {
                return true;
            }
            if (choice < FIRST_CHOICE || choice >= options.size() + FIRST_CHOICE) {
                System.out.println(UNKNOWN_OPTION);
                continue;
            }
            runSafely(options.get(choice - FIRST_CHOICE));
        }
        return false;
    }

    private void show() {
        System.out.println();
        System.out.println(title);
        header.run();
        for (int i = 0; i < options.size(); i++) {
            System.out.printf(" %2d) %s%n", i + FIRST_CHOICE, options.get(i).label());
        }
        System.out.printf(" %2d) %s%n", BACK_CHOICE, backLabel);
    }

    private void runSafely(Option option) {
        try {
            option.action().run();
            if (option.pauseAfter()) {
                pause();
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
            pause();
        }
    }

    private void pause() {
        inputReader.readLine(CONTINUE_PROMPT);
    }
}
