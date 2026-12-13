package projectOneFiles;

//Imported to use JUnit testing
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
}
