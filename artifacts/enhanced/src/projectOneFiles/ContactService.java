
package projectOneFiles;

import java.util.List;

// Class used to manage contact operations and business logic
public class ContactService {

    // Repository used to store and retrieve contacts
    private final ContactRepository repository;

    // Default constructor that uses in-memory storage
    public ContactService() {
        this(new InMemoryContactRepository());
    }

    // Allows a different repository to be used for storing contacts
    public ContactService(ContactRepository repository) {

        // Makes sure a valid repository is provided
        if (repository == null) {
            throw new IllegalArgumentException("Repository cannot be null");
        }

        this.repository = repository;
    }

    // Retrieves a contact from the repository using its ID
    public Contact getContact(String contactID) {
        return repository.findById(contactID);
    }

    // Adds a new contact if the contact and its ID are valid
    public void addContact(Contact contact) {

        // Makes sure the contact isn't null
        if (contact == null) {
            throw new IllegalArgumentException("Contact cannot be null");
        }

        // Checks if the contact ID is already being used
        if (repository.existsById(contact.getContactID())) {
            throw new IllegalArgumentException("Contact ID already exists");
        }

        repository.save(contact);
    }

    // Deletes a contact if the given ID exists
    public void deleteContact(String contactID) {

        if (!repository.existsById(contactID)) {
            throw new IllegalArgumentException("Contact not found");
        }

        repository.deleteById(contactID);
    }

    // Updates the first name of an existing contact
    public void updateFirstName(String contactID, String firstName) {
        Contact contact = requireContact(contactID);
        contact.setFirstName(firstName);
        repository.save(contact);
    }

    // Updates the last name of an existing contact
    public void updateLastName(String contactID, String lastName) {
        Contact contact = requireContact(contactID);
        contact.setLastName(lastName);
        repository.save(contact);
    }

    // Updates the phone number of an existing contact
    public void updatePhoneNumber(String contactID, String phoneNumber) {
        Contact contact = requireContact(contactID);
        contact.setPhoneNumber(phoneNumber);
        repository.save(contact);
    }

    // Updates the address of an existing contact
    public void updateAddress(String contactID, String address) {
        Contact contact = requireContact(contactID);
        contact.setAddress(address);
        repository.save(contact);
    }

    // Retrieves a list of all the contacts currently stored
    public List<Contact> getAllContacts() {
        return repository.findAll();
    }

    // Searches for contacts that match the given full name
    public List<Contact> searchByName(String fullName) {
        return repository.findByName(fullName);
    }

    // Searches for contacts whose names start with the given prefix
    public List<Contact> searchByNamePrefix(String prefix) {
        return repository.findByNamePrefix(prefix);
    }

    // Retrieves all contacts in alphabetical order
    public List<Contact> getAllContactsSorted() {
        return repository.findAllSorted();
    }

    // Retrieves a contact and makes sure it exists before making changes
    private Contact requireContact(String contactID) {
        Contact contact = repository.findById(contactID);

        // Throws an exception if the contact couldn't be found
        if (contact == null) {
            throw new IllegalArgumentException("Contact not found");
        }

        return contact;
    }
}
