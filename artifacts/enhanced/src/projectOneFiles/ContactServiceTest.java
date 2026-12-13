
package projectOneFiles;

// Imported to use JUnit testing
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

// Main class for Contact Service Test
public class ContactServiceTest {

    ContactService service = new ContactService();
    Contact contact = new Contact("Mia", "Goth", "202125", "4078117576", "4132 Pearl X Dr");

    @Test
    void testAddingContact() {
        service.addContact(contact);
        service.deleteContact(contact.getContactID());

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            service.deleteContact(contact.getContactID());
        });
    }

    @Test
    void testAddingDuplicateID() {

        service.addContact(contact);

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            service.addContact(contact);
        });
    }

    @Test
    void testDeletingUnavailableContact() {

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            service.deleteContact(contact.getContactID());
        });
    }

    @Test
    void testUpdatingFirstName() {
        service.addContact(contact);

        service.updateFirstName(contact.getContactID(), "MiaMia");

        Contact updatedFirstName = service.getContact(contact.getContactID());
        assertTrue(updatedFirstName.getFirstName().equals("MiaMia"));
    }

    @Test
    void testUpdatingFirstNameTooLong() {
        service.addContact(contact);

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            service.updateFirstName(contact.getContactID(), "MiaMiaButTooLong");
        });
    }

    @Test
    void testUpdatingLastName() {
        service.addContact(contact);

        service.updateLastName(contact.getContactID(), "GothGoth");

        Contact updatedLastName = service.getContact(contact.getContactID());
        assertTrue(updatedLastName.getLastName().equals("GothGoth"));
    }

    @Test
    void testUpdatingLastNameTooLong() {

        service.addContact(contact);

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            service.updateLastName(contact.getContactID(), "GothGothButTooLong");
        });
    }

    @Test
    void testUpdatingPhoneNumber() {
        service.addContact(contact);

        service.updatePhoneNumber(contact.getContactID(), "4078117577");

        Contact updatedPhone = service.getContact(contact.getContactID());
        assertTrue(updatedPhone.getPhoneNumber().equals("4078117577"));
    }

    @Test
    void testUpdatingPhoneNumberWrongLength() {
        service.addContact(contact);

        // Throws an exception if the phone number is too short
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            service.updatePhoneNumber(contact.getContactID(), "407811757");
        });

        // Throws an exception if the phone number is too long
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            service.updatePhoneNumber(contact.getContactID(), "40781175769");
        });
    }

    @Test
    void testUpdatingAddress() {

        service.addContact(contact);

        service.updateAddress(contact.getContactID(), "4132 Pearl X Rd");

        Contact updatedAddress = service.getContact(contact.getContactID());
        assertTrue(updatedAddress.getAddress().equals("4132 Pearl X Rd"));
    }

    @Test
    void testUpdatingAddressTooLong() {
        service.addContact(contact);

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            service.updateAddress(contact.getContactID(), "4132 Pearl X Rd Are Also Some Good Movies");
        });
    }

    // Tests if the service rejects a null contact
    @Test
    void testAddNullContact() {
        ContactService service = new ContactService();

        assertThrows(IllegalArgumentException.class, () -> {
            service.addContact(null);
        });
    }

    // Tests if all of the stored contacts can be retrieved
    @Test
    void testGetAllContacts() {
        ContactService service = new ContactService();

        Contact contact1 = new Contact("John", "Smith", "001", "2025550100", "123 Main St");
        Contact contact2 = new Contact("Jane", "Doe", "002", "2025550101", "456 Main St");

        service.addContact(contact1);
        service.addContact(contact2);

        assertEquals(2, service.getAllContacts().size());

        // Checks if each contact ID exists in the returned list
        assertTrue(service.getAllContacts().stream()
                .anyMatch(c -> c.getContactID().equals("001")));

        assertTrue(service.getAllContacts().stream()
                .anyMatch(c -> c.getContactID().equals("002")));
    }

    // Tests if an empty list is returned when no contacts are stored
    @Test
    void testGetAllContactsEmpty() {
        ContactService service = new ContactService();

        assertTrue(service.getAllContacts().isEmpty());
    }

    // Makes sure null is returned if the contact doesn't exist
    @Test
    void testGetNonexistentContact() {
        ContactService service = new ContactService();

        assertNull(service.getContact("999"));
    }

    // Tests if the service can use a repository provided to it
    @Test
    void testInjectedRepository() {
        ContactRepository repository = new InMemoryContactRepository();
        ContactService service = new ContactService(repository);

        Contact contact = new Contact("John", "Smith", "001", "2025550100", "123 Main St");

        service.addContact(contact);

        // Retrieves the contact stored in the injected repository
        Contact storedContact = repository.findById("001");

        // Makes sure the stored contact contains the correct information
        assertNotNull(storedContact);
        assertEquals(contact.getContactID(), storedContact.getContactID());
        assertEquals(contact.getFirstName(), storedContact.getFirstName());
        assertEquals(contact.getLastName(), storedContact.getLastName());
        assertEquals(contact.getPhoneNumber(), storedContact.getPhoneNumber());
        assertEquals(contact.getAddress(), storedContact.getAddress());
    }

    // Makes sure the service cannot be created without a valid repository
    @Test
    void testNullRepository() {
        assertThrows(IllegalArgumentException.class, () -> {
            new ContactService(null);
        });
    }
}
