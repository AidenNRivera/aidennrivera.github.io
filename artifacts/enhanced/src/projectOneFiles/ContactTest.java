package projectOneFiles;

// Imported to use JUnit testing
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

// Main class for Contact Test
public class ContactTest {
	
	// @Test is used to declare that the method below is a tester method
	@Test
	void testContact() {
		
		// Creates a new contact to test
		Contact contact = new Contact("Alec", "Baldwin", "111212", "4072345151", "123 Beetlejuice Ave");
	
		// Verifies that getter methods return the values passed into the constructor
		assertTrue(contact.getFirstName().equals("Alec"));
		assertTrue(contact.getLastName().equals("Baldwin"));
		assertTrue(contact.getContactID().equals("111212"));
		assertTrue(contact.getPhoneNumber().equals("4072345151"));
		assertTrue(contact.getAddress().equals("123 Beetlejuice Ave"));
	}
	
	// Tester method for first name being too long
	@Test
	void testFirstNameTooLong() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			new Contact("AlecIsTooLong", "Baldwin", "111212", "4072345151", "123 Beetlejuice Ave");
		});
	}
	
	// Tester method for first name being null
	@Test
	void testFirstNameIsNull() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			new Contact(null, "Baldwin", "111212", "4072345151", "123 Beetlejuice Ave");
		});
	}
	
	// Tester method for last name being too long
	@Test
	void testLastNameTooLong() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			new Contact("Alec", "BaldwinIsTooLong", "111212", "4072345151", "123 Beetlejuice Ave");
		});
	}
	
	// Tester method for last name being null
	@Test
	void testLastNameIsNull() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			new Contact("Alec", null, "111212", "4072345151", "123 Beetlejuice Ave");
		});
	}
	
	// Tester method for contact ID being too long
	@Test
	void testContactIDTooLong() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			new Contact("Alec", "Baldwin", "11121245678", "4072345151", "123 Beetlejuice Ave");
		});
	}
	
	// Tester method for contact ID being null
	@Test
	void testContactIDIsNull() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			new Contact("Alec", "Baldwin", null, "4072345151", "123 Beetlejuice Ave");
		});
	}
	
	// Tester method for phone number being too short
	@Test
	void testPhoneNumberTooShort() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			new Contact("Alec", "Baldwin", "111212", "407234515", "123 Beetlejuice Ave");
		});
	}
	
	// Tester method for phone number being too long
	@Test 
	void testPhoneNumberTooLong() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			new Contact("Alec", "Baldwin", "111212", "40723451519", "123 Beetlejuice Ave");
		});
	}
	
	// Tester method for phone number being null
	@Test 
	void testPhoneNumberIsNull() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			new Contact("Alec", "Baldwin", "111212", null, "123 Beetlejuice Ave");
		});
	}
	
	// Tester method for address being too long
	@Test
	void testAddressTooLong() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			new Contact("Alec", "Baldwin", "111212", "4072345151", "123 Beetlejuice Ave A Good Movie");
		});
	}
	
	// Tester method for address being null
	@Test
	void testAddressIsNull() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> {
			new Contact("Alec", "Baldwin", "111212", "4072345151", null);
		});
	}

	// Tests if an empty first name is rejected
	@Test
	void testFirstNameIsEmpty() {
    	assertThrows(IllegalArgumentException.class, () -> {
        	new Contact("", "Smith", "001", "2025550100", "123 Test Ave");
    	});
	}

	// Tests if a last name containing only spaces is rejected
	@Test
	void testLastNameIsBlank() {
    	assertThrows(IllegalArgumentException.class, () -> {
        	new Contact("John", "   ", "001", "2025550100", "123 Test Ave");
    	});
	}
	
	// Tests if a phone number containing letters is rejected
	@Test
	void testPhoneNumberContainsLetters() {
    	assertThrows(IllegalArgumentException.class, () -> {
        	new Contact("John", "Smith", "001", "abcdefghij", "123 Test Ave");
    	});
	}

	// Makes sure an invalid update doesn't change the original phone number
	@Test
	void testInvalidPhoneNumberUpdate() {
    	Contact contact = new Contact("John", "Smith", "001", "2025550100", "123 Test Ave");
    	assertThrows(IllegalArgumentException.class, () -> {
        	contact.setPhoneNumber("abcdefghij");
    	});

    	assertEquals("2025550100", contact.getPhoneNumber());
	}
}
