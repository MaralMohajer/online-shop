package org.example.cli;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.example.model.Address;
import org.example.model.Email;
import org.example.model.PhoneNumber;
import org.example.model.User;
import org.example.service.AuthService;
import org.example.service.UserService;

/**
 * Terminal screens for the customer's profile and address book.
 */
public class AccountCli {

    private static final String NONE = "-";

    private final AuthService authService;
    private final UserService userService;
    private final InputReader inputReader;

    /**
     * Creates the screens.
     *
     * @param authService provides the logged-in user
     * @param userService reads and updates account data
     * @param inputReader reads user input
     */
    public AccountCli(AuthService authService, UserService userService,
                      InputReader inputReader) {
        this.authService = authService;
        this.userService = userService;
        this.inputReader = inputReader;
    }

    /**
     * Shows the logged-in user's profile without the password (DS05).
     */
    public void showProfile() {
        User user = currentUser();
        System.out.println("-- My account --");
        System.out.println("Email:        " + user.getEmail().map(Email::value).orElse(NONE));
        System.out.println("Mobile:       "
                + user.getPhone().map(PhoneNumber::value).orElse(NONE));
        System.out.println("Role:         " + user.getRole());
        System.out.println("Member since: " + user.getCreatedAt().toLocalDate());
        System.out.println("Addresses:");
        List<Map.Entry<String, Address>> addresses = sortedAddresses(user);
        if (addresses.isEmpty()) {
            System.out.println("  (none)");
        }
        addresses.forEach(entry -> System.out.println("  - " + describe(user, entry)));
    }

    /**
     * Replaces the email and mobile number; an empty answer removes the value (DS06, DS06b).
     */
    public void editContactInfo() {
        User user = currentUser();
        System.out.println("-- Edit contact info (Enter = no value) --");
        System.out.println("Current email:  " + user.getEmail().map(Email::value).orElse(NONE));
        System.out.println("Current mobile: "
                + user.getPhone().map(PhoneNumber::value).orElse(NONE));
        Optional<String> email = inputReader.readOptional("New email: ");
        Optional<String> phone = inputReader.readOptional("New mobile number: ");
        userService.updateContactInfo(user.getId(), email.map(Email::new).orElse(null),
                phone.map(PhoneNumber::new).orElse(null));
        System.out.println("Your account was updated.");
    }

    /**
     * Adds a new address and optionally makes it the default (DS07a).
     */
    public void addAddress() {
        User user = currentUser();
        System.out.println("-- New address --");
        String addressId = userService.addAddress(user.getId(), readAddress());
        if (askYesNo("Make this your default address?")) {
            userService.markAddressAsDefault(user.getId(), addressId);
        }
        System.out.println("The address was saved.");
    }

    /**
     * Edits an address; pressing Enter keeps a field's current value (DS07b).
     */
    public void editAddress() {
        User user = currentUser();
        Map.Entry<String, Address> entry = chooseAddress(user);
        Address old = entry.getValue();
        System.out.println("-- Edit address (Enter = keep current value) --");
        Address updated = new Address(
                keepOrReplace("Receiver name", old.receiverName()),
                new PhoneNumber(keepOrReplace("Receiver mobile", old.phone().value())),
                keepOrReplace("Country", old.country()),
                keepOrReplace("City", old.city()),
                keepOrReplace("Street address", old.streetAddress()),
                keepOrReplace("Postal code", old.postalCode()),
                keepOrReplace("Title", old.title()));
        userService.updateAddress(user.getId(), entry.getKey(), updated);
        if (askYesNo("Make this your default address?")) {
            userService.markAddressAsDefault(user.getId(), entry.getKey());
        }
        System.out.println("The address was updated.");
    }

    /**
     * Removes one of the user's addresses (DS07c).
     */
    public void removeAddress() {
        User user = currentUser();
        Map.Entry<String, Address> entry = chooseAddress(user);
        userService.removeAddress(user.getId(), entry.getKey());
        System.out.println("The address was removed.");
    }

    private Address readAddress() {
        return new Address(
                inputReader.readLine("Receiver name: "),
                new PhoneNumber(inputReader.readLine("Receiver mobile (09xxxxxxxxx): ")),
                inputReader.readLine("Country: "),
                inputReader.readLine("City: "),
                inputReader.readLine("Street address: "),
                inputReader.readLine("Postal code (10 digits): "),
                inputReader.readLine("Title (e.g. Home, Work): "));
    }

    private User currentUser() {
        return userService.getById(authService.requireLoggedIn().getId());
    }

    private Map.Entry<String, Address> chooseAddress(User user) {
        List<Map.Entry<String, Address>> addresses = sortedAddresses(user);
        if (addresses.isEmpty()) {
            throw new IllegalStateException("You have no saved addresses.");
        }
        return inputReader.readChoice("Choose an address:", addresses,
                entry -> describe(user, entry));
    }

    private String keepOrReplace(String label, String currentValue) {
        return inputReader.readOptional(label + " [" + currentValue + "]: ")
                .orElse(currentValue);
    }

    private boolean askYesNo(String question) {
        return inputReader.readChoice(question, List.of(true, false),
                answer -> answer ? "Yes" : "No");
    }

    private static List<Map.Entry<String, Address>> sortedAddresses(User user) {
        return user.getAddresses().entrySet().stream()
                .sorted(Comparator.comparing(entry -> entry.getValue().title()))
                .toList();
    }

    private static String describe(User user, Map.Entry<String, Address> entry) {
        boolean isDefault = user.getDefaultAddressId()
                .filter(entry.getKey()::equals)
                .isPresent();
        return entry.getValue().formatted() + (isDefault ? " (default)" : "");
    }
}
