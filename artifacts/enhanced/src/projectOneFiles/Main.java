
package projectOneFiles;

import java.util.Scanner;
import java.util.List;
import java.sql.SQLException;

// Class used to allow the user to interact with the contact management system
public class Main {

    public static void main(String[] args) {

        // Initializes the database before starting the application
        try {
            DatabaseManager.initializeDatabase();

        } catch (SQLException e) {
            System.out.println("Failed to initialize the database.");
            System.out.println("Error: " + e.getMessage());
            return;
        }

        // Uses SQLite to store contacts permanently
        ContactService service = new ContactService(
            new SQLiteContactRepository()
        );

        Scanner scanner = new Scanner(System.in);

        boolean running = true;

        // Keeps the program running until the user chooses to exit
        while (running) {

            displayMenu();

            System.out.print("Enter your choice: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    viewAllContacts(service, scanner);
                    break;

                case "2":
                    addContact(service, scanner);
                    break;

                case "3":
                    searchContact(service, scanner);
                    break;

                case "4":
                    updateContact(service, scanner);
                    break;

                case "5":
                    deleteContact(service, scanner);
                    break;

                case "6":
                    running = false;
                    System.out.println("Exiting contact management system...");
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
                    break;
            }
        }

        scanner.close();
    }

    // Displays the available options for the user
    private static void displayMenu() {
        System.out.println("\n===== Contact Management System =====");
        System.out.println("1. View all contacts");
        System.out.println("2. Add a contact");
        System.out.println("3. Search for a contact");
        System.out.println("4. Update a contact");
        System.out.println("5. Delete a contact");
        System.out.println("6. Exit");
    }

    // Allows the user to enter information to create a new contact
    private static void addContact(ContactService service, Scanner scanner) {

        System.out.println("\n===== Add a Contact =====");

        // Gathers the required information from the user
        System.out.print("Enter contact ID: ");
        String contactID = scanner.nextLine();

        System.out.print("Enter first name: ");
        String firstName = scanner.nextLine();

        System.out.print("Enter last name: ");
        String lastName = scanner.nextLine();

        System.out.print("Enter phone number: ");
        String phoneNumber = scanner.nextLine();

        System.out.print("Enter address: ");
        String address = scanner.nextLine();

        // Attempts to create and add the contact
        try {
            Contact contact = new Contact(
                firstName, lastName, contactID, phoneNumber, address
            );

            service.addContact(contact);

            System.out.println("Contact successfully added!");

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Displays the information of an individual contact
    private static void displayContact(Contact contact) {

        System.out.println("------------------------------");
        System.out.println("Contact ID: " + contact.getContactID());
        System.out.println("First Name: " + contact.getFirstName());
        System.out.println("Last Name: " + contact.getLastName());
        System.out.println("Phone Number: " + contact.getPhoneNumber());
        System.out.println("Address: " + contact.getAddress());
        System.out.println("------------------------------");
    }

    // Allows the user to choose how all contacts are displayed
    private static void viewAllContacts(
            ContactService service, Scanner scanner) {

        System.out.println("\n===== View Contacts =====");
        System.out.println("1. View all contacts (unsorted)");
        System.out.println("2. View contacts alphabetically");
        System.out.println("3. Cancel");

        System.out.print("Enter your choice: ");
        String choice = scanner.nextLine();

        List<Contact> contacts;

        try {
            switch (choice) {
                case "1":
                    // Retrieves contacts without a guaranteed order
                    contacts = service.getAllContacts();
                    break;

                case "2":
                    // Retrieves contacts in alphabetical order
                    contacts = service.getAllContactsSorted();
                    break;

                case "3":
                    System.out.println("View cancelled.");
                    return;

                default:
                    System.out.println("Invalid choice.");
                    return;
            }

            if (contacts.isEmpty()) {
                System.out.println("No contacts found.");
                return;
            }

            // Displays each contact in the selected order
            for (Contact contact : contacts) {
                displayContact(contact);
            }

            System.out.println("Total contacts: " + contacts.size());

        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Allows the user to search by ID, full name, or name prefix
    private static void searchContact(
            ContactService service, Scanner scanner) {

        System.out.println("\n===== Search for a Contact =====");
        System.out.println("1. Search by contact ID");
        System.out.println("2. Search by full name");
        System.out.println("3. Search by name prefix");
        System.out.println("4. Cancel");

        System.out.print("Enter your choice: ");
        String choice = scanner.nextLine();

        try {
            switch (choice) {

                case "1":
                    // Searches for a contact using its unique ID
                    System.out.print("Enter contact ID: ");
                    String contactID = scanner.nextLine();

                    Contact contact = service.getContact(contactID);

                    if (contact == null) {
                        System.out.println("Contact not found.");
                    } else {
                        displayContact(contact);
                    }
                    break;

                case "2":
                    // Searches for contacts matching the full name
                    System.out.print("Enter full name: ");
                    String fullName = scanner.nextLine();

                    List<Contact> nameResults =
                            service.searchByName(fullName);

                    displaySearchResults(nameResults);
                    break;

                case "3":
                    // Searches for contacts using a name prefix
                    System.out.print("Enter name prefix: ");
                    String prefix = scanner.nextLine();

                    List<Contact> prefixResults =
                            service.searchByNamePrefix(prefix);

                    displaySearchResults(prefixResults);
                    break;

                case "4":
                    System.out.println("Search cancelled.");
                    break;

                default:
                    System.out.println("Invalid search choice.");
                    break;
            }

        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Displays all contacts returned by a search
    private static void displaySearchResults(List<Contact> results) {

        if (results.isEmpty()) {
            System.out.println("No matching contacts found.");
            return;
        }

        // Displays each matching contact
        for (Contact contact : results) {
            displayContact(contact);
        }

        System.out.println("Matching contacts: " + results.size());
    }

    // Allows the user to update an existing contact
    private static void updateContact(
            ContactService service, Scanner scanner) {

        System.out.println("\n===== Update a Contact =====");

        System.out.print("Enter contact ID: ");
        String contactID = scanner.nextLine();

        try {
            Contact contact = service.getContact(contactID);

            if (contact == null) {
                System.out.println("Contact not found.");
                return;
            }

            displayContact(contact);

            System.out.println("1. Update first name");
            System.out.println("2. Update last name");
            System.out.println("3. Update phone number");
            System.out.println("4. Update address");
            System.out.println("5. Cancel");

            System.out.print("Enter your choice: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    System.out.print("Enter new first name: ");
                    service.updateFirstName(
                        contactID, scanner.nextLine()
                    );
                    break;

                case "2":
                    System.out.print("Enter new last name: ");
                    service.updateLastName(
                        contactID, scanner.nextLine()
                    );
                    break;

                case "3":
                    System.out.print("Enter new phone number: ");
                    service.updatePhoneNumber(
                        contactID, scanner.nextLine()
                    );
                    break;

                case "4":
                    System.out.print("Enter new address: ");
                    service.updateAddress(
                        contactID, scanner.nextLine()
                    );
                    break;

                case "5":
                    System.out.println("Update cancelled.");
                    return;

                default:
                    System.out.println("Invalid choice.");
                    return;
            }

            System.out.println("Contact successfully updated!");

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // Allows the user to delete an existing contact
    private static void deleteContact(
            ContactService service, Scanner scanner) {

        System.out.println("\n===== Delete a Contact =====");

        System.out.print("Enter contact ID: ");
        String contactID = scanner.nextLine();

        try {
            Contact contact = service.getContact(contactID);

            if (contact == null) {
                System.out.println("Contact not found.");
                return;
            }

            displayContact(contact);

            // Asks for confirmation before deleting the contact
            System.out.print(
                "Are you sure you want to delete this contact? (Y/N): "
            );

            String confirmation = scanner.nextLine();

            if (!confirmation.equalsIgnoreCase("Y")) {
                System.out.println("Deletion cancelled.");
                return;
            }

            service.deleteContact(contactID);

            System.out.println("Contact successfully deleted!");

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
