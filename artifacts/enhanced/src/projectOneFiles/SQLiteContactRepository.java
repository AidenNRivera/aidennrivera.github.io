
package projectOneFiles;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Class used to store and retrieve contacts using SQLite
public class SQLiteContactRepository implements ContactRepository {

    // Stores the database location used by this repository
    private final String databaseUrl;

    // Constructor that uses the main application database
    public SQLiteContactRepository() {
        this("jdbc:sqlite:contacts.db");
    }

    // Constructor that allows a different database to be used
    public SQLiteContactRepository(String databaseUrl) {

        if (databaseUrl == null || databaseUrl.isBlank()) {
            throw new IllegalArgumentException(
                "Database URL cannot be empty"
            );
        }

        this.databaseUrl = databaseUrl;
    }

    // Creates a Contact object using information from a database row
    private Contact createContact(ResultSet results) throws SQLException {
        return new Contact(
            results.getString("first_name"),
            results.getString("last_name"),
            results.getString("contact_id"),
            results.getString("phone_number"),
            results.getString("address")
        );
    }

    // Saves a new contact or updates an existing one
    @Override
    public void save(Contact contact) {

        if (contact == null) {
            throw new IllegalArgumentException("Contact cannot be null");
        }

        // Inserts a contact or updates it if the ID already exists
        String sql = """
            INSERT INTO contacts (
                contact_id,
                first_name,
                last_name,
                phone_number,
                address
            )
            VALUES (?, ?, ?, ?, ?)
            ON CONFLICT(contact_id) DO UPDATE SET
                first_name = excluded.first_name,
                last_name = excluded.last_name,
                phone_number = excluded.phone_number,
                address = excluded.address
            """;

        try (Connection connection = DatabaseManager.getConnection(databaseUrl);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            // Replaces each placeholder with the contact information
            statement.setString(1, contact.getContactID());
            statement.setString(2, contact.getFirstName());
            statement.setString(3, contact.getLastName());
            statement.setString(4, contact.getPhoneNumber());
            statement.setString(5, contact.getAddress());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Failed to save contact: " + e.getMessage(), e
            );
        }
    }

    // Retrieves a contact from the database using its ID
    @Override
    public Contact findById(String contactID) {

        String sql = """
            SELECT *
            FROM contacts
            WHERE contact_id = ?
            """;

        try (Connection connection = DatabaseManager.getConnection(databaseUrl);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, contactID);

            try (ResultSet results = statement.executeQuery()) {

                if (results.next()) {
                    return createContact(results);
                }
            }

            return null;

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Failed to retrieve contact: " + e.getMessage(), e
            );
        }
    }

    // Deletes a contact from the database using its ID
    @Override
    public void deleteById(String contactID) {

        String sql = "DELETE FROM contacts WHERE contact_id = ?";

        try (Connection connection = DatabaseManager.getConnection(databaseUrl);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, contactID);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Failed to delete contact: " + e.getMessage(), e
            );
        }
    }

    // Checks if a contact with the given ID exists in the database
    @Override
    public boolean existsById(String contactID) {

        String sql = "SELECT 1 FROM contacts WHERE contact_id = ?";

        try (Connection connection = DatabaseManager.getConnection(databaseUrl);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, contactID);

            try (ResultSet results = statement.executeQuery()) {
                return results.next();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Failed to check contact: " + e.getMessage(), e
            );
        }
    }

    // Retrieves all contacts currently stored in the database
    @Override
    public List<Contact> findAll() {

        List<Contact> contacts = new ArrayList<>();

        String sql = "SELECT * FROM contacts";

        try (Connection connection = DatabaseManager.getConnection(databaseUrl);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {

            // Converts each database row into a Contact object
            while (results.next()) {
                contacts.add(createContact(results));
            }

            return contacts;

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Failed to retrieve contacts: " + e.getMessage(), e
            );
        }
    }

    // Searches for contacts using their exact full name
    @Override
    public List<Contact> findByName(String fullName) {

        List<Contact> contacts = new ArrayList<>();

        if (fullName == null || fullName.isBlank()) {
            return contacts;
        }

        // Makes the search case-insensitive
        String normalizedName =
                fullName.trim().toLowerCase(Locale.ROOT);

        String sql = """
            SELECT *
            FROM contacts
            WHERE lower(trim(first_name) || ' ' || trim(last_name)) = ?
            ORDER BY contact_id
            """;

        try (Connection connection = DatabaseManager.getConnection(databaseUrl);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, normalizedName);

            try (ResultSet results = statement.executeQuery()) {

                // Adds each matching contact to the list
                while (results.next()) {
                    contacts.add(createContact(results));
                }
            }

            return contacts;

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Failed to search contacts by name: " + e.getMessage(), e
            );
        }
    }

    // Searches for contacts whose full names begin with a prefix
    @Override
    public List<Contact> findByNamePrefix(String prefix) {

        List<Contact> contacts = new ArrayList<>();

        if (prefix == null || prefix.isBlank()) {
            return contacts;
        }

        // Makes the search case-insensitive
        String normalizedPrefix =
                prefix.trim().toLowerCase(Locale.ROOT);

        String sql = """
            SELECT *
            FROM contacts
            WHERE substr(
                lower(trim(first_name) || ' ' || trim(last_name)),
                1,
                length(?)
            ) = ?
            ORDER BY lower(trim(first_name)),
                     lower(trim(last_name)),
                     contact_id
            """;

        try (Connection connection = DatabaseManager.getConnection(databaseUrl);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, normalizedPrefix);
            statement.setString(2, normalizedPrefix);

            try (ResultSet results = statement.executeQuery()) {

                // Adds each matching contact to the list
                while (results.next()) {
                    contacts.add(createContact(results));
                }
            }

            return contacts;

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Failed to search contacts by prefix: " + e.getMessage(), e
            );
        }
    }

    // Retrieves all contacts in alphabetical order
    @Override
    public List<Contact> findAllSorted() {

        List<Contact> contacts = new ArrayList<>();

        String sql = """
            SELECT *
            FROM contacts
            ORDER BY lower(trim(first_name)),
                     lower(trim(last_name)),
                     contact_id
            """;

        try (Connection connection = DatabaseManager.getConnection(databaseUrl);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {

            // Adds contacts in alphabetical order
            while (results.next()) {
                contacts.add(createContact(results));
            }

            return contacts;

        } catch (SQLException e) {
            throw new IllegalStateException(
                "Failed to retrieve sorted contacts: " + e.getMessage(), e
            );
        }
    }

    // Tests the repository using the main application database
    public static void main(String[] args) {

        try {
            DatabaseManager.initializeDatabase();

            SQLiteContactRepository repository =
                    new SQLiteContactRepository();

            System.out.println("===== SQLite Repository Test =====");

            // Retrieves all contacts from the main database
            List<Contact> contacts = repository.findAllSorted();

            for (Contact contact : contacts) {
                System.out.println(
                    contact.getContactID() + ": " +
                    contact.getFirstName() + " " +
                    contact.getLastName()
                );
            }

            System.out.println("Total contacts: " + contacts.size());

        } catch (SQLException | IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
