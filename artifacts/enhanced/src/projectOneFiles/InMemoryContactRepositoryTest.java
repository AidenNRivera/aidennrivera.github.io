
package projectOneFiles;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.util.List;

// Class used to test the functionality of the in-memory repository
public class InMemoryContactRepositoryTest {

    private ContactRepository repository;
    private Contact contact;

    // Creates a new repository and contact before each test
    @BeforeEach
    void setUp() {
        repository = new InMemoryContactRepository();

        contact = new Contact("John", "Smith", "001",
                              "2025550100", "123 Main St");
    }

    // Checks if two contacts contain the same information
    private void assertContactDataEquals(Contact expected, Contact actual) {
        assertNotNull(actual);
        assertEquals(expected.getContactID(), actual.getContactID());
        assertEquals(expected.getFirstName(), actual.getFirstName());
        assertEquals(expected.getLastName(), actual.getLastName());
        assertEquals(expected.getPhoneNumber(), actual.getPhoneNumber());
        assertEquals(expected.getAddress(), actual.getAddress());
    }

    // Checks if a list contains a contact with the given ID
    private boolean containsContactID(List<Contact> contacts, String contactID) {
        for (Contact current : contacts) {
            if (current.getContactID().equals(contactID)) {
                return true;
            }
        }

        return false;
    }

    // Tests if a contact can be saved in the repository
    @Test
    void testSaveContact() {
        repository.save(contact);

        assertContactDataEquals(contact, repository.findById("001"));
    }

    // Tests if a contact can be retrieved using its ID
    @Test
    void testFindById() {
        repository.save(contact);

        Contact result = repository.findById("001");

        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        assertEquals("Smith", result.getLastName());
    }

    // Makes sure null is returned if the contact doesn't exist
    @Test
    void testFindByInvalidId() {
        assertNull(repository.findById("999"));
    }

    // Tests if the repository can determine if a contact exists
    @Test
    void testExistsById() {
        repository.save(contact);

        assertTrue(repository.existsById("001"));
        assertFalse(repository.existsById("999"));
    }

    // Tests if a contact can be removed from the repository
    @Test
    void testDeleteContact() {
        repository.save(contact);
        repository.deleteById("001");

        assertFalse(repository.existsById("001"));
        assertNull(repository.findById("001"));
    }

    // Makes sure an existing contact can be updated without creating a duplicate
    @Test
    void testUpdateExistingContact() {
        repository.save(contact);

        Contact updatedContact = new Contact(
            "Michael", "Smith", "001",
            "2025550100", "123 Main St"
        );

        repository.save(updatedContact);

        assertEquals("Michael",
                     repository.findById("001").getFirstName());

        assertEquals(1, repository.findAll().size());
    }

    // Tests if all contacts stored in the repository can be retrieved
    @Test
    void testFindAllContacts() {
        Contact secondContact = new Contact(
            "Jane", "Doe", "002",
            "2025550101", "456 Main St"
        );

        repository.save(contact);
        repository.save(secondContact);

        List<Contact> contacts = repository.findAll();

        assertEquals(2, contacts.size());
        assertTrue(containsContactID(contacts, "001"));
        assertTrue(containsContactID(contacts, "002"));
    }

    // Makes sure modifying the returned list doesn't remove stored contacts
    @Test
    void testFindAllReturnsSeparateList() {
        repository.save(contact);

        List<Contact> contacts = repository.findAll();
        contacts.clear();

        assertTrue(contacts.isEmpty());
        assertTrue(repository.existsById("001"));
        assertEquals(1, repository.findAll().size());
    }

    // Tests if a contact can be found using its full name
    @Test
    void testFindByName() {
        repository.save(contact);

        List<Contact> results = repository.findByName("John Smith");

        assertEquals(1, results.size());
        assertTrue(containsContactID(results, "001"));
    }

    // Makes sure name searching works regardless of capitalization
    @Test
    void testFindByNameCaseInsensitive() {
        repository.save(contact);

        List<Contact> results = repository.findByName("JOHN SMITH");

        assertEquals(1, results.size());
        assertTrue(containsContactID(results, "001"));
    }

    // Tests if contacts with the same name can both be found
    @Test
    void testFindByNameDuplicates() {
        Contact secondContact = new Contact(
            "JOHN", "SMITH", "002",
            "2025550101", "456 Main St"
        );

        repository.save(contact);
        repository.save(secondContact);

        List<Contact> results = repository.findByName("john smith");

        assertEquals(2, results.size());
        assertTrue(containsContactID(results, "001"));
        assertTrue(containsContactID(results, "002"));
    }

    // Tests if searching by a name prefix returns matching contacts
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

        List<Contact> results = repository.findByNamePrefix("jo");

        assertEquals(2, results.size());
        assertTrue(containsContactID(results, "001"));
        assertTrue(containsContactID(results, "002"));
        assertFalse(containsContactID(results, "003"));
    }

    // Makes sure changing a name also updates the name index
    @Test
    void testNameIndexUpdates() {
        repository.save(contact);

        // Changes the contact's name and saves the updated information
        contact.setFirstName("Michael");
        repository.save(contact);

        // The old name should no longer return the contact
        assertTrue(repository.findByName("john smith").isEmpty());

        // The new name should return the updated contact
        List<Contact> results = repository.findByName("michael smith");

        assertEquals(1, results.size());
        assertTrue(containsContactID(results, "001"));
    }

    // Makes sure deleting a contact also removes its name index entry
    @Test
    void testNameIndexAfterDeletion() {
        repository.save(contact);

        repository.deleteById("001");

        assertTrue(repository.findByName("john smith").isEmpty());
        assertTrue(repository.findByNamePrefix("jo").isEmpty());
        assertFalse(repository.existsById("001"));
    }

    // Tests if contacts are returned in alphabetical order
    @Test
    void testFindAllSorted() {
        Contact secondContact = new Contact(
            "Alice", "Johnson", "002",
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

    // Tests if sorting an empty repository returns an empty list
    @Test
    void testFindAllSortedEmpty() {
        List<Contact> results = repository.findAllSorted();

        assertTrue(results.isEmpty());
    }

    // Makes sure updating a contact's name also updates its sorted position
    @Test
    void testSortedAfterNameUpdate() {
        Contact secondContact = new Contact(
            "Alice", "Johnson", "002",
            "2025550101", "456 Main St"
        );

        repository.save(contact);
        repository.save(secondContact);

        // Changes John's name so it should appear before Alice
        contact.setFirstName("Aaron");
        repository.save(contact);

        List<Contact> results = repository.findAllSorted();

        assertEquals(2, results.size());
        assertEquals("Aaron", results.get(0).getFirstName());
        assertEquals("Alice", results.get(1).getFirstName());
    }

    // Makes sure deleted contacts no longer appear in sorted results
    @Test
    void testSortedAfterDeletion() {
        Contact secondContact = new Contact(
            "Alice", "Johnson", "002",
            "2025550101", "456 Main St"
        );

        repository.save(contact);
        repository.save(secondContact);

        repository.deleteById("001");

        List<Contact> results = repository.findAllSorted();

        assertEquals(1, results.size());
        assertEquals("Alice", results.get(0).getFirstName());
        assertFalse(containsContactID(results, "001"));
    }

    // Makes sure changing the original contact doesn't change the saved copy
    @Test
    void testSaveCreatesDefensiveCopy() {
        repository.save(contact);

        // Changes the original contact after it has been saved
        contact.setFirstName("Michael");

        Contact storedContact = repository.findById("001");

        // The stored contact should still have its original name
        assertEquals("John", storedContact.getFirstName());
        assertEquals(1, repository.findByName("john smith").size());
        assertTrue(repository.findByName("michael smith").isEmpty());
    }

    // Makes sure modifying a retrieved contact doesn't change stored data
    @Test
    void testFindByIdReturnsDefensiveCopy() {
        repository.save(contact);

        // Retrieves and modifies a copy of the contact
        Contact retrievedContact = repository.findById("001");
        retrievedContact.setFirstName("Michael");

        // Retrieves the contact again to check its stored information
        Contact storedContact = repository.findById("001");

        assertEquals("John", storedContact.getFirstName());
        assertEquals(1, repository.findByName("john smith").size());
        assertTrue(repository.findByName("michael smith").isEmpty());
    }

    // Makes sure contacts returned in a list are separate copies
    @Test
    void testFindAllReturnsDefensiveCopies() {
        repository.save(contact);

        // Retrieves the list and modifies one of its contacts
        List<Contact> contacts = repository.findAll();
        contacts.get(0).setFirstName("Michael");

        // The stored contact should remain unchanged
        Contact storedContact = repository.findById("001");

        assertEquals("John", storedContact.getFirstName());
        assertEquals(1, repository.findByName("john smith").size());
    }

    // Makes sure modifying search results doesn't affect the name index
    @Test
    void testSearchReturnsDefensiveCopies() {
        repository.save(contact);

        // Changes a contact returned by exact-name searching
        Contact nameResult = repository.findByName("john smith").get(0);
        nameResult.setFirstName("Michael");

        // Changes a contact returned by prefix searching
        Contact prefixResult = repository.findByNamePrefix("jo").get(0);
        prefixResult.setLastName("Brown");

        // Changes a contact returned by alphabetical sorting
        Contact sortedResult = repository.findAllSorted().get(0);
        sortedResult.setFirstName("Alice");

        // Makes sure none of the changes affected the stored contact
        Contact storedContact = repository.findById("001");

        assertEquals("John", storedContact.getFirstName());
        assertEquals("Smith", storedContact.getLastName());

        // Makes sure the original name index still works correctly
        assertEquals(1, repository.findByName("john smith").size());
        assertEquals(1, repository.findByNamePrefix("jo").size());

        assertTrue(repository.findByName("michael smith").isEmpty());
        assertTrue(repository.findByName("john brown").isEmpty());
        assertTrue(repository.findByName("alice smith").isEmpty());
    }
}
