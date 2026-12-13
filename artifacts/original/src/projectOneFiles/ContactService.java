package projectOneFiles;

// Imported to utilize hashmaps
import java.util.HashMap;

// Main class for ContactService.java
public class ContactService {
	
	// Creates a hashmap that takes a string and a contact, named contacts
	private HashMap<String, Contact> contacts;
	
	// Method that initializes the hashmap
	public ContactService() {
		contacts = new HashMap<>();
	}
	
	// Getter used for testing
	public Contact getContact(String contactID) {
	    return contacts.get(contactID);
	}
	
	// Method that adds a contact to the hashmap
	public void addContact(Contact newContact) {
		
		// Creates an id variable that stores the contact ID from the new contact
		String id = newContact.getContactID();
		
		// If the hashmap finds the id already, throws an exception
		if (contacts.containsKey(id)) {
			throw new IllegalArgumentException("Invalid contact ID");
		}
		
		// Puts the contact inside the hashmap if requirements are met
		contacts.put(id, newContact);
	}
	
	// Method that deletes a contact from the hashmap
	public void deleteContact(String contactID) {
		
		// If the ID is not found inside of the hashmap, throws an exception
		if (!contacts.containsKey(contactID)) {
			throw new IllegalArgumentException("Contact not found");
		}
		
		// If requirements are met, removes the ID from the hashmap
		contacts.remove(contactID);
	}
	
	// Method that updates the first name connected to the ID
	public void updateFirstName(String contactID, String newFirstName) {
		
		// If the ID is not found inside of the hashmap, throws an exception
		if (!contacts.containsKey(contactID)) {
			throw new IllegalArgumentException("Contact not found");
		}
		
		// Creates a reference to the contact ID inside the hashmap
		Contact c = contacts.get(contactID);
		
		// Uses the reference to change the first name
		c.setFirstName(newFirstName);
	}
	
	
	// Method that updates the last name connected to the ID
	public void updateLastName(String contactID, String newLastName) {
		
		// If the ID is not found inside of the hashmap, throws an exception
		if (!contacts.containsKey(contactID)) {
			throw new IllegalArgumentException("Contact not found");
		}
		
		// Creates a reference to the contact ID inside the hashmap
		Contact c = contacts.get(contactID);
		
		// Uses the reference to change the last name
		c.setLastName(newLastName);
	}
	
	
	// Method that updates the phone number connected to the ID
	public void updatePhoneNumber(String contactID, String newPhoneNumber) {
		
		// If the ID is not found inside of the hashmap, throws an exception
		if (!contacts.containsKey(contactID)) {
			throw new IllegalArgumentException("Contact not found");
		}
		
		// Creates a reference to the contact ID inside the hashmap
		Contact c = contacts.get(contactID);
		
		// Uses the reference to change the phone number
		c.setPhoneNumber(newPhoneNumber);
	}
	
	// Method that updates the address connected to the ID
	public void updateAddress(String contactID, String newAddress) {
		
		// If the ID is not found inside of the hashmap, throws an exception
		if (!contacts.containsKey(contactID)) {
			throw new IllegalArgumentException("Contact not found");
		}
		
		// Creates a reference to the contact ID inside the hashmap
		Contact c = contacts.get(contactID);
		
		// Uses the reference to change the address
		c.setAddress(newAddress);
	}
}
