
package projectOneFiles;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// Class used to test SQLite database operations
public class SQLiteContactRepositoryTest {

    // Creates a temporary folder for each test
    @TempDir
    Path tempDir;

    private SQLiteContactRepository repository;
    private String databaseUrl;
    private Contact contact;

    // Creates a separate database before each test
    @BeforeEach
    void setUp() throws SQLException {

        // Creates the location for the temporary database
        Path databasePath = tempDir.resolve("test.db");

        databaseUrl = "jdbc:sqlite:" +
                databasePath.toAbsolutePath();

        // Creates the contacts table in the test database
        DatabaseManager.initializeDatabase(databaseUrl);

        // Connects the repository to the test database
        repository = new SQLiteContactRepository(databaseUrl);

        contact = new Contact(
            "John", "Smith", "001",
            "2025550100", "123 Main St"
        );
    }

    // Tests if a contact can be saved to SQLite
    @Test
    void testSaveContact() {
        repository.save(contact);

        assertTrue(repository.existsById("001"));
        assertEquals(1, repository.findAll().size());
    }

    // Makes sure searching for a nonexistent contact returns null
    @Test
    void testFindNonexistentContact() {
        assertNull(repository.findById("999"));
    }

    // Tests if saving an existing ID updates the contact
    @Test
    void testUpdateContact() {
        repository.save(contact);

        // Changes the phone number and saves the contact again
        contact.setPhoneNumber("2025550199");
        repository.save(contact);

        Contact updated = repository.findById("001");

        assertEquals("2025550199", updated.getPhoneNumber());
        assertEquals(1, repository.findAll().size());
    }

    // Tests if the repository can check whether a contact exists
    @Test
    void testExistsById() {
        repository.save(contact);

        assertTrue(repository.existsById("001"));
        assertFalse(repository.existsById("999"));
    }

    // Tests if a contact can be deleted from SQLite
    @Test
    void testDeleteContact() {
        repository.save(contact);

        repository.deleteById("001");

        assertFalse(repository.existsById("001"));
        assertNull(repository.findById("001"));
    }

    // Tests if all stored contacts can be retrieved
    @Test
    void testFindAllContacts() {
        Contact secondContact = new Contact(
            "Jane", "Doe", "002",
            "2025550101", "456 Main St"
        );

        repository.save(contact);
        repository.save(secondContact);

        List<Contact> results = repository.findAll();

        assertEquals(2, results.size());
    }

    // Tests case-insensitive searching with duplicate names
    @Test
    void testFindByName() {
        Contact secondContact = new Contact(
            "JOHN", "SMITH", "002",
            "2025550101", "456 Main St"
        );

        repository.save(contact);
        repository.save(secondContact);

        List<Contact> results =
                repository.findByName("john smith");

        assertEquals(2, results.size());
        assertEquals("001", results.get(0).getContactID());
        assertEquals("002", results.get(1).getContactID());
    }

    // Tests searching for contacts using a name prefix
    @Test
    void testFindByNamePrefix() {
        Contact secondContact = new Contact(
            "Jonathan", "Davis", "002",
            "2025550101", "456 Main St"
        );

        Contact thirdContact = new Contact(
            "Jane", "Doe", "003",
            "2025550102", "789 Main St"
        );

        repository.save(contact);
        repository.save(secondContact);
        repository.save(thirdContact);

        List<Contact> results =
                repository.findByNamePrefix("JO");

        assertEquals(2, results.size());

        assertTrue(results.stream().anyMatch(
            c -> c.getContactID().equals("001")
        ));

        assertTrue(results.stream().anyMatch(
            c -> c.getContactID().equals("002")
        ));
    }

    // Tests if contacts are returned alphabetically
    @Test
    void testFindAllSorted() {
        Contact secondContact = new Contact(
            "Alice", "Jones", "002",
            "2025550101", "456 Main St"
        );

        Contact thirdContact = new Contact(
            "Michael", "Brown", "003",
            "2025550102", "789 Main St"
        );

        repository.save(contact);
        repository.save(secondContact);
        repository.save(thirdContact);

        List<Contact> results = repository.findAllSorted();

        assertEquals(3, results.size());
        assertEquals("Alice", results.get(0).getFirstName());
        assertEquals("John", results.get(1).getFirstName());
        assertEquals("Michael", results.get(2).getFirstName());
    }

    // Makes sure saved contacts remain available across connections
    @Test
    void testDatabasePersistence() {
        repository.save(contact);

        // Creates a new repository using the same database file
        SQLiteContactRepository secondRepository =
                new SQLiteContactRepository(databaseUrl);

        Contact retrieved = secondRepository.findById("001");

        assertNotNull(retrieved);
        assertEquals("John", retrieved.getFirstName());
        assertEquals("Smith", retrieved.getLastName());
    }

    // Tests if ContactService can use the SQLite repository
    @Test
    void testServiceIntegration() {
        ContactService service = new ContactService(repository);

        service.addContact(contact);

        assertNotNull(service.getContact("001"));
        assertEquals(1, service.getAllContacts().size());

        // Updates the contact through the service
        service.updateFirstName("001", "Michael");

        assertEquals(
            "Michael",
            repository.findById("001").getFirstName()
        );

        service.deleteContact("001");

        assertFalse(repository.existsById("001"));
    }

    // Makes sure the repository rejects null contacts
    @Test
    void testSaveNullContact() {
        assertThrows(IllegalArgumentException.class, () -> {
            repository.save(null);
        });
    }

    // Makes sure ContactService rejects duplicate contact IDs
    @Test
    void testDuplicateContactID() {
        ContactService service = new ContactService(repository);

        Contact secondContact = new Contact(
            "Jane", "Doe", "001",
            "2025550101", "456 Main St"
        );

        service.addContact(contact);

        // The service should reject another contact using ID 001
        assertThrows(IllegalArgumentException.class, () -> {
            service.addContact(secondContact);
        });

        // Makes sure the original contact was not replaced
        assertEquals("John",
            repository.findById("001").getFirstName());

        assertEquals(1, repository.findAll().size());
    }

    // Makes sure invalid updates do not change stored information
    @Test
    void testInvalidContactInformation() {
        ContactService service = new ContactService(repository);

        service.addContact(contact);

        // Attempts to save a phone number that is too short
        assertThrows(IllegalArgumentException.class, () -> {
            service.updatePhoneNumber("001", "123");
        });

        // Makes sure the original phone number is still stored
        Contact storedContact = repository.findById("001");

        assertEquals("2025550100",
            storedContact.getPhoneNumber());
    }

    // Tests that SQL injection input cannot change the query
    @Test
    void testSQLInjectionProtection() {
        Contact secondContact = new Contact(
            "Jane", "Doe", "002",
            "2025550101", "456 Main St"
        );

        repository.save(contact);
        repository.save(secondContact);

        // Attempts to manipulate the SQL query using a contact ID
        String suspiciousInput = "' OR 1=1 --";

        // The input should not retrieve an unrelated contact
        assertNull(repository.findById(suspiciousInput));
        assertFalse(repository.existsById(suspiciousInput));

        // Attempts to delete contacts using the same input
        repository.deleteById(suspiciousInput);

        // Both original contacts should still exist
        assertTrue(repository.existsById("001"));
        assertTrue(repository.existsById("002"));

        assertEquals(2, repository.findAll().size());
    }

    // Makes sure database errors are reported when the table is missing
    @Test
    void testMissingDatabaseTable() {

        // Creates a separate database location without initializing it
        Path missingDatabasePath =
                tempDir.resolve("missing_table.db");

        String missingDatabaseUrl = "jdbc:sqlite:" +
                missingDatabasePath.toAbsolutePath();

        SQLiteContactRepository emptyRepository =
                new SQLiteContactRepository(missingDatabaseUrl);

        // The contacts table does not exist in this database
        assertThrows(IllegalStateException.class, () -> {
            emptyRepository.findAll();
        });
    }
}
