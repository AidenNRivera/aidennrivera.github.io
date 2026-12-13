
package projectOneFiles;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Class used to compare linear searching and TreeMap indexed searching
public class SearchPerformanceTest {

    // Number of contacts used for each performance comparison
    private static final int[] DATASET_SIZES = {
        100, 1000, 5000, 10000
    };

    // Number of searches performed before measuring execution time
    private static final int WARMUP_RUNS = 300;

    // Number of searches used for each measurement
    private static final int TEST_RUNS = 1000;

    // Stores search results so they are used during performance testing
    private static volatile int resultCount = 0;

    public static void main(String[] args) {

        System.out.println("===== Search Performance Comparison =====");
        System.out.println("Comparing linear search and TreeMap indexed search");
        System.out.println();

        // Runs a performance comparison for each dataset size
        for (int size : DATASET_SIZES) {
            runPerformanceTest(size);
        }
    }

    // Creates sample contacts and compares both search methods
    private static void runPerformanceTest(int size) {

        ContactRepository repository = new InMemoryContactRepository();

        // Creates the requested number of contacts
        for (int i = 0; i < size; i++) {

            String contactID = String.format(
                Locale.ROOT, "ID%08d", i
            );

            String firstName = String.format(
                Locale.ROOT, "Name%05d", i
            );

            Contact contact = new Contact(
                firstName,
                "Test",
                contactID,
                "2025550100",
                "123 Main St"
            );

            repository.save(contact);
        }

        // Retrieves the contacts for linear searching
        List<Contact> contacts = new ArrayList<>(repository.findAll());

        // Chooses the final generated contact as the search target
        String targetName = String.format(
            Locale.ROOT, "Name%05d Test", size - 1
        );

        // Makes sure both search methods return the correct contact
        List<Contact> linearResults = linearSearch(contacts, targetName);
        List<Contact> indexedResults = repository.findByName(targetName);

        if (linearResults.size() != 1 ||
                indexedResults.size() != 1 ||
                !linearResults.get(0).getContactID().equals(
                    indexedResults.get(0).getContactID())) {

            throw new IllegalStateException(
                "Search methods returned different results"
            );
        }

        // Performs warm-up searches before measuring performance
        for (int i = 0; i < WARMUP_RUNS; i++) {
            resultCount += linearSearch(contacts, targetName).size();
            resultCount += repository.findByName(targetName).size();
        }

        // Measures the average execution time of linear searching
        long linearStart = System.nanoTime();

        for (int i = 0; i < TEST_RUNS; i++) {
            resultCount += linearSearch(contacts, targetName).size();
        }

        long linearEnd = System.nanoTime();

        // Measures the average execution time of indexed searching
        long indexedStart = System.nanoTime();

        for (int i = 0; i < TEST_RUNS; i++) {
            resultCount += repository.findByName(targetName).size();
        }

        long indexedEnd = System.nanoTime();

        // Calculates the average time per search in nanoseconds
        double linearAverage =
                (double) (linearEnd - linearStart) / TEST_RUNS;

        double indexedAverage =
                (double) (indexedEnd - indexedStart) / TEST_RUNS;

        // Displays the results for the current dataset size
        System.out.println("Dataset Size: " + size + " contacts");

        System.out.printf(
            Locale.ROOT,
            "Linear Search Average: %.2f ns%n",
            linearAverage
        );

        System.out.printf(
            Locale.ROOT,
            "Indexed Search Average: %.2f ns%n",
            indexedAverage
        );

        // Calculates the performance difference between both methods
        if (indexedAverage > 0) {

            double speedup = linearAverage / indexedAverage;

            System.out.printf(
                Locale.ROOT,
                "Linear / Indexed Time Ratio: %.2fx%n",
                speedup
            );
        }

        System.out.println("----------------------------------------");
    }

    // Searches through every contact to find matching full names
    private static List<Contact> linearSearch(
            List<Contact> contacts, String fullName) {

        List<Contact> results = new ArrayList<>();

        // Normalizes the requested name before searching
        String normalizedName =
                fullName.trim().toLowerCase(Locale.ROOT);

        // Checks each contact to see if its full name matches
        for (Contact contact : contacts) {

            String contactName = (
                contact.getFirstName().trim() + " " +
                contact.getLastName().trim()
            ).toLowerCase(Locale.ROOT);

            if (contactName.equals(normalizedName)) {
                results.add(contact);
            }
        }

        return results;
    }
}
