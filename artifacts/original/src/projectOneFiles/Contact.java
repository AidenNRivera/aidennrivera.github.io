package projectOneFiles;

// Main class for Contact.java
public class Contact {
	
	private String firstName;
	private String lastName;
	private String contactID;
	private String phoneNumber;
	private String address;
	
	// Constructor inside the class that gathers contact information
	public Contact(String firstName, String lastName, String contactID, String phoneNumber, String address) {
		
		// Throws an exception if requirements aren't met
		if (firstName == null || firstName.length() > 10) {
			throw new IllegalArgumentException("Invalid first name");
		}
		if (lastName == null || lastName.length() > 10) {
			throw new IllegalArgumentException("Invalid last name");
		}
		if (contactID == null || contactID.length() > 10) {
			throw new IllegalArgumentException("Invalid contact ID");
		}
		if (phoneNumber == null || phoneNumber.length() != 10) {
			throw new IllegalArgumentException("Invalid phone number");
		}
		if (address == null || address.length() > 30) {
			throw new IllegalArgumentException("Invalid address");
		}
		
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
	
	// Setter that sets the first name, if requirements aren't met, throws an exception
	public void setFirstName(String firstName) {
		if (firstName == null || firstName.length() > 10) {
			throw new IllegalArgumentException("Invalid first name");
		}
		
		// Sets firstName variable to the set first name
		this.firstName = firstName;
	}
	
	// Getter to retrieve the last name
	public String getLastName() {
		return lastName;
	}
	
	// Setter that sets the last name, if requirements aren't met, throws an exception
	public void setLastName(String lastName) {
		if (lastName == null || lastName.length() > 10) {
			throw new IllegalArgumentException("Invalid last name");
		}
		
		// Sets lastName variable to the set last name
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
	
	// Setter that sets the phone number, if requirements aren't met, throws an exception
	public void setPhoneNumber(String phoneNumber) {
		if (phoneNumber == null || phoneNumber.length() != 10) {
			throw new IllegalArgumentException("Invalid phone number");
		}
		
		// Sets phonerNumber variable to the set phone number
		this.phoneNumber = phoneNumber;
	}
	
	// Getter to retrieve the address
	public String getAddress() {
		return address;
	}
	
	// Setter that sets the address, if requirements aren't met, throws an exception
	public void setAddress(String address) {
		if (address == null || address.length() > 30) {
			throw new IllegalArgumentException("Invalid address");
		}
		
		// Sets address variable to the set address
		this.address = address;
	}
}
