
package projectOneFiles;

import java.util.List;

// Interface that defines the operations used to store and retrieve contacts
public interface ContactRepository {

    // Adds a contact to the repository
    void save(Contact contact);

    // Retrieves a contact using its ID
    Contact findById(String contactID);

    // Checks if a contact with the given ID exists
    boolean existsById(String contactID);

    // Removes a contact using its ID
    void deleteById(String contactID);

    // Retrieves all of the contacts currently stored
    List<Contact> findAll();

    // Finds contacts that match the given full name
    List<Contact> findByName(String fullName);

    // Finds contacts whose full names begin with the given prefix
    List<Contact> findByNamePrefix(String prefix);

    // Retrieves all contacts in alphabetical order
    List<Contact> findAllSorted();
}
