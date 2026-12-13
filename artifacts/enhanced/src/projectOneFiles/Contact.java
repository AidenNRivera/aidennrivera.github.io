package projectOneFiles;

// Main class for Contact.java
public class Contact {
	
	private String firstName;
	private String lastName;
	// Makes sure the contact ID can't be changed after creation
	private final String contactID;
	private String phoneNumber;
	private String address;
	
	// Constructor inside the class that gathers contact information
	public Contact(String firstName, String lastName, String contactID, String phoneNumber, String address) {
		
		// Checks if the contact information meets the requirements
    	validateText(firstName, 10, "first name");
    	validateText(lastName, 10, "last name");
    	validateText(contactID, 10, "contact ID");
    	validatePhoneNumber(phoneNumber);
    	validateText(address, 30, "address");
		
		// Sets the variables if the requirements are met
		this.firstName = firstName;
		this.lastName = lastName;
		this.contactID = contactID;
		this.phoneNumber = phoneNumber;
		this.address = address;
	}
	
	// Getter to retrieve the first name
	public String getFirstName() {
		return firstName;
	}
	
	// Validates and updates the first name of the contact
	public void setFirstName(String firstName) {
    	validateText(firstName, 10, "first name");
        this.firstName = firstName;
	}
	
	// Getter to retrieve the last name
	public String getLastName() {
		return lastName;
	}
	
	// Validates and updates the last name of the contact
	public void setLastName(String lastName) {
    	validateText(lastName, 10, "last name");
    	this.lastName = lastName;
	}
	
	// Getter to retrieve the contact ID, no setter since it is NOT settable via requirements
	public String getContactID() {
		return contactID;
	}
	
	// Getter to retrieve the phone number
	public String getPhoneNumber() {
		return phoneNumber;
	}
	
	// Makes sure the phone number is valid before updating it
	public void setPhoneNumber(String phoneNumber) {
    	validatePhoneNumber(phoneNumber);
    	this.phoneNumber = phoneNumber;
	}
	
	// Getter to retrieve the address
	public String getAddress() {
		return address;
	}
	
	// Validates and updates the address of the contact
	public void setAddress(String address) {
    	validateText(address, 30, "address");
    	this.address = address;
	}

	// Checks if the given field is blank, null, or exceeds its character limit
	private void validateText(String value, int maxLength, String fieldName) {
    	if (value == null || value.isBlank() || value.length() > maxLength) {
        	throw new IllegalArgumentException("Invalid " + fieldName);
    	}
	}

	// Makes sure the phone number contains exactly 10 digits
	private void validatePhoneNumber(String phoneNumber) {
    	if (phoneNumber == null || !phoneNumber.matches("[0-9]{10}")) {
    	    throw new IllegalArgumentException("Invalid phone number");
    	}
	}
}
