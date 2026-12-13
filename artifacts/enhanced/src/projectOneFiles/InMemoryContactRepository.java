
package projectOneFiles;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.Set;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;

// Class used to store and manage contacts in memory
public class InMemoryContactRepository implements ContactRepository {

    private final HashMap<String, Contact> contacts;

    // Stores contact IDs by name to make searching and sorting easier
    private final TreeMap<String, Set<String>> nameIndex;

    // Keeps track of the name each contact ID was previously stored under
    private final HashMap<String, String> indexedNames;

    // Constructor used to initialize the data structures
    public InMemoryContactRepository() {
        contacts = new HashMap<>();
        nameIndex = new TreeMap<>();
        indexedNames = new HashMap<>();
    }

    // Creates a consistent name format for searching and sorting contacts
    private String normalizeName(Contact contact) {
        return (contact.getFirstName().trim() + " " +
                contact.getLastName().trim()).toLowerCase(Locale.ROOT);
    }

    // Creates a separate Contact object with the same information
    private Contact copyContact(Contact original) {
        return new Contact(
            original.getFirstName(),
            original.getLastName(),
            original.getContactID(),
            original.getPhoneNumber(),
            original.getAddress()
        );
    }

    // Removes a contact ID from its previous name index
    private void removeFromNameIndex(String contactID) {

        // Retrieves the name that was previously associated with this ID
        String oldName = indexedNames.remove(contactID);

        if (oldName == null) {
            return;
        }

        Set<String> contactIDs = nameIndex.get(oldName);

        if (contactIDs != null) {
            contactIDs.remove(contactID);

            // Removes the name completely if no contacts are using it
            if (contactIDs.isEmpty()) {
                nameIndex.remove(oldName);
            }
        }
    }

    // Saves a copy of a contact and updates the name index
    @Override
    public void save(Contact contact) {

        if (contact == null) {
            throw new IllegalArgumentException("Contact cannot be null");
        }

        String contactID = contact.getContactID();
        String normalizedName = normalizeName(contact);

        // Creates a copy before storing the contact
        Contact storedContact = copyContact(contact);

        // Removes the previous name entry before saving
        removeFromNameIndex(contactID);

        // Stores a separate copy instead of the original object
        contacts.put(contactID, storedContact);

        // Adds the contact ID to the correct name entry
        nameIndex.computeIfAbsent(
            normalizedName, key -> new HashSet<>()
        ).add(contactID);

        // Remembers which name this contact ID is indexed under
        indexedNames.put(contactID, normalizedName);
    }

    // Retrieves a copy of a contact using its ID
    @Override
    public Contact findById(String contactID) {

        Contact contact = contacts.get(contactID);

        // Returns a copy if the contact exists
        return contact == null ? null : copyContact(contact);
    }

    // Checks if a contact with the given ID exists
    @Override
    public boolean existsById(String contactID) {
        return contacts.containsKey(contactID);
    }

    // Removes a contact from both the HashMap and name index
    @Override
    public void deleteById(String contactID) {

        // Removes the contact from the name index first
        removeFromNameIndex(contactID);

        // Removes the contact from the main HashMap
        contacts.remove(contactID);
    }

    // Returns copies of all the stored contacts
    @Override
    public List<Contact> findAll() {

        List<Contact> results = new ArrayList<>();

        // Creates a separate copy of each stored contact
        for (Contact contact : contacts.values()) {
            results.add(copyContact(contact));
        }

        return results;
    }

    // Searches for contacts using their full name
    @Override
    public List<Contact> findByName(String fullName) {

        List<Contact> results = new ArrayList<>();

        // Returns an empty list if the search input is invalid
        if (fullName == null || fullName.isBlank()) {
            return results;
        }

        // Converts the search input into a consistent format
        String normalizedName = fullName.trim().toLowerCase(Locale.ROOT);

        // Retrieves the contact IDs associated with the name
        Set<String> contactIDs = nameIndex.get(normalizedName);

        if (contactIDs == null) {
            return results;
        }

        // Retrieves copies of the matching contacts
        for (String contactID : contactIDs) {
            Contact contact = contacts.get(contactID);

            if (contact != null) {
                results.add(copyContact(contact));
            }
        }

        return results;
    }

    // Searches for contacts whose names begin with the given prefix
    @Override
    public List<Contact> findByNamePrefix(String prefix) {

        List<Contact> results = new ArrayList<>();

        // Returns an empty list if the search input is invalid
        if (prefix == null || prefix.isBlank()) {
            return results;
        }

        // Converts the prefix into the same format as our stored names
        String normalizedPrefix = prefix.trim().toLowerCase(Locale.ROOT);

        // Starts searching from the first possible matching name
        for (Map.Entry<String, Set<String>> entry :
                nameIndex.tailMap(normalizedPrefix, true).entrySet()) {

            // Stops searching once the names no longer match the prefix
            if (!entry.getKey().startsWith(normalizedPrefix)) {
                break;
            }

            // Retrieves copies of all contacts associated with the name
            for (String contactID : entry.getValue()) {
                Contact contact = contacts.get(contactID);

                if (contact != null) {
                    results.add(copyContact(contact));
                }
            }
        }

        return results;
    }

    // Retrieves copies of all contacts in alphabetical order
    @Override
    public List<Contact> findAllSorted() {

        List<Contact> results = new ArrayList<>();

        // Loops through the names in alphabetical order
        for (Map.Entry<String, Set<String>> entry : nameIndex.entrySet()) {

            // Retrieves copies of all contacts associated with each name
            for (String contactID : entry.getValue()) {
                Contact contact = contacts.get(contactID);

                if (contact != null) {
                    results.add(copyContact(contact));
                }
            }
        }

        return results;
    }
}
